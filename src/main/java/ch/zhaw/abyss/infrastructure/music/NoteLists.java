package ch.zhaw.abyss.infrastructure.music;

import java.util.ArrayList;
import java.util.List;

/**
 * Bearbeitet fertige Notenlisten: wiederholt ein Muster bis zur Stücklänge und behält nur Noten in
 * bestimmten Takten.
 *
 * <p>Muster: Pure Fabrication (aus {@link Notation} gelöst).
 */
final class NoteLists {
    /** Toleranz in Schlägen, damit Rundungsfehler eine Note nicht über eine Grenze schieben. */
    private static final double BEAT_TOLERANCE = 1e-9;

    private NoteLists() {}

    /**
     * Wiederholt ein Muster bis zur Stücklänge; Noten ab dem Stückende entfallen.
     *
     * @param pattern Noten eines Musters, Schläge ab Musterbeginn
     * @param patternBeats Musterlänge in Schlägen, grösser als 0
     * @param totalBeats Stücklänge in Schlägen
     * @return verschobene Kopien der Noten, Durchgang für Durchgang in Musterfolge
     */
    static List<Note> repeat(List<Note> pattern, double patternBeats, double totalBeats) {
        var notes = new ArrayList<Note>();
        for (double offset = 0; offset < totalBeats - BEAT_TOLERANCE; offset += patternBeats)
            for (var note : pattern)
                if (note.beat() + offset < totalBeats - BEAT_TOLERANCE)
                    notes.add(note.shifted(offset));
        return notes;
    }

    /**
     * Behält nur Noten, die in den angegebenen Takten beginnen.
     *
     * @param notes Noten, Schläge ab Stückbeginn
     * @param bars Taktbereiche wie {@code "9-16,25-32"} oder einzelne Takte, gezählt ab 1
     * @param barBeats Taktlänge in Schlägen
     * @return behaltene Noten in ihrer bisherigen Folge
     */
    static List<Note> inBars(List<Note> notes, String bars, double barBeats) {
        var ranges = new ArrayList<int[]>();
        for (String range : bars.split(",")) {
            String[] ends = range.trim().split("-");
            int from = Integer.parseInt(ends[0]);
            int to = ends.length > 1 ? Integer.parseInt(ends[1]) : from;
            ranges.add(new int[] {from, to});
        }
        var result = new ArrayList<Note>();
        for (var note : notes) {
            int bar = (int) Math.floor(note.beat() / barBeats + BEAT_TOLERANCE) + 1;
            for (int[] r : ranges)
                if (bar >= r[0] && bar <= r[1]) {
                    result.add(note);
                    break;
                }
        }
        return result;
    }
}
