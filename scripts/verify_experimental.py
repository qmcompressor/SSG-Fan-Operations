#!/usr/bin/env python3
"""Check bundled registry, exact URL hygiene, and regression-sensitive settings."""
import json
import re
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import urlsplit
from xml.etree import ElementTree

root = Path(__file__).resolve().parents[1]
assets = root / "app/src/main/assets"
registry = json.loads((assets / "modules.json").read_text(encoding="utf-8"))
assert len(registry) == 6 and len({m["id"] for m in registry}) == 6
assert len({m["url"] for m in registry}) == 6
for m in registry:
    u = urlsplit(m["url"])
    assert u.scheme == "https" and u.netloc == "script.google.com"
    assert re.fullmatch(r"/macros/s/[A-Za-z0-9_-]+/exec", u.path) and not u.query and not u.fragment
    assert m["title"]

class Cards(HTMLParser):
    def __init__(self): super().__init__(); self.cards = []
    def handle_starttag(self, tag, attrs):
        a = dict(attrs)
        if tag == "a" and "app-card" in a.get("class", "").split():
            assert a["href"] == "#" and a["aria-disabled"] == "true"
            self.cards.append(a["data-module-id"])

html = (assets / "om-next.html").read_text(encoding="utf-8")
parser = Cards(); parser.feed(html)
assert parser.cards == [m["id"] for m in registry]
assert "https://script.google.com/macros/s/" not in html
assert "Data unavailable" in html
source = (root / "app/src/main/java/com/ssg/fanoperations/MainActivity.java").read_text()
for required in ["setWebContentsDebuggingEnabled(false)", "setAllowFileAccess(false)",
                 "setAllowUniversalAccessFromFileURLs(false)", "MIXED_CONTENT_NEVER_ALLOW",
                 "handler.cancel()", "removeAllCookies", "WebViewAssetLoader"]:
    assert required in source, required
for prohibited in ["addJavascriptInterface(", "handler.proceed()", "hideAppsScriptInfoStrip", "hideAppsScriptNotice"]:
    assert prohibited not in source, prohibited

a = "{http://schemas.android.com/apk/res/android}"
manifest = ElementTree.parse(root / "app/src/main/AndroidManifest.xml").getroot()
app = manifest.find("application")
assert app.attrib[a+"allowBackup"] == "false" and app.attrib[a+"usesCleartextTraffic"] == "false"
assert app.attrib[a+"fullBackupContent"] == "false" and app.attrib[a+"dataExtractionRules"] == "@xml/data_extraction_rules"
rules = ElementTree.parse(root / "app/src/main/res/xml/data_extraction_rules.xml").getroot()
for section in ("cloud-backup", "device-transfer"):
    assert {x.attrib["domain"] for x in rules.find(section).findall("exclude")} == {"root","file","database","sharedpref","external","device_root","device_file","device_database","device_sharedpref"}
print("PASS: six registry entries, six cards, URL validation, no fake KPI, key WebView protections and manifest checks")
