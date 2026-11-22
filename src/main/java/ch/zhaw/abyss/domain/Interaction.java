package ch.zhaw.abyss.domain;

/**
 * Was die Interaktionstaste an der aktuellen Position der Figur auslöst, samt Taste und
 * Kurzbeschriftung für die Anzeige. Die Entscheidung selbst trifft {@link InteractionRules}.
 *
 * <p>Datentabelle: je Konstante die Taste und die Beschriftung, wie die Darstellung sie zeigt.
 */
public enum Interaction {
    /** Nichts in Reichweite, oder der Tauchgang ist zu Ende. */
    NONE("", ""),
    /** Offene Beute eines gesicherten Raums. */
    REWARD("E", "BEUTE"),
    /** Werkstatt eines gesicherten Raums. */
    WORKSHOP("E", "WERKSTATT"),
    /** Schwarzmarkt eines gesicherten Raums. */
    MERCHANT("E", "HANDELN"),
    /** Schrein, solange dort noch nicht gehandelt wurde. */
    SHRINE("E", "SCHREIN"),
    /** Ausgang eines gesicherten Raums. */
    EXIT("E", "WEITER"),
    /** Bereiter Notschalter in Reichweite, solange der Raum läuft. */
    CONSOLE("E", "SCHALTER"),
    /** Ausgang, solange der Raum läuft; die Taste bewirkt nichts. */
    LOCKED("", "VERRIEGELT");

    /** Taste und Kurzbeschriftung für die Anzeige. */
    private final String key, label;

    /**
     * Legt Taste und Beschriftung einer Interaktion fest.
     *
     * @param key Taste für die Anzeige, leer, wenn die Taste nichts bewirkt
     * @param label Kurzbeschriftung für die Anzeige
     */
    Interaction(String key, String label) {
        this.key = key;
        this.label = label;
    }

    /**
     * Liefert die Taste, die die Anzeige neben der Beschriftung zeigt.
     *
     * @return Taste für die Anzeige, leer, wenn die Taste nichts bewirkt
     */
    public String key() {
        return key;
    }

    /**
     * Liefert die Kurzbeschriftung der Interaktion.
     *
     * @return Kurzbeschriftung für die Anzeige
     */
    public String label() {
        return label;
    }
}
