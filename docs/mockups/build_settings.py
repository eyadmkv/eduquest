import pathlib
FONT = pathlib.Path("/tmp/eduquest/app/src/main/res/font")
OUT = pathlib.Path("/tmp/settings-mock/settings.html")

CSS = f"""
@font-face {{ font-family:'PlexArabic'; src:url('file://{FONT}/plex_arabic_regular.ttf'); font-weight:400; }}
@font-face {{ font-family:'PlexArabic'; src:url('file://{FONT}/plex_arabic_semibold.ttf'); font-weight:600; }}
@font-face {{ font-family:'PlexArabic'; src:url('file://{FONT}/plex_arabic_bold.ttf'); font-weight:700; }}
:root {{
  --ink10:#0A1440; --ink40:#22377F; --ink90:#DEE4FF;
  --marigold40:#8A5A00; --marigold90:#FFE9B5; --marigold10:#2A1B00;
  --paper0:#FFFFFF; --paper50:#FBFAF6; --paper100:#F6F4EE; --paper200:#EFECE3;
  --paper400:#D9D5C9; --paper600:#7C7A70; --paper700:#4C4A42; --paper900:#1B1A17;
  --hairline:#E3DFD3; --tint:#EDF0FA;
}}
* {{ box-sizing:border-box; margin:0; padding:0; }}
body {{ background:#8f8d86; margin:0; }}
html {{ background:#8f8d86; }}
section {{
  display:none; width:411px; height:891px; background:var(--paper50); color:var(--paper900);
  font-family:'PlexArabic',sans-serif; position:relative; overflow:hidden;
  flex-direction:column; direction:rtl;
}}
section:target {{ display:flex; }}
.statusbar {{ height:28px; display:flex; align-items:center; justify-content:space-between;
  padding:0 20px; font-size:12px; font-weight:600; color:var(--paper700); flex:none; }}
.appbar {{ display:flex; align-items:center; gap:10px; height:56px; padding:0 20px 0 20px; flex:none; }}
.appbar .back {{ width:22px; height:22px; color:var(--paper900); }}
.appbar h1 {{ font-size:24px; line-height:32px; font-weight:700; letter-spacing:-0.2px; }}
.body {{ flex:1; overflow:hidden; padding:4px 20px 0 20px; display:flex; flex-direction:column; gap:16px; }}
.sect {{ display:flex; align-items:center; gap:8px; margin-top:4px; }}
.sect .ic {{ width:16px; height:16px; color:var(--marigold40); }}
.sect span {{ font-size:12px; font-weight:700; letter-spacing:0.4px; color:var(--marigold40); }}
.card {{ background:var(--paper0); border:1px solid var(--hairline); border-radius:16px; overflow:hidden; }}
.row {{ display:flex; align-items:center; gap:12px; padding:12px 14px; min-height:56px; }}
.row + .row {{ border-top:1px solid var(--hairline); }}
.row .chip {{ width:36px; height:36px; border-radius:999px; background:var(--tint); color:var(--ink40);
  display:flex; align-items:center; justify-content:center; flex:none; }}
.row .chip svg {{ width:17px; height:17px; }}
.row .txt {{ flex:1; min-width:0; }}
.row .t {{ font-size:14px; font-weight:700; line-height:20px; }}
.row .s {{ font-size:12px; line-height:17px; color:var(--paper600); margin-top:1px; }}
.row .v {{ font-size:13px; font-weight:600; color:var(--paper700); }}
.row .chev {{ width:16px; height:16px; color:var(--paper400); flex:none; }}
.row.sel {{ background:var(--paper0); }}
.row.sel .t {{ color:var(--ink40); }}
.row .tick {{ width:18px; height:18px; color:var(--ink40); flex:none; }}
.note {{ font-size:12px; line-height:18px; color:var(--paper600); padding:0 4px; }}
/* the picker sheet, drawn over the page */
.scrim {{ position:absolute; inset:0; background:rgba(10,20,64,0.34); }}
.sheet {{ position:absolute; left:0; right:0; bottom:0; background:var(--paper0);
  border-radius:22px 22px 0 0; padding:10px 18px 30px 18px; box-shadow:0 -12px 40px rgba(10,20,64,0.22); }}
.sheet .grab {{ width:36px; height:4px; border-radius:999px; background:var(--paper400); margin:0 auto 14px auto; }}
.sheet h2 {{ font-size:17px; font-weight:700; margin-bottom:10px; }}
.sheet .opt {{ display:flex; align-items:center; gap:10px; padding:11px 12px; border-radius:12px; min-height:48px; }}
.sheet .opt.sel {{ background:var(--tint); }}
.sheet .opt .t {{ flex:1; font-size:14px; font-weight:600; }}
.sheet .opt.sel .t {{ color:var(--ink40); font-weight:700; }}
.sheet .opt .s {{ font-size:12px; color:var(--paper600); }}
.sheet .opt .tick {{ width:17px; height:17px; color:var(--ink40); }}
.sheet .opt .dot {{ width:18px; height:18px; border-radius:999px; border:1.5px solid var(--paper400); flex:none; }}
/* 56dp icon-only bottom bar */
.navbar {{ height:56px; margin:0 20px 10px 20px; border-radius:16px; background:var(--paper0);
  border:1px solid var(--hairline); display:flex; align-items:center; justify-content:space-around; flex:none; }}
.navbar .item {{ width:40px; height:40px; display:flex; align-items:center; justify-content:center;
  color:var(--paper600); border-radius:12px; }}
.navbar .item.on {{ background:var(--ink90); color:var(--ink40); }}
.navbar .item svg {{ width:20px; height:20px; }}
"""

