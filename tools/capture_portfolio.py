#!/usr/bin/env python3
"""Two screenshots of the shipped app, driven through its own UI.

The app is the release APK, so there is no instrumentation to drive: this taps the screens the way
a person would, reading the view hierarchy between taps so a missing button says so instead of
tapping empty paper. The pictures go into the directory given on the command line.

The app is put into Arabic by the onboarding language step, which is the app's own setting and not
a system locale change, so the captures show the app as a learner who picked Arabic sees it.
"""

import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG = "com.eyadmkv.eduquest"
OUT = sys.argv[1] if len(sys.argv) > 1 else "captures"

AR_CONTINUE = "متابعة"
AR_FINISH = "ابدأ التعلّم"
AR_SKIP = "تخطَّ الآن"
AR_OPEN = "افتح"
AR_START_PRACTICE = "ابدأ التدريب"
AR_CHECK = "تحقق من الإجابة"
AR_OBJECTIVES = "ما ستتعلمه"
AR_WHY = "لماذا"
AR_ARABIC = "العربية"


def adb(*args, timeout=120):
    return subprocess.run(["adb", *args], capture_output=True, text=True, timeout=timeout)


def dump():
    """The current screen's nodes, as (text, clickable, bounds-centre) tuples."""
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    raw = adb("exec-out", "cat", "/sdcard/ui.xml").stdout
    start = raw.find("<?xml")
    if start < 0:
        return []
    try:
        root = ET.fromstring(raw[start:])
    except ET.ParseError:
        return []
    nodes = []
    for node in root.iter("node"):
        text = (node.get("text") or "").strip()
        desc = (node.get("content-desc") or "").strip()
        bounds = node.get("bounds") or ""
        match = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
        if not match:
            continue
        x1, y1, x2, y2 = map(int, match.groups())
        nodes.append(
            {
                "text": text,
                "desc": desc,
                "clickable": node.get("clickable") == "true",
                "centre": ((x1 + x2) // 2, (y1 + y2) // 2),
            }
        )
    return nodes


def log_screen(label):
    texts = [n["text"] for n in dump() if n["text"]]
    print(f"[{label}] on screen: {texts[:14]}", flush=True)


def tap(x, y, pause=0.8):
    adb("shell", "input", "tap", str(x), str(y))
    time.sleep(pause)


def wait_for(predicate, what, timeout=45):
    deadline = time.time() + timeout
    while time.time() < deadline:
        for node in dump():
            if predicate(node):
                return node
        time.sleep(1)
    log_screen(f"waiting for {what} timed out")
    raise SystemExit(f"never found {what}")


def tap_text(text, what=None, timeout=45, exact=True):
    def matches(node):
        value = node["text"] or node["desc"]
        return (value == text) if exact else (text in value)

    node = wait_for(matches, what or text, timeout)
    tap(*node["centre"])
    return node


def tap_first_option():
    """The first row a step offers: stage, grade, or an answer option."""
    for node in dump():
        if node["clickable"] and node["text"]:
            tap(*node["centre"])
            return node["text"]
    raise SystemExit("no clickable row on this step")


def shot(name):
    path = os.path.join(OUT, name)
    with open(path, "wb") as handle:
        result = subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=handle)
    if result.returncode != 0:
        raise SystemExit(f"screencap failed for {name}")
    print(f"wrote {path} ({os.path.getsize(path)} bytes)", flush=True)


def main():
    os.makedirs(OUT, exist_ok=True)
    adb("shell", "am", "force-stop", PKG)
    adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(6)
    log_screen("launch")

    # Onboarding, in Arabic: the language step is the app's own setting.
    if any(n["text"] == AR_ARABIC for n in dump()):
        tap_text(AR_ARABIC, "Arabic language option")
        time.sleep(2)
        log_screen("after choosing Arabic")

    for step in range(8):
        nodes = dump()
        texts = {n["text"] for n in nodes}
        if AR_FINISH in texts:
            tap_text(AR_FINISH, "finish")
            break
        if AR_SKIP in texts:
            tap_text(AR_SKIP, "skip subjects")
            continue
        # A step that asks for a stage or a grade has options and a Continue button; a step with
        # nothing to answer only has Continue.
        has_options = sum(1 for n in nodes if n["clickable"] and n["text"]) > 1
        if has_options and AR_CONTINUE in texts:
            picked = tap_first_option()
            print(f"picked option: {picked}", flush=True)
            time.sleep(0.6)
            tap_text(AR_CONTINUE, "continue")
        elif AR_CONTINUE in texts:
            tap_text(AR_CONTINUE, "continue")
        else:
            time.sleep(1)
    time.sleep(4)
    log_screen("home")

    # 1. A lesson: reading time and objectives.
    tap_text(AR_OPEN, "open the next lesson", exact=False)
    wait_for(lambda n: AR_OBJECTIVES in (n["text"] or ""), "the objectives heading")
    time.sleep(1.5)
    log_screen("lesson")
    shot("lesson-ar-1080x2400.png")

    # 2. A question, answered, with the explanation showing.
    tap_text(AR_START_PRACTICE, "start practice", exact=False)
    time.sleep(2)
    log_screen("quiz")
    answered = tap_first_option()
    print(f"answered with: {answered}", flush=True)
    time.sleep(0.6)
    tap_text(AR_CHECK, "check answer", exact=False)
    wait_for(lambda n: AR_WHY in (n["text"] or ""), "the explanation heading")
    time.sleep(1.2)
    log_screen("answered")
    shot("question-answered-ar-1080x2400.png")


if __name__ == "__main__":
    main()
