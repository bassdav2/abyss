package ch.zhaw.abyss.domain;

/**
 * Verhalten der Prismenkaiserin, der Endgegnerin am Grund des Abgrunds ab dem zweiten Durchlauf:
 * pendelt schwebend über dem Saal, wählt das nächste Angriffsmuster aus der Rotation, entrückt nach
 * jedem Phasenwechsel, sinkt nach jedem Muster erschöpft herab und beginnt nach zu langem Kampf zu
 * rasen.
 *
 * <p>Die neun Muster stehen je in einer eigenen Klasse, jedes mit einer erlernbaren Lösung:
 * Prismenbolzen ({@link EmpressBolts}), Lichtlanzen ({@link EmpressLanceRows}), Lichtsturz ({@link
 * EmpressDash}), Ewiger Regenbogen ({@link EmpressRainbow}) und Sonnentanz ({@link
 * EmpressSunDance}); ab der mittleren Phase Lanzenregen ({@link EmpressLanceRain}), nur in der
 * mittleren Phase Brut ({@link EmpressBrood}), nur in der letzten Phase Sternenbruch ({@link
 * EmpressStarburst}). Die Entrückung ({@link EmpressAscend}) steht nicht in der Rotation; sie wird
 * nach jedem Phasenwechsel erzwungen.
 *
 * <p>Arbeitsfelder am {@link Enemy}: {@code step} merkt die Phase, für die die Kaiserin schon
 * entrückt ist; {@code aux} hält die Drehrichtung von Sonnentanz und Regenbogen; {@code clock}
 * zählt die Sekunden seit Angriffsbeginn; {@code homeX} ist der Startplatz des Lichtsturzes; {@code
 * veiled} und {@code furious} sind die Merker für Entrückung und Raserei.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link BossBrain},
 * {@link BossAttack}, {@link AttackRotation}.
 */
final class EmpressBrain extends BossBrain {
    /**
     * Mustercode der Prismenbolzen ({@value}). Die Zahlenwerte der Codes lesen auch Tests und QA.
     */
    static final int BOLTS = 0;

    /** Mustercode der Lichtlanzen ({@value}). */
    static final int LANCES = 1;

    /** Mustercode des Sonnentanzes ({@value}). */
    static final int SUN_DANCE = 2;

    /** Mustercode des Lichtsturzes ({@value}). */
    static final int DASH = 3;

    /** Mustercode des Ewigen Regenbogens ({@value}). */
    static final int RAINBOW = 4;

    /** Mustercode des Lanzenregens ({@value}). */
    static final int RAIN = 5;

    /** Mustercode der Brut, mit der die Kaiserin Prismaquallen ruft ({@value}). */
    static final int BROOD = 6;

    /** Mustercode des Sternenbruchs ({@value}). */
    static final int STARBURST = 7;

    /**
     * Mustercode der Entrückung nach einem Phasenwechsel; steht nicht in der Rotation ({@value}).
     */
    static final int ASCEND = 8;

    /**
     * Kampfdauer in Sekunden, nach der die Kaiserin zu rasen beginnt ({@value}); gemessen an {@code
     * animationTime} des Gegners.
     */
    static final double FURY = 240;

    /**
     * Schwebehöhe als y-Koordinate der Unterkante der Kaiserin, 250 Welteinheiten über dem Boden:
     * mit einem Sprung oder von den Stegen aus erreichbar.
     */
    static final double HOVER = GameRun.FLOOR - 250;

    /**
     * Ruhehöhe als y-Koordinate der Unterkante der Kaiserin, 120 Welteinheiten über dem Boden:
     * Erschöpft sinkt sie nach jedem Muster so tief herab, das Fenster zum Zuschlagen.
     */
    static final double LOW = GameRun.FLOOR - 120;

    /** Tempo der Schwebewelle in Radiant je Sekunde ({@value}). */
    private static final double BOB_RADIANS_PER_SECOND = 1.1;

    /** Ausschlag der Schwebewelle über und unter der Schwebehöhe in Welteinheiten ({@value}). */
    private static final int BOB_AMPLITUDE = 26;

    /** Flugtempo im Ruheverhalten in Welteinheiten je Sekunde ({@value}). */
    private static final int IDLE_SPEED = 160;

    /** Tempo des Pendelns um die Raummitte in Radiant je Sekunde ({@value}). */
    private static final double SWAY_RADIANS_PER_SECOND = .45;

    /** Weite des Pendelns beidseits der Raummitte in Welteinheiten ({@value}). */
    private static final int SWAY_AMPLITUDE = 430;

    /** Drehrichtung im Uhrzeigersinn, als Wert von {@code aux} ({@value}). */
    private static final int CLOCKWISE = 1;

