package ch.zhaw.abyss.domain;

/**
 * Gerüst für das Verhalten eines Bosses: leitet jeden Haken von {@link Brain}, der vom gewählten
 * Angriffsmuster abhängt, an das Muster weiter und legt fest, was davor läuft.
 *
 * <p>Nicht zuständig für Uhr, Hilfswert und Zufall: Diese Klasse enthält dazu keine Anweisung.
 * Jeder Boss behandelt sie anders, deshalb stehen sie in seinen Vorspann-Haken. Ebenfalls beim Boss
 * bleiben Bewegung ({@code approach}, {@code idle}), Bereitschaft ({@code ready}) und die Haken
 * ohne Bezug zum Muster ({@code tick}, {@code spawned}, {@code phaseChanged}, {@code hidden}).
 *
 * <p>Zustandslos wie jedes {@link Brain}. Das Muster wird vor jedem Aufruf neu über {@code
 * enemy.pattern} in {@link #attacks} nachgeschlagen und nie gemerkt: Der Mustercode bleibt nach
 * einem abgebrochenen Angriff stehen, ist vor der ersten Wahl 0 und wird auch von aussen gelesen.
 *
 * <p>Hakenfolge. Jede hier als {@code final} überschriebene Methode ruft zuerst den Vorspann des
 * Bosses, falls es für sie einen gibt, und danach den Haken des Musters:
 *
 * <ol>
 *   <li>{@code choose}: {@link #selectPattern}, dann {@link BossAttack#chosen}.
 *   <li>{@code windupTime}: {@link BossAttack#windupSeconds}.
 *   <li>{@code telegraph}: {@link BossAttack#telegraph}.
 *   <li>{@code windup}: {@link BossAttack#windup}.
 *   <li>{@code strikeTime}: {@link BossAttack#strikeSeconds}.
 *   <li>{@code strikeStart}: {@link #beforeBegin}, dann {@link BossAttack#begin}.
 *   <li>{@code strike}: {@link #beforeStrike}, dann {@link BossAttack#strike} mit dessen Ergebnis.
 *   <li>{@code recoverTime}: {@link BossAttack#recoverSeconds}.
 *   <li>{@code cooldown}: {@link BossAttack#cooldownSeconds}, als Vorgabe {@link #cooldownSeconds}.
 *   <li>{@code strikeEnd}: {@link #beforeEnd}, dann {@link BossAttack#end}.
 *   <li>{@code recover}: {@link BossAttack#recover}, als Vorgabe {@link #rest}.
 * </ol>
 *
 * <p>Einen Boss umstellen (Vorbild: {@link ReactorBrain} mit seinen sieben Mustern): Die Klasse
 * erbt von {@code BossBrain} statt von {@link Brain}. Je Mustercode entsteht eine Klasse, die
 * {@link BossAttack} umsetzt und aus jedem {@code switch (e.pattern)} ihren Zweig übernimmt, auch
 * den Wert eines {@code default}-Zweigs. {@link #attacks} liefert je Code das eine Exemplar. Was
 * heute vor einem {@code switch} steht, zieht mit denselben Zeilen in derselben Folge in den
 * Vorspann: die Wahl aus der Rotation samt erzwungenen Mustern nach {@link #selectPattern}, das
 * Rücksetzen der Uhr und Zufallszüge nach {@link #beforeBegin}, das Fortschreiben der Uhr nach
 * {@link #beforeStrike}, Aufräumen ohne Bezug zum Muster nach {@link #beforeEnd}. Eine Erholung
 * oder Abklingzeit, die für alle Muster gleich ist, steht in {@link #rest} und {@link
 * #cooldownSeconds}. Bausteine, die mehrere Muster eines Bosses teilen, bleiben als statische
 * Methoden beim Boss; ein Muster ruft kein anderes Muster.
 *
 * <p>Muster: Schablonenmethode (Gerüst) und Strategie (Kontext), Mitspieler {@link BossAttack}.
 */
abstract class BossBrain extends Brain {
    /** Nummer der ersten Phase eines Bosses, wie sie in {@code enemy.phase} steht ({@value}). */
    static final int OPENING_PHASE = 0;

    /** Nummer der mittleren Phase eines Bosses, ab dem ersten Phasenwechsel ({@value}). */
    static final int MIDDLE_PHASE = 1;

    /** Nummer der letzten Phase eines Bosses ({@value}). */
    static final int FINAL_PHASE = 2;

    /**
     * Liefert die Tabelle der Angriffsmuster dieses Bosses. Der Index ist der Mustercode ({@code
     * enemy.pattern}); für jeden Code, den {@link #selectPattern} setzen kann, steht dort ein
     * Exemplar. Die Tabelle ist je Boss eine Konstante und wird nie verändert.
     *
     * @return geteilte Musterexemplare, Index = Mustercode
     */
    abstract BossAttack[] attacks();

    /**
     * Vorspann der Wahl: setzt {@code enemy.pattern}, in der Regel aus der Rotation ({@link
     * AttackRotation}) und dem Angriffszähler, samt allem, was der Boss dabei unabhängig vom Muster
     * tut (erzwungene Muster, Drehrichtung). Läuft vor dem Wechsel ins Ausholen.
     *
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     */
    abstract void selectPattern(Enemy enemy, GameRun run);

    /**
     * Vorspann des Angriffsbeginns: die Zeilen, die der Boss vor jedem Muster ausführt, etwa die
     * Uhr zurücksetzen oder einen Zufallswert ziehen; leer, wenn es keine gibt. Läuft einmal,
     * direkt vor {@link BossAttack#begin}.
     *
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     */
    abstract void beforeBegin(Enemy enemy, GameRun run);

    /**
     * Vorspann jedes Angriffsschritts: schreibt die Uhr so fort, wie der Boss es für alle seine
     * Muster tut, oder lässt sie stehen. Läuft direkt vor {@link BossAttack#strike}.
     *
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     * @return Uhrstand in Sekunden, den das Muster als {@code clockBefore} erhält: bei einem Boss,
     *     der hier fortschreibt und den Vorwert braucht, der Stand vor dem Fortschreiben; sonst der
     *     aktuelle Stand
     */
    abstract double beforeStrike(Enemy enemy, GameRun run, double seconds);

    /**
     * Vorspann des Angriffsendes: Aufräumen, das der Boss nach jedem Muster ausführt. Läuft einmal
     * direkt vor {@link BossAttack#end}, nachdem der Angriffszähler erhöht wurde, und nur, wenn der
     * Angriff nicht von aussen unterbrochen wurde. Vorgabe: nichts.
     *
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     */
    void beforeEnd(Enemy enemy, GameRun run) {}

    /**
     * Haken: Verhalten in der Erholung für jedes Muster, das kein eigenes festlegt. Vorgabe: das
     * Ruheverhalten ({@link #idle}).
     *
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     */
    void rest(Enemy enemy, GameRun run, double seconds) {
        idle(enemy, run, seconds);
    }

    /**
     * Haken: Abklingzeit für jedes Muster, das keine eigene festlegt.
     *
     * @param enemy gesteuerter Boss
     * @return Abklingzeit bis zum nächsten Ausholen in Sekunden, vor dem Faktor für «Flink»
     */
    abstract double cooldownSeconds(Enemy enemy);

    /** Schablonenmethode: {@link #selectPattern}, dann {@link BossAttack#chosen} des Musters. */
    @Override
    final void choose(Enemy enemy, GameRun run) {
        selectPattern(enemy, run);
        attack(enemy).chosen(enemy, run);
    }

    /** Leitet weiter an {@link BossAttack#windupSeconds} des gewählten Musters. */
    @Override
    final double windupTime(Enemy enemy) {
        return attack(enemy).windupSeconds(enemy);
    }

    /** Leitet weiter an {@link BossAttack#telegraph} des gewählten Musters. */
    @Override
    final Telegraph telegraph(Enemy enemy, GameRun run) {
        return attack(enemy).telegraph(enemy, run);
    }

    /** Leitet weiter an {@link BossAttack#windup} des gewählten Musters. */
    @Override
    final void windup(Enemy enemy, GameRun run, double seconds) {
        attack(enemy).windup(this, enemy, run, seconds);
    }

    /** Leitet weiter an {@link BossAttack#strikeSeconds} des gewählten Musters. */
    @Override
    final double strikeTime(Enemy enemy) {
        return attack(enemy).strikeSeconds(enemy);
    }

    /** Schablonenmethode: {@link #beforeBegin}, dann {@link BossAttack#begin} des Musters. */
    @Override
    final void strikeStart(Enemy enemy, GameRun run) {
        beforeBegin(enemy, run);
        attack(enemy).begin(enemy, run);
    }

    /**
     * Schablonenmethode: {@link #beforeStrike}, dann {@link BossAttack#strike} des Musters mit dem
     * Uhrstand, den der Vorspann geliefert hat.
     */
    @Override
    final void strike(Enemy enemy, GameRun run, double seconds) {
        double clockBefore = beforeStrike(enemy, run, seconds);
        attack(enemy).strike(this, enemy, run, seconds, clockBefore);
    }

    /** Schablonenmethode: {@link #beforeEnd}, dann {@link BossAttack#end} des Musters. */
    @Override
    final void strikeEnd(Enemy enemy, GameRun run) {
        beforeEnd(enemy, run);
        attack(enemy).end(enemy, run);
    }

    /** Leitet weiter an {@link BossAttack#recoverSeconds} des gewählten Musters. */
    @Override
    final double recoverTime(Enemy enemy) {
        return attack(enemy).recoverSeconds(enemy);
    }

    /** Leitet weiter an {@link BossAttack#cooldownSeconds} des gewählten Musters. */
    @Override
    final double cooldown(Enemy enemy) {
        return attack(enemy).cooldownSeconds(this, enemy);
    }

    /** Leitet weiter an {@link BossAttack#recover} des gewählten Musters. */
    @Override
    final void recover(Enemy enemy, GameRun run, double seconds) {
        attack(enemy).recover(this, enemy, run, seconds);
    }

    /** Schlägt das Muster zum aktuellen Mustercode des Bosses nach, ohne es zu merken. */
    private BossAttack attack(Enemy enemy) {
        return attacks()[enemy.pattern];
    }
}
