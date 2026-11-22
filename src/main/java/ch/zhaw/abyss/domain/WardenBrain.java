package ch.zhaw.abyss.domain;

/**
 * Verhalten des Schottmeisters, des Bosses der Hecksektion: rückt der Figur nach, wählt das nächste
 * Angriffsmuster aus der Rotation und setzt nach einem Ankertreffer sofort mit einem Stampfer nach.
 *
 * <p>Die acht Muster stehen je in einer eigenen Klasse: Ansturm ({@link WardenCharge}), Stampfer
 * ({@link WardenSlam}) und Ankerwurf ({@link WardenAnchor}); ab der mittleren Phase Finte ({@link
 * WardenFeint}), Verstärkung ({@link WardenSummon}), Sprung ({@link WardenLeap}) und Schottfall
 * ({@link WardenBulkheadFall}). Ab dem zweiten Durchlauf kommt der Nietenring ({@link
 * WardenRivets}) dazu, und die Finte steht schon in der ersten Phase.
 *
 * <p>Was mehrere Muster teilen, bleibt hier, damit kein Muster ein anderes ruft: der Stampfer
 * selbst ({@link #slam}) für Stampfer, Sprung und Nietenring, Ausholzeit und Vorwarnung des
 * Ansturms für Ansturm und Finte, die Bodenvorwarnung für Stampfer und Nietenring.
 *
 * <p>Arbeitsfelder am Gegner: {@code clock} zählt die Sekunden seit Angriffsbeginn (die Finte setzt
 * sie beim Bremsen zurück). {@code step} trägt die Schrittmarke; alle Werte stehen hier, weil eine
 * Marke einen abgebrochenen Angriff überlebt und dann vom nächsten Muster gelesen wird. {@code aux}
 * sagt, ob der Angriff aus der Rotation stammt oder vom Anker erzwungen ist.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link BossBrain}), Mitspieler {@link BossAttack}, {@link AttackRotation}.
 */
final class WardenBrain extends BossBrain {
    /**
     * Mustercode des Ansturms ({@value}). Wert nie ändern, die Tests ({@code BossGolden}, {@code
     * BossMechanicsTest}) vergleichen die Zahlenwerte.
     */
    static final int CHARGE = 0;

    /** Mustercode des Stampfers ({@value}). */
    static final int SLAM = 1;

    /** Mustercode der Verstärkung ({@value}). */
    static final int SUMMON = 2;

    /** Mustercode des Sprungs ({@value}). */
    static final int LEAP = 3;

    /** Mustercode der Finte ({@value}). */
    static final int FEINT = 4;

    /** Mustercode des Ankerwurfs ({@value}). Nur bei diesem Muster zählt ein Ankertreffer. */
    static final int ANCHOR = 5;

    /** Mustercode des Schottfalls ({@value}). */
    static final int RAIN = 6;

    /** Mustercode des Nietenrings ({@value}). */
    static final int RIVETS = 7;

    /**
     * Schrittmarke: keine gesetzt ({@value}). Ausgangswert nach jedem abgeschlossenen Angriff;
     * Finte und Nietenring lesen ihn als «noch am Anfang».
     */
    static final int UNMARKED = 0;

    /**
     * Schrittmarke: Der Anker hat getroffen, der nächste Angriff ist ein Stampfer ({@value}). Sie
     * wird in {@link #anchorLanded} gesetzt, sobald der Anker die Figur erreicht.
     */
    static final int HOOKED = 1;

    /** Schrittmarke des Nietenrings: Die Druckwellen in Sprunghöhe sind gefeuert ({@value}). */
    static final int UPPER_WAVE_FIRED = 2;

    /** Schrittmarke der Finte: Er hat gebremst und steht ({@value}). */
    static final int FEINT_BRAKING = 3;

    /** Schrittmarke der Finte: Er stürmt zurück ({@value}). */
    static final int FEINT_RETURNING = 4;

    /** Wert von {@code aux}: Der Angriff stammt aus der Rotation ({@value}). */
    static final int FROM_ROTATION = 0;

    /** Wert von {@code aux}: Ein Ankertreffer hat den Stampfer erzwungen ({@value}). */
    static final int FORCED_BY_HOOK = 1;

    /** Tempo des Ansturms und der ersten Stufe der Finte in Welteinheiten je Sekunde ({@value}). */
    static final int CHARGE_SPEED = 640;

    /** Reichweite der Trefferzone vor dem stürmenden Schottmeister in Welteinheiten ({@value}). */
    static final int CHARGE_REACH = 90;

    /** Höhe der Trefferzone des stürmenden Schottmeisters ab dem Boden ({@value}). */
    static final int CHARGE_HEIGHT = 150;