ICONS = {
 "back":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 6l6 6-6 6"/></svg>',
 "globe":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c2.5 3 2.5 15 0 18M12 3c-2.5 3-2.5 15 0 18"/></svg>',
 "book":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"><path d="M4 5.5A2.5 2.5 0 016.5 3H19v15H6.5A2.5 2.5 0 004 20.5z"/><path d="M4 18.5V5.5"/></svg>',
 "layers":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"><path d="M12 3l9 5-9 5-9-5 9-5z"/><path d="M3 13l9 5 9-5"/></svg>',
 "grid":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="3" width="7" height="7" rx="2"/><rect x="14" y="3" width="7" height="7" rx="2"/><rect x="3" y="14" width="7" height="7" rx="2"/><rect x="14" y="14" width="7" height="7" rx="2"/></svg>',
 "info":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><circle cx="12" cy="12" r="9"/><path d="M12 11v6M12 8h.01"/></svg>',
 "trash":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"><path d="M4 7h16M9 7V5h6v2M6 7l1 13h10l1-13"/></svg>',
 "shield":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"><path d="M12 3l7 3v6c0 5-3 8-7 9-4-1-7-4-7-9V6z"/></svg>',
 "tick":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M5 13l4 4L19 7"/></svg>',
 "chev":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 6l-6 6 6 6"/></svg>',
 "home":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"><path d="M4 11l8-7 8 7v9a1 1 0 01-1 1h-5v-6H10v6H5a1 1 0 01-1-1z"/></svg>',
 "trophy":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"><path d="M7 4h10v5a5 5 0 01-10 0z"/><path d="M7 5H4v2a3 3 0 003 3M17 5h3v2a3 3 0 01-3 3M9 20h6M12 14v6"/></svg>',
 "chart":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/></svg>',
 "gear":'<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"><circle cx="12" cy="12" r="3.2"/><path d="M19.4 15a1.7 1.7 0 00.3 1.9l.1.1a2 2 0 11-2.8 2.8l-.1-.1a1.7 1.7 0 00-1.9-.3 1.7 1.7 0 00-1 1.5V21a2 2 0 11-4 0v-.1a1.7 1.7 0 00-1.1-1.5 1.7 1.7 0 00-1.9.3l-.1.1a2 2 0 11-2.8-2.8l.1-.1a1.7 1.7 0 00.3-1.9 1.7 1.7 0 00-1.5-1H3a2 2 0 110-4h.1a1.7 1.7 0 001.5-1.1 1.7 1.7 0 00-.3-1.9l-.1-.1a2 2 0 112.8-2.8l.1.1a1.7 1.7 0 001.9.3H9a1.7 1.7 0 001-1.5V3a2 2 0 114 0v.1a1.7 1.7 0 001 1.5 1.7 1.7 0 001.9-.3l.1-.1a2 2 0 112.8 2.8l-.1.1a1.7 1.7 0 00-.3 1.9V9a1.7 1.7 0 001.5 1H21a2 2 0 110 4h-.1a1.7 1.7 0 00-1.5 1z"/></svg>',
}

def icon(name, cls="ic"): return ICONS[name].replace("<svg ", f'<svg class="{cls}" ', 1)

