#!/usr/bin/env python3
"""Builds the EDUQUEST challenge mockup sheet as one HTML file with one <section> per screen.

Screens are rendered one at a time with headless Chrome using #id, so each attachment is a
single phone screen. Every colour, radius and type size below is copied from the app's own
design tokens (core/designsystem/theme), and the fonts are the app's bundled TTFs.
"""
import pathlib

ROOT = pathlib.Path("/tmp/eduquest/app/src/main/res/font")
OUT = pathlib.Path("/tmp/mockups/mockups.html")

CSS = f"""
@font-face {{ font-family:'Inter'; src:url('file://{ROOT}/inter_regular.ttf'); font-weight:400; }}
@font-face {{ font-family:'Inter'; src:url('file://{ROOT}/inter_medium.ttf'); font-weight:500; }}
@font-face {{ font-family:'Inter'; src:url('file://{ROOT}/inter_semibold.ttf'); font-weight:600; }}
@font-face {{ font-family:'Inter'; src:url('file://{ROOT}/inter_bold.ttf'); font-weight:700; }}
@font-face {{ font-family:'Fraunces'; src:url('file://{ROOT}/fraunces_semibold.ttf'); font-weight:600; }}
@font-face {{ font-family:'Fraunces'; src:url('file://{ROOT}/fraunces_bold.ttf'); font-weight:700; }}
@font-face {{ font-family:'PlexArabic'; src:url('file://{ROOT}/plex_arabic_regular.ttf'); font-weight:400; }}
@font-face {{ font-family:'PlexArabic'; src:url('file://{ROOT}/plex_arabic_semibold.ttf'); font-weight:600; }}
@font-face {{ font-family:'PlexArabic'; src:url('file://{ROOT}/plex_arabic_bold.ttf'); font-weight:700; }}

:root {{
  --ink40:#22377F; --ink10:#0A1440; --ink90:#DEE4FF;
  --marigold40:#8A5A00; --marigold90:#FFE9B5; --marigold10:#2A1B00;
  --paper0:#FFFFFF; --paper50:#FBFAF6; --paper100:#F6F4EE; --paper200:#EFECE3; --paper300:#E6E2D8;
  --paper400:#D9D5C9; --paper600:#7C7A70; --paper700:#4C4A42; --paper900:#1B1A17;
  --success:#1F6B45; --success-container:#CDEEDC; --on-success-container:#06301C;
  --warning:#8A5300; --warning-container:#FFE7C2; --on-warning-container:#2C1700;
  --hairline:#E3DFD3;
}}
* {{ box-sizing:border-box; margin:0; padding:0; }}
body {{ background:#8f8d86; }}
section {{
  display:none; width:411px; height:891px; background:var(--paper50); color:var(--paper900);
  font-family:'Inter',sans-serif; position:relative; overflow:hidden;
  flex-direction:column; padding:0 20px;
}}
section:target {{ display:flex; }}
section[dir=rtl] {{ font-family:'PlexArabic',sans-serif; }}
section:target:not([dir=rtl]) .display {{ font-family:'Fraunces',serif; }}

.appbar {{ display:flex; align-items:center; gap:12px; height:64px; margin:0 -20px; padding:0 20px; }}
.appbar .back {{ width:24px; height:24px; }}
.appbar h1 {{ font-size:20px; line-height:27px; font-weight:600; letter-spacing:-0.2px; }}
.appbar .spacer {{ flex:1; }}

.card {{ background:var(--paper0); border:1px solid var(--hairline); border-radius:18px; padding:20px; }}
.card.tight {{ padding:16px; }}
.eyebrow {{ font-size:12px; line-height:17px; font-weight:600; letter-spacing:0.6px;
  text-transform:uppercase; color:var(--marigold40); }}
h2.display {{ font-size:30px; line-height:37px; font-weight:600; letter-spacing:-0.3px; margin-top:8px; }}
p.body {{ font-size:16px; line-height:25px; color:var(--paper700); margin-top:10px; }}
p.note {{ font-size:13px; line-height:19px; color:var(--paper700); }}

.rules {{ display:flex; flex-direction:column; gap:12px; margin-top:16px; }}
.rule {{ display:flex; align-items:center; gap:12px; font-size:14px; line-height:22px; }}
.rule .dot {{ width:32px; height:32px; border-radius:10px; background:var(--ink90); color:var(--ink10);
  display:flex; align-items:center; justify-content:center; font-size:13px; font-weight:600; flex:none; }}
.rule b {{ font-weight:600; }}

.btn {{ height:52px; border-radius:14px; display:flex; align-items:center; justify-content:center;
  font-size:14px; font-weight:600; letter-spacing:0.07px; }}
.btn.primary {{ background:var(--ink40); color:#fff; }}
.btn.secondary {{ background:transparent; color:var(--ink40); border:1px solid var(--paper400); }}
.btn.text {{ background:transparent; color:var(--ink40); }}
.btn.disabled {{ background:var(--paper200); color:var(--paper600); }}
.footer {{ margin-top:auto; padding-bottom:24px; display:flex; flex-direction:column; gap:8px; }}

.chip {{ display:inline-flex; align-items:center; gap:8px; height:36px; padding:0 14px; border-radius:999px;
  background:var(--marigold90); color:var(--marigold10); font-size:14px; font-weight:600; }}
.chip.calm {{ background:var(--paper200); color:var(--paper700); }}
.chip.ok {{ background:var(--success-container); color:var(--on-success-container); }}
.timerbar {{ display:flex; height:6px; border-radius:999px; background:var(--paper200); overflow:hidden; margin-top:10px; }}
.timerbar > i {{ flex:none; display:block; height:6px; width:66%; background:var(--marigold40); }}

.qmeta {{ display:flex; align-items:center; justify-content:space-between; margin-top:8px; }}
.qmeta .of {{ font-size:13px; font-weight:600; color:var(--paper600); }}
h3.q {{ font-size:22px; line-height:29px; font-weight:600; margin-top:14px; }}
.options {{ display:flex; flex-direction:column; gap:10px; margin-top:16px; }}
.option {{ display:flex; align-items:center; gap:12px; min-height:56px; padding:12px 16px;
  background:var(--paper0); border:1px solid var(--paper300); border-radius:14px; font-size:16px; }}
.option.sel {{ border:2px solid var(--ink40); background:var(--ink90); padding:11px 15px; }}
.option .key {{ width:26px; height:26px; border-radius:999px; border:1px solid var(--paper400);
  display:flex; align-items:center; justify-content:center; font-size:12px; font-weight:600; flex:none;
  color:var(--paper700); background:var(--paper0); }}
.option.sel .key {{ background:var(--ink40); color:#fff; border-color:var(--ink40); }}

.score {{ font-family:'Fraunces',serif; font-size:44px; line-height:50px; font-weight:600; }}
section[dir=rtl] .score {{ font-family:'PlexArabic',sans-serif; }}
.ledger {{ display:flex; flex-direction:column; gap:2px; margin-top:8px; }}
.ledger .row {{ display:flex; justify-content:space-between; align-items:center; height:44px;
  font-size:14px; border-top:1px solid var(--hairline); }}
.ledger .row:first-child {{ border-top:none; }}
.ledger .row b {{ font-weight:600; font-size:15px; }}
.big-icon {{ width:64px; height:64px; border-radius:999px; display:flex; align-items:center;
  justify-content:center; font-size:28px; }}
.big-icon.ok {{ background:var(--success-container); color:var(--on-success-container); }}
.big-icon.lock {{ background:var(--paper200); color:var(--paper700); }}

.bar {{ display:flex; height:8px; border-radius:999px; background:var(--paper200); overflow:hidden; }}
.bar > i {{ flex:none; display:block; height:8px; background:var(--ink40); }}
.bar.ok > i {{ background:var(--success); }}
.meter-head {{ display:flex; align-items:baseline; justify-content:space-between; }}
.meter-head .pct {{ font-family:'Fraunces',serif; font-size:25px; line-height:32px; font-weight:600; }}
section[dir=rtl] .meter-head .pct {{ font-family:'PlexArabic',sans-serif; }}

.checklist {{ display:flex; flex-direction:column; gap:10px; margin-top:14px; }}
.check {{ display:flex; align-items:center; gap:10px; font-size:14px; color:var(--paper700); }}
.check .tick {{ width:22px; height:22px; border-radius:999px; background:var(--success-container);
  color:var(--on-success-container); display:flex; align-items:center; justify-content:center;
  font-size:12px; flex:none; }}
.check .open {{ width:22px; height:22px; border-radius:999px; border:1.5px solid var(--paper400); flex:none; }}
.check.pending {{ color:var(--paper900); font-weight:600; }}
"""


