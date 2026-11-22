package ch.zhaw.abyss.ui;

/**
 * Bildschirm, den das Fenster zeigt; die Namen sind Vertrag von {@link GameWindow#screenName()}.
 */
enum ScreenId {
    /** Titel. */
    TITLE,
    /** Vorbereitung eines Tauchgangs. */
    LOADOUT,
    /** Aussehen der Figur. */
    WARDROBE,
    /** Freischalten mit Sammlung, Erfolgen und Synergien. */
    ARCHIVE,
    /** Talente mit Rängen, Skill-Bäumen und Waffenmeisterschaft. */
    CAREER,
    /** Optionen. */
    SETTINGS,
    /** Steuerung. */
    HELP,
    /** Spiel ohne Bildschirm darüber. */
    PLAY,
    /** Pause. */
    PAUSE,
    /** Beute, Werkstatt oder Händler. */
    REWARD,
    /** Level-Up mit Kartenwahl. */
    LEVEL_UP,
    /** Schrein. */
    SHRINE,
    /** Wahl des nächsten Raums. */
    ROUTE,
    /** Ausrüstung. */
    INVENTORY,
    /** Bootskarte. */
    MAP,
    /** Ergebnis des Tauchgangs, nach dem ersten Sieg mit Siegesszene davor. */
    OUTCOME
}
