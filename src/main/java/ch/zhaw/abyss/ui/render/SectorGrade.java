package ch.zhaw.abyss.ui.render;

/**
 * Farbstimmung einer Sektion als unveränderliches Paar aus Schatten- und Lichtfarbe. Die
 * Abgrund-Tönung mischt der Aufrufer in eigene lokale Variablen, nie in die Tabelle.
 *
 * @param shadow Schattenfarbe ARGB
 * @param highlight Lichtfarbe ARGB
 */
record SectorGrade(int shadow, int highlight) {
    /** Schattenfarbe der ersten Sektion, warmes Rostbraun. */
    private static final int RUST_SHADOW = 0xFF301808;

    /** Lichtfarbe der ersten Sektion, warmes Orange. */
    private static final int RUST_HIGHLIGHT = 0xFFFFC890;

    /** Schattenfarbe der zweiten Sektion, tiefes Grün. */
    private static final int KELP_SHADOW = 0xFF0A2A1A;

    /** Lichtfarbe der zweiten Sektion, helles Mint. */
    private static final int KELP_HIGHLIGHT = 0xFFB0FFD0;

    /** Schattenfarbe der dritten Sektion, dunkles Violett. */
    private static final int VIOLET_SHADOW = 0xFF1A1036;

    /** Lichtfarbe der dritten Sektion, helles Flieder. */
    private static final int VIOLET_HIGHLIGHT = 0xFFE0C8FF;

    /** Schattenfarbe der Tiefsee ab der vierten Sektion, Nachtblau. */
    private static final int DEEP_SEA_SHADOW = 0xFF0A1A36;

    /** Lichtfarbe der Tiefsee ab der vierten Sektion, Eisblau. */
    private static final int DEEP_SEA_HIGHLIGHT = 0xFFB8E0FF;

    /**
     * Liefert die Farbstimmung einer Sektion.
     *
     * @param sector Sektion des Raums; ab 3 gilt die Tiefsee-Stimmung
     * @return Farbstimmung der Sektion
     */
    static SectorGrade of(int sector) {
        return switch (sector) {
            case 0 -> new SectorGrade(RUST_SHADOW, RUST_HIGHLIGHT);
            case 1 -> new SectorGrade(KELP_SHADOW, KELP_HIGHLIGHT);
            case 2 -> new SectorGrade(VIOLET_SHADOW, VIOLET_HIGHLIGHT);
            default -> new SectorGrade(DEEP_SEA_SHADOW, DEEP_SEA_HIGHLIGHT);
        };
    }
}
