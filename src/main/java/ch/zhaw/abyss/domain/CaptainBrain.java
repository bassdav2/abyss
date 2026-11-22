package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Verhalten des Lotsen, des Bosses der Brücke im ersten Durchlauf: hält Abstand zur Figur, blinzelt
 * Nahkämpfern davon, wählt das nächste Angriffsmuster aus der Rotation und verschwindet bei jedem
 * Phasenwechsel hinter einer Ankerkette, bevor er zurückkehrt.
 *
 * <p>Der Kampf ist einer ums Ausweichen. Der Lotse trägt Deckung und blockt fast alles; nur in den
 * Pausen nach seinen Mustern dringt Schaden durch, und auch dann nur ein Stück ({@link
 * CaptainGuard} füllt die Deckung, {@link Combat} verbraucht sie). Die Pausen sind die Fenster für
 * Schaden; nach schweren Mustern dauern sie länger.
 *
 * <p>Die dreizehn Muster stehen je in einer eigenen Klasse: Harpune ({@link CaptainHarpoon}),
 * Ansturm ({@link CaptainCharge}), Bodenwelle ({@link CaptainWave}), Drohnen ({@link
 * CaptainDrones}), Sperrfeuer ({@link CaptainBarrage}), Torpedofächer ({@link CaptainTorpedo}),
 * Kreuzfeuer ({@link CaptainCrossfire}), Enterkommando ({@link CaptainBoarding}), Taktfeuer ({@link
 * CaptainRhythm}), Ankerkette ({@link CaptainAnchors}), Zielstrahlen ({@link CaptainBeams}),
 * Enterangriff ({@link CaptainBlink}) und Sonarringe ({@link CaptainRings}). Wegblinzeln und
 * Rückkehr stehen in {@link CaptainTeleport}.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link BossBrain}), Mitspieler {@link BossAttack}, {@link AttackRotation}.
 */
final class CaptainBrain extends BossBrain {
    /**
     * Mustercode der Harpune ({@value}); Wert nie ändern, die Tests ({@code BossGolden}, {@code
     * BossMechanicsTest}) vergleichen die Zahlenwerte.
     */
    static final int HARPOON = 0;

    /** Mustercode des Ansturms ({@value}). */
    static final int CHARGE = 1;

    /** Mustercode der Bodenwelle ({@value}). */
    static final int WAVE = 2;

    /** Mustercode der Drohnen ({@value}). */
    static final int DRONES = 3;

    /** Mustercode des Sperrfeuers ({@value}). */
    static final int BARRAGE = 4;

    /** Mustercode des Torpedofächers ({@value}). */
    static final int TORPEDO = 5;

    /** Mustercode des Kreuzfeuers ({@value}). */
    static final int CROSSFIRE = 6;

    /** Mustercode des Enterkommandos ({@value}). */
    static final int BOARDING = 7;

    /** Mustercode des Taktfeuers ({@value}). */
    static final int RHYTHM = 8;

    /** Mustercode der Ankerkette ({@value}). */
    static final int ANCHORS = 9;

    /** Mustercode der Zielstrahlen ({@value}). */
    static final int BEAMS = 10;

    /** Mustercode des Enterangriffs ({@value}). */
    static final int BLINK = 11;

    /** Mustercode der Sonarringe ({@value}). */
    static final int RINGS = 12;

    /** Rotation der Muster je Phase; sie ist in jedem Durchlauf dieselbe. */
    private static final AttackRotation ROTATION =
            AttackRotation.of(
                    new int[][] {
                        {HARPOON, RHYTHM, CHARGE, TORPEDO, BEAMS, WAVE},
                        {CROSSFIRE, ANCHORS, BLINK, TORPEDO, RINGS, RHYTHM, DRONES, HARPOON},
                        {
                            BARRAGE, BEAMS, ANCHORS, BLINK, RHYTHM, BOARDING, RINGS, TORPEDO,
                            CROSSFIRE
                        }
                    });

    /** Lage der tiefen Lanzen des Taktfeuers in Welteinheiten, zum Überspringen ({@value}). */
    static final double LOW = WorldGeometry.FLOOR - 32;

    /** Lage der hohen Lanzen des Taktfeuers in Welteinheiten, zum Untenbleiben ({@value}). */
    static final double HIGH = WorldGeometry.FLOOR - 150;

