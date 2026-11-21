package ch.zhaw.abyss.domain;

/**
 * Pflegt alle Gegner je Schritt: Zeitgeber, Brand, Regeneration, Elite-Schild, Verhalten und
 * Bewegung samt Rückstoss.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link Enemy}.
 */
final class EnemyUpkeep {
    /** Rückstoss eines Brandschadens: keiner. */
    private static final int NO_KNOCKBACK = 0;

    /** Anteil des Höchstlebens, den ein regenerierender Gegner je Sekunde heilt. */
    private static final double REGENERATION_SHARE_PER_SECOND = .05;

    /** Obergrenze des Elite-Schilds als Anteil des Höchstlebens. */
    private static final double ELITE_SHIELD_MAX_SHARE = .35;

    /** Anteil des Höchstlebens, um den sich der Elite-Schild je Sekunde auflädt. */
    private static final double ELITE_SHIELD_REFILL_SHARE_PER_SECOND = .1;

    /** Abklingrate des Rückstosses je Sekunde (Exponent der e-Funktion). */
    private static final int KNOCKBACK_DECAY_PER_SECOND = 9;

    private final GameRun run;

    EnemyUpkeep(GameRun run) {
        this.run = run;
    }

    void update(double seconds) {
        for (int i = 0; i < run.enemies.size(); i++) {
            var enemy = run.enemies.get(i);
            if (!enemy.alive()) continue;
            tickAndBurn(enemy, seconds);
            if (!enemy.alive()) continue;
            regenerate(enemy, seconds);
            act(enemy, seconds);
            moveWithKnockback(enemy, seconds);
        }
    }

    private void tickAndBurn(Enemy enemy, double seconds) {
        enemy.hurtTime = Math.max(0, enemy.hurtTime - seconds);
        enemy.animationTime += seconds;
        double burn = enemy.statuses.update(seconds);
        if (burn > 0) run.combat.hitEnemy(enemy, burn, Combat.Source.BURN, NO_KNOCKBACK, enemy.x);
    }

    private void regenerate(Enemy enemy, double seconds) {
        enemy.regenDelay -= seconds;
        if (enemy.affix == Affix.REGENERATING && enemy.regenDelay <= 0)
            enemy.health =
                    Math.min(
                            enemy.maxHealth,
                            enemy.health
                                    + enemy.maxHealth * REGENERATION_SHARE_PER_SECOND * seconds);
        run.threats.regenerate(enemy, seconds);
        if (enemy.affix == Affix.SHIELDED && enemy.regenDelay <= 0)
            enemy.eliteShield =
                    Math.min(
                            enemy.maxHealth * ELITE_SHIELD_MAX_SHARE,
                            enemy.eliteShield
                                    + enemy.maxHealth
                                            * ELITE_SHIELD_REFILL_SHARE_PER_SECOND
                                            * seconds);
    }

    private void act(Enemy enemy, double seconds) {
        if (enemy.statuses.active(Status.FREEZE)) {
            enemy.vx = 0;
            if (enemy.flying()) enemy.vy = 0;
        } else if (enemy.statuses.active(Status.SHOCK) && enemy.staggerable()) enemy.vx = 0;
        else enemy.behavior.update(enemy, run, seconds * enemy.statuses.slowFactor());
    }

    private void moveWithKnockback(Enemy enemy, double seconds) {
        double own = enemy.vx;
        if (enemy.state != Enemy.State.HIDDEN) {
            enemy.vx = own + enemy.knockVx + run.machinery.push(enemy);
            enemy.move(run.layout(), seconds);
            enemy.vx = own;
        }
        enemy.knockVx *= Math.exp(-KNOCKBACK_DECAY_PER_SECOND * seconds);
    }
}