def rules_block(items):
    rows = "".join(
        f'<div class="rule"><span class="dot">{badge}</span><span>{text}</span></div>'
        for badge, text in items
    )
    return f'<div class="rules">{rows}</div>'


def appbar(title, rtl=False):
    chevron = "›" if rtl else "‹"
    return f'<div class="appbar"><span class="back" style="font-size:26px;color:var(--paper700)">{chevron}</span><h1>{title}</h1><span class="spacer"></span></div>'


# ---------------------------------------------------------------- timed challenge

def timed_entry(t):
    return f"""
{appbar(t['bar'])}
<div class="card" style="margin-top:8px">
  <div class="eyebrow">{t['eyebrow']}</div>
  <h2 class="display">{t['title']}</h2>
  <p class="body">{t['body']}</p>
  {rules_block([(t['n1'], t['r1']), (t['n2'], t['r2']), ("•", t['r3'])])}
</div>
<div class="card tight" style="margin-top:12px;background:var(--paper100);border-color:var(--paper200)">
  <p class="note">{t['a11y']}</p>
</div>
<div class="footer">
  <div class="btn primary">{t['start']}</div>
  <div class="btn text">{t['later']}</div>
</div>"""


def timed_progress(t):
    options = "".join(
        f'<div class="option{" sel" if sel else ""}"><span class="key">{k}</span><span>{label}</span></div>'
        for k, label, sel in t['options']
    )
    return f"""
{appbar(t['bar'])}
<div class="qmeta">
  <span class="of">{t['of']}</span>
  <span class="chip">{t['timer']}</span>
</div>
<div class="timerbar"><i></i></div>
<p class="note" style="margin-top:8px;color:var(--success)">{t['extra']}</p>
<h3 class="q">{t['q']}</h3>
<div class="options">{options}</div>
<div class="footer">
  <div class="btn primary">{t['next']}</div>
</div>"""


