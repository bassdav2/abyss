package ch.zhaw.abyss.domain;

/**
 * Brutnest: speit im Takt Milben aus, bis es zerstört ist.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link EnemyBehavior}, {@link Brain}.
 */
final class HiveBrain extends Brain {
    /** Wartezeit in Sekunden, bis ein Nest mit vollzähliger Brut wieder nachzählt ({@value}). */
    private static final double FULL_BROOD_RETRY_SECONDS = .6;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Länge des Takts in Angriffen, in dem das Nest einmal eine Zündmilbe ausspeit ({@value}). */
    private static final int FUSE_EVERY_ATTACKS = 3;

    /** Stelle im Takt, an der die Zündmilbe kommt: Rest des Angriffszählers ({@value}). */
    private static final int FUSE_ATTACK_REMAINDER = 2;

    /** Waagrechter Abstand des Schlupforts vom Nest in Welteinheiten ({@value}). */
    private static final int HATCH_OFFSET = 40;

    /** Höhe des gemeldeten Auswurfs über dem Fusspunkt des Nests in Welteinheiten ({@value}). */
    private static final int VENT_HEIGHT = 20;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .4;

    /** Eskalation beim Erscheinen, über der ein Nest schneller brütet ({@value}). */
    private static final int FAST_BROOD_ABOVE_ESCALATION = 10;

    /** Abklingzeit eines schnell brütenden Nests in Sekunden ({@value}). */
    private static final double FAST_COOLDOWN_SECONDS = 1.5;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double COOLDOWN_SECONDS = 2.2;

    @Override
    void idle(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = 0;
    }

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        if (minions(enemy, run) < run.hiveBrood()) return true;
        enemy.actionCooldown = FULL_BROOD_RETRY_SECONDS;
        return false;
    }

    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        var kind =
                run.escalation() > 0 && enemy.attacks % FUSE_EVERY_ATTACKS == FUSE_ATTACK_REMAINDER
                        ? EnemyKind.FUSE
                        : EnemyKind.MITE;
        double side = enemy.attacks % 2 == 0 ? -1 : 1;
        run.summon(kind, enemy.x + side * HATCH_OFFSET, GameRun.FLOOR, enemy);
        run.emit(
                new GameEvent(
                        GameEvent.Type.SPAWN,
                        enemy.x,
                        enemy.y - VENT_HEIGHT,
                        kind.ordinal(),
                        "vent"));
    }

    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    @Override
    double cooldown(Enemy enemy) {
        // aux hält die Eskalation beim Erscheinen: tiefe Nester brüten schneller.
        return enemy.aux > FAST_BROOD_ABOVE_ESCALATION ? FAST_COOLDOWN_SECONDS : COOLDOWN_SECONDS;
    }

    @Override
    void spawned(Enemy enemy, GameRun run) {
        enemy.aux = run.escalation();
    }
}
