# Snow DTap

Fabric-Mod fuer Minecraft 1.21.11.

Ablauf: Gegner hitten, Obsidian platzieren -> Mod wechselt auf Crystal -> ein Linksklick -> Double Pop.

## Bauen (GitHub Actions)
1. Neues Repo auf GitHub anlegen und den INHALT dieser ZIP hochladen (der Ordner .github muss mit drin sein).
2. Reiter "Actions" -> "Build" laeuft automatisch.
3. Wenn er gruen ist: Build anklicken -> unten bei "Artifacts" snow-dtap herunterladen.
4. Die .jar (ohne "-sources") in den mods-Ordner legen. Fabric API wird gebraucht.

Triple Pop: in DTapClient.java `POPS = 2` auf `3` aendern.

## Anchor Helper
Anchor setzen -> Mod wechselt auf Glowstone -> Rechtsklick (laden) -> Mod wechselt zurueck auf den Anchor-Slot -> Rechtsklick (zuenden) -> direkt naechstes Anchor setzen.
Glowstone und Anchor muessen in der Hotbar sein. An/Aus mit Taste K (Snow DTap bleibt auf J).
Hinweis: In der Overworld/im End explodiert das Anchor, im Nether nicht.