    /**
     * Schaden des Ansturms und der ersten Stufe der Finte vor dem Schadensfaktor des Tauchgangs
     * ({@value}).
     */
    static final int CHARGE_DAMAGE = 20;

    /**
     * Reichweite des Stampfers beidseits des Schottmeisters in Welteinheiten ({@value}); zugleich
     * Radius im Ereignis und in der Vorwarnung des Sprungs.
     */
    static final int SLAM_REACH = 170;

    /** Waagrechter Abstand zur Figur in Welteinheiten, ab dem er stehen bleibt ({@value}). */
    private static final int APPROACH_DISTANCE = 280;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden, für alle Muster gleich ({@value}). */
    private static final double COOLDOWN_SECONDS = .4;

    /** Ausholzeit von Ansturm und Finte in Sekunden vor dem ersten Phasenwechsel ({@value}). */
    private static final double CHARGE_WINDUP_SECONDS = .95;

    /** Ausholzeit von Ansturm und Finte in Sekunden ab dem ersten Phasenwechsel ({@value}). */
    private static final double ENRAGED_CHARGE_WINDUP_SECONDS = .8;

    /** Abstand des Endes der Ansturm-Vorwarnung zur Wand in Welteinheiten ({@value}). */
    private static final int CHARGE_TELEGRAPH_WALL_MARGIN = 50;

    /** Abstand der Bodenvorwarnung des Stampfers zu beiden Wänden in Welteinheiten ({@value}). */
    private static final int SLAM_TELEGRAPH_WALL_MARGIN = 60;

    /** Tempo der Druckwellen des Stampfers vor dem ersten Phasenwechsel ({@value}). */
    private static final int SHOCKWAVE_SPEED = 430;

    /** Tempo der Druckwellen des Stampfers ab dem ersten Phasenwechsel ({@value}). */
    private static final int ENRAGED_SHOCKWAVE_SPEED = 520;

    /**
     * Schaden des Stampfers an der Figur in Reichweite, vor dem Schadensfaktor des Tauchgangs
     * ({@value}); für jeden Stampfer gleich.
     */
    private static final int SLAM_DIRECT_DAMAGE = 18;

    /**
     * Rotation der Muster je Phase: ein Satz für den ersten Durchlauf, ein zweiter mit dem
     * Nietenring ab dem zweiten.
     */
    private static final AttackRotation ROTATION =
            AttackRotation.of(
                    new int[][] {
                        {CHARGE, SLAM, ANCHOR, CHARGE, SLAM},
                        {FEINT, SLAM, SUMMON, LEAP, ANCHOR, RAIN},
                        {RAIN, FEINT, LEAP, SLAM, CHARGE, SUMMON, LEAP}
                    },
                    new int[][] {
                        {CHARGE, RIVETS, ANCHOR, FEINT, SLAM},
                        {FEINT, RIVETS, SUMMON, LEAP, ANCHOR, RAIN, RIVETS},
                        {RAIN, FEINT, RIVETS, LEAP, SLAM, CHARGE, RIVETS, SUMMON, LEAP}
                    });

