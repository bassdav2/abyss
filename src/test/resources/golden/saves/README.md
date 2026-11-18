# Feste Spielstände der Golden-Master-Tests

Diese Dateien sind Eingaben, keine Sollwerte. Die Tests legen sie in einem temporären Verzeichnis
unter den Namen `profile.properties` und `checkpoint.properties` ab und lassen das Spiel sie laden.
Was dabei herauskommen muss, steht in `../portable/saves-*.txt` und, für die Fortsetzung mit einem
simulierten Raum, in `../<fingerabdruck>/saves-continue.txt`.

| Datei | Inhalt |
|---|---|
| `profile-v3.properties`, `checkpoint-v3.properties` | Format 3, Zeile für Zeile so, wie das Spiel heute schreibt. Jeder Schlüssel hat einen Wert ungleich der Vorgabe; `saves-write.txt` hält das in den Zeilen `abdeckung` fest. |
| `profile-v2.properties`, `checkpoint-v2.properties` | Format 2 mit allen Schlüsseln, die dieses Format kannte, dazu ein Modul mit zu hoher Stufe und ein unbekanntes Modul. |
| `profile-v2-capture.properties`, `checkpoint-v2-capture.properties` | Format 2 genau so, wie `tools/capture_views.py` es für Bildschirmaufnahmen schreibt (Raum 8). Die übrigen Räume des Werkzeugs leiten die Tests daraus ab. |
| `profile-v1.properties`, `checkpoint-v1.properties` | Format 1 mit allen Schlüsseln, die dieses Format kannte. |

## Regeln

- Die Dateien bleiben unverändert. Wer einen Wert ändert, ändert Eingaben und muss die Sollwerte neu
  aufzeichnen; das ist nur zusammen mit einer bewussten Änderung des Dateiformats sinnvoll.
- Kommt ein Schlüssel zum Format 3 dazu, nennt ihn die Zeile `abdeckung` in `saves-write.txt` als
  Schlüssel mit Vorgabewert. Dann gehört er mit einem eigenen Wert in die Datei des Formats 3.
- Die Laufbahn im Profil des Formats 3 hat höchstens zwei gekaufte Knoten je Wirkung. Mit mehr
  Knoten hinge die Summe der Verstärkungen von der Reihenfolge einer Menge ab und könnte zwischen
  zwei Programmstarts im letzten Bit kippen.
- Die zweite Kommentarzeile trägt im Spiel das Datum des Speicherns. Hier steht ein festes Datum;
  es wird nie gelesen.