    // Deckung: Anteile am maximalen Leben. Offen ist der Lotse in Erholung und Betäubung.

    /** Mindeststand der Deckung beim Öffnen zur Erholung, Anteil des Lebens ({@value}). */
    static final double OPEN_BURST = .03;

    /** Mindeststand der Deckung beim Öffnen durch Betäubung, Anteil des Lebens ({@value}). */
    static final double STUN_BURST = .05;

    /** Füllrate der offenen Deckung als Anteil des Lebens je Sekunde ({@value}). */
    static final double OPEN_RATE = .018;

    /** Obergrenze der offenen Deckung als Anteil des Lebens ({@value}). */
    static final double OPEN_CAP = .06;

    /** Füllrate der geschlossenen Deckung als Anteil des Lebens je Sekunde ({@value}). */
    static final double CLOSED_RATE = .004;

    /** Obergrenze und Startwert der geschlossenen Deckung als Anteil des Lebens ({@value}). */
    static final double CLOSED_CAP = .012;

    /** Flugrichtung einer Lanze nach rechts in Radiant ({@value}); links ist π, abwärts π/2. */
    static final int LANCE_RIGHTWARD_RADIANS = 0;

    /** Farbton der Stahllanzen und ihrer Geschosse ({@value}). */
    private static final int STEEL_LANCE_HUE = 0;

    /** Abstand zur Figur in Welteinheiten, unter dem der Lotse zurückweicht ({@value}). */
    private static final int KEEP_DISTANCE_MIN = 300;

    /** Abstand zur Figur in Welteinheiten, über dem der Lotse heranläuft ({@value}). */
    private static final int KEEP_DISTANCE_MAX = 430;

    /** Abstand zur Figur in Welteinheiten, unter dem der Lotse wegblinzelt ({@value}). */
    private static final int BLINK_TRIGGER_DISTANCE = 150;

    /** Dauer des Verschwindens beim Phasenwechsel in Sekunden ({@value}). */
    private static final double HIDDEN_SECONDS = 2.4;

    /** Abklingzeit in Sekunden nach der Rückkehr, bevor der Lotse wieder ausholt ({@value}). */
    private static final double RETURN_COOLDOWN_SECONDS = .4;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden, für alle Muster gleich ({@value}). */
    private static final double COOLDOWN_SECONDS = .25;

    /** Angriffsmuster des Lotsen, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        new CaptainHarpoon(),
        new CaptainCharge(),
        new CaptainWave(),
        new CaptainDrones(),
        new CaptainBarrage(),
        new CaptainTorpedo(),
        new CaptainCrossfire(),
        new CaptainBoarding(),
        new CaptainRhythm(),
        new CaptainAnchors(),
        new CaptainBeams(),
        new CaptainBlink(),
        new CaptainRings()
    };

    /** Zählt zuerst die Abklingzeit des Wegblinzelns herunter und füllt danach die Deckung nach. */
    @Override
    void tick(Enemy enemy, GameRun run, double seconds) {
        CaptainTeleport.coolDown(enemy, seconds);
        CaptainGuard.refill(enemy, run, seconds);
    }

    /** Setzt am Ende des Auftritts die Deckung auf ihren Startwert. */
    @Override
    void spawned(Enemy enemy, GameRun run) {
        CaptainGuard.fillToClosedCap(enemy);
    }

