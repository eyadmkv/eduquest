import json, pathlib
FONT = pathlib.Path("/tmp/eduquest/app/src/main/res/font")
paths = json.load(open('/tmp/settings-mock/splash_paths.json'))
OUT = pathlib.Path('/tmp/settings-mock/splash.html')

# index 0 is the cream plate, 1..2 are the marigold corner washes.
PLATE = 0
WASH = {1, 2}

def svg(paths_subset, color=None, size=192, extra=""):
    body = []
    for i, (fill, d) in enumerate(paths):
        if i not in paths_subset: continue
        body.append(f'<path d="{d}" fill="{color or fill}"/>')
    return (f'<svg width="{size}" height="{size}" viewBox="0 0 512 512" '
            f'xmlns="http://www.w3.org/2000/svg">{extra}{"".join(body)}</svg>')

ART = [i for i in range(len(paths)) if i not in WASH]        # plate + the mark
MARK = [i for i in range(len(paths)) if i not in WASH and i != PLATE]  # the mark alone

CSS = f"""
@font-face {{ font-family:'PlexArabic'; src:url('file://{FONT}/plex_arabic_bold.ttf'); font-weight:700; }}
* {{ box-sizing:border-box; margin:0; padding:0; }}
body {{ background:#8f8d86; margin:0; }}
section {{ display:none; width:411px; height:891px; position:relative; overflow:hidden;
  flex-direction:column; align-items:center; justify-content:center; direction:rtl;
  font-family:'PlexArabic',sans-serif; }}
section:target {{ display:flex; }}
.status {{ position:absolute; top:0; left:0; right:0; height:34px; display:flex; align-items:center;
  justify-content:space-between; padding:0 22px; font-size:12.5px; font-weight:700; }}
.centre {{ display:flex; flex-direction:column; align-items:center; }}
.brand {{ position:absolute; bottom:64px; left:0; right:0; text-align:center; font-size:22px;
  font-weight:700; letter-spacing:0.2px; }}
.hint {{ position:absolute; bottom:26px; left:0; right:0; text-align:center; font-size:11px; opacity:.55; }}
"""
INK = "#11121A"; CREAM = "#FBFAF6"; PLATE_C = "#FFF8E8"; MARIGOLD = "#F7B928"

# A — the launcher icon itself, masked to the device shape, on the page colour
A = f"""
<section id="a" style="background:{INK};color:{CREAM}">
  <div class="status" style="color:{CREAM}"><span>١٢:٤٠</span><span>‏▮▮▮ ٥</span></div>
  <div class="centre">{svg(ART, size=192)}</div>
  <div class="hint" style="color:{CREAM}">الأيقونة نفسها، بقناعها</div>
</section>
"""
# the section wrapper above is replaced below; keep structure simple

A_MARK = "".join(f'<path d="{d}" fill="{fill}"/>' for i,(fill,d) in enumerate(paths) if i not in WASH and i != PLATE)
A = f"""<section id="a" style="background:{INK};color:{CREAM}">
  <div class="status"><span>١٢:٤٠</span><span>‏▮▮▮ ٥</span></div>
  <div class="centre"><svg width="192" height="192" viewBox="0 0 512 512" xmlns="http://www.w3.org/2000/svg">
    <defs><clipPath id="sq"><rect x="0" y="0" width="512" height="512" rx="114" ry="114"/></clipPath></defs>
    <g clip-path="url(#sq)">
      <rect x="0" y="0" width="512" height="512" fill="{PLATE_C}"/>
      <g transform="translate(256,268) scale(0.70) translate(-256,-268)">{A_MARK}</g>
    </g>
  </svg></div>
</section>"""

B_MARK = "".join(f'<path d="{d}" fill="{CREAM}"/>' for i,(fill,d) in enumerate(paths) if i not in WASH and i != PLATE)
B = f"""<section id="b" style="background:{INK};color:{CREAM}">
  <div class="status"><span>١٢:٤٠</span><span>‏▮▮▮ ٥</span></div>
  <div class="centre"><svg width="176" height="176" viewBox="0 0 512 512" xmlns="http://www.w3.org/2000/svg">
    <g transform="translate(0,-47)">{B_MARK}</g>
  </svg></div>
</section>"""

C = f"""<section id="c" style="background:{CREAM};color:#1B1A17">
  <div class="status"><span>١٢:٤٠</span><span>‏▮▮▮ ٥</span></div>
  <div class="centre">{svg(MARK, size=184)}</div>
  <div class="brand" style="color:#1B1A17">إديوكويست</div>
</section>"""

html = f"<!doctype html><meta charset='utf-8'><style>{CSS}</style><body>{A}{B}{C}</body>"
OUT.write_text(html, encoding='utf-8')
print("wrote", OUT)