def timed_result(t):
    return f"""
{appbar(t['bar'])}
<div class="card" style="margin-top:8px">
  <div class="score">{t['score']}</div>
  <p class="note" style="margin-top:2px">{t['scoreLabel']}</p>
  <div class="ledger">
    <div class="row"><span>{t['wrong']}</span><b>{t['wrongN']}</b></div>
    <div class="row"><span>{t['skipped']}</span><b>{t['skippedN']}</b></div>
    <div class="row"><span>{t['time']}</span><b>{t['timeN']}</b></div>
  </div>
</div>
<div class="footer">
  <div class="btn primary">{t['review']}</div>
  <div class="btn secondary">{t['again']}</div>
  <div class="btn text">{t['done']}</div>
</div>"""


def timed_locked(t):
    return f"""
{appbar(t['bar'])}
<div class="card" style="margin-top:8px">
  <div class="big-icon lock">🔒</div>
  <h2 class="display" style="font-size:25px;line-height:32px;margin-top:16px">{t['title']}</h2>
  <p class="body">{t['body']}</p>
  <div class="meter-head" style="margin-top:18px">
    <span class="of" style="font-size:13px;font-weight:600;color:var(--paper600)">{t['have']}</span>
    <span class="pct" style="font-size:17px">{t['haveN']}</span>
  </div>
  <div class="bar" style="margin-top:8px"><i style="width:62%"></i></div>
</div>
<div class="footer">
  <div class="btn primary">{t['go']}</div>
</div>"""


# ---------------------------------------------------------------- topic mastery

def mastery_entry(t):
    return f"""
{appbar(t['bar'])}
<div class="card" style="margin-top:8px">
  <div class="eyebrow">{t['eyebrow']}</div>
  <h2 class="display">{t['title']}</h2>
  <div class="meter-head" style="margin-top:18px">
    <span class="of" style="font-size:13px;font-weight:600;color:var(--paper600)">{t['masteryLabel']}</span>
    <span class="pct">{t['pct']}</span>
  </div>
  <div class="bar" style="margin-top:8px"><i style="width:62%"></i></div>
  <p class="body" style="margin-top:16px">{t['body']}</p>
</div>
<div class="card tight" style="margin-top:12px;background:var(--paper100);border-color:var(--paper200)">
  <p class="note">{t['a11y']}</p>
</div>
<div class="footer">
  <div class="btn primary">{t['start']}</div>
  <div class="btn text">{t['later']}</div>
</div>"""


def mastery_progress(t):
    options = "".join(
        f'<div class="option{" sel" if sel else ""}"><span class="key">{k}</span><span>{label}</span></div>'
        for k, label, sel in t['options']
    )
    return f"""
{appbar(t['bar'])}
<div class="qmeta">
  <span class="of">{t['of']}</span>
  <span class="chip calm">{t['topic']}</span>
</div>
<div class="bar" style="margin-top:12px"><i style="width:50%"></i></div>
<h3 class="q">{t['q']}</h3>
<div class="options">{options}</div>
<div class="footer">
  <div class="btn primary">{t['next']}</div>
</div>"""


def mastery_result(t):
    return f"""
{appbar(t['bar'])}
<div class="card" style="margin-top:8px">
  <div class="big-icon ok">✓</div>
  <h2 class="display" style="font-size:25px;line-height:32px;margin-top:16px">{t['title']}</h2>
  <p class="body">{t['body']}</p>
  <div class="ledger">
    <div class="row"><span>{t['correct']}</span><b>{t['correctN']}</b></div>
    <div class="row"><span>{t['threshold']}</span><b>{t['thresholdN']}</b></div>
    <div class="row"><span>{t['time']}</span><b>{t['timeN']}</b></div>
  </div>
</div>
<div class="footer">
  <div class="btn primary">{t['back']}</div>
  <div class="btn secondary">{t['review']}</div>
</div>"""


def mastery_locked(t):
    return f"""
{appbar(t['bar'])}
<div class="card" style="margin-top:8px">
  <div class="big-icon lock">🔒</div>
  <h2 class="display" style="font-size:25px;line-height:32px;margin-top:16px">{t['title']}</h2>
  <p class="body">{t['body']}</p>
  <div class="checklist">
    <div class="check"><span class="tick">✓</span><span>{t['c1']}</span></div>
    <div class="check"><span class="tick">✓</span><span>{t['c2']}</span></div>
    <div class="check"><span class="tick">✓</span><span>{t['c3']}</span></div>
    <div class="check pending"><span class="open"></span><span>{t['c4']}</span></div>
  </div>
</div>
<div class="footer">
  <div class="btn primary">{t['go']}</div>
</div>"""


EN = {
    "timed_entry": dict(
        bar="Timed challenge", eyebrow="Fractions · Mathematics", title="Fractions timed challenge",
        body="Answer as many questions as you can before the clock runs out. The timer starts when you tap start and keeps running while you think.",
        r1="questions in this challenge", r2="on the clock", r3="your score is the answers you get right",
        n1="10", n2="5:00",
        a11y="The time left is always written in words and numbers, not only as a bar. With large text on, the clock gives you 1.5 times the time, so the challenge stays the same challenge.",
        start="Start challenge", later="Not now"),
    "timed_progress": dict(
        bar="Timed challenge", of="Question 3 of 10", timer="4:12 left",
        extra="Extra time on · 1.5× the clock",
        q="Which fraction is equivalent to 3/4?",
        options=[("A", "6/8", True), ("B", "4/5", False), ("C", "2/3", False), ("D", "5/6", False)],
        next="Next question"),
    "timed_result": dict(
        bar="Timed challenge", score="7 / 10", scoreLabel="answers correct", correct="Correct", correctN="7",
        wrong="Wrong", wrongN="2", skipped="Skipped", skippedN="1", time="Time used", timeN="3:48 of 5:00",
        review="Review answers", again="Try again", done="Done"),
    "timed_locked": dict(
        bar="Timed challenge", title="This challenge is locked",
        body="A timed challenge opens once Fractions has 10 reviewed questions. It has 5 so far.",
        have="Reviewed questions", haveN="5 / 10", go="Go to the unit"),
    "mastery_entry": dict(
        bar="Topic mastery", eyebrow="Fractions · Mathematics", title="Show the topic is yours",
        masteryLabel="Topic mastery", pct="62%", body="A mastery challenge draws on every lesson in this topic. Pass it and the topic is marked mastered.",
        a11y="It takes about 8 minutes and there is no clock on this one, so you can think.",
        start="Start mastery challenge", later="Not now"),
    "mastery_progress": dict(
        bar="Mastery check", of="Question 4 of 10", topic="Fractions",
        q="Which is larger, 2/3 or 3/4?",
        options=[("A", "2/3", False), ("B", "3/4", True), ("C", "They are equal", False), ("D", "Cannot tell", False)],
        next="Next question"),
    "mastery_result": dict(
        bar="Mastery check", title="Fractions is mastered",
        body="You answered enough of the topic correctly to mark it mastered. It stays mastered, even if a later attempt goes worse.",
        correct="Correct answers", correctN="8 of 10", threshold="Needed to master", thresholdN="7 of 10",
        time="Time taken", timeN="7:12", back="Back to the topic", review="Review answers"),
    "mastery_locked": dict(
        bar="Topic mastery", title="Mastery opens after the lessons",
        body="A topic is only checked once you have finished its lessons, so the challenge can draw on all of them.",
        c1="Lesson 1 · What a fraction is", c2="Lesson 2 · Equivalent fractions",
        c3="Lesson 3 · Comparing fractions", c4="Lesson 4 · Fractions of an amount",
        go="Continue lesson 4"),
}

