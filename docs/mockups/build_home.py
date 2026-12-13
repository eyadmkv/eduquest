import subprocess, pathlib

FONTS = "file:///tmp/eduquest/app/src/main/res/font"

BASE_CSS = f"""
@font-face {{ font-family: Fraunces; src: url({FONTS}/fraunces_semibold.ttf); font-weight: 600; }}
@font-face {{ font-family: Fraunces; src: url({FONTS}/fraunces_bold.ttf); font-weight: 700; }}
@font-face {{ font-family: Inter; src: url({FONTS}/inter_regular.ttf); font-weight: 400; }}
@font-face {{ font-family: Inter; src: url({FONTS}/inter_medium.ttf); font-weight: 500; }}
@font-face {{ font-family: Inter; src: url({FONTS}/inter_semibold.ttf); font-weight: 600; }}
@font-face {{ font-family: Inter; src: url({FONTS}/inter_bold.ttf); font-weight: 700; }}
:root {{
  --ink: #0A1440; --ink40: #22377F; --ink90: #DEE4FF;
  --marigold: #8A5A00; --marigold80: #F7C763; --marigold90: #FFE9B5;
  --teal: #2E55A0; --teal90: #D9E4FF;
  --paper: #FBFAF6; --paper100: #F6F4EE; --paper200: #EFECE3; --paper300: #E6E2D8;
  --line: #E6E2D8; --muted: #7C7A70; --body: #4C4A42;
}}
* {{ box-sizing: border-box; margin: 0; padding: 0; }}
html, body {{ width: 411px; height: 891px; }}
body {{ background: var(--paper); font-family: Inter, sans-serif; color: var(--ink);
  -webkit-font-smoothing: antialiased; overflow: hidden; }}
.screen {{ width: 411px; height: 891px; position: relative; overflow: hidden; }}
.display {{ font-family: Fraunces, serif; font-weight: 600; letter-spacing: -0.01em; }}
.mono-num {{ font-variant-numeric: tabular-nums; }}
.status {{ height: 24px; display:flex; align-items:center; justify-content:space-between;
  padding: 0 18px; font-size: 11px; font-weight: 600; color: var(--ink); }}
.nav {{ position:absolute; left:0; right:0; bottom:0; height: 80px; background: #fff;
  border-top: 1px solid var(--line); display:flex; align-items:center; }}
.nav .item {{ flex:1; display:flex; flex-direction:column; align-items:center; gap:5px;
  font-size: 10px; font-weight: 500; color: var(--muted); }}
.nav .item.on {{ color: var(--ink); }}
.nav .dot {{ width: 26px; height: 26px; border-radius: 9px; background: transparent; display:flex; align-items:center; justify-content:center; color: var(--muted); }}
.nav .item.on .dot {{ background: var(--ink90); color: var(--ink40); }}
.pill {{ display:inline-flex; align-items:center; gap:6px; border-radius: 999px;
  padding: 5px 10px; font-size: 11px; font-weight: 600; }}
.glyph {{ width: 34px; height: 34px; border-radius: 11px; display:flex; align-items:center;
  justify-content:center; font-size: 15px; }}
.bar {{ height: 6px; border-radius: 999px; background: var(--paper200); overflow:hidden; }}
.bar > i {{ display:block; height:100%; border-radius:999px; background: var(--ink40); }}
"""


ICONS = {
 "home": '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 10.5 12 4l8 6.5"/><path d="M6 10v9h12v-9"/></svg>',
 "book": '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 5.5A1.5 1.5 0 0 1 6.5 4H18v14H6.5A1.5 1.5 0 0 0 5 19.5z"/><path d="M5 19.5A1.5 1.5 0 0 1 6.5 18H18v2H6.5"/></svg>',
 "trophy": '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M8 4h8v5a4 4 0 0 1-8 0z"/><path d="M8 5H5v2a3 3 0 0 0 3 3"/><path d="M16 5h3v2a3 3 0 0 1-3 3"/><path d="M12 13v4"/><path d="M9 20h6"/></svg>',
 "chart": '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M5 20V9"/><path d="M12 20V4"/><path d="M19 20v-7"/></svg>',
 "gear": '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="3"/><path d="M12 3v2.5M12 18.5V21M3 12h2.5M18.5 12H21M5.6 5.6l1.8 1.8M16.6 16.6l1.8 1.8M18.4 5.6l-1.8 1.8M7.4 16.6l-1.8 1.8"/></svg>',
 "refresh": '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 12a8 8 0 0 1 13.7-5.6L20 8"/><path d="M20 4v4h-4"/><path d="M20 12a8 8 0 0 1-13.7 5.6L4 16"/><path d="M4 20v-4h4"/></svg>',
 "sigma": '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M18 5H7l6 7-6 7h11"/></svg>',
 "flask": '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M9 3h6"/><path d="M10 3v6L5.5 18a2 2 0 0 0 1.8 3h9.4a2 2 0 0 0 1.8-3L14 9V3"/><path d="M7.5 14h9"/></svg>',
 "speech": '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M20 12a7 7 0 0 1-7 7H9l-4 3v-4.6A7 7 0 0 1 4 12a7 7 0 0 1 7-7h2a7 7 0 0 1 7 7z"/></svg>',
}

