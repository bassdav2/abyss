package ch.zhaw.abyss.domain;

/**
 * Ein Angriffsmuster eines Bosses: alles, was nur für dieses eine Muster gilt, von der Wirkung der
 * Wahl über Ausholen und Angriff bis zur Erholung.
 *
 * <p>Nicht zuständig für die Wahl des Musters, für die Bewegung des Bosses und für Anweisungen, die
 * vor jedem Muster eines Bosses gleich laufen (Uhr, Hilfswert, Zufallszug); das bleibt im Verhalten
 * des Bosses ({@link BossBrain}).
 *
 * <p>Zustandslos: Je Muster gibt es ein geteiltes Exemplar, das im Verhalten des Bosses in einer
 * Tabelle unter seinem Mustercode steht. Alles Veränderliche liegt am {@link Enemy}; Zwischenwerte
 * merkt sich ein Muster nur in den Arbeitsfeldern des Gegners ({@code clock}, {@code aux}, {@code
 * step}, {@code burst}), nie in eigenen Feldern.
 *
 * <p>Hakenfolge eines Angriffs. {@link BossBrain} ruft die Haken in dieser Folge; vor jedem Aufruf
 * schlägt es das Muster neu über {@code enemy.pattern} nach:
 *
 * <ol>
 *   <li>{@link #chosen}: einmal, direkt nach der Musterwahl und noch vor dem Wechsel ins Ausholen.
 *   <li>{@link #windupSeconds}, danach {@link #telegraph}: je einmal beim Wechsel ins Ausholen.
 *   <li>{@link #windup}: jeden Schritt des Ausholens.
 *   <li>{@link #strikeSeconds}, danach {@link #begin}: je einmal beim Wechsel in den Angriff.
 *       Dazwischen leert das Gerüst Treffermerker und {@code burst}.
 *   <li>{@link #strike}: jeden Schritt des Angriffs.
 *   <li>{@link #recoverSeconds}, {@link #cooldownSeconds}, {@link #end}: je einmal am Ende eines
 *       Angriffs, der nicht von aussen unterbrochen wurde. Vor {@link #end} steigt der
 *       Angriffszähler.
 *   <li>{@link #recover}: jeden Schritt der Erholung.
 * </ol>
 *
 * <p>Ein Angriff kann jederzeit von aussen abgebrochen werden; dann laufen die restlichen Haken
 * nicht. Kein Haken darf sich darauf verlassen, dass ein früherer Angriff aufgeräumt hat, und
 * keiner räumt für einen späteren auf. Die Erholung läuft auch ohne vorherigen Angriff, wenn der
 * Boss von aussen freigelegt wird; dann gilt das zuletzt gewählte Muster, vor der ersten Wahl das
 * Muster mit dem Code 0.
 *
 * <p>Vorgaben gibt es nur, wo sie für jeden Boss dasselbe bedeuten: nichts tun, keine Vorwarnung,
 * das Ruhe- und Erholungsverhalten und die Abklingzeit des Bosses. Die drei Zeiten haben keine
 * Vorgabe, weil jeder Boss andere Werte hat: Jedes Muster nennt seine eigenen, auch wenn sie früher
 * im {@code default}-Zweig einer Verzweigung standen.
 *
 * <p>Muster: Strategie (Schnittstelle), Mitspieler {@link BossBrain} (Kontext).
 */
interface BossAttack {
    /**
     * Haken: läuft einmal direkt nach der Musterwahl, vor dem Wechsel ins Ausholen und vor {@link
     * #windupSeconds} und {@link #telegraph}. Hier stehen Wirkungen, die schon beim Ansagen
     * eintreten: Lanzen und Einschläge setzen, Ziel oder Standort ändern. Vorgabe: nichts.
     *
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     */
    default void chosen(Enemy enemy, GameRun run) {}

    /**
     * Haken: läuft einmal direkt nach dem Wechsel ins Ausholen.
     *
     * @param enemy gesteuerter Boss
     * @return Ausholzeit dieses Musters in Sekunden, vor dem Faktor für «Flink»
     */
    double windupSeconds(Enemy enemy);

    /**
     * Haken: läuft einmal nach {@link #windupSeconds}. Vorgabe: keine Vorwarnung.
     *
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     * @return Vorwarnung dieses Musters oder {@code null}, wenn es keine zeigt
     */
    default Telegraph telegraph(Enemy enemy, GameRun run) {
        return null;
    }

    /**
     * Haken: läuft jeden Schritt des Ausholens, nachdem die Ausholzeit heruntergezählt wurde.
     * Vorgabe: das Ruheverhalten des Bosses ({@link Brain#idle}).
     *
     * @param brain Verhalten des Bosses, für dessen Ruheverhalten
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     */
    default void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        brain.idle(enemy, run, seconds);
    }

    /**
     * Haken: läuft einmal beim Wechsel vom Ausholen in den Angriff, vor {@link #begin}.
     *
     * @param enemy gesteuerter Boss
     * @return Angriffsdauer dieses Musters in Sekunden
     */
    double strikeSeconds(Enemy enemy);

    /**
     * Haken: läuft einmal zu Beginn des Angriffs, nach {@link BossBrain#beforeBegin}. Vorgabe:
     * nichts.
     *
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     */
    default void begin(Enemy enemy, GameRun run) {}

    /**
     * Haken: läuft jeden Schritt des Angriffs nach {@link BossBrain#beforeStrike}, bevor die
     * Angriffszeit heruntergezählt wird. Vorgabe: nichts.
     *
     * @param brain Verhalten des Bosses, für dessen Ruheverhalten
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     * @param clockBefore Uhrstand in Sekunden, den {@link BossBrain#beforeStrike} dieses Bosses
     *     liefert; was er bedeutet, steht dort
     */
    default void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {}

    /**
     * Haken: läuft einmal als letzter Schritt eines nicht unterbrochenen Angriffs, nach {@link
     * BossBrain#beforeEnd}. Vorgabe: nichts.
     *
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     */
    default void end(Enemy enemy, GameRun run) {}

    /**
     * Haken: läuft einmal am Ende des Angriffs, vor {@link #cooldownSeconds} und {@link #end}.
     *
     * @param enemy gesteuerter Boss
     * @return Erholungszeit nach diesem Muster in Sekunden, vor dem Faktor nach dem ersten
     *     Phasenwechsel
     */
    double recoverSeconds(Enemy enemy);

    /**
     * Haken: läuft einmal am Ende des Angriffs nach {@link #recoverSeconds}. Vorgabe: die
     * Abklingzeit, die für alle Muster des Bosses gilt ({@link BossBrain#cooldownSeconds}).
     *
     * @param brain Verhalten des Bosses, für dessen Abklingzeit
     * @param enemy gesteuerter Boss
     * @return Abklingzeit bis zum nächsten Ausholen in Sekunden, vor dem Faktor für «Flink»
     */
    default double cooldownSeconds(BossBrain brain, Enemy enemy) {
        return brain.cooldownSeconds(enemy);
    }

    /**
     * Haken: läuft jeden Schritt der Erholung, nachdem die Erholungszeit heruntergezählt wurde.
     * Vorgabe: das Erholungsverhalten des Bosses ({@link BossBrain#rest}).
     *
     * @param brain Verhalten des Bosses, für dessen Erholungsverhalten
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     */
    default void recover(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        brain.rest(enemy, run, seconds);
    }
}