AR = {
    "timed_entry": dict(
        bar="تحدٍّ موقوت", eyebrow="الكسور · الرياضيات", title="تحدي الكسور الموقوت",
        body="أجب عن أكبر عدد من الأسئلة قبل انتهاء الوقت. تبدأ الساعة عند الضغط على ابدأ، ولا تتوقف وأنت تفكر.",
        r1="أسئلة في هذا التحدي", r2="على الساعة", r3="درجتك هي الإجابات الصحيحة",
        n1="١٠", n2="٥:٠٠",
        a11y="يظهر الوقت المتبقي دائمًا بالكلمات والأرقام، لا كشريط فقط. ومع تكبير الخط تحصل على وقت إضافي مقداره مرة ونصف، فيبقى التحدي كما هو.",
        start="ابدأ التحدي", later="ليس الآن"),
    "timed_progress": dict(
        bar="تحدٍّ موقوت", of="السؤال ٣ من ١٠", timer="٤:١٢ متبقية",
        extra="الوقت الإضافي مُفعَّل · مرة ونصف",
        q="أي كسر يكافئ ٣/٤؟",
        options=[("أ", "٦/٨", True), ("ب", "٤/٥", False), ("ج", "٢/٣", False), ("د", "٥/٦", False)],
        next="السؤال التالي"),
    "timed_result": dict(
        bar="تحدٍّ موقوت", score="٧ من ١٠", scoreLabel="إجابات صحيحة", correct="صحيحة", correctN="٧",
        wrong="خاطئة", wrongN="٢", skipped="متروكة", skippedN="١", time="الوقت المستغرق", timeN="٣:٤٨ من ٥:٠٠",
        review="راجع الإجابات", again="أعد المحاولة", done="تم"),
    "timed_locked": dict(
        bar="تحدٍّ موقوت", title="هذا التحدي مغلق",
        body="يُفتح التحدي الموقوت عندما يصبح في الكسور ١٠ أسئلة مراجَعة. لديك ٥ حتى الآن.",
        have="أسئلة مراجَعة", haveN="٥ من ١٠", go="انتقل إلى الوحدة"),
    "mastery_entry": dict(
        bar="إتقان الموضوع", eyebrow="الكسور · الرياضيات", title="أثبت إتقانك للموضوع",
        masteryLabel="إتقان الموضوع", pct="٦٢٪", body="يجمع تحدّي الإتقان أسئلة من كل دروس الموضوع. اجتَزه ليُسجَّل الموضوع متقَنًا.",
        a11y="يستغرق نحو ٨ دقائق، ولا ساعة في هذا التحدي، فلك أن تفكر على راحتك.",
        start="ابدأ تحدّي الإتقان", later="ليس الآن"),
    "mastery_progress": dict(
        bar="فحص الإتقان", of="السؤال ٤ من ١٠", topic="الكسور",
        q="أيهما أكبر، ٢/٣ أم ٣/٤؟",
        options=[("أ", "٢/٣", False), ("ب", "٣/٤", True), ("ج", "متساويان", False), ("د", "لا يمكن الحكم", False)],
        next="السؤال التالي"),
    "mastery_result": dict(
        bar="فحص الإتقان", title="أتقنت الكسور",
        body="أجبت عن عدد كافٍ من أسئلة الموضوع لتُسجّله متقَنًا. ويبقى متقَنًا حتى لو جاءت محاولة لاحقة أضعف.",
        correct="إجابات صحيحة", correctN="٨ من ١٠", threshold="المطلوب للإتقان", thresholdN="٧ من ١٠",
        time="الوقت المستغرق", timeN="٧:١٢", back="العودة إلى الموضوع", review="راجع الإجابات"),
    "mastery_locked": dict(
        bar="إتقان الموضوع", title="يُفتح الإتقان بعد الدروس",
        body="لا يُفحص الموضوع إلا بعد إنهاء دروسه، حتى يستند التحدي إليها كلها.",
        c1="الدرس ١ · ما الكسر", c2="الدرس ٢ · الكسور المتكافئة",
        c3="الدرس ٣ · مقارنة الكسور", c4="الدرس ٤ · كسر من مقدار",
        go="أكمل الدرس ٤"),
}

