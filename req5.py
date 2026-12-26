import json

d = {
    "lanes": "api34-small,api34-small-bigfont,api34-pixel5",
    "checks": "all",
    "why": "full check set on the head 9766fdff: the whole walk on the smallest screen at font 1.0 and 1.3 and on a normal-size control, so the count of distinct checks with a verdict is measurable on the tree the board is about.",
}
open("/tmp/work/lanes-request.json", "w", encoding="utf-8").write(json.dumps(d, ensure_ascii=False, indent=2) + "\n")
print("ok")
