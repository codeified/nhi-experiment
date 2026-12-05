"""Remove Microsoft account presence IDs (w15:presenceInfo) from a .docx's word/people.xml.
Usage: python3 strip_presence.py IN.docx OUT.docx. Author display names are kept."""
import sys, re, zipfile

src, dst = sys.argv[1], sys.argv[2]
zin = zipfile.ZipFile(src)
with zipfile.ZipFile(dst, 'w') as zout:
    for info in zin.infolist():
        data = zin.read(info.filename)
        if info.filename == 'word/people.xml':
            txt = data.decode('utf-8')
            txt = re.sub(r'<w15:presenceInfo\b[^>]*/>', '', txt)
            txt = re.sub(r'<w15:presenceInfo\b[^>]*>.*?</w15:presenceInfo>', '', txt, flags=re.S)
            data = txt.encode('utf-8')
        zout.writestr(info, data, compress_type=info.compress_type)
