package ch.zhaw.abyss.domain;

/**
 * Nietenring des Schottmeisters ab dem zweiten Durchlauf: ein Stampfer, aus dem Bolzen im Halbkreis
 * nach oben fliegen, mit einer Lücke in Richtung der Figur. Kurz darauf folgt ein zweites Paar
 * Druckwellen in Sprunghöhe: erst springen, dann stehen bleiben.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link WardenBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenRivets implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .85;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .7;

    /** Schaden einer Druckwelle am Boden vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int SHOCKWAVE_DAMAGE = 15;

    /** Plätze im Halbkreis vor der letzten Phase, die Lücke mitgezählt ({@value}). */
    private static final int RIVET_COUNT = 12;

    /** Plätze im Halbkreis in der letzten Phase, die Lücke mitgezählt ({@value}). */
    private static final int FINAL_PHASE_RIVET_COUNT = 16;

    /** Halbe Breite der Lücke in Richtung der Figur in Radiant ({@value}). */
    private static final double GAP_HALF_ANGLE_RADIANS = .2;

    /** Höhe der Mündung über der Körpermitte in Welteinheiten ({@value}). */
    private static final int MUZZLE_HEIGHT_ABOVE_CENTER = 20;

    /** Tempo der Bolzen in Welteinheiten je Sekunde ({@value}). */
    private static final int RIVET_SPEED = 360;

    /** Schaden eines Bolzens vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int RIVET_DAMAGE = 9;

    /** Radius eines Bolzens in Welteinheiten ({@value}). */
    private static final int RIVET_RADIUS = 9;

    /** Lebensdauer eines Bolzens in Sekunden ({@value}). */
    private static final int RIVET_LIFETIME_SECONDS = 4;

    /** Uhrstand in Sekunden, nach dem die Druckwellen in Sprunghöhe starten ({@value}). */
    private static final double UPPER_WAVE_AT_SECONDS = .45;

    /** Abstand des Startpunkts einer oberen Druckwelle vom Schottmeister ({@value}). */
    private static final int UPPER_WAVE_SIDE_OFFSET = 70;

    /** Höhe der oberen Druckwellen über dem Boden in Welteinheiten ({@value}). */
    private static final int UPPER_WAVE_HEIGHT_ABOVE_FLOOR = 150;

    /** Tempo der oberen Druckwellen in Welteinheiten je Sekunde ({@value}). */
    private static final int UPPER_WAVE_SPEED = 470;

    /** Schaden einer oberen Druckwelle vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int UPPER_WAVE_DAMAGE = 15;

    /** Radius einer oberen Druckwelle in Welteinheiten ({@value}). */
    private static final int UPPER_WAVE_RADIUS = 22;

    /** Lebensdauer einer oberen Druckwelle in Sekunden ({@value}). */
    private static final int UPPER_WAVE_LIFETIME_SECONDS = 4;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.3;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Dieselbe Bodenzone wie beim Stampfer. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return WardenBrain.slamTelegraph(run);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Stampft zuerst ({@link WardenBrain#slam}, zwei Kennungen) und feuert danach den Nietenring.
     * Die Folge ist bindend: Der Treffer des Stampfers kann sofort auf den Schottmeister
     * zurückwirken.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        WardenBrain.slam(enemy, run, SHOCKWAVE_DAMAGE);
        rivets(enemy, run);
    }

    /**
     * Nietenring: Bolzen fliegen im Halbkreis nach oben aus dem Stampfer, gleichmässig von links
     * nach rechts verteilt. Plätze, die näher als die halbe Lückenbreite an der Richtung zur Figur
     * liegen, bleiben leer. Verbraucht je Bolzen eine Kennung.
     */
    private static void rivets(Enemy enemy, GameRun run) {
        int count = enemy.phase >= BossBrain.FINAL_PHASE ? FINAL_PHASE_RIVET_COUNT : RIVET_COUNT;
        double toward = Math.atan2(run.player.centerY() - enemy.centerY(), run.player.x - enemy.x);
        for (int i = 0; i < count; i++) {
            double angle = -Math.PI + i * Math.PI / (count - 1);
            if (Math.abs(Math.atan2(Math.sin(angle - toward), Math.cos(angle - toward)))
                    < GAP_HALF_ANGLE_RADIANS) continue;
            run.projectileSpawner.shoot(
                    Projectile.Kind.BOLT,
                    false,
                    enemy.x,
                    enemy.centerY() - MUZZLE_HEIGHT_ABOVE_CENTER,
                    Math.cos(angle) * RIVET_SPEED,
                    Math.sin(angle) * RIVET_SPEED,
                    RIVET_DAMAGE * run.scaling.enemyDamage(),
                    RIVET_RADIUS,
                    RIVET_LIFETIME_SECONDS);
        }
    }

    /**
     * Schickt einmal je Angriff, sobald die Uhr den Startzeitpunkt überschreitet, je eine
     * Druckwelle in Sprunghöhe nach links und rechts (zwei Kennungen) und setzt dafür die
     * Schrittmarke {@link WardenBrain#UPPER_WAVE_FIRED}. Steht beim Angriffsbeginn schon eine
     * Marke, etwa nach einem abgebrochenen Angriff, bleiben die oberen Druckwellen aus.
     */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        // Zweite Druckwelle in Sprunghöhe: erst springen, dann stehen bleiben.
        if (enemy.step == WardenBrain.UNMARKED && enemy.clock > UPPER_WAVE_AT_SECONDS) {
            enemy.step = WardenBrain.UPPER_WAVE_FIRED;
            for (int side : new int[] {-1, 1})
                run.projectileSpawner.shoot(
                        Projectile.Kind.SHOCKWAVE,
                        false,
                        enemy.x + side * UPPER_WAVE_SIDE_OFFSET,
                        WorldGeometry.FLOOR - UPPER_WAVE_HEIGHT_ABOVE_FLOOR,
                        side * UPPER_WAVE_SPEED,
                        0,
                        UPPER_WAVE_DAMAGE * run.scaling.enemyDamage(),
                        UPPER_WAVE_RADIUS,
                        UPPER_WAVE_LIFETIME_SECONDS);
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
