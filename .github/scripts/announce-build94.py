"""Send the verified OCHORD 3.0 launch artwork with the release message."""
import json
import os
from pathlib import Path
import secrets
from urllib.parse import urlsplit, urlunsplit, parse_qsl, urlencode
from urllib.request import Request, urlopen

release = json.loads(Path("/tmp/release.json").read_text())
if (release["tag_name"] != "v3.0" or release["draft"] or release["prerelease"]
        or release["html_url"] != "https://github.com/moaajib/OCHORD/releases/tag/v3.0"):
    raise SystemExit("Expected the published stable v3.0 release")

expected = {f"OCHORD-v3.0{s}.apk" for s in ("", "_arm64-v8a", "_armeabi-v7a", "_x86_64")}
if {a["name"] for a in release["assets"] if a["state"] == "uploaded"} != expected | {"SHA256SUMS.txt"}:
    raise SystemExit("Release downloads are incomplete")

message = """# OCHORD 3.0 is live · Stable Build 94

**Discord Rich Presence now uses the Discord Social SDK.** Reconnect once in OCHORD’s Discord settings. Use the Discord app you’re signed into or choose **Connect with Discord**. Pick the wording, audio quality details and buttons on your activity card. Private Listening pauses sharing.

**Make it yours**
• Import custom fonts for the app, artists, albums, player and lyrics. Adjust title size and alignment or add a PNG or WebP wordmark.
• Try Adaptive Glass in Theme Aware or Dynamic mode. Rearrange the player shortcuts and open lyrics or Up Next beside the cover on tablets.
• Guest saves persist across restarts. Album credits can show verified barcodes. Storage & Cache separates private downloads from temporary files.

**Leaving 2.0 behind**
Artist History, the Now Playing screensaver, Cover Studio, smart playlists, personal folders, saved queues and the old Discord login have been removed. Replay and regular playlists remain. The release notes cover all the settings changes.

**Update** by opening OCHORD online and choosing Download, then Install. Keep your current app installed. Pick ARM64 for most phones or Universal if unsure.

[Downloads, checksums and full changelog](<https://github.com/moaajib/OCHORD/releases/tag/v3.0>) · [See the new designs](<https://moaajib.github.io/OCHORD/>)

Thanks to everyone who tested 3.0. Which font are you using first?"""

art = [
    ("discord", "Discord Rich Presence with the Discord Social SDK"),
    ("launch", "OCHORD 3.0 for Android phones and tablets"),
    ("type", "Custom artist and album lettering"),
    ("glass", "Light and dark album pages"),
    ("tablet", "Player and lyrics on a landscape tablet"),
]
payload = {"content": message, "allowed_mentions": {"parse": []},
           "attachments": [{"id": i, "filename": name + ".png", "description": label}
                           for i, (name, label) in enumerate(art)]}
if len(message) > 2000:
    raise SystemExit("Announcement too long")

boundary = secrets.token_hex(20)
body = bytearray()


def part(disposition, mime, data):
    body.extend((f"--{boundary}\r\nContent-Disposition: form-data; {disposition}\r\n"
                 f"Content-Type: {mime}\r\n\r\n").encode())
    body.extend(data)
    body.extend(b"\r\n")

part('name="payload_json"', "application/json", json.dumps(payload).encode())
for i, (name, _) in enumerate(art):
    data = Path(f"website/public/v3/{name}.png").read_bytes()
    if not data.startswith(b"\x89PNG\r\n\x1a\n"):
        raise SystemExit("Invalid banner")
    part(f'name="files[{i}]"; filename="{name}.png"', "image/png", data)
body.extend(f"--{boundary}--\r\n".encode())

endpoint = urlsplit(os.environ["DISCORD_WEBHOOK_URL"])
query = dict(parse_qsl(endpoint.query))
query["wait"] = "true"
request = Request(urlunsplit(endpoint._replace(query=urlencode(query))), data=bytes(body),
                  headers={"Content-Type": f"multipart/form-data; boundary={boundary}",
                           "User-Agent": "OCHORD-Release-Bot/1.0"}, method="POST")
with urlopen(request, timeout=90) as response:
    sent = json.load(response)
print("Discord message", sent["channel_id"], sent["id"], "attachments", len(sent["attachments"]))
if {a["filename"] for a in sent["attachments"]} != {a[0]+".png" for a in art}:
    raise SystemExit("Check the posted message before any retry")