    /** Drehrichtung im Gegenuhrzeigersinn, als Wert von {@code aux} ({@value}). */
    private static final int COUNTERCLOCKWISE = -1;

    /** Faktor auf den Schaden der Geschosse, Lanzen und Strahlen, wenn die Kaiserin rast. */
    private static final double FURIOUS_DAMAGE_FACTOR = 1.5;

    /** Radius der Kreisvorwarnung vor einem Ring in Welteinheiten ({@value}). */
    static final int RING_TELEGRAPH_RADIUS = 180;

    /** Lückenwinkel für {@link #ring}, der keine Lücke lässt: Der Ring ist geschlossen. */
    static final double CLOSED_RING = Double.NaN;

    /** Halbe Breite der Lücke eines Rings als Winkel in Radiant ({@value}). */
    private static final double RING_GAP_HALF_ANGLE_RADIANS = .32;

    /** Schaden eines Geschosses eines Rings vor Schadensfaktor und Raserei ({@value}). */
    private static final int RING_BOLT_DAMAGE = 9;

    /** Radius eines Geschosses eines Rings in Welteinheiten ({@value}). */
    private static final int RING_BOLT_RADIUS = 9;

    /** Lebensdauer eines Geschosses eines Rings in Sekunden ({@value}). */
    private static final int RING_BOLT_LIFETIME_SECONDS = 5;

    /** Sinktempo in der Erholung in Welteinheiten je Sekunde ({@value}). */
    private static final int REST_SPEED = 260;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden, wenn die Kaiserin rast ({@value}). */
    private static final double FURIOUS_COOLDOWN_SECONDS = .1;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double COOLDOWN_SECONDS = .3;

    /**
     * Rotation der Muster je Phase; sie ist in jedem Durchlauf dieselbe. Die Entrückung steht nicht
     * darin.
     */
    private static final AttackRotation ROTATION =
            AttackRotation.of(
                    new int[][] {
                        {BOLTS, LANCES, DASH, RAINBOW, LANCES, SUN_DANCE},
                        {SUN_DANCE, BOLTS, RAIN, DASH, BROOD, RAINBOW, LANCES},
                        {STARBURST, DASH, SUN_DANCE, RAIN, BOLTS, DASH, RAINBOW, LANCES}
                    });

    /** Angriffsmuster der Prismenkaiserin, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        new EmpressBolts(),
        new EmpressLanceRows(),
        new EmpressSunDance(),
        new EmpressDash(),
        new EmpressRainbow(),
        new EmpressLanceRain(),
        new EmpressBrood(),
        new EmpressStarburst(),
        new EmpressAscend()
    };

    /**
     * Ruheverhalten: hält den Platz und folgt der Schwebewelle um die Schwebehöhe. Gilt auch im
     * Ausholen und im Angriff jedes Musters, das die Kaiserin nicht selbst bewegt.
     */
    @Override
    void idle(Enemy enemy, GameRun run, double seconds) {
        Steering.flyTo(
                enemy,
                enemy.x,
                HOVER + Math.sin(run.elapsed() * BOB_RADIANS_PER_SECOND) * BOB_AMPLITUDE,
                IDLE_SPEED);
    }

    /**
     * Pendelt schwebend um die Raummitte, den Blick zur Figur. Dauert der Kampf länger als {@link
     * #FURY} Sekunden, beginnt die Kaiserin hier zu rasen: genau einmal, mit dem Ereignis «FURY».
     * Geprüft wird nur in der Annäherung, nicht mitten in einem Muster.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double center = run.layout().width() / 2;
        double swayX = center + Math.sin(run.elapsed() * SWAY_RADIANS_PER_SECOND) * SWAY_AMPLITUDE;
        Steering.flyTo(
                enemy,
                swayX,
                HOVER + Math.sin(run.elapsed() * BOB_RADIANS_PER_SECOND) * BOB_AMPLITUDE,
                Steering.speed(enemy));
        if (!enemy.furious && enemy.animationTime > FURY) {
            enemy.furious = true;
            run.emit(new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.centerY(), 0, "FURY"));
        }
    }

    /** Holt aus, sobald die Abklingzeit abgelaufen ist. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return true;
    }

    /** Liefert die neun Muster der Prismenkaiserin, Index = Mustercode. */
    @Override
    BossAttack[] attacks() {
        return ATTACKS;
    }

