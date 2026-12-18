# -*- coding: utf-8 -*-
import os, json, base64, hashlib, urllib.request, urllib.error

TOKEN = open(r"D:\通用工作区\tools\gh\.auth\token").read().strip()
OWNER = "Yna-554"
REPO = "xiaomi-pad6pro-bass-boost"
ROOT = r"D:\APP\audio-lab"

def api(method, url, data=None):
    body = None if data is None else json.dumps(data).encode("utf-8")
    req = urllib.request.Request(url, data=body, method=method, headers={
        "Authorization": "Bearer " + TOKEN,
        "User-Agent": "audio-lab",
        "Accept": "application/vnd.github+json",
        "Content-Type": "application/json",
    })
    try:
        with urllib.request.urlopen(req, timeout=120) as r:
            return json.loads(r.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        raise SystemExit(f"HTTP {e.code} {method} {url}: {e.read().decode('utf-8', 'replace')}")

base = f"https://api.github.com/repos/{OWNER}/{REPO}"
ref = api("GET", base + "/git/ref/heads/main")
head = ref["object"]["sha"]
tree = api("GET", base + f"/git/trees/{head}?recursive=1")
remote = {e["path"]: e for e in tree["tree"] if e["type"] == "blob"}
head_tree = api("GET", base + f"/git/commits/{head}")["tree"]["sha"]

def ignored(rel):
    rel = rel.replace("\\", "/")
    if rel.startswith(".git/"):
        return True
    ig = ["src/app/.gradle/", "src/app/.kotlin/", "src/app/.idea/", "src/app/build/",
          "src/app/app/build/", "src/app/.cxx/", "src/app/local.properties",
          "src/hook/build/", "src/module/tools/build-tmp/", "src/hook/dualboost-hook.apk.idsig"]
    if any(rel == x or rel.startswith(x) for x in ig):
        return True
    b = os.path.basename(rel)
    if b in (".DS_Store", "Thumbs.db", "desktop.ini") or b.endswith((".iml", ".hprof", ".pyc", ".idsig")):
        return True
    return False

local = {}
for r, ds, fs in os.walk(ROOT):
    ds[:] = [d for d in ds if not ignored(os.path.relpath(os.path.join(r, d), ROOT))]
    for f in fs:
        full = os.path.join(r, f)
        rel = os.path.relpath(full, ROOT).replace("\\", "/")
        if ignored(rel):
            continue
        local[rel] = full

def blobsha(b):
    return hashlib.sha1(b"blob %d\0" % len(b) + b).hexdigest()

changes = []  # (path, mode, sha_or_None)
for rel, full in sorted(local.items()):
    b = open(full, "rb").read()
    h = blobsha(b)
    if rel in remote and remote[rel]["sha"] == h:
        continue
    changes.append((rel, h, full, "modified" if rel in remote else "added"))
deleted = [p for p in sorted(remote) if p not in local]
print("changes:", len(changes), "added:", sum(1 for x in changes if x[3] == "added"),
      "modified:", sum(1 for x in changes if x[3] == "modified"), "deleted:", len(deleted))
for rel, h, full, kind in changes:
    print(" ", kind[0].upper(), rel, os.path.getsize(full))
for p in deleted:
    print("  D", p)

entries = []
for rel, h, full, kind in changes:
    b = open(full, "rb").read()
    blob = api("POST", base + "/git/blobs", {"content": base64.b64encode(b).decode("ascii"), "encoding": "base64"})
    mode = remote[rel]["mode"] if rel in remote else "100644"
    entries.append({"path": rel, "mode": mode, "type": "blob", "sha": blob["sha"]})
for p in deleted:
    entries.append({"path": p, "mode": remote[p]["mode"], "type": "blob", "sha": None})

msg = ("v0.4.0: Dual-Dolby Bass Boost channel + headless DMS trigger + tuner integration (App v0.9.0, Hook v1.0.0)\n\n"
       "- Module scripts: OEM extra tuning dax-extra.xml (speaker_bb*), no stock dax-default mount; headless DMS trigger (dolby-trigger.jar), no auto jump to Sound Effects; uninstall cleanup\n"
       "- Hook APK project (com.audiolab.dualboost) with fixed resources.arsc packaging\n"
       "- Tuner App v0.9.0: Sound Effects entry, post-apply Bass Boost hint dialog, Hook auto-install\n"
       "- README/CHANGELOG bilingual updates; module v0.4.0 zip + release\n\n"
       "v0.4.0：双杜比 Bass Boost 通道 + 无界面 DMS 触发 + 调音台集成（App v0.9.0 / Hook v1.0.0）")
new_tree = api("POST", base + "/git/trees", {"base_tree": head_tree, "tree": entries})
commit = api("POST", base + "/git/commits", {"message": msg, "tree": new_tree["sha"], "parents": [head]})
upd = api("PATCH", base + "/git/refs/heads/main", {"sha": commit["sha"], "force": False})
print("new commit:", commit["sha"])
print("ref main:", upd["object"]["sha"])