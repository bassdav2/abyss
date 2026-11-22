package ch.zhaw.abyss.domain;

/**
 * Verhalten einer Gegnerart: entscheidet je Simulationsschritt über Bewegung, Kampfzustand und
 * Angriffe eines Gegners.
 *
 * <p>Was eine Art sonst von den anderen unterscheidet, sagen Haken und Abfragen mit leerer Vorgabe:
 * die Folgen eines Abschusses ({@link #defeated}, {@link #detonate}), eines Ankertreffers ({@link
 * #anchorLanded}) und feste Eigenschaften ({@link #carriesCore}, {@link #immovable}, {@link
 * #bearsShield}, {@link #bearsShell}). So muss kein Aufrufer die Gegnerart abfragen.
 *
 * <p>Zustandslos: Ein Exemplar wird von allen Gegnern derselben Art geteilt, alles Veränderliche
 * liegt am {@link Enemy}.
 *
 * <p>Muster: Strategie (Schnittstelle), Mitspieler {@link Enemy} (Kontext), {@link Brain}.
 */
interface EnemyBehavior {
    /**
     * Entscheidet Bewegung, Zustandswechsel und Angriffe für einen Simulationsschritt. Darf den
     * Zufallsstrom des Tauchgangs ziehen, Kennungen verbrauchen und Ereignisse melden.
     *
     * @param enemy gesteuerter Gegner
     * @param run laufender Tauchgang, über den das Verhalten Figur, Raum und Kampf erreicht
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     */
    void update(Enemy enemy, GameRun run, double seconds);

    /**
     * Haken: Folgen, die nur diese Art hat, wenn ein Gegner besiegt ist. Läuft einmal je Abschuss,
     * nach Zählung und Beute und vor den Folgen am Gegner selbst ({@link Enemy#onDefeated}). Darf
     * Ereignisse melden. Vorgabe: keine.
     *
     * @param enemy besiegter Gegner
     * @param run laufender Tauchgang
     */
    default void defeated(Enemy enemy, GameRun run) {}

    /**
     * Haken: Explosion, mit der ein besiegter Gegner dieser Art vergeht. Läuft einmal je Abschuss,
     * nach den Upgrade-Wirkungen des Abschusses und vor der Explosion der Elite-Eigenschaft
     * «Instabil». Vorgabe: keine.
     *
     * @param enemy besiegter Gegner
     * @param run laufender Tauchgang
     * @param player Figur, einmal zu Beginn des Abschusses gelesen
     */
    default void detonate(Enemy enemy, GameRun run, Player player) {}

    /**
     * Sagt, ob jeder Gegner dieser Art einen Kern als Beute trägt, den er beim Abschuss fallen
     * lässt, auch ohne Elite-Eigenschaft. Vorgabe: nein.
     *
     * @return {@code true}, wenn die Art immer einen Kern fallen lässt
     */
    default boolean carriesCore() {
        return false;
    }

    /**
     * Sagt, ob Gegner dieser Art fest montiert sind: Weder Rückstoss noch Sog noch das
     * Auseinanderschieben eng stehender Gegner bewegt sie. Vorgabe: nein.
     *
     * @return {@code true}, wenn äussere Kräfte die Art nicht von der Stelle bewegen
     */
    default boolean immovable() {
        return false;
    }

    /**
     * Sagt, ob Gegner dieser Art einen Schild vor sich tragen, an dem Treffer von vorn abprallen.
     * Nicht gemeint ist der Schild der Elite-Eigenschaft «Schildgenerator». Vorgabe: nein.
     *
     * @return {@code true}, wenn die Art einen Schild trägt
     */
    default boolean bearsShield() {
        return false;
    }

    /**
     * Sagt, ob Gegner dieser Art eine Schale tragen, die gewöhnliche Treffer von vorn fast ganz
     * abfängt. Vorgabe: nein.
     *
     * @return {@code true}, wenn die Art eine Schale trägt
     */
    default boolean bearsShell() {
        return false;
    }

    /**
     * Haken: Ein Anker dieses Gegners hat die Figur getroffen. Eine Art, die gerade einen Anker
     * wirft, merkt sich den Treffer. Vorgabe: kein Ankerwurf.
     *
     * @param enemy Gegner, dem der Anker gehört
     * @return {@code true}, wenn der Treffer zählt und der Anker die Figur heranzieht
     */
    default boolean anchorLanded(Enemy enemy) {
        return false;
    }
}