def page(body, extra=""):
    return f"""<!doctype html><html><head><meta charset="utf-8"><style>{BASE_CSS}{extra}</style></head>
<body><div class="screen">{body}</div></body></html>"""

NAV = """
<div class="nav">
  <div class="item on"><div class="dot">{home}</div>Home</div>
  <div class="item"><div class="dot">{book}</div>Learn</div>
  <div class="item"><div class="dot">{trophy}</div>Quests</div>
  <div class="item"><div class="dot">{chart}</div>Progress</div>
  <div class="item"><div class="dot">{gear}</div>Settings</div>
</div>""".format(**ICONS)

STATUS = """<div class="status"><span>9:41</span><span>4G &#9679;&#9679;&#9679;</span></div>"""

# ---------- Direction A: Parliament's rhythm, Eduquest's clothes ----------
A_CSS = """
.masthead { padding: 10px 20px 14px; display:flex; align-items:center; gap:12px; }
.masthead .who { flex:1; }
.masthead .hi { font-size: 12px; color: var(--muted); font-weight: 500; }
.masthead .name { font-size: 21px; line-height: 1.1; margin-top: 3px; }
.avatar { width: 42px; height: 42px; border-radius: 999px; background: var(--ink90);
  display:flex; align-items:center; justify-content:center; font-size: 14px; font-weight: 700; color: var(--ink40); }
.hero { margin: 2px 20px 0; border-radius: 28px; background: var(--ink); color: #fff; padding: 20px; position: relative; overflow: hidden; }
.hero .kicker { background: var(--marigold90); color: var(--marigold); }
.hero h1 { font-size: 24px; line-height: 1.12; margin: 12px 0 7px; }
.hero p { font-size: 13px; line-height: 1.45; color: #D8DCF0; }
.hero .cta { margin-top: 14px; height: 48px; border-radius: 16px; background: #fff; color: var(--ink);
  display:flex; align-items:center; justify-content:center; gap:8px; font-size: 15px; font-weight: 600; }
.hero .alt { margin-top: 12px; text-align:center; font-size: 13px; font-weight: 600; color: #C9D2F2; }
.hero .mark { position:absolute; right:-26px; top:-18px; width: 150px; height: 150px; border-radius: 999px;
  background: rgba(255,255,255,0.06); }
.actions { margin: 12px 20px 0; border: 1px solid var(--line); border-radius: 18px; background:#fff;
  display:flex; padding: 10px 4px; }
.actions .a { flex:1; display:flex; flex-direction:column; align-items:center; gap:6px; }
.actions .a .g { width: 34px; height: 34px; border-radius: 12px; background: var(--paper100);
  display:flex; align-items:center; justify-content:center; font-size: 14px; }
.actions .a span { font-size: 10px; font-weight: 600; color: var(--body); }
.stats { margin: 10px 20px 0; border-radius: 24px; background:#fff; border:1px solid var(--line);
  display:flex; padding: 16px 18px; }
.stats .s { flex:1; }
.stats .s b { font-size: 18px; }
.stats .s span { display:block; font-size: 11px; color: var(--muted); margin-top:2px; }
.sec { display:flex; align-items:center; gap:10px; padding: 14px 20px 6px; }
.sec .bar2 { width: 4px; height: 30px; border-radius: 2px; background: var(--marigold); }
.sec h2 { font-size: 18px; flex:1; }
.sec a { font-size: 12px; font-weight: 600; color: var(--teal); text-decoration:none; }
.rows { padding: 0 20px; display:flex; flex-direction:column; gap:8px; }
.row { background:#fff; border:1px solid var(--line); border-radius:18px; padding: 11px 12px;
  display:flex; align-items:center; gap:12px; }
.row .t { flex:1; }
.row .t b { font-size: 14px; }
.row .t span { display:block; font-size: 11px; color: var(--muted); margin-top:2px; }
.row .pct { font-size: 11px; font-weight: 600; color: var(--body); }
"""

