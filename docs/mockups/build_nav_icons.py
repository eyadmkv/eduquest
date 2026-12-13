"""Draws the bottom bar's icon set: five glyphs, outlined and filled, and the bar in both states.

Run: python3 docs/mockups/build_nav_icons.py   (needs google-chrome)
Writes docs/mockups/png/nav-icons.png at 2x, 822px wide, the phone's 411dp.
"""

import pathlib
import subprocess

OUT = pathlib.Path(__file__).resolve().parent / "png" / "nav-icons.png"
FONTS = pathlib.Path(__file__).resolve().parents[2] / "app/src/main/res/font"

# One family: 24dp grid, 1.8 stroke, round caps and joins, no detail that disappears at 24px.
# Outlined for the tab you are not on, the same drawing closed and filled for the tab you are on.
ICONS = {
    "Home": (
        '<path d="M4 20.2V10.4L12 3.8l8 6.6v9.8H4z"/>'
        '<path d="M9.6 20.2v-5.4h4.8v5.4"/>',
        '<path fill-rule="evenodd" d="M4 20.2V10.4L12 3.8l8 6.6v9.8H4zM9.6 20.2v-5.4h4.8v5.4z"/>',
    ),
    "Learn": (
        '<path d="M12 6.9C10.1 5.4 7.6 4.7 4.4 4.7v13.6c3.2 0 5.7.7 7.6 2.2 '
        '1.9-1.5 4.4-2.2 7.6-2.2V4.7c-3.2 0-5.7.7-7.6 2.2z"/>'
        '<path d="M12 6.9v13.6"/>',
        '<path d="M12 6.9C10.1 5.4 7.6 4.7 4.4 4.7v13.6c3.2 0 5.7.7 7.6 2.2 '
        '1.9-1.5 4.4-2.2 7.6-2.2V4.7c-3.2 0-5.7.7-7.6 2.2z"/>'
        '<path class="knock" d="M12 6.9v13.6" stroke-width="1.5"/>',
    ),
    "Quests": (
        '<path d="M6.4 3.4v17.2"/>'
        '<path d="M6.4 4.9c2.9-1.7 5.9 1.6 8.9 0v7.2c-3 1.6-6-1.7-8.9 0z"/>',
        '<path d="M6.4 3.4v17.2"/>'
        '<path d="M6.4 4.9c2.9-1.7 5.9 1.6 8.9 0v7.2c-3 1.6-6-1.7-8.9 0z" fill="currentColor"/>',
    ),
    "Progress": (
        '<path d="M3.8 17.4l4.9-4.9 3.1 3.1 7.6-7.6"/>'
        '<path d="M15.1 7.9h4.3v4.3"/>',
        '<path d="M3.8 17.4l4.9-4.9 3.1 3.1 7.6-7.6" stroke-width="2.6"/>'
        '<path d="M15.4 7.5h4.1v4.1z" fill="currentColor" stroke="none"/>',
    ),
    "Settings": (
        '<path d="M3.4 9.2h5.2"/><circle cx="11.4" cy="9.2" r="2.8"/><path d="M14.2 9.2h6.4"/>'
        '<path d="M3.4 15.4h8.4"/><circle cx="14.6" cy="15.4" r="2.8"/><path d="M17.4 15.4h3.2"/>',
        '<path d="M3.4 9.2h5.2" stroke-width="2.4"/><circle cx="11.4" cy="9.2" r="3.2" fill="currentColor"/>'
        '<path d="M14.2 9.2h6.4" stroke-width="2.4"/>'
        '<path d="M3.4 15.4h8.4" stroke-width="2.4"/><circle cx="14.6" cy="15.4" r="3.2" fill="currentColor"/>'
        '<path d="M17.4 15.4h3.2" stroke-width="2.4"/>',
    ),
}

ORDER = ["Home", "Learn", "Quests", "Progress", "Settings"]


def svg(name, state, size):
    outline, filled = ICONS[name]
    body = filled if state == "filled" else outline
    return (
        f'<svg width="{size}" height="{size}" viewBox="0 0 24 24" fill="none" '
        f'stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">'
        f"{body}</svg>"
    )


