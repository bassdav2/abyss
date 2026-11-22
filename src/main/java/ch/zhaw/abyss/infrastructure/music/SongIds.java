package ch.zhaw.abyss.infrastructure.music;

/**
 * Hält die Kennungen der elf Stücke, unter denen der Katalog {@link Scores} sie führt und die
 * Musikregie sie anfordert.
 *
 * <p>Die Kennungen sind Vertrag: {@link MusicDirector} fordert die Stücke über diese Konstanten an,
 * Tests und Werkzeuge fordern sie wörtlich an. Werte nie ändern.
 */
final class SongIds {
    /** Titelbildschirm: {@value}. */
    static final String TITLE = "title";

    /** Hecksektion: {@value}. */
    static final String HOLD = "hold";

    /** Maschinendeck: {@value}. */
    static final String ENGINE = "engine";

    /** Forschungsdeck: {@value}. */
    static final String RESEARCH = "research";

    /** Kommandodeck: {@value}. */
    static final String COMMAND = "command";

    /** Kampf gegen einen Boss ohne eigenes Stück: {@value}. */
    static final String BOSS = "boss";

    /** Kampf gegen den Lotsen ({@code EnemyKind.CAPTAIN}); die Kennung {@value} bleibt deutsch. */
    static final String CAPTAIN = "lotse";

    /** Kampf gegen die Prismenkaiserin: {@value}. */
    static final String EMPRESS = "empress";

    /** Kampf nach der Eskalation: {@value}. */
    static final String ABYSS = "abyss";

    /** Atempause in Versorgung, Händlerin, Werkstatt und Schrein: {@value}. */
    static final String HAVEN = "haven";

    /** Sieg und Auftauchen: {@value}. */
    static final String ENDING = "ending";

    private SongIds() {}
}
