import json

d = {
    "lanes": "api34-small,api34-small-bigfont,api34-pixel5,api29-pixel2,api34-bigfont,api34-arabic",
    "checks": "all",
    "why": "full check set on the head 40b9e8e, six lanes: the whole walk on each device, so the count of distinct checks that emitted a verdict is measurable on the tree the board is about.",
}
open("/tmp/work/lanes-request.json", "w", encoding="utf-8").write(json.dumps(d, ensure_ascii=False, indent=2) + "\n")
print("ok")
