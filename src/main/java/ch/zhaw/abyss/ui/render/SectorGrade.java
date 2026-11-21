package ch.zhaw.abyss.ui.render;

/**
 * Farbstimmung einer Sektion als unveränderliches Paar aus Schatten- und Lichtfarbe. Die
 * Abgrund-Tönung mischt der Aufrufer in eigene lokale Variablen, nie in die Tabelle.
 *
 * @param shadow Schattenfarbe ARGB
 * @param highlight Lichtfarbe ARGB
 */
record SectorGrade(int shadow, int highlight) {
    /**
     * Liefert die Farbstimmung einer Sektion.
     *
     * @param sector Sektion des Raums; ab 3 gilt die Tiefsee-Stimmung
     * @return Farbstimmung der Sektion
     */
    static SectorGrade of(int sector) {
        return switch (sector) {
            case 0 -> new SectorGrade(0xFF301808, 0xFFFFC890);
            case 1 -> new SectorGrade(0xFF0A2A1A, 0xFFB0FFD0);
            case 2 -> new SectorGrade(0xFF1A1036, 0xFFE0C8FF);
            default -> new SectorGrade(0xFF0A1A36, 0xFFB8E0FF);
        };
    }
}
