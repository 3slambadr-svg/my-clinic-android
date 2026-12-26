import json

p = "/tmp/work/gate/lanes.json"
d = json.load(open(p, encoding="utf-8"))
names = [l["name"] for l in d["lanes"]]
if "api34-small-bigfont" not in names:
    d["lanes"].append({
        "name": "api34-small-bigfont",
        "api": 34,
        "target": "google_apis",
        "profile": "Nexus 4",
        "cores": 4,
        "ram": "2048M",
        "locale": "en-US",
        "font_scale": "1.3",
        "why": "384x640 dp at font scale 1.3: the smallest viewport at the largest accessibility text, where a screen that fits at 1.0 has to overflow",
    })
with open(p, "w", encoding="utf-8") as f:
    f.write(json.dumps(d, ensure_ascii=False, indent=2) + "\n")
print("lanes:", [l["name"] for l in d["lanes"]])
