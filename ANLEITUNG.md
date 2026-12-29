# Invsee Summary (Minecraft 1.21.11, Fabric)

## JAR bauen

### Ohne Programme zu installieren (GitHub)
1. Auf github.com ein neues Repository anlegen.
2. Den Inhalt dieses Ordners hochladen, inklusive `.github` (versteckter Ordner).
   Falls `.github` fehlt: "Add file > Create new file", Name `.github/workflows/build.yml`,
   Inhalt aus der gleichnamigen Datei einfügen.
3. Tab "Actions" öffnen, den Lauf "build" abwarten, unten "invsee-summary" herunterladen.

### Am PC (JDK 25 installiert)
Im Ordner ausführen: `gradlew.bat build` (Windows) bzw. `./gradlew build`.
Die JAR liegt danach in `build/libs/`.

## Installieren
JAR und die Fabric API (für 1.21.11) in den `mods`-Ordner legen.

## Benutzen
- Taste K (änderbar unter Config > Taste): öffnet das Glas-Menü.
- Main: Invsee Summary (Items wählen), Item-Anzeige, Eigenes Inventar, 0x ausblenden, In Stacks, Pos. & Größe.
- Combat: Blast Prot rot, Turtle Master blau, Gapple gold (andere Spieler werden eingefärbt, nicht durch Wände sichtbar).
- Visuals: Menü-Design (9 Farbstile), Designs, Textfarbe, Ecken, Animation, Deckkraft, Schriftart.
- Player: Drop-Tweaks. Gesperrte Items lassen sich nicht mit Q werfen (Hotbar und Inventar), mit der Maus aus dem Inventar ziehen geht.
  Das Kreativ-Inventar ist nicht geschützt.
- Config: Sprache (22 Sprachen mit Suche), Taste, Menü-Buttons verschieben, Alles zurücksetzen.
- Rechtsklick auf Item oder Design = Favorit. Eigene Farben unter Designs > Eigenes Design.
- Mit Mod Menu öffnet das Zahnrad das Menü.
- In Kisten und invsee zählt nur der obere Teil, im eigenen Inventar (E) deine Items. Shulker-Inhalte nicht.


## Neue Änderungen
- Die Gapple-Gold-Markierung bleibt aktiv, solange beim beobachteten Spieler Absorptionsleben vorhanden ist.
- Unter Combat gibt es den Schalter „Gegner-Herzen“. Wenn aktiviert, zeigt das InvSee-Zusammenfassungsfenster Lebens- und Absorptionsherzen des Spielers an, sofern dessen Name im Fenstertitel vorkommt und der Spieler in der geladenen Welt sichtbar/geladen ist.
