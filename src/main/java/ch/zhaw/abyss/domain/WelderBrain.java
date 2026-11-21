package ch.zhaw.abyss.domain;

/**
 * Verhalten des Schweissroboters, eines Bodengegners: rückt heran und hält einen kurzen
 * Flammenstrahl in Blickrichtung, der die Figur trifft und entzündet.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class WelderBrain extends Brain {
    /** Abstand zur Figur in Welteinheiten, bis auf den der Roboter heranrückt ({@value}). */
    private static final int APPROACH_DISTANCE = 150;

    /** Waagrechter Abstand in Welteinheiten, unter dem der Roboter ausholt ({@value}). */
    private static final int ATTACK_RANGE = 180;

    /** Höhenunterschied zur Figur in Welteinheiten, unter dem der Roboter ausholt ({@value}). */
    private static final int ATTACK_HEIGHT_GAP = 70;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .6;

    /** Abstand des fernen Flammenendes von der Gegnermitte in Welteinheiten ({@value}). */
    private static final int FLAME_REACH = 215;

    /** Dauer des Flammenstrahls in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = 1.0;

    /** Abstand des Flammenereignisses vor der Gegnermitte in Welteinheiten ({@value}). */
    private static final int FLAME_EVENT_FORWARD_OFFSET = 60;

    /** Höhe des Flammenereignisses über dem Fusspunkt in Welteinheiten ({@value}). */
    private static final int FLAME_EVENT_HEIGHT = 50;

    /** Abstand des nahen Flammenendes von der Gegnermitte in Welteinheiten ({@value}). */
    private static final int FLAME_START_OFFSET = 20;

    /** Oberkante der Flammenzone über dem Fusspunkt in Welteinheiten ({@value}). */
    private static final int FLAME_TOP_HEIGHT = 80;

    /** Länge der Flammenzone in Welteinheiten ({@value}). */
    private static final int FLAME_LENGTH = 195;

    /** Höhe der Flammenzone in Welteinheiten ({@value}). */
    private static final int FLAME_HEIGHT = 60;

    /** Schaden eines Flammentreffers vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int FLAME_DAMAGE = 6;

    /** Dauer des Brands nach einem Flammentreffer in Sekunden ({@value}). */
    private static final double BURN_SECONDS = 2.5;

    /** Brandschaden je Sekunde vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BURN_DAMAGE_PER_SECOND = 4;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .9;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double COOLDOWN_SECONDS = 1.3;

    /** Rückt bis auf Flammenreichweite an die Figur heran. */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, APPROACH_DISTANCE);
    }

    /** Holt aus, sobald die Figur waagrecht und in der Höhe in Reichweite ist. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.abs(Steering.dx(enemy, run)) < ATTACK_RANGE
                && Math.abs(Steering.dy(enemy, run)) < ATTACK_HEIGHT_GAP;
    }

    /** Ausholzeit in Sekunden. */
    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Bodenvorwarnung vom Roboter bis zum fernen Flammenende. */
    @Override
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.FLOOR,
                enemy.x,
                enemy.y,
                enemy.x + enemy.facing * FLAME_REACH,
                enemy.y);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /** Meldet das Ereignis {@code FLAME} vor dem Roboter. */
    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        run.emit(
                GameEvent.at(
                        GameEvent.Type.FLAME,
                        enemy.x + enemy.facing * FLAME_EVENT_FORWARD_OFFSET,
                        enemy.y - FLAME_EVENT_HEIGHT));
    }

    /**
     * Prüft jeden Schritt, ob die Flammenzone die Figur erreicht. Nur ein angenommener Treffer
     * entzündet sie; die Trefferprüfung kann über die Figur auf den Roboter zurückwirken.
     */
    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        double left = enemy.facing > 0 ? enemy.x + FLAME_START_OFFSET : enemy.x - FLAME_REACH;
        var flame = new Bounds(left, enemy.y - FLAME_TOP_HEIGHT, FLAME_LENGTH, FLAME_HEIGHT);
        if (flame.intersects(run.player.bounds())) {
            if (run.combat.hurtPlayer(FLAME_DAMAGE * run.enemyDamage(), enemy.x, enemy, false))
                run.player.statuses.ignite(
                        BURN_SECONDS, BURN_DAMAGE_PER_SECOND * run.enemyDamage());
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden. */
    @Override
    double cooldown(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }
}
