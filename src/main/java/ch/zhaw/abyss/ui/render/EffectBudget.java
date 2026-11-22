package ch.zhaw.abyss.ui.render;

/**
 * Zählt je Bild Treffer, Schwarmabschüsse und Blocks, damit Funken, Trümmer, Trefferpausen und
 * Wackeln im Schwarm im Rahmen bleiben, und merkt sich, wann zuletzt «GEBLOCKT» erschien.
 *
 * <p>Nicht zuständig für die Schwellen; die stehen bei den Reaktionen, die zählen.
 *
 * <p>Muster: Pure Fabrication (trennt die gemeinsamen Zähler eines Bildes von den zustandslosen
 * Reaktionen).
 */
final class EffectBudget {
    /** Treffer und kritische Treffer seit Bildbeginn, gemeinsam gezählt. */
    private int hits;

    /** Abschüsse von Schwarmgegnern und Eiern seit Bildbeginn. */
    private int downs;

    /** Schild- und Blocktreffer seit Bildbeginn, gemeinsam gezählt. */
    private int blocks;

    /**
     * Uhr von {@link ScreenFeel} in Sekunden, als zuletzt «GEBLOCKT» erschien; überdauert {@link
     * #reset()}.
     */
    private double lastBlock;

    /** Setzt die Zähler für ein neues Bild zurück; der Zeitpunkt der Blockmeldung bleibt. */
    void reset() {
        hits = 0;
        downs = 0;
        blocks = 0;
    }

    /**
     * Zählt einen Treffer oder kritischen Treffer.
     *
     * @return Treffer seit Bildbeginn, dieser eingeschlossen
     */
    int countHit() {
        return ++hits;
    }

    /**
     * Liefert die Treffer seit Bildbeginn.
     *
     * @return Anzahl Treffer und kritische Treffer
     */
    int hits() {
        return hits;
    }

    /**
     * Zählt einen Abschuss eines Schwarmgegners oder Eis.
     *
     * @return Schwarmabschüsse seit Bildbeginn, dieser eingeschlossen
     */
    int countSwarmDown() {
        return ++downs;
    }

    /**
     * Liefert die Schwarmabschüsse seit Bildbeginn.
     *
     * @return Anzahl Abschüsse von Schwarmgegnern und Eiern
     */
    int swarmDowns() {
        return downs;
    }

    /**
     * Zählt einen Schild- oder Blocktreffer.
     *
     * @return Schild- und Blocktreffer seit Bildbeginn, dieser eingeschlossen
     */
    int countBlock() {
        return ++blocks;
    }

    /**
     * Liefert die Schild- und Blocktreffer seit Bildbeginn.
     *
     * @return Anzahl Schild- und Blocktreffer
     */
    int blocks() {
        return blocks;
    }

    /**
     * Liefert den Zeitpunkt der letzten Blockmeldung.
     *
     * @return Uhr von {@link ScreenFeel} in Sekunden; 0, solange keine erschien
     */
    double lastBlockLabelSeconds() {
        return lastBlock;
    }

    /**
     * Merkt sich, dass gerade «GEBLOCKT» erschien.
     *
     * @param seconds Uhr von {@link ScreenFeel} in Sekunden
     */
    void rememberBlockLabel(double seconds) {
        lastBlock = seconds;
    }
}
