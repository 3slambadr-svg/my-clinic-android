"""مركز أول عنصر في شجرة الـUI نصّه أو وصفه فيه الكلمة المطلوبة (بمقاس الجهاز)."""
import re
import sys

want = sys.argv[1]
xml = open('/tmp/ui.xml', encoding='utf-8', errors='ignore').read()
for tag in re.findall(r'<node[^>]*>', xml):
    text = re.search(r'text="([^"]*)"', tag)
    desc = re.search(r'content-desc="([^"]*)"', tag)
    label = ((text.group(1) if text else '') + ' ' + (desc.group(1) if desc else '')).strip()
    if want in label:
        box = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', tag)
        if box:
            print((int(box.group(1)) + int(box.group(3))) // 2,
                  (int(box.group(2)) + int(box.group(4))) // 2)
            sys.exit(0)
sys.exit(0)
