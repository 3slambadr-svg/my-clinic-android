import json

d = {
    "lanes": "api34-small,api34-small-bigfont,api34-pixel5",
    "checks": "split",
    "why": "fleet sweep on head 40b9e8e: every screen group walked on the smallest screen at font 1.0 and 1.3 and on a normal-size control. One job per lane per group so a failure names its screen.",
}
open("/tmp/work/lanes-request.json", "w", encoding="utf-8").write(json.dumps(d, ensure_ascii=False, indent=2) + "\n")
print(open("/tmp/work/lanes-request.json", encoding="utf-8").read())
