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
- Taste K (änderbar im Auswahlmenü oben links oder in den Steuerungsoptionen) oder Button "Summary-Items": Auswahl öffnen.
- Items anklicken (grün = gewählt), Suchleiste oben, Mausrad zum Scrollen.
- Bei /invsee und in Kisten erscheint rechts die Summe.
- Gezählt wird nur der obere Teil, nicht dein eigenes Inventar. Shulker-Inhalte nicht.
