package ch.zhaw.abyss.domain;

/**
 * Lichtsturz der Prismenkaiserin: Sie fliegt an die Wand gegenüber der Figur und stürzt auf deren
 * Höhe quer durch den Saal; hinter ihr bleibt eine Spur langsam fallender Funken.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressDash implements BossAttack {
    /** Abstand des Startplatzes vom Raumrand in Welteinheiten ({@value}). */
    private static final int START_WALL_DISTANCE = 110;

    /** Grösste Höhe der Sturzbahn über dem Boden in Welteinheiten ({@value}). */
    private static final int HIGHEST_PATH_HEIGHT = 430;

    /** Kleinste Höhe der Sturzbahn über dem Boden in Welteinheiten ({@value}). */
    private static final int LOWEST_PATH_HEIGHT = 60;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Flugtempo zum Startplatz in Welteinheiten je Sekunde ({@value}). */
    private static final int APPROACH_SPEED = 1500;

    /** Angriffsdauer in Sekunden, falls die Kaiserin die Wand nicht früher erreicht ({@value}). */
    private static final double STRIKE_SECONDS = 1.4;

    /** Tempo des Sturzes in Welteinheiten je Sekunde ({@value}). */
    private static final int DASH_SPEED = 1700;

    /** Steiggeschwindigkeit je Welteinheit Abstand zur Sturzbahn, je Sekunde ({@value}). */
    private static final int PATH_CORRECTION_PER_SECOND = 4;

    /** Schaden der Berührung vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int CONTACT_DAMAGE = 22;

    /** Faktor auf den Schaden der Berührung, wenn die Kaiserin rast ({@value}). */
    private static final int FURIOUS_CONTACT_FACTOR = 2;

    /** Abstand zwischen zwei Funken der Spur in Sekunden ({@value}). */
    private static final double SPARK_INTERVAL_SECONDS = .06;

    /** Zeit in Sekunden, die der Sturz mindestens dauert, bevor er an der Wand endet ({@value}). */
    private static final double MIN_DASH_SECONDS = .2;

    /** Falltempo eines Funkens beim Entstehen in Welteinheiten je Sekunde ({@value}). */
    private static final int SPARK_FALL_SPEED = 60;

    /** Schaden eines Funkens vor Schadensfaktor und Raserei ({@value}). */
    private static final int SPARK_DAMAGE = 8;

    /** Radius eines Funkens in Welteinheiten ({@value}). */
    private static final int SPARK_RADIUS = 8;

    /** Lebensdauer eines Funkens in Sekunden ({@value}). */
    private static final double SPARK_LIFETIME_SECONDS = 3.2;

    /** Schwerkraft auf einen Funken in Welteinheiten je Quadratsekunde ({@value}). */
    private static final int SPARK_GRAVITY = 160;

    /** Wanderung des Farbtons der Funken in Umläufen des Farbkreises je Sekunde ({@value}). */
    private static final int SPARK_HUE_TURNS_PER_SECOND = 2;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.2;

    /**
     * Legt schon bei der Wahl die Sturzbahn fest: den Startplatz an der Wand, die der Figur
     * gegenüberliegt ({@code homeX}), und die Höhe der Figur in diesem Augenblick, begrenzt auf den
     * Bereich der Sturzbahn ({@code targetY}). Die Vorwarnung liest beides gleich danach.
     */
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        double width = run.view().layout().width();
        enemy.homeX = run.player.x < width / 2 ? width - START_WALL_DISTANCE : START_WALL_DISTANCE;
        enemy.targetY =
                WorldGeometry.clamp(
                        run.player.centerY(),
                        WorldGeometry.FLOOR - HIGHEST_PATH_HEIGHT,
                        WorldGeometry.FLOOR - LOWEST_PATH_HEIGHT);
    }

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Zielstrahl auf der Höhe der Sturzbahn vom Startplatz bis vor die andere Wand. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return Telegraph.aim(
                enemy.homeX,
                enemy.targetY,
                run.view().layout().width() - enemy.homeX,
                enemy.targetY);
    }

    /** Fliegt zum Startplatz auf die Höhe der Sturzbahn. */
    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        Steering.flyTo(enemy, enemy.homeX, enemy.targetY + enemy.height / 2, APPROACH_SPEED);
    }

    /** Angriffsdauer in Sekunden; der Sturz endet früher, sobald er die Wand erreicht. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /** Richtet den Blick zur anderen Wand und stoppt die senkrechte Bewegung. */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        enemy.facing = enemy.homeX < run.view().layout().width() / 2 ? 1 : -1;
        enemy.vy = 0;
    }

    /**
     * Stürzt mit festem Tempo in Blickrichtung und hält dabei die Höhe der Sturzbahn. Die Berührung
     * schadet höchstens einmal je Angriff; im Funkentakt bleibt ein Funke zurück; nach der
     * Mindestdauer beendet die Wand den Angriff vorzeitig. Die Folge der Anweisungen ist bindend:
     * Die Berührung kann über die Abwehr der Figur auf die Kaiserin zurückwirken.
     */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        enemy.vx = enemy.facing * DASH_SPEED;
        enemy.vy = (enemy.targetY + enemy.height / 2 - enemy.y) * PATH_CORRECTION_PER_SECOND;
        Strikes.contact(enemy, run, CONTACT_DAMAGE * (enemy.furious ? FURIOUS_CONTACT_FACTOR : 1));
        if (Math.floor(clockBefore / SPARK_INTERVAL_SECONDS)
                != Math.floor(enemy.clock / SPARK_INTERVAL_SECONDS)) trail(enemy, run);
        if (Steering.atWall(enemy, run) && enemy.clock > MIN_DASH_SECONDS) enemy.stateTime = 0;
    }

    /**
     * Lässt an der Stelle der Kaiserin einen Funken zurück, der langsam fällt; sein Farbton folgt
     * der Uhr des Angriffs. Verbraucht eine Kennung.
     */
    private static void trail(Enemy enemy, GameRun run) {
        var spark =
                run.projectileSpawner.shoot(
                        Projectile.Kind.PRISM,
                        false,
                        enemy.x,
                        enemy.centerY(),
                        0,
                        SPARK_FALL_SPEED,
                        SPARK_DAMAGE * EmpressBrain.power(enemy, run),
                        SPARK_RADIUS,
                        SPARK_LIFETIME_SECONDS);
        spark.gravity = SPARK_GRAVITY;
        spark.hue = (enemy.clock * SPARK_HUE_TURNS_PER_SECOND) % 1;
    }

    /** Hält die Kaiserin am Ende des Sturzes an. */
    @Override
    public void end(Enemy enemy, GameRun run) {
        enemy.vx = 0;
        enemy.vy = 0;
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
