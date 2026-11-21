package ch.zhaw.abyss.domain;

/**
 * Verhalten des Schrottläufers, eines vierbeinigen Bodengegners: rückt heran, springt der Figur auf
 * Stege nach und stürmt aus kurzer Distanz mit einem Nahkampftreffer vor.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class ScuttlerBrain extends Brain {
    /** Abstand zur Figur in Welteinheiten, bis auf den der Läufer heranrückt ({@value}). */
    private static final int APPROACH_DISTANCE = 190;

    /** Höhenvorsprung der Figur in Welteinheiten, ab dem der Läufer ihr nachspringt ({@value}). */
    private static final int HOP_HEIGHT_GAP = 90;

    /** Waagrechter Abstand in Welteinheiten, unter dem der Läufer nachspringt ({@value}). */
    private static final int HOP_RANGE = 280;

    /** Sprungversuche je Sekunde; die Chance je Schritt ist Rate mal Schrittweite ({@value}). */
    private static final double HOP_CHANCE_PER_SECOND = 1.6;

    /** Absprungtempo nach oben in Welteinheiten je Sekunde ({@value}). */
    private static final int HOP_SPEED = 830;

    /** Waagrechter Abstand in Welteinheiten, unter dem der Läufer ausholt ({@value}). */
    private static final int ATTACK_RANGE = 240;

    /** Höhenunterschied zur Figur in Welteinheiten, unter dem der Läufer ausholt ({@value}). */
    private static final int ATTACK_HEIGHT_GAP = 80;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .6;

    /** Länge der Bodenvorwarnung in Blickrichtung in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_LENGTH = 270;

    /** Dauer des Ansturms in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .32;

    /** Tempo des Ansturms in Welteinheiten je Sekunde ({@value}). */
    private static final int CHARGE_SPEED = 680;

    /** Faktor auf das Ansturmtempo eines Elitegegners «Flink» ({@value}; 1 = unverändert). */
    private static final double SWIFT_CHARGE_FACTOR = 1.2;

    /** Reichweite der Trefferzone vor dem Läufer in Welteinheiten ({@value}). */
    private static final int MELEE_REACH = 72;

    /** Höhe der Trefferzone ab dem Fusspunkt in Welteinheiten ({@value}). */
    private static final int MELEE_HEIGHT = 60;

    /** Schaden des Treffers vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int MELEE_DAMAGE = 10;

    /**
     * Rückt heran. Steht die Figur höher und nah genug, springt der Läufer ihr vom Boden aus nach;
     * nur dann zieht der Schritt einen Zufallswert.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, APPROACH_DISTANCE);
        // Bitgenau (V1): Der Zufallszug bleibt letzter Operand der Kette.
        if (enemy.grounded
                && Steering.dy(enemy, run) < -HOP_HEIGHT_GAP
                && Math.abs(Steering.dx(enemy, run)) < HOP_RANGE
                && run.rng.nextDouble() < seconds * HOP_CHANCE_PER_SECOND) enemy.vy = -HOP_SPEED;
    }

    /** Holt aus, sobald der Läufer am Boden steht und die Figur in Reichweite ist. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < ATTACK_RANGE
                && Math.abs(Steering.dy(enemy, run)) < ATTACK_HEIGHT_GAP
                && enemy.grounded;
    }

    /** Ausholzeit in Sekunden. */
    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Bodenvorwarnung vom Läufer aus in Blickrichtung. */
    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.FLOOR,
                enemy.x,
                enemy.y,
                enemy.x + enemy.facing * TELEGRAPH_LENGTH,
                enemy.y);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Stürmt jeden Schritt in Blickrichtung vor und prüft danach den einmaligen Nahkampftreffer.
     */
    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        enemy.vx =
                enemy.facing
                        * CHARGE_SPEED
                        * (enemy.affix == Affix.SWIFT ? SWIFT_CHARGE_FACTOR : 1);
        Strikes.melee(enemy, run, MELEE_REACH, MELEE_HEIGHT, MELEE_DAMAGE);
    }
}