A_BODY = STATUS + """
<div class="masthead">
  <div class="who">
    <div class="hi">Good evening</div>
    <div class="name display">Eyad</div>
  </div>
  <div class="pill" style="background:var(--marigold90); color:var(--marigold)">&#9679; 2-day streak</div>
  <div class="avatar">EM</div>
</div>

<div class="hero">
  <div class="mark"></div>
  <span class="pill kicker">UP NEXT &middot; MATHEMATICS</span>
  <h1 class="display">What is a fraction?</h1>
  <p>Fractions, lesson 1. Six questions, about four minutes, and it picks up where you stopped.</p>
  <div class="cta">Open lesson &#8594;</div>
  <div class="alt">Practise instead</div>
</div>

<div class="actions">
  <div class="a"><div class="g">{book}</div><span>Learn</span></div>
  <div class="a"><div class="g">{trophy}</div><span>Quests</span></div>
  <div class="a"><div class="g">{chart}</div><span>Progress</span></div>
  <div class="a"><div class="g">{refresh}</div><span>Review</span></div>
</div>

<div class="stats">
  <div class="s"><b class="mono-num">4</b><span>lessons done</span></div>
  <div class="s"><b class="mono-num">120</b><span>XP earned</span></div>
  <div class="s"><b class="mono-num">2</b><span>day streak</span></div>
</div>

<div class="sec"><div class="bar2"></div><h2 class="display">Your subjects</h2><a>See all</a></div>
<div class="rows">
  <div class="row">
    <div class="glyph" style="background:#DEE4FF; color:#22377F">{sigma}</div>
    <div class="t"><b>Mathematics</b><span>Fractions &middot; 1 of 6 lessons</span>
      <div class="bar" style="margin-top:8px"><i style="width:17%"></i></div></div>
    <div class="pct">1/6</div>
  </div>
  <div class="row">
    <div class="glyph" style="background:#CDEFE7; color:#0F6E63">{flask}</div>
    <div class="t"><b>Science</b><span>Matter and change &middot; 2 of 5 lessons</span>
      <div class="bar" style="margin-top:8px"><i style="width:40%; background:#0F6E63"></i></div></div>
    <div class="pct">2/5</div>
  </div>
  <div class="row">
    <div class="glyph" style="background:#F6E0EC; color:#9B2E74">{speech}</div>
    <div class="t"><b>English</b><span>Present simple &middot; 1 of 4 lessons</span>
      <div class="bar" style="margin-top:8px"><i style="width:25%; background:#9B2E74"></i></div></div>
    <div class="pct">1/4</div>
  </div>
</div>
""" + NAV

# ---------- Direction B: one thing at a time ----------
B_CSS = """
.top { padding: 8px 20px 10px; display:flex; align-items:center; gap:10px; }
.top .mark2 { font-size: 17px; letter-spacing: -0.01em; }
.top .right { margin-left:auto; display:flex; align-items:center; gap:8px; }
.stage { margin: 6px 0 0; padding: 22px 20px 24px; background: var(--ink); color:#fff; border-radius: 0 0 32px 32px; position:relative; overflow:hidden; }
.stage .watermark { position:absolute; right:-30px; bottom:-40px; font-size: 170px; line-height:1;
  color: rgba(255,255,255,0.07); font-family: Fraunces, serif; }
.stage .kicker { background: rgba(255,255,255,0.14); color:#EAEEFB; }
.stage h1 { font-size: 30px; line-height: 1.1; margin: 16px 0 10px; max-width: 300px; }
.stage .sub { font-size: 13px; color:#D8DCF0; line-height:1.45; max-width: 290px; }
.stage .cta { margin-top: 20px; height: 54px; border-radius: 18px; background: var(--marigold80);
  color: #2A1B00; display:flex; align-items:center; justify-content:center; font-size: 16px; font-weight: 700; }
.stage .fine { margin-top: 12px; font-size: 12px; color:#B9C3E6; display:flex; gap:14px; }
.rail { display:flex; gap:10px; padding: 18px 20px 4px; }
.card { width: 148px; border-radius: 20px; background:#fff; border:1px solid var(--line); padding: 14px; }
.card .t { font-size: 13px; font-weight: 600; margin-top: 10px; }
.card .m { font-size: 11px; color: var(--muted); margin-top: 2px; }
.card .bar { margin-top: 10px; }
.today { padding: 6px 20px 0; }
.today h2 { font-size: 18px; padding: 12px 0 10px; }
.step { display:flex; align-items:center; gap:12px; padding: 12px 0; border-bottom:1px solid var(--line); }
.step:last-child { border-bottom:none; }
.step .n { width: 26px; height: 26px; border-radius: 999px; border:1.5px solid var(--paper300);
  display:flex; align-items:center; justify-content:center; font-size: 11px; font-weight:700; color: var(--muted); }
.step.done .n { background: var(--ink90); border-color: var(--ink90); color: var(--ink40); }
.step.now .n { background: var(--ink); border-color: var(--ink); color:#fff; }
.step .b { flex:1; }
.step .b b { font-size: 13px; }
.step .b span { display:block; font-size: 11px; color: var(--muted); margin-top:2px; }
.step .go { font-size: 12px; font-weight: 600; color: var(--teal); }
"""

