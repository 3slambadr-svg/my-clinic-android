import json

d = {
    "lanes": "api34-small,api34-small-bigfont",
    "checks": "all",
    "why": "observation only on head 40b9e8e: the locked login screen at 384x640 (is the bottom bar drawn over the password field, is the done button on screen and tappable), the patient file at font 1.0 and 1.3 (does the phone number appear anywhere), and the service picker (is there a service named lizer). No code changes.",
}
open("/tmp/work/lanes-request.json", "w", encoding="utf-8").write(json.dumps(d, ensure_ascii=False, indent=2) + "\n")
print("written")
