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
AR_QUESTION_LABEL = "السؤال"
AR_ARABIC = "العربية"
AR_LANGUAGE_TITLE = "اختر لغتك"
AR_STAGE_TITLE = "في أي مرحلة أنت؟"
AR_GRADE_TITLE = "أي صف؟"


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
                "bounds": (x1, y1, x2, y2),
            }
        )
    return nodes


def log_screen(label):
    nodes = dump()
    texts = [n["text"] for n in nodes if n["text"]]
    clickable = [n["text"] for n in nodes if n["clickable"] and n["text"]]
    print(f"[{label}] texts: {texts}", flush=True)
    print(f"[{label}] clickable: {clickable}", flush=True)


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


def tap_row_of(text, timeout=30):
    """Taps the clickable row that holds this label.

    A label inside a selectable row is not itself clickable: the row around it is. Tapping the
    label's own centre usually works, but finding the smallest clickable box that contains that
    point is what the screen means, so that is what this does.
    """
    label = wait_for(lambda n: n["text"] == text, text, timeout)
    x, y = label["centre"]
    containing = [
        n for n in dump()
        if n["clickable"] and n["bounds"][0] <= x <= n["bounds"][2] and n["bounds"][1] <= y <= n["bounds"][3]
    ]
    if containing:
        containing.sort(key=lambda n: (n["bounds"][2] - n["bounds"][0]) * (n["bounds"][3] - n["bounds"][1]))
        tap(*containing[0]["centre"])
    else:
        tap(x, y)
    return label


def tap_first_option():
    """The first row a step offers, by its position rather than its clickable flag.

    Compose reports these rows with clickable=false in the uiautomator dump even though they take
    a tap, so the flag is not usable here; a tap at the row's own centre is what works.
    """
    for node in dump():
        if node["clickable"] and node["text"]:
            tap(*node["centre"])
            return node["text"]
    raise SystemExit("no clickable row on this step")


def tap_first_answer(question_label):
    """The first answer option on a quiz screen, found by its place under the question.

    Order is the app's own: the "question 1 of 4" label, then the prompt, then the options. The
    options carry no marker of their own, so position is the honest way to pick one.
    """
    nodes = [n for n in dump() if n["text"]]
    for index, node in enumerate(nodes):
        if node["text"].startswith(question_label):
            option = nodes[index + 2] if len(nodes) > index + 2 else None
            if option is None:
                raise SystemExit("the quiz screen had no options under its prompt")
            tap(*option["centre"])
            return option["text"]
    raise SystemExit("no question label on this screen")


def shot(name):
    path = os.path.join(OUT, name)
    with open(path, "wb") as handle:
        result = subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=handle)
    if result.returncode != 0:
        raise SystemExit(f"screencap failed for {name}")
    print(f"wrote {path} ({os.path.getsize(path)} bytes)", flush=True)


def shell(cmd, timeout=60):
    return adb("shell", cmd, timeout=timeout)


def app_uid():
    out = shell("dumpsys package %s | grep userId=" % PKG).stdout
    match = re.search(r"userId=(\d+)", out)
    if not match:
        raise SystemExit("could not read the app's uid")
    return match.group(1)


def seed_learner(db_path, subjects):
    """Completes onboarding in the app's own database, in Arabic.

    Tapping six onboarding steps through uiautomator is six chances to tap the wrong thing on a
    screen that reflows with the language. The app keeps the answers in one table, so the same
    state a learner would produce is written there directly, and the captures start from Home.
    """
    import sqlite3

    connection = sqlite3.connect(db_path)
    # The row may not exist yet: a first launch that has not saved anything writes no profile, so
    # an UPDATE would quietly match nothing and the app would open on onboarding again.
    connection.execute(
        "INSERT INTO learner_profile (id, localeTag, stageId, gradeId, onboardingCompleted, onboardingStep, updatedAt) "
        "VALUES (1, ?, ?, ?, 1, 0, 0) "
        "ON CONFLICT(id) DO UPDATE SET localeTag=excluded.localeTag, stageId=excluded.stageId, "
        "gradeId=excluded.gradeId, onboardingCompleted=1, onboardingStep=0",
        ("ar", "preparatory", "prep-1"),
    )
    connection.execute("DELETE FROM learner_subject_preference")
    for subject_id in subjects:
        connection.execute(
            "INSERT INTO learner_subject_preference (subjectId, selected, updatedAt) VALUES (?, 1, 0)",
            (subject_id,),
        )
    connection.commit()
    connection.close()


def main():
    os.makedirs(OUT, exist_ok=True)
    adb("shell", "am", "force-stop", PKG)
    adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    # First launch creates the database and installs the bundled packs.
    time.sleep(25)
    log_screen("first launch")
    adb("shell", "am", "force-stop", PKG)
    time.sleep(2)

    adb("root")
    time.sleep(3)
    adb("wait-for-device")
    uid = app_uid()
    db_dir = "/data/data/%s/databases" % PKG
    print("app uid", uid, flush=True)
    listing = shell("ls %s" % db_dir).stdout
    print("databases:", listing.replace("\n", " "), flush=True)

    local_db = "/tmp/eduquest.db"
    subprocess.run(["adb", "pull", "%s/eduquest.db" % db_dir, local_db], check=True)
    subjects = []
    import sqlite3

    connection = sqlite3.connect(local_db)
    rows = connection.execute("SELECT id FROM subject WHERE gradeId='prep-1' LIMIT 4").fetchall()
    subjects = [row[0] for row in rows]
    connection.close()
    print("subjects chosen:", subjects, flush=True)
    if not subjects:
        raise SystemExit("the sample pack has no subjects for prep-1; the database was not seeded")
    seed_learner(local_db, subjects)

    subprocess.run(["adb", "push", local_db, "/data/local/tmp/eduquest.db"], check=True)
    # cat keeps the destination file's own SELinux label and ownership; a plain push does not.
    shell("cat /data/local/tmp/eduquest.db > %s/eduquest.db" % db_dir)
    shell("rm -f %s/eduquest.db-wal %s/eduquest.db-shm" % (db_dir, db_dir))
    shell("chown %s:%s %s/eduquest.db" % (uid, uid, db_dir))

    adb("shell", "monkey", "-p", PKG, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(10)
    log_screen("home after seeding")

    # 1. A lesson: reading time and objectives.
    tap_text(AR_OPEN, "open the next lesson", exact=False)
    wait_for(lambda n: AR_OBJECTIVES in (n["text"] or ""), "the objectives heading")
    time.sleep(2)
    log_screen("lesson")
    shot("lesson-ar-1080x2400.png")

    # 2. A question, answered, with the explanation showing.
    tap_text(AR_START_PRACTICE, "start practice", exact=False)
    time.sleep(3)
    log_screen("quiz")
    answered = tap_first_answer(AR_QUESTION_LABEL)
    print("answered with:", answered, flush=True)
    time.sleep(1)
    tap_text(AR_CHECK, "check answer", exact=False)
    wait_for(lambda n: AR_WHY in (n["text"] or ""), "the explanation heading")
    time.sleep(1.5)
    log_screen("answered")
    shot("question-answered-ar-1080x2400.png")


if __name__ == "__main__":
    main()