ARZ = {
    "timed_entry": dict(
        bar="تحدي بوقت", eyebrow="الكسور · رياضة", title="تحدي الكسور بوقت",
        body="جاوب على قد ما تقدر قبل ما الوقت يخلص. الساعة بتبدأ لما تدوس ابدأ، وبتفضل تجري وانت بتفكر.",
        r1="أسئلة في التحدي", r2="على الساعة", r3="درجتك هي الإجابات الصح",
        n1="١٠", n2="٥:٠٠",
        a11y="الوقت اللي فاضل بيظهر دايمًا بالكلام والأرقام، مش شريط لوحده. ولما تكبّر الخط بيبقى معاك وقت زيادة مرة ونص، فالتحدي بيفضل هو هو.",
        start="ابدأ التحدي", later="مش دلوقتي"),
    "mastery_entry": dict(
        bar="إتقان الموضوع", eyebrow="الكسور · رياضة", title="خلّي الموضوع بتاعك",
        masteryLabel="إتقان الموضوع", pct="٦٢٪", body="تحدي الإتقان بيجمع أسئلة من كل دروس الموضوع. عُدّيه والموضوع يتسجل متقن.",
        a11y="بياخد حوالي ٨ دقايق، ومفيش ساعة في التحدي ده، فخد وقتك في التفكير.",
        start="ابدأ تحدي الإتقان", later="مش دلوقتي"),
}

ARZ["timed_result"] = dict(
    bar="تحدي بوقت", score="٧ من ١٠", scoreLabel="إجابات صح", correct="صح", correctN="٧",
    wrong="غلط", wrongN="٢", skipped="سايب", skippedN="١", time="الوقت اللي أخدته", timeN="٣:٤٨ من ٥:٠٠",
    review="راجع الإجابات", again="جرّب تاني", done="خلاص")

SCREENS = [
    ("a1-timed-entry-en", timed_entry, EN, False),
    ("a1-timed-entry-ar", timed_entry, AR, True),
    ("a1-timed-entry-arz", timed_entry, ARZ, True),
    ("a2-timed-progress-en", timed_progress, EN, False),
    ("a2-timed-progress-ar", timed_progress, AR, True),
    ("a3-timed-result-en", timed_result, EN, False),
    ("a3-timed-result-ar", timed_result, AR, True),
    ("a3-timed-result-arz", timed_result, ARZ, True),
    ("a4-timed-locked-en", timed_locked, EN, False),
    ("a4-timed-locked-ar", timed_locked, AR, True),
    ("b1-mastery-entry-en", mastery_entry, EN, False),
    ("b1-mastery-entry-ar", mastery_entry, AR, True),
    ("b1-mastery-entry-arz", mastery_entry, ARZ, True),
    ("b2-mastery-progress-en", mastery_progress, EN, False),
    ("b2-mastery-progress-ar", mastery_progress, AR, True),
    ("b3-mastery-result-en", mastery_result, EN, False),
    ("b3-mastery-result-ar", mastery_result, AR, True),
    ("b4-mastery-locked-en", mastery_locked, EN, False),
    ("b4-mastery-locked-ar", mastery_locked, AR, True),
]

SCREENS = [s for s in SCREENS if s]

parts = [f"<!doctype html><meta charset='utf-8'><style>{CSS}</style><body>"]
for name, fn, table, rtl in SCREENS:
    body = fn(table[name.split('-', 1)[1].rsplit('-', 1)[0]] if False else table["_".join(name.split('-')[1:-1]).replace('-', '_')])
    dirattr = " dir=rtl" if rtl else ""
    parts.append(f"<section id='{name}'{dirattr}>{body}</section>")
parts.append("</body>")
OUT.parent.mkdir(parents=True, exist_ok=True)
OUT.write_text("\n".join(parts), encoding="utf-8")
print("wrote", OUT, "screens:", len(SCREENS))