    /**
     * Hält einen Abstandskorridor zur Figur und blinzelt davon, sobald sie zu nahe kommt und die
     * Abklingzeit des Wegblinzelns abgelaufen ist: Schaden gibt es in seinen Pausen, nicht im
     * Gedränge.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.keepDistance(enemy, run, KEEP_DISTANCE_MIN, KEEP_DISTANCE_MAX);
        if (enemy.blinkCooldown <= 0 && Math.abs(Steering.dx(enemy, run)) < BLINK_TRIGGER_DISTANCE)
            CaptainTeleport.blinkAway(enemy, run);
    }

    /**
     * Verschwindet beim Wechsel in eine höhere Phase für eine feste Dauer und löscht die
     * Vorwarnung; ein laufender Angriff bricht damit ab, ohne aufzuräumen. Lässt dabei eine
     * einzelne Welle der Ankerkette fallen und meldet beim Wechsel in die letzte Phase {@code
     * MACHINE} mit dem Text «ORDER».
     */
    @Override
    void phaseChanged(Enemy enemy, GameRun run) {
        enemy.state = State.HIDDEN;
        enemy.stateTime = HIDDEN_SECONDS;
        enemy.telegraph = null;
        CaptainAnchors.drop(enemy, run, true);
        if (enemy.phase == FINAL_PHASE)
            run.emit(new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.y, 0, "ORDER"));
    }

    /**
     * Zählt die Dauer des Verschwindens selbst herunter, denn die Schablone zählt dort keine Zeit.
     * Ist sie abgelaufen, kehrt der Lotse zurück und nähert sich nach einer kurzen Abklingzeit
     * wieder an.
     */
    @Override
    void hidden(Enemy enemy, GameRun run, double seconds) {
        enemy.stateTime -= seconds;
        if (enemy.stateTime > 0) return;
        CaptainTeleport.reappear(enemy, run);
        enemy.state = State.APPROACH;
        enemy.actionCooldown = RETURN_COOLDOWN_SECONDS;
    }

    /** Holt aus, sobald die Abklingzeit abgelaufen ist. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return true;
    }

    /** Liefert die dreizehn Muster des Lotsen, Index = Mustercode. */
    @Override
    BossAttack[] attacks() {
        return ATTACKS;
    }

    /** Wählt das Muster, das in der Rotation der laufenden Phase an der Reihe ist. */
    @Override
    void selectPattern(Enemy enemy, GameRun run) {
        enemy.pattern = ROTATION.patternAt(enemy.phase, enemy.attacks, run.view().cycle());
    }

    /** Tut nichts: Der Lotse setzt vor einem Angriff keine Uhr und zieht keinen Zufallswert. */
    @Override
    void beforeBegin(Enemy enemy, GameRun run) {}

    /**
     * Lässt die Uhr stehen: Der Lotse setzt sie nie und schreibt sie nie fort.
     *
     * @return aktueller Uhrstand in Sekunden
     */
    @Override
    double beforeStrike(Enemy enemy, GameRun run, double seconds) {
        return enemy.clock;
    }

    /** Abklingzeit in Sekunden, für alle Muster gleich. */
    @Override
    double cooldownSeconds(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }

    /**
     * Erzeugt eine Stahllanze; geteilter Baustein von Kreuzfeuer, Taktfeuer, Ankerkette und
     * Zielstrahlen. Die Lanze ist danach noch nicht gesetzt.
     *
     * @param run laufender Tauchgang; sein Schadensfaktor skaliert den Schaden
     * @param x Startpunkt waagrecht in Welteinheiten
     * @param y Startpunkt senkrecht in Welteinheiten
     * @param angle Flugrichtung in Radiant
     * @param speed Tempo in Welteinheiten je Sekunde
     * @param damage Schaden vor dem Schadensfaktor des Tauchgangs
     * @param warning Vorwarnzeit in Sekunden
     * @return neue Stahllanze
     */
    static Lance steelLance(
            GameRun run,
            double x,
            double y,
            double angle,
            double speed,
            double damage,
            double warning) {
        return new Lance(
                x,
                y,
                angle,
                speed,
                damage * run.scaling.enemyDamage(),
                warning,
                Lance.Style.STEEL,
                STEEL_LANCE_HUE);
    }

    /**
     * Setzt die Lanzen des Taktfeuers.
     *
     * <p>Einstieg für die Tests ({@code CaptainTest}); das Muster selbst ruft {@link
     * CaptainRhythm#fire}.
     *
     * @param enemy Lotse, dessen Phase die Taktfolge bestimmt
     * @param run laufender Tauchgang
     */
    static void rhythm(Enemy enemy, GameRun run) {
        CaptainRhythm.fire(enemy, run);
    }

    /**
     * Setzt die Lanzen der Ankerkette.
     *
     * <p>Einstieg für die Tests ({@code CaptainTest}); Muster und Phasenwechsel rufen {@link
     * CaptainAnchors#drop}.
     *
     * @param enemy Lotse; seine Lage bestimmt die Startwand, seine Phase die zweite Welle
     * @param run laufender Tauchgang
     * @param transition {@code true} beim Phasenwechsel: nur die erste Welle
     */
    static void anchors(Enemy enemy, GameRun run, boolean transition) {
        CaptainAnchors.drop(enemy, run, transition);
    }
}
