# Golden-Master-Sollwerte

Dieses Verzeichnis hält fest, wie sich ABYSS heute verhält: Simulation, Raumerzeugung, Bilder, Ton
und Spielstände. Die Golden-Master-Tests rechnen dasselbe neu und vergleichen es bitgenau mit diesen
Dateien. Sie sind das Sicherheitsnetz für Umbauten, die das Verhalten nicht ändern dürfen: Eine
vertauschte Reihenfolge von Zufallszügen, eine andere Klammerung einer Gleitkommarechnung oder ein
verschobenes Ereignis macht einen Test rot und nennt die erste betroffene Zeile.

## Aufbau

| Ort | Inhalt |
|---|---|
| `portable/` | Sollwerte, die auf jeder Plattform gleich sind (Raumpläne, Tabellen, Partituren, Spielstände). |
| `<fingerabdruck>/` | Sollwerte der Referenzplattform (Simulation, Bilder, Ton). Der Name ist der Fingerabdruck der Mathematikbibliothek; `PLATFORM.txt` nennt Betriebssystem, Architektur, JDK und den Commit des Produktionscodes beim Aufzeichnen. |
| `saves/` | Feste Spielstand-Dateien als Eingaben der Spielstand-Tests. |
| `src/qa/java/ch/zhaw/abyss/qa/golden/` | Harness: Hash, Ablage, Fingerabdruck, Treiber für Tauchgänge, Leseklasse für den Zustand. |
| `src/test/java/ch/zhaw/abyss/golden/` | Dünne JUnit-Klassen mit `@Tag("golden")`; plattformgebundene zusätzlich `@Tag("golden-reference")`. |

Jede Solldatei ist Text: eine Zeile je Raum oder Einheit, mit lesbarem Kontext und 64-Bit-Hashes.
In den Dateien stehen keine Namen von Klassen, Methoden oder Record-Komponenten; Klassen dürfen
also umbenannt und verschoben werden, ohne dass sich ein Sollwert ändert.

## Befehle

```sh
./gradlew test                             # enthält die portablen Golden-Tests
./gradlew goldenMaster -Pgolden.required   # alle Golden-Tests; fehlende Referenzwerte sind ein Fehler
./gradlew goldenMaster                     # alle Golden-Tests; ohne Referenzwerte für diese Plattform übersprungen
./gradlew goldenMaster --tests '*PlatformGoldenTest'   # ein einzelnes Ziel
./gradlew goldenRecord -Pgolden.commit=$(git rev-parse --short HEAD)   # Sollwerte neu aufzeichnen
./gradlew goldenTrace -Prun=<Lauf> -Proom=<Raum>       # einen Raum Schritt für Schritt als Klartext
```

Vor jedem Pull Request, der Produktionscode umbaut:

```sh
./gradlew test checkJavaFormat javadoc goldenMaster -Pgolden.required
```

`goldenMaster` und `goldenRecord` laufen immer; sie gelten nie als «aktuell».

## Wenn ein Golden-Test rot wird

Die Meldung nennt die Solldatei, die erste abweichende Zeile mit Soll und Ist und die Ist-Datei
unter `build/golden/actual/`. Der genannte `diff`-Befehl zeigt alle Abweichungen. Die erste
abweichende Zeile ist der erste Raum oder die erste Einheit, in der sich das Verhalten geändert hat.

Dann gibt es genau zwei Möglichkeiten:

1. Die Änderung sollte das Verhalten nicht ändern: Der Umbau enthält einen Fehler. Den Code
   korrigieren, nicht den Sollwert.
2. Die Änderung soll das Verhalten ändern (neue Spielregel, Balance): Das ist kein Umbau mehr. Die
   Sollwerte werden in einem eigenen Schritt neu aufgezeichnet (siehe Regel).

## Regel für Sollwerte

**Sollwerte werden nur auf unverändertem Produktionscode aufgezeichnet.** Ein Commit, der
Produktionscode (`src/main`) und Sollwerte (dieses Verzeichnis) zugleich ändert, wird im Review
abgelehnt. Wer Verhalten bewusst ändert, liefert zwei Commits: zuerst die Änderung am Code mit ihren
Tests, danach, auf genau diesem Stand, die neu aufgezeichneten Sollwerte mit der Begründung, warum
sie sich ändern.

Dasselbe gilt für den Harness: Eine Anpassung der Leseklasse `StateDigest` an eine umbenannte
Abfrage ändert keinen Sollwert. Ändert sie einen, liest sie etwas anderes als vorher.

Der Ausgangsstand der Sollwerte trägt den Tag `golden-base`; `git diff <Basis-Commit> golden-base --
src/main` ist leer.

## Vorgehen auf einer anderen Plattform

Winkel-, Potenz- und Logarithmusfunktionen dürfen je nach Prozessor und Laufzeit im letzten Bit
abweichen. Deshalb gelten die Sollwerte für Simulation, Bilder und Ton nur für Plattformen mit
demselben Fingerabdruck der Mathematikbibliothek.

- Gibt es für den eigenen Fingerabdruck kein Verzeichnis, werden die plattformgebundenen Tests
  übersprungen, nicht rot. Die Meldung nennt den Fingerabdruck. Die portablen Tests laufen überall.
- Rechnet die eigene Plattform gleich wie die Referenz, greift das vorhandene Verzeichnis von selbst.
- Eigene Referenzwerte: den Stand des Tags `golden-base` auschecken, `./gradlew goldenRecord`
  ausführen, das neu entstandene Verzeichnis `<fingerabdruck>/` einchecken. Die Datei `math.txt`
  darin zeigt im Vergleich mit der Referenz, welche Funktion anders rechnet.
- Auf dem Referenzrechner darf ein Überspringen nicht unbemerkt bleiben: dort immer mit
  `-Pgolden.required` prüfen.

## Einen Golden-Test schreiben

```java
@Tag("golden")
@Tag("golden-reference") // nur, wenn das Ergebnis an der Mathematikbibliothek hängt
@ExtendWith(GoldenExtension.class)
class BeispielGoldenTest {
    @Test
    void verhaeltSichWieAufgezeichnet() {
        List<String> lines = …; // eine Zeile je Einheit: lesbarer Kontext und Hashes
        GoldenFile.verify(GoldenFile.Tier.REFERENCE, "beispiel.txt", lines);
    }
}
```

- `GoldenExtension` legt Sprache (de-CH) und Testspieler fest und stellt beides danach wieder her.
- Hashes entstehen mit `Hash64`: Gleitkommazahlen als rohes Bitmuster, Aufzählungen als
  Ordnungszahl, Mengen und Abbildungen in der Reihenfolge der Aufzählung.
- Den Zustand eines Tauchgangs liest ausschliesslich `StateDigest`; Tauchgänge spielt
  ausschliesslich `Replay`.
- Nie die Textform eines Records (`toString()`) in eine Zeile oder einen Hash schreiben.
  `GoldenFile` weist solche Zeilen zurück.
- Dauerhafte Verstärkungen eines Tauchgangs (`MetaBonus`) werden in Golden-Läufen fest vorgegeben
  und nicht aus mehr als zwei gekauften Knoten derselben Wirkung berechnet: Diese Summe hängt von
  der Reihenfolge einer Menge ab und kann zwischen zwei Programmstarts im letzten Bit kippen.
