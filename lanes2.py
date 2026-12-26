import json

p = "/tmp/work/gate/lanes.json"
d = json.load(open(p, encoding="utf-8"))

# one group per screen area, so a lane can be handed to a tester with a named scope
d["groups"]["visits"] = ["C21a", "C21b", "C21c", "C21d", "C21e", "C21f"]
d["groups"]["screens"] = ["C22", "C23", "C24", "C25"]
d["groups"]["lock"] = ["C12", "C12b", "C12c", "C12d"]

# small-screen lanes at both font scales, plus a normal-size control
have = {l["name"] for l in d["lanes"]}
add = [
    {"name": "api34-small-bigfont", "api": 34, "target": "google_apis", "profile": "Nexus 4",
     "cores": 4, "ram": "2048M", "locale": "en-US", "font_scale": "1.3",
     "why": "384x640 dp at font 1.3: the smallest viewport at the largest accessibility text"},
    {"name": "api34-small-arabic", "api": 34, "target": "google_apis", "profile": "Nexus 4",
     "cores": 4, "ram": "2048M", "locale": "ar-EG", "font_scale": "1.0",
     "why": "384x640 dp in Arabic: RTL layout and Arabic digits on the smallest screen"},
    {"name": "api34-pixel5-bigfont", "api": 34, "target": "google_apis", "profile": "pixel_5",
     "cores": 4, "ram": "2048M", "locale": "en-US", "font_scale": "1.3",
     "why": "normal size at font 1.3: separates a fold problem from a font-scale problem"},
]
for l in add:
    if l["name"] not in have:
        d["lanes"].append(l)

with open(p, "w", encoding="utf-8") as f:
    f.write(json.dumps(d, ensure_ascii=False, indent=2) + "\n")
print("groups:", sorted(d["groups"]))
print("lanes:", [l["name"] for l in d["lanes"]])
