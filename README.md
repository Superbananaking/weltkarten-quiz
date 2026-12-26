# Weltkarten-Quiz

Geografie-Quiz für das Handy, auf Deutsch und Englisch: Länder auf der Karte finden und benennen, Hauptstädte, Flaggen, „Alle Länder nennen“ und eine Erkunden-Karte. Regionen: Welt, Europa, Asien, Afrika, Nordamerika (mit Mittelamerika und Karibik), Südamerika, Ozeanien. 197 Länder (193 UN-Mitglieder plus Kosovo, Palästina, Taiwan, Vatikanstadt).

**App öffnen:** https://superbananaking.github.io/weltkarten-quiz/

## Android-App (offline)

Die App enthält alle Karten, Flaggen und Daten und läuft ohne Internet.

1. Auf dem Handy herunterladen: **https://github.com/Superbananaking/weltkarten-quiz/releases/latest/download/weltquiz.apk**
2. Die Datei öffnen. Beim ersten Mal fragt Android, ob der Browser Apps installieren darf: erlauben.
3. Updates: dieselbe Datei neu herunterladen und öffnen. Sie ersetzt die alte Version, Rekorde bleiben erhalten.

### Widget „Tagesziel“

Die App bringt ein eigenes Widget mit: lange auf den Startbildschirm drücken → Widgets → Weltquiz → „Weltquiz Tagesziel“. Es zeigt das gewählte Quiz und drei Kacheln für heute. Jede fertig gespielte Runde dieses Quiz füllt eine Kachel, um Mitternacht beginnt der neue Tag bei 0. Antippen öffnet die App direkt in diesem Quiz. Welches Quiz das Tagesziel ist, stellst du auf der Startseite der App ein (Karte „Tagesziel“) oder nach einer Runde mit „Als Tagesziel festlegen“.

Die APK baut GitHub Actions bei jeder Änderung automatisch (`.github/workflows/android.yml`, Projekt in `android/`). Der Signierschlüssel liegt mit im Repo, damit jede neue APK die alte ersetzen kann. Installiere deshalb nur APKs aus den Releases dieses Repos.

## Als Web-App aufs Handy (sobald GitHub Pages läuft)

- **iPhone (Safari):** Seite öffnen → Teilen → „Zum Home-Bildschirm“.
- **Android (Chrome):** Seite öffnen → Menü (⋮) → „App installieren“ bzw. „Zum Startbildschirm hinzufügen“.

Nach dem ersten Öffnen funktioniert die App auch offline. Bestwerte werden lokal auf dem Gerät gespeichert.

## Aufbau

Reine statische Web-App ohne Build-Schritt auf dem Server:

| Datei | Inhalt |
|---|---|
| `index.html` | App (HTML, CSS, JavaScript, Länderdaten, gebündeltes d3-geo und topojson-client) |
| `world.json` | Ländergrenzen als TopoJSON (Natural Earth 1:50 Mio., vereinfacht) |
| `flags.json` | Flaggen als SVG |
| `sw.js` | Service Worker für den Offline-Betrieb. Nach Änderungen `VERSION` erhöhen, damit installierte Apps aktualisieren. |
| `manifest.webmanifest`, `icon-*.png` | Installation als App |

## Quellen und Lizenzen

- Kartengeometrie: [Natural Earth](https://www.naturalearthdata.com/) (gemeinfrei), über [world-atlas](https://github.com/topojson/world-atlas) (ISC)
- Länderdaten (Namen, Hauptstädte, Regionen): [mledoze/countries](https://github.com/mledoze/countries), Open Database License (ODbL) 1.0. Die Daten in `index.html` sind davon abgeleitet und ergänzt (deutsche Exonyme für Hauptstädte, Hinweise, alternative Schreibweisen); sie stehen ebenfalls unter der ODbL.
- Flaggen: [flag-icons](https://github.com/lipis/flag-icons) (MIT)
- Bibliotheken: [d3-geo](https://github.com/d3/d3-geo), [d3-array](https://github.com/d3/d3-array) (ISC), [topojson-client](https://github.com/topojson/topojson-client) (ISC)
- Schrift: [Overpass](https://github.com/RedHatOfficial/Overpass) (SIL Open Font License 1.1)

Die vollständigen Lizenztexte stehen in `THIRD_PARTY_LICENSES.md`.
