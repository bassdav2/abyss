package ch.zhaw.abyss.domain;

/**
 * Ein Angriffsmuster eines Wächters: alles, was nur für dieses eine Muster gilt, von der Wirkung
 * der Wahl über Ausholen und Angriff bis zur Erholung.
 *
 * <p>Nicht zuständig für die Wahl des Musters, für die Bewegung des Wächters und für Anweisungen,
 * die vor jedem Muster eines Wächters gleich laufen (Uhr, Hilfswert, Zufallszug); das bleibt im
 * Gehirn des Wächters ({@link BossBrain}).
 *
 * <p>Zustandslos: Je Muster gibt es ein geteiltes Exemplar, das im Gehirn in einer Tabelle unter
 * seinem Mustercode steht. Alles Veränderliche liegt am {@link Enemy}; Zwischenwerte merkt sich ein
 * Muster nur in den Arbeitsfeldern des Gegners ({@code clock}, {@code aux}, {@code step}, {@code
 * burst}), nie in eigenen Feldern.
 *
 * <p>Hakenfolge eines Angriffs. {@link BossBrain} ruft die Haken in dieser Folge; vor jedem Aufruf
 * schlägt es das Muster neu über {@code enemy.pattern} nach:
 *
 * <ol>
 *   <li>{@link #chosen}: einmal, direkt nach der Musterwahl und noch vor dem Wechsel ins Ausholen.
 *   <li>{@link #windupSeconds}, danach {@link #telegraph}: je einmal beim Wechsel ins Ausholen.
 *   <li>{@link #windup}: jeden Schritt des Ausholens.
 *   <li>{@link #strikeSeconds}, danach {@link #begin}: je einmal beim Wechsel in den Angriff.
 *   <li>{@link #strike}: jeden Schritt des Angriffs.
 *   <li>{@link #recoverSeconds}, {@link #cooldownSeconds}, {@link #end}: je einmal am Ende eines
 *       Angriffs, der nicht von aussen unterbrochen wurde.
 *   <li>{@link #recover}: jeden Schritt der Erholung.
 * </ol>
 *
 * <p>Ein Angriff kann jederzeit von aussen abgebrochen werden; dann laufen die restlichen Haken
 * nicht. Kein Haken darf sich darauf verlassen, dass ein früherer Angriff aufgeräumt hat, und
 * keiner räumt für einen späteren auf. Die drei Zeiten haben keine Vorgabe, weil jeder Wächter
 * andere Werte hat: Jedes Muster nennt seine eigenen.
 *
 * <p>Muster: Strategie (Schnittstelle), Mitspieler {@link BossBrain} (Kontext).
 */
interface BossAttack {
    /**
     * Haken: läuft einmal direkt nach der Musterwahl, vor dem Wechsel ins Ausholen und vor {@link
     * #windupSeconds} und {@link #telegraph}. Hier stehen Wirkungen, die schon beim Ansagen
     * eintreten: Lanzen und Einschläge setzen, Ziel oder Standort ändern. Vorgabe: nichts.
     *
     * @param enemy gesteuerter Wächter
     * @param run laufender Tauchgang
     */
    default void chosen(Enemy enemy, GameRun run) {}

    /**
     * Haken: läuft einmal direkt nach dem Wechsel ins Ausholen.
     *
     * @param enemy gesteuerter Wächter
     * @return Ausholzeit dieses Musters in Sekunden, vor dem Faktor für «Flink»
     */
    double windupSeconds(Enemy enemy);

    /**
     * Haken: läuft einmal nach {@link #windupSeconds}. Vorgabe: keine Vorwarnung.
     *
     * @param enemy gesteuerter Wächter
     * @param run laufender Tauchgang
     * @return Vorwarnung dieses Musters oder {@code null}, wenn es keine zeigt
     */
    default Telegraph telegraph(Enemy enemy, GameRun run) {
        return null;
    }

    /**
     * Haken: läuft jeden Schritt des Ausholens, nachdem die Ausholzeit heruntergezählt wurde.
     * Vorgabe: das Ruheverhalten des Wächters ({@link Brain#idle}).
     *
     * @param brain Gehirn des Wächters, für dessen Ruheverhalten
     * @param enemy gesteuerter Wächter
     * @param run laufender Tauchgang
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     */
    default void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        brain.idle(enemy, run, seconds);
    }

    /**
     * Haken: läuft einmal beim Wechsel vom Ausholen in den Angriff, vor {@link #begin}.
     *
     * @param enemy gesteuerter Wächter
     * @return Angriffsdauer dieses Musters in Sekunden
     */
    double strikeSeconds(Enemy enemy);

    /**
     * Haken: läuft einmal zu Beginn des Angriffs, nach {@link BossBrain#beforeBegin}. Vorgabe:
     * nichts.
     *
     * @param enemy gesteuerter Wächter
     * @param run laufender Tauchgang
     */
    default void begin(Enemy enemy, GameRun run) {}

    /**
     * Haken: läuft jeden Schritt des Angriffs nach {@link BossBrain#beforeStrike}, bevor die
     * Angriffszeit heruntergezählt wird. Vorgabe: nichts.
     *
     * @param brain Gehirn des Wächters, für dessen Ruheverhalten
     * @param enemy gesteuerter Wächter
     * @param run laufender Tauchgang
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     * @param clockBefore Uhrstand in Sekunden, den {@link BossBrain#beforeStrike} dieses Wächters
     *     liefert; was er bedeutet, steht dort
     */
    default void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {}

    /**
     * Haken: läuft einmal als letzter Schritt eines nicht unterbrochenen Angriffs, nach {@link
     * BossBrain#beforeEnd}. Vorgabe: nichts.
     *
     * @param enemy gesteuerter Wächter
     * @param run laufender Tauchgang
     */
    default void end(Enemy enemy, GameRun run) {}

    /**
     * Haken: läuft einmal am Ende des Angriffs, vor {@link #cooldownSeconds} und {@link #end}.
     *
     * @param enemy gesteuerter Wächter
     * @return Erholungszeit nach diesem Muster in Sekunden, vor dem Faktor nach dem ersten
     *     Phasenwechsel
     */
    double recoverSeconds(Enemy enemy);

    /**
     * Haken: läuft einmal am Ende des Angriffs nach {@link #recoverSeconds}. Vorgabe: die
     * Abklingzeit, die für alle Muster des Wächters gilt ({@link BossBrain#cooldownSeconds}).
     *
     * @param brain Gehirn des Wächters, für dessen Abklingzeit
     * @param enemy gesteuerter Wächter
     * @return Abklingzeit bis zum nächsten Ausholen in Sekunden, vor dem Faktor für «Flink»
     */
    default double cooldownSeconds(BossBrain brain, Enemy enemy) {
        return brain.cooldownSeconds(enemy);
    }

    /**
     * Haken: läuft jeden Schritt der Erholung, nachdem die Erholungszeit heruntergezählt wurde.
     * Vorgabe: das Erholungsverhalten des Wächters ({@link BossBrain#rest}).
     *
     * @param brain Gehirn des Wächters, für dessen Erholungsverhalten
     * @param enemy gesteuerter Wächter
     * @param run laufender Tauchgang
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     */
    default void recover(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        brain.rest(enemy, run, seconds);
    }
}
