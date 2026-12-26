"""Kopiert die Web-App in die Android-App (android/app/src/main/assets).

Karte und Flaggen werden direkt in die Seite eingebettet (window.__W, window.__F),
weil eine WebView aus file:// keine JSON-Dateien per fetch laden darf.
Läuft in GitHub Actions vor jedem Build; die Quelle bleibt index.html, world.json und flags.json im Repo.
"""
import pathlib
import shutil

root = pathlib.Path(__file__).resolve().parent.parent
assets = root / "android" / "app" / "src" / "main" / "assets"
if assets.exists():
    shutil.rmtree(assets)
(assets / "fonts").mkdir(parents=True)

html = (root / "index.html").read_text(encoding="utf-8")
world = (root / "world.json").read_text(encoding="utf-8")
flags = (root / "flags.json").read_text(encoding="utf-8")
assert "</script" not in world and "</script" not in flags

marker = "<script>const COUNTRIES="
assert marker in html, "index.html hat nicht den erwarteten Aufbau"
html = html.replace(marker, "<script>window.__W=" + world + ";window.__F=" + flags + ";</script>\n" + marker, 1)
# Was nur die Web-Version braucht (Manifest, Icons, Service Worker), fällt in der App weg
for line in ['<link rel="manifest" href="manifest.webmanifest">\n',
             '<link rel="icon" type="image/png" sizes="32x32" href="icon-32.png">\n',
             '<link rel="apple-touch-icon" href="apple-touch-icon.png">\n',
             "<script>if('serviceWorker' in navigator)addEventListener('load',()=>navigator.serviceWorker.register('sw.js').catch(()=>{}))</script>\n"]:
    assert line in html, line
    html = html.replace(line, "")
(assets / "index.html").write_text(html, encoding="utf-8")

for font in (root / "fonts").glob("*.woff2"):
    shutil.copy(font, assets / "fonts" / font.name)
print("assets:", sorted(p.name for p in assets.rglob("*") if p.is_file()))
