package ch.zhaw.abyss.domain;

/**
 * Was die Interaktionstaste an der aktuellen Position der Figur auslöst, samt Taste und
 * Kurzbeschriftung für die Anzeige. Die Entscheidung selbst trifft {@link GameRun#interaction()}.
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
    private final String key, label;

    /**
     * @param key Taste für die Anzeige, leer, wenn die Taste nichts bewirkt
     * @param label Kurzbeschriftung für die Anzeige
     */
    Interaction(String key, String label) {
        this.key = key;
        this.label = label;
    }

    /**
     * @return Taste für die Anzeige, leer, wenn die Taste nichts bewirkt
     */
    public String key() {
        return key;
    }

    /**
     * @return Kurzbeschreibung für die Anzeige
     */
    public String label() {
        return label;
    }
}
