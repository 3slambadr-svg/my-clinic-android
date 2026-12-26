import json

d = {
    "lanes": "api34-small",
    "checks": "all",
    "why": "pictures on fix/reports-summary f346af8e: the full walk (no sharding - the shard path ran none of its own checks) so the reports screen and supplies section are photographed on the tree he asked about.",
}
open("/tmp/work/lanes-request.json", "w", encoding="utf-8").write(json.dumps(d, ensure_ascii=False, indent=2) + "\n")
print("ok")