def bar(selected):
    items = []
    for name in ORDER:
        on = name == selected
        items.append(
            f'<div class="item{(" on" if on else "")}">'
            f'<span class="dot">{svg(name, "filled" if on else "outline", 24)}</span>'
            f"<span>{name}</span></div>"
        )
    return f'<div class="bar">{"".join(items)}</div>'


def legend():
    rows = []
    for name in ORDER:
        rows.append(
            f'<div class="legendrow"><span class="lg">{svg(name, "outline", 40)}</span>'
            f'<span class="lg">{svg(name, "filled", 40)}</span>'
            f'<span class="lbl">{name}</span></div>'
        )
    return "".join(rows)


HTML = f"""<!doctype html><html><head><meta charset="utf-8"><style>
@font-face {{ font-family: Inter; src: url(file://{FONTS}/inter_regular.ttf); font-weight: 400; }}
@font-face {{ font-family: Inter; src: url(file://{FONTS}/inter_medium.ttf); font-weight: 500; }}
@font-face {{ font-family: Inter; src: url(file://{FONTS}/inter_semibold.ttf); font-weight: 600; }}
:root {{ --ink:#0A1440; --ink40:#22377F; --ink90:#DEE4FF; --paper:#FBFAF6;
  --paper200:#EFECE3; --line:#E6E2D8; --muted:#7C7A70; --body:#4C4A42; }}
* {{ box-sizing:border-box; margin:0; padding:0; }}
body {{ width:822px; background:var(--paper); font-family:Inter,sans-serif; color:var(--ink);
  -webkit-font-smoothing:antialiased; padding:0 0 28px; }}
h1 {{ font-size:20px; font-weight:600; padding:24px 32px 4px; }}
p.sub {{ font-size:13px; color:var(--body); padding:0 32px 20px; max-width:700px; line-height:1.5; }}
.wrap {{ padding:0 32px; }}
.card {{ background:#fff; border:1px solid var(--line); border-radius:16px; overflow:hidden;
  margin-bottom:22px; }}
.caption {{ font-size:11px; font-weight:600; letter-spacing:.06em; text-transform:uppercase;
  color:var(--muted); padding:14px 16px 10px; }}
.bar {{ display:flex; align-items:center; height:80px; border-top:1px solid var(--line); }}
.item {{ flex:1; display:flex; flex-direction:column; align-items:center; gap:5px;
  font-size:10px; font-weight:500; color:var(--muted); }}
.item.on {{ color:var(--ink); }}
.dot {{ width:44px; height:28px; border-radius:10px; display:flex; align-items:center;
  justify-content:center; color:var(--muted); }}
.item.on .dot {{ background:var(--ink90); color:var(--ink40); }}
.legendrow {{ display:flex; align-items:center; gap:28px; padding:10px 18px;
  border-top:1px solid var(--paper200); }}
.legendrow:first-child {{ border-top:none; }}
.lg {{ color:var(--ink40); display:flex; }}
.lbl {{ font-size:13px; font-weight:600; color:var(--ink); }}
.knock {{ stroke:var(--bg); }}
</style></head><body>
<h1>Bottom bar: one icon family, outlined and filled</h1>
<p class="sub">24dp grid, 1.8 stroke, round caps and joins, drawn to the same geometry as the
subject glyphs. Outlined is the tab you are not on; the same drawing, closed and filled, is the tab
you are. The selected tab keeps the tinted pill it has now.</p>
<div class="wrap">
  <div class="card"><div class="caption">Home selected</div>{bar("Home")}</div>
  <div class="card"><div class="caption">Quests selected</div>{bar("Quests")}</div>
  <div class="card"><div class="caption">The five, at 40dp: outlined, filled</div>{legend()}</div>
</div>
</body></html>"""

page = pathlib.Path("/tmp/nav-icons.html")
page.write_text(HTML, encoding="utf-8")
subprocess.run(
    [
        "google-chrome", "--headless=new", "--hide-scrollbars",
        "--force-device-scale-factor=1", "--window-size=822,920",
        f"--screenshot={OUT}", f"file://{page}",
    ],
    check=True,
    stdout=subprocess.DEVNULL,
    stderr=subprocess.DEVNULL,
)
print(OUT)