B_BODY = STATUS + """
<div class="top">
  <div class="mark2 display">Eduquest</div>
  <div class="right">
    <div class="pill" style="background:var(--marigold90); color:var(--marigold)">&#9679; 2 days</div>
    <div class="avatar" style="width:34px;height:34px;font-size:12px">EM</div>
  </div>
</div>

<div class="stage">
  <div class="watermark">{sigma}</div>
  <span class="pill kicker">MATHEMATICS &middot; LESSON 1</span>
  <h1 class="display">What is a fraction?</h1>
  <div class="sub">Six questions, about four minutes. Everything you answer is saved on this phone.</div>
  <div class="cta">Start where I stopped &#8594;</div>
  <div class="fine"><span>Fractions</span><span>&middot;</span><span>1 of 6 lessons</span><span>&middot;</span><span>120 XP</span></div>
</div>

<div class="rail">
  <div class="card">
    <div class="glyph" style="background:#DEE4FF; color:#22377F">{sigma}</div>
    <div class="t">Mathematics</div><div class="m">1 of 6 lessons</div>
    <div class="bar"><i style="width:17%"></i></div>
  </div>
  <div class="card">
    <div class="glyph" style="background:#CDEFE7; color:#0F6E63">{flask}</div>
    <div class="t">Science</div><div class="m">2 of 5 lessons</div>
    <div class="bar"><i style="width:40%; background:#0F6E63"></i></div>
  </div>
  <div class="card">
    <div class="glyph" style="background:#F6E0EC; color:#9B2E74">{speech}</div>
    <div class="t">English</div><div class="m">1 of 4 lessons</div>
    <div class="bar"><i style="width:25%; background:#9B2E74"></i></div>
  </div>
</div>

<div class="today">
  <h2 class="display">Today</h2>
  <div class="step done"><div class="n">&#10003;</div><div class="b"><b>Reading a fraction</b><span>Lesson &middot; finished</span></div></div>
  <div class="step now"><div class="n">2</div><div class="b"><b>What is a fraction?</b><span>Lesson &middot; 6 questions</span></div><div class="go">Open</div></div>
  <div class="step"><div class="n">3</div><div class="b"><b>Practice: fractions</b><span>8 questions &middot; 10 XP each</span></div><div class="go">Start</div></div>
  <div class="step"><div class="n">4</div><div class="b"><b>Topic mastery</b><span>Opens after 10 reviewed questions</span></div></div>
</div>
""" + NAV

pathlib.Path('home-a.html').write_text(page(A_BODY.format(**ICONS), A_CSS), encoding='utf-8')
pathlib.Path('home-b.html').write_text(page(B_BODY.format(**ICONS), B_CSS), encoding='utf-8')

chrome = 'google-chrome'
for name in ('home-a', 'home-b'):
    subprocess.run([chrome, '--headless=new', '--hide-scrollbars', '--force-device-scale-factor=2',
                    '--window-size=411,891', f'--screenshot=/tmp/home-mock/{name}.png',
                    f'file:///tmp/home-mock/{name}.html'], check=True,
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    print('rendered', name)
