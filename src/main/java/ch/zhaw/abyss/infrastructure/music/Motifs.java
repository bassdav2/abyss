package ch.zhaw.abyss.infrastructure.music;

/**
 * Hält die Motive, die mehrere Partituren teilen: das Leitmotiv, seine Akkordfolge und die
 * Schlagmuster in Sechzehnteln.
 *
 * <p>Partiturdaten: Zeichenketten in der Notenschrift von {@link Notation}.
 */
final class Motifs {
    /** Leitmotiv in d-Moll, acht Takte. */
    static final String THEME =
            "d5:12 f5:4 | e5:8 c5:8 | d5:12 a5:4 | g5:8 e5:8 | f5:4 g5:4 a5:8 | g5:4 e5:4 c5:8"
                    + " | bb4:4 d5:4 g5:4 f5:4 | e5:8 c#5:4 a4:4";

    /** Akkordfolge des Leitmotivs, ein Akkord je Takt, acht Takte. */
    static final String THEME_CHORDS = "Bbmaj7 C Dm A7 Bbmaj7 C Gm A7";

    /** Ein Takt mit betontem Schlag auf jeder Viertel (Four on the Floor). */
    static final String FOUR = "X . . . X . . . X . . . X . . .";

    /** Ein Takt mit betonten Schlägen auf 2 und 4. */
    static final String BACKBEAT = ". . . . X . . . . . . . X . . .";

    /** Ein Takt mit Achteln zwischen den Vierteln. */
    static final String OFFBEAT = ". . x . . . x . . . x . . . x .";

    /** Ein Takt Achtel im Wechsel normal und Geisternote. */
    static final String EIGHTHS = "x o x o x o x o x o x o x o x o";

    /** Ein Takt mit einem betonten Schlag auf der Eins. */
    static final String ONE = "X . . . . . . . . . . . . . . .";

    /** Ein Takt Wirbel in der zweiten Hälfte, zum Schluss betont. */
    static final String ROLL = ". . . . x . x . x x x x X X X X";

    /** Ein Takt mit kurzem Auftakt in den letzten Sechzehnteln. */
    static final String FILL = ". . . . . . . . . . x . x x X X";

    /** Zwei Takte gebrochener Rhythmus (Breakbeat). */
    static final String BREAK = "X . . . . . . . . . X . . . . . | X . . . . . . . . . X . . X . .";

    private Motifs() {}
}