    /** Angriffsmuster des Schottmeisters, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        new WardenCharge(),
        new WardenSlam(),
        new WardenSummon(),
        new WardenLeap(),
        new WardenFeint(),
        new WardenAnchor(),
        new WardenBulkheadFall(),
        new WardenRivets()
    };

    /** Rückt der Figur nach, bis sie in Angriffsnähe ist. */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, APPROACH_DISTANCE);
    }

    /** Holt aus, sobald die Abklingzeit abgelaufen ist. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return true;
    }

    /** Liefert die acht Muster des Schottmeisters, Index = Mustercode. */
    @Override
    BossAttack[] attacks() {
        return ATTACKS;
    }

    /**
     * Wählt das Muster. Hat der Anker getroffen, ist es der erzwungene Stampfer: Er löscht die
     * Marke und belegt den nächsten Platz der Rotation, das dort eingetragene Muster entfällt.
     * Sonst ist es das Muster, das in der Rotation der laufenden Phase an der Reihe ist.
     */
    @Override
    void selectPattern(Enemy enemy, GameRun run) {
        if (enemy.step == HOOKED) {
            enemy.step = UNMARKED;
            enemy.pattern = SLAM;
            enemy.aux = FORCED_BY_HOOK;
            return;
        }
        enemy.aux = FROM_ROTATION;
        enemy.pattern = ROTATION.patternAt(enemy.phase, enemy.attacks, run.view().cycle());
    }

    /** Setzt vor jedem Angriff die Uhr zurück. */
    @Override
    void beforeBegin(Enemy enemy, GameRun run) {
        enemy.clock = 0;
    }

    /**
     * Schreibt die Uhr vor jedem Angriffsschritt fort.
     *
     * @return Uhrstand in Sekunden nach dem Fortschreiben; die Muster lesen ihn direkt am Gegner
     */
    @Override
    double beforeStrike(Enemy enemy, GameRun run, double seconds) {
        enemy.clock += seconds;
        return enemy.clock;
    }

    /**
     * Löscht nach einem abgeschlossenen Angriff die Schrittmarke, ausser der Anker hat getroffen:
     * Diese Marke braucht die nächste Wahl. Nach einem abgebrochenen Angriff läuft der Haken nicht,
     * die Marke von Finte oder Nietenring bleibt dann stehen.
     */
    @Override
    void beforeEnd(Enemy enemy, GameRun run) {
        if (enemy.step != HOOKED) enemy.step = UNMARKED;
    }

    /** Merkt den Ankertreffer mit {@link #HOOKED}, solange der Ankerwurf läuft. */
    @Override
    public boolean anchorLanded(Enemy enemy) {
        if (enemy.pattern != ANCHOR) return false;
        enemy.step = HOOKED;
        return true;
    }

    /** Abklingzeit in Sekunden, für alle Muster gleich. */
    @Override
    double cooldownSeconds(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }

    /**
     * Ausholzeit des Ansturms; die Finte holt genauso aus, damit sie bis zum Bremsen nicht vom
     * Ansturm zu unterscheiden ist.
     *
     * @param enemy gesteuerter Schottmeister
     * @return Ausholzeit in Sekunden, vor dem Faktor für «Flink»; kürzer ab dem ersten
     *     Phasenwechsel
     */
    static double chargeWindupSeconds(Enemy enemy) {
        return enemy.enraged ? ENRAGED_CHARGE_WINDUP_SECONDS : CHARGE_WINDUP_SECONDS;
    }

    /**
     * Vorwarnung des Ansturms, die auch die Finte zeigt: eine Bodenlinie vom Schottmeister bis kurz
     * vor die Wand, auf die er blickt.
     *
     * @param enemy gesteuerter Schottmeister
     * @param run laufender Tauchgang
     * @return Bodenlinie vom Standort bis vor die Wand in Blickrichtung
     */
    static Telegraph chargeTelegraph(Enemy enemy, GameRun run) {
        double width = run.view().layout().width();
        return Telegraph.floor(
                enemy.x,
                enemy.y,
                enemy.facing > 0
                        ? width - CHARGE_TELEGRAPH_WALL_MARGIN
                        : CHARGE_TELEGRAPH_WALL_MARGIN,
                enemy.y);
    }

    /**
     * Vorwarnung des Stampfers, die auch der Nietenring zeigt: der ganze Boden der Arena, mit
     * Abstand zu beiden Wänden.
     *
     * @param run laufender Tauchgang
     * @return Bodenzone über die Raumbreite
     */
    static Telegraph slamTelegraph(GameRun run) {
        double width = run.view().layout().width();
        return Telegraph.floor(
                SLAM_TELEGRAPH_WALL_MARGIN,
                WorldGeometry.FLOOR,
                width - SLAM_TELEGRAPH_WALL_MARGIN,
                0);
    }

    /**
     * Stampft auf den Boden, in dieser Folge: Druckwellen nach beiden Seiten (zwei Kennungen),
     * Ereignis {@code SLAM}, dann der Treffer an der Figur, wenn sie in Reichweite am Boden steht.
     * Der Treffer zählt als Nahkampf und kann über Dornenpanzer und Schild der Figur sofort auf den
     * Schottmeister zurückwirken. Baustein von Stampfer, Sprung und Nietenring.
     *
     * @param enemy gesteuerter Schottmeister
     * @param run laufender Tauchgang
     * @param damage Schaden einer Druckwelle vor dem Schadensfaktor des Tauchgangs; der Schaden des
     *     Treffers an der Figur hängt nicht davon ab
     */
    static void slam(Enemy enemy, GameRun run, double damage) {
        run.projectileSpawner.shockwaves(
                enemy.x,
                damage * run.scaling.enemyDamage(),
                enemy.enraged ? ENRAGED_SHOCKWAVE_SPEED : SHOCKWAVE_SPEED);
        run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, SLAM_REACH, ""));
        if (Math.abs(Steering.dx(enemy, run)) < SLAM_REACH && run.player.grounded)
            run.combat.hurtPlayer(
                    SLAM_DIRECT_DAMAGE * run.scaling.enemyDamage(), enemy.x, enemy, true);
    }
}
