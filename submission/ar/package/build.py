import subprocess, sys, pathlib, re
md = sys.argv[1]; out = sys.argv[2]
text = pathlib.Path(md).read_text(encoding='utf-8')
# A diacritic (shadda, tanween, fatha...) is a break opportunity in Chrome's Arabic
# line breaker, which splits words like متحقّق or شهريًا across two lines.
# A word joiner after each mark closes that break without changing the text on the page.
text = re.sub(r'([\u064B-\u0652\u0670])(?=[\u0621-\u064A])', '\\1\u2060', text)
body = subprocess.run(['pandoc', '-f', 'markdown', '-t', 'html5'], input=text, capture_output=True, text=True, check=True).stdout
def cell_code(m):
    inner = m.group(1)
    inner = inner.replace('/', '/\u200b').replace('-', '-\u200b').replace('.', '.\u200b')
    return '<code>' + inner + '</code>'

def td_block(m):
    return re.sub(r'<code>(.*?)</code>', cell_code, m.group(0), flags=re.S)

body = re.sub(r'<td[^>]*>.*?</td>', td_block, body, flags=re.S)
html = f"""<!doctype html><html dir="rtl" lang="ar"><head><meta charset="utf-8">
<link rel="stylesheet" href="style.css"></head><body>{body}</body></html>"""
pathlib.Path('tmp.html').write_text(html, encoding='utf-8')
subprocess.run(['google-chrome','--headless','--no-sandbox','--disable-gpu','--no-pdf-header-footer',
                f'--print-to-pdf={out}','--virtual-time-budget=8000','tmp.html'], check=True,
               capture_output=True, text=True)
print('built', out)
