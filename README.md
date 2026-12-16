# Weltkarten-Quiz

Geografie-Quiz für das Handy, auf Deutsch und Englisch: Länder auf der Karte finden und benennen, Hauptstädte, Flaggen, „Alle Länder nennen“ und eine Erkunden-Karte. Regionen: Welt, Europa, Asien, Afrika, Nordamerika (mit Mittelamerika und Karibik), Südamerika, Ozeanien. 197 Länder (193 UN-Mitglieder plus Kosovo, Palästina, Taiwan, Vatikanstadt).

**App öffnen:** https://superbananaking.github.io/weltkarten-quiz/

## Aufs Handy installieren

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