def row(ic, title, sub=None, value=None, chev=False, sel=False, tick=False, tag=None):
    parts = [f'<div class="row{" sel" if sel else ""}">',
             f'<div class="chip">{icon(ic)}</div>',
             f'<div class="txt"><div class="t">{title}</div>']
    if sub: parts.append(f'<div class="s">{sub}</div>')
    parts.append('</div>')
    if value: parts.append(f'<div class="v">{value}</div>')
    if tick: parts.append(icon("tick","tick"))
    if chev: parts.append(icon("chev","chev"))
    parts.append('</div>')
    return "".join(parts)

def navbar(active="gear"):
    items = ["home","book","trophy","chart","gear"]
    html = '<div class="navbar">'
    for i in items:
        cls = "item on" if i == active else "item"
        html += f'<div class="{cls}">{icon(i)}</div>'
    return html + '</div>'

def appbar():
    return f'<div class="statusbar"><span>١٢:٤٠</span><span>‏▮▮▮ ٥</span></div><div class="appbar">{icon("back","back")}<h1>الإعدادات</h1></div>'

def sect(text, ic):
    return f'<div class="sect">{icon(ic)}<span>{text}</span></div>'

# ---------------- A: rows on the page, sheets for language and stage
A = f"""
{appbar()}
<div class="body">
  {sect("اللغة","globe")}
  <div class="card">
    {row("globe","English","الواجهة والدروس بالإنجليزي")}
    {row("globe","العربية","الواجهة والدروس بالفصحى")}
    {row("globe","العامية المصرية","الواجهة والدروس بالمصري", sel=True, tick=True)}
  </div>
  {sect("التعلّم","book")}
  <div class="card">
    {row("layers","المرحلة والصف","الإعدادية · الصف الأول", chev=True)}
    {row("grid","مواد التركيز","٣ مواد مختارة", chev=True)}
  </div>
  {sect("المحتوى","layers")}
  <div class="card">
    {row("layers","المحتوى المثبّت","حزمة تجريبية واحدة", chev=True)}
  </div>
  {sect("عن إديوكويست","info")}
  <div class="card">
    {row("info","عن التطبيق","الإصدار ١٫٠٫٠", chev=True)}
    {row("shield","الخصوصية","بلا إعلانات، بلا حساب", chev=True)}
    {row("trash","حذف سجل التعلّم", None, chev=True)}
  </div>
</div>
<div class="scrim"></div>
<div class="sheet">
  <div class="grab"></div>
  <h2>المرحلة والصف</h2>
  <div class="opt sel">{icon("tick","tick")}<span class="t">الإعدادية · الصف الأول</span></div>
  <div class="opt"><span class="dot"></span><span class="t">الإعدادية · الصف الثاني</span></div>
  <div class="opt"><span class="dot"></span><span class="t">الثانوية · الصف الأول</span></div>
  <div class="opt"><span class="dot"></span><span class="t">الثانوية · الصف الثاني</span></div>
</div>
{navbar()}
"""

# ---------------- B: language and stage as summary rows, chosen in sheets
B = f"""
{appbar()}
<div class="body">
  {sect("التفضيلات","globe")}
  <div class="card">
    {row("globe","اللغة","العامية المصرية", chev=True)}
    {row("layers","المرحلة والصف","الإعدادية · الأول", chev=True)}
  </div>
  {sect("مواد التركيز","grid")}
  <div class="card">
    {row("grid","الرياضيات","مفعّلة", tick=True)}
    {row("grid","العلوم","مفعّلة", tick=True)}
    {row("grid","الإنجليزية","غير مفعّلة")}
  </div>
  {sect("المحتوى","layers")}
  <div class="card">
    {row("layers","المحتوى المثبّت","حزمة تجريبية واحدة", chev=True)}
  </div>
  {sect("عن إديوكويست","info")}
  <div class="card">
    {row("info","عن التطبيق","الإصدار ١٫٠٫٠", chev=True)}
    {row("shield","الخصوصية","بلا إعلانات، بلا حساب", chev=True)}
    {row("trash","حذف سجل التعلّم", None, chev=True)}
  </div>
</div>
{navbar()}
"""

html = f"<!doctype html><meta charset='utf-8'><style>{CSS}</style><body><section id='a'>{A}</section><section id='b'>{B}</section></body>"
OUT.write_text(html, encoding="utf-8")
print("wrote", OUT)
