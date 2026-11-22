package ch.zhaw.abyss.ui;

/**
 * Wechsel zwischen den Bildschirmen, wie ihn die Bildschirmklassen auslösen.
 *
 * <p>Jeder Wechsel wirkt sofort, auch mitten im Zeichnen eines Bildschirms: Eingaben und Fokus
 * werden zurückgesetzt, und der alte Bildschirm zeichnet sein Bild danach zu Ende.
 *
 * <p>Muster: Indirection (Rolle zwischen Bildschirmen und Bildschirmzustand), umgesetzt von {@link
 * ScreenFlow}.
 */
interface ScreenNavigation {
    /** Wechselt zum Titel und gibt einen laufenden Tauchgang frei. */
    void title();

    /** Öffnet die Vorbereitung eines Tauchgangs. */
    void loadout();

    /** Öffnet das Aussehen der Figur. */
    void wardrobe();

    /**
     * Öffnet das Freischalten und gibt einen laufenden Tauchgang frei.
     *
     * @param tab Reiter ab 0: die Kategorien der Freischaltungen, danach Sammlung, Erfolge und
     *     Synergien
     */
    void archive(int tab);

    /** Öffnet die Talente mit Rängen, Skill-Bäumen und Waffenmeisterschaft. */
    void career();

    /**
     * Öffnet die Optionen.
     *
     * @param inGame {@code true}, wenn sie aus der Pause eines Tauchgangs geöffnet werden; Escape
     *     führt dann in die Pause zurück
     */
    void settings(boolean inGame);

    /**
     * Öffnet die Steuerung.
     *
     * @param inGame {@code true}, wenn sie aus der Pause eines Tauchgangs geöffnet wird; Escape
     *     führt dann in die Pause zurück
     */
    void help(boolean inGame);

    /** Kehrt ins Spiel zurück; ohne laufenden Tauchgang geschieht nichts. */
    void play();

    /** Öffnet die Pause; ohne laufenden Tauchgang geschieht nichts. */
    void pause();

    /** Öffnet die Wahl des nächsten Raums. */
    void route();

    /** Öffnet Beute, Werkstatt oder Händler des Raums. */
    void reward();

    /** Öffnet den Schrein. */
    void shrine();

    /** Öffnet die Ausrüstung. */
    void inventory();

    /** Öffnet die Bootskarte. */
    void map();

    /** Öffnet das Ergebnis des Tauchgangs; nach dem ersten Sieg läuft zuerst die Siegesszene. */
    void outcome();
}
