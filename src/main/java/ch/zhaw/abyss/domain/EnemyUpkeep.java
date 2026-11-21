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

    void update(double dt) {
        for (int i = 0; i < run.enemies.size(); i++) {
            var e = run.enemies.get(i);
            if (!e.alive()) continue;
            tickAndBurn(e, dt);
            if (!e.alive()) continue;
            regenerate(e, dt);
            act(e, dt);
            moveWithKnockback(e, dt);
        }
    }

    private void tickAndBurn(Enemy e, double dt) {
        e.hurtTime = Math.max(0, e.hurtTime - dt);
        e.animationTime += dt;
        double burn = e.statuses.update(dt);
        if (burn > 0) run.combat.hitEnemy(e, burn, Combat.Source.BURN, NO_KNOCKBACK, e.x);
    }

    private void regenerate(Enemy e, double dt) {
        e.regenDelay -= dt;
        if (e.affix == Affix.REGENERATING && e.regenDelay <= 0)
            e.health =
                    Math.min(
                            e.maxHealth,
                            e.health + e.maxHealth * REGENERATION_SHARE_PER_SECOND * dt);
        run.threats.regenerate(e, dt);
        if (e.affix == Affix.SHIELDED && e.regenDelay <= 0)
            e.eliteShield =
                    Math.min(
                            e.maxHealth * ELITE_SHIELD_MAX_SHARE,
                            e.eliteShield
                                    + e.maxHealth * ELITE_SHIELD_REFILL_SHARE_PER_SECOND * dt);
    }

    private void act(Enemy e, double dt) {
        if (e.statuses.active(Status.FREEZE)) {
            e.vx = 0;
            if (e.flying()) e.vy = 0;
        } else if (e.statuses.active(Status.SHOCK) && e.staggerable()) e.vx = 0;
        else e.behavior.update(e, run, dt * e.statuses.slowFactor());
    }

    private void moveWithKnockback(Enemy e, double dt) {
        double own = e.vx;
        if (e.state != Enemy.State.HIDDEN) {
            e.vx = own + e.knockVx + run.machinery.push(e);
            e.move(run.layout(), dt);
            e.vx = own;
        }
        e.knockVx *= Math.exp(-KNOCKBACK_DECAY_PER_SECOND * dt);
    }
}
