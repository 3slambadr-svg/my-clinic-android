import json

d = {
    "lanes": "api34-small",
    "checks": "home,screens",
    "why": "pictures first: home, the reports screen with the period summary, and the supplies section on fix/reports-summary f346af8e, 384x640.",
}
open("/tmp/work/lanes-request.json", "w", encoding="utf-8").write(json.dumps(d, ensure_ascii=False, indent=2) + "\n")
print("written")
