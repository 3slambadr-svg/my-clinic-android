import json

d = {
    "lanes": "api34-small",
    "checks": "all",
    "why": "the lock screen on the head f504d7a (87d809ab + one more commit): does the lock hold, is the done button on screen and tappable with the keyboard up at 384x640, and what does C12d say. Full walk because the shard path runs none of its own checks.",
}
open("/tmp/work/lanes-request.json", "w", encoding="utf-8").write(json.dumps(d, ensure_ascii=False, indent=2) + "\n")
print("ok")
