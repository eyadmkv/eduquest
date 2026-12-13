import subprocess, pathlib, os

base = os.path.dirname(os.path.abspath(__file__))
arb = os.path.join(base, 'ar')
pkg = os.path.join(arb, 'package')

def demote(text):
    out = []
    for line in text.split('\n'):
        if line.startswith('# '):
            out.append('## ' + line[2:])
        elif line.startswith('## '):
            out.append('### ' + line[3:])
        elif line.startswith('### '):
            out.append('#### ' + line[4:])
        else:
            out.append(line)
    return '\n'.join(out)

def strip_header(text):
    lines = text.split('\n')
    i = 0
    while i < len(lines) and not lines[i].startswith('---'):
        i += 1
    return '\n'.join(lines[i + 1:]) if i < len(lines) else text

parts1 = [
    ('القسم الأول: نظرة عامة على المشروع', 'PROJECT_OVERVIEW.md'),
    ('القسم الثاني: المشكلة والابتكار', 'PROBLEM_AND_INNOVATION.md'),
    ('القسم الثالث: تحليل المنافسين', 'COMPETITOR_ANALYSIS.md'),
    ('القسم الرابع: النظرة التقنية', 'TECHNICAL_OVERVIEW.md'),
    ('القسم الخامس: حالة المحتوى والملكية الفكرية', 'CONTENT_AND_IP_STATUS.md'),
    ('القسم السادس: نتائج الاختبارات', 'TEST_RESULTS.md'),
]
head1 = """# Eduquest: ملف المشروع

**جائزة الدولة للمبدع الصغير، الدورة السابعة**
**الفرع: الإبداع والابتكار، مسار التطبيقات والمواقع الإلكترونية**
**الفئة العمرية الثانية: أكبر من 12 حتى 18 سنة**

**الإصدار:** 1.0.5، رقم البناء 8
**بصمة ملف APK (SHA-256):** `6b871fb46c34b3fed674a43f14eb9ad426aaf2712fd51a9b84b4472358f5dcc5`
**تنزيل التطبيق:** https://github.com/eyadmkv/eduquest/releases/download/v1.0.5/eduquest-v1.0.5.apk
**الشيفرة:** https://github.com/eyadmkv/eduquest

> هذا الملف يجمع ستة مستندات في مستند واحد، لأن الاستمارة تقبل خمسة ملفات على الأكثر. وكل قسم فيه قائم بذاته، ويمكن قراءته منفردًا.

## المحتويات

1. نظرة عامة على المشروع
2. المشكلة والابتكار
3. تحليل المنافسين
4. النظرة التقنية
5. حالة المحتوى والملكية الفكرية
6. نتائج الاختبارات
"""
body = ['---\n\n# ' + t + '\n\n' + demote(strip_header(open(os.path.join(arb, f)).read())) for t, f in parts1]
open(os.path.join(pkg, '01-ملف-المشروع.md'), 'w').write(head1 + '\n' + '\n\n'.join(body))

parts2 = [
    ('القسم الأول: بيان مساهمة مقدّم العمل', 'APPLICANT_CONTRIBUTION.md'),
    ('القسم الثاني: إفصاح استخدام أدوات الذكاء الاصطناعي', 'AI_DISCLOSURE.md'),
]
head2 = """# بيان مساهمة مقدّم العمل وإفصاح الذكاء الاصطناعي

**جائزة الدولة للمبدع الصغير، الدورة السابعة، الفرع: الإبداع والابتكار**
**الإصدار المسلَّم:** 1.0.5، رقم البناء 8

> **حالة هذا الملف: مسوّدة بمواضع ناقصة.** المواضع الموسومة بعبارة **[مقدّم العمل]** يملأها مقدّم العمل بنفسه. ولا يجوز تسليم الملف قبل ذلك.
"""
body = ['---\n\n# ' + t + '\n\n' + demote(strip_header(open(os.path.join(arb, f)).read())) for t, f in parts2]
open(os.path.join(pkg, '02-بيان-المساهمة-والإفصاح.md'), 'w').write(head2 + '\n' + '\n\n'.join(body))

for src, out in [('01-ملف-المشروع.md', '01-ملف-المشروع.pdf'),
                 ('02-بيان-المساهمة-والإفصاح.md', '02-بيان-المساهمة-والإفصاح.pdf'),
                 ('03-بيان-حقوق-الملكية-الفكرية.md', '03-بيان-حقوق-الملكية-الفكرية.pdf')]:
    subprocess.run(['python3', 'build.py', src, out], cwd=pkg, check=True, capture_output=True, text=True)
    p = os.path.join(pkg, out)
    print(out, os.path.getsize(p), 'bytes')
