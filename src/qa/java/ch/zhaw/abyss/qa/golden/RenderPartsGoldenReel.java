package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.ArrayList;
import java.util.List;

/**
 * Sammelt die Bilder einer Szene für das Golden-Master-Ziel «Renderer-Bausteine» und fasst sie in
 * Abschnitte fester Länge zusammen. Je Abschnitt entsteht eine Zeile mit einem Hash je Bildebene
 * über alle Bilder des Abschnitts; so nennt die erste abweichende Zeile den Zeitraum, in dem sich
 * eine Szene zum ersten Mal anders zeichnet.
 */
final class RenderPartsGoldenReel {
    private final String label;
    private final int sectionFrames;
    private final List<String> layerNames;
    private final List<String> lines = new ArrayList<>();
    private Hash64[] section;
    private int frames;
    private int pending;
    private String note = "";

    /**
     * @param label Anfang jeder Zeile: Gruppe und Szene
     * @param sectionFrames Bilder je Abschnitt und Zeile
     * @param layerNames Bezeichnungen der Bildebenen in der Reihenfolge, in der sie gemeldet werden
     */
    RenderPartsGoldenReel(String label, int sectionFrames, String... layerNames) {
        this.label = label;
        this.sectionFrames = sectionFrames;
        this.layerNames = List.of(layerNames);
        this.section = fresh();
    }

    private Hash64[] fresh() {
        var hashes = new Hash64[layerNames.size()];
        for (int index = 0; index < hashes.length; index++) hashes[index] = new Hash64();
        return hashes;
    }

    /**
     * Mischt einen Zahlenwert in den laufenden Abschnitt, etwa eine Rückmeldung der Darstellung an
     * die Spielschleife. Der Wert geht in den Hash der ersten Bildebene ein.
     *
     * @param value Wert
     */
    void mix(double value) {
        section[0].add(value);
    }

    /**
     * Nimmt ein Bild auf.
     *
     * @param layers Bildebenen in der Reihenfolge der Bezeichnungen
     */
    void add(Frame... layers) {
        for (int index = 0; index < layers.length; index++)
            section[index].add(layers[index].pixels());
        frames++;
        pending++;
        if (pending == sectionFrames) close();
    }

    /**
     * Hängt an die Zeile des laufenden Abschnitts einen lesbaren Zusatz, etwa Zählwerte.
     *
     * @param text Zusatz ohne führendes Leerzeichen
     */
    void note(String text) {
        note = " " + text;
    }

    private void close() {
        var line = new StringBuilder(label).append(" bilder=").append(frames - pending).append("-");
        line.append(frames - 1);
        for (int index = 0; index < section.length; index++)
            line.append(" ").append(layerNames.get(index)).append("=").append(section[index].hex());
        lines.add(line.append(note).toString());
        section = fresh();
        pending = 0;
        note = "";
    }

    /**
     * @return Zeilen aller Abschnitte; ein angefangener Abschnitt wird abgeschlossen
     */
    List<String> lines() {
        if (pending > 0) close();
        return List.copyOf(lines);
    }
}