    /**
     * Wählt das nächste Muster. Liegt die Phase über der, für die die Kaiserin zuletzt entrückt ist
     * ({@code step}), erzwingt sie die Entrückung und wird unangreifbar; die Entrückung belegt den
     * nächsten Platz der Rotation, und die Drehrichtung in {@code aux} bleibt stehen. Sonst kommt
     * das Muster, das in der Rotation der laufenden Phase an der Reihe ist, und die Drehrichtung
     * wechselt nach jedem vollen Umlauf der Rotation (Ganzzahlrechnung mit der Länge der Folge).
     */
    @Override
    void selectPattern(Enemy enemy, GameRun run) {
        if (enemy.step < enemy.phase) {
            // Phasenwechsel: sie entrückt und bereitet den geschlossenen Ring vor.
            enemy.step = enemy.phase;
            enemy.pattern = ASCEND;
            enemy.veiled = true;
            return;
        }
        enemy.pattern = ROTATION.patternAt(enemy.phase, enemy.attacks, run.cycle());
        enemy.aux =
                (enemy.attacks / ROTATION.lengthAt(enemy.phase, run.cycle())) % 2 == 0
                        ? CLOCKWISE
                        : COUNTERCLOCKWISE;
    }

    /**
     * Schadensfaktor für Geschosse, Lanzen und Strahlen der Kaiserin: der Schadensfaktor des
     * Tauchgangs, in der Raserei erhöht. Geteilter Baustein der Muster; jede Stelle liest ihn neu.
     * Der Berührungsschaden des Lichtsturzes hat seinen eigenen Faktor.
     *
     * @param enemy die Kaiserin
     * @param run laufender Tauchgang
     * @return Faktor auf den Grundschaden eines Musters
     */
    static double power(Enemy enemy, GameRun run) {
        return run.enemyDamage() * (enemy.furious ? FURIOUS_DAMAGE_FACTOR : 1);
    }

    /**
     * Setzt vor jedem Angriff die Uhr zurück; der Ring der Entrückung liest sie gleich danach als
     * Drehwinkel.
     */
    @Override
    void beforeBegin(Enemy enemy, GameRun run) {
        enemy.clock = 0;
    }

    /**
     * Schreibt die Uhr vor jedem Angriffsschritt fort.
     *
     * @return Uhrstand in Sekunden vor dem Fortschreiben; daran erkennen die Muster, welche
     *     Taktgrenze der Schritt überschritten hat
     */
    @Override
    double beforeStrike(Enemy enemy, GameRun run, double seconds) {
        double before = enemy.clock;
        enemy.clock += seconds;
        return before;
    }

    /**
     * Feuert einen Ring aus Prismageschossen um die Kaiserin: gleichmässig auf {@code count} Plätze
     * verteilt und um den Uhrstand {@code enemy.clock} verdreht, der dafür als Winkel in Radiant
     * gelesen wird. Plätze, die näher als die halbe Lückenbreite an {@code gapAngle} liegen,
     * bleiben leer. Verbraucht je gefeuertem Geschoss eine Kennung und meldet danach einen Schuss.
     * Geteilter Baustein von Sternenbruch und Entrückung.
     *
     * @param enemy die Kaiserin
     * @param run laufender Tauchgang
     * @param count Anzahl der Plätze auf dem Ring, die Lücke eingerechnet
     * @param speed Tempo der Geschosse in Welteinheiten je Sekunde
     * @param gapAngle Richtung der Lücke in Radiant, oder {@link #CLOSED_RING} für einen Ring ohne
     *     Lücke
     */
    static void ring(Enemy enemy, GameRun run, int count, double speed, double gapAngle) {
        for (int k = 0; k < count; k++) {
            double angle = k * Math.PI * 2 / count + enemy.clock;
            if (!Double.isNaN(gapAngle)
                    && Math.abs(Math.atan2(Math.sin(angle - gapAngle), Math.cos(angle - gapAngle)))
                            < RING_GAP_HALF_ANGLE_RADIANS) continue;
            var bolt =
                    run.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            enemy.x,
                            enemy.centerY(),
                            Math.cos(angle) * speed,
                            Math.sin(angle) * speed,
                            RING_BOLT_DAMAGE * power(enemy, run),
                            RING_BOLT_RADIUS,
                            RING_BOLT_LIFETIME_SECONDS);
            bolt.hue = k / (double) count;
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.centerY()));
    }

    /**
     * Erholung nach jedem Muster: Die Kaiserin sinkt auf die Ruhehöhe herab und ist dort leichter
     * zu erreichen.
     */
    @Override
    void rest(Enemy enemy, GameRun run, double seconds) {
        Steering.flyTo(enemy, enemy.x, LOW, REST_SPEED);
    }

    /** Hebt am Ende jedes Angriffs die Entrückung auf. */
    @Override
    void beforeEnd(Enemy enemy, GameRun run) {
        enemy.veiled = false;
    }

    /** Abklingzeit in Sekunden, für alle Muster gleich; in der Raserei kürzer. */
    @Override
    double cooldownSeconds(Enemy enemy) {
        return enemy.furious ? FURIOUS_COOLDOWN_SECONDS : COOLDOWN_SECONDS;
    }
}
