package ch.zhaw.abyss.domain;

/**
 * Pflegt alle Gegner je Schritt: Zeitgeber, Brand, Regeneration, Elite-Schild, Verhalten und
 * Bewegung samt Rückstoss.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link Enemy}.
 */
final class EnemyUpkeep {
    private final GameRun run;

    EnemyUpkeep(GameRun run) {
        this.run = run;
    }

    void update(double dt) {
        for (int i = 0; i < run.enemies.size(); i++) {
            var e = run.enemies.get(i);
            if (!e.alive()) continue;
            e.hurtTime = Math.max(0, e.hurtTime - dt);
            e.animationTime += dt;
            double burn = e.statuses.update(dt);
            if (burn > 0) run.combat.hitEnemy(e, burn, Combat.Source.BURN, 0, e.x);
            if (!e.alive()) continue;
            e.regenDelay -= dt;
            if (e.affix == Affix.REGENERATING && e.regenDelay <= 0)
                e.health = Math.min(e.maxHealth, e.health + e.maxHealth * .05 * dt);
            run.threats.regenerate(e, dt);
            if (e.affix == Affix.SHIELDED && e.regenDelay <= 0)
                e.eliteShield = Math.min(e.maxHealth * .35, e.eliteShield + e.maxHealth * .1 * dt);
            if (e.statuses.active(Status.FREEZE)) {
                e.vx = 0;
                if (e.flying()) e.vy = 0;
            } else if (e.statuses.active(Status.SHOCK) && e.staggerable()) e.vx = 0;
            else e.behavior.update(e, run, dt * e.statuses.slowFactor());
            double own = e.vx;
            if (e.state != Enemy.State.HIDDEN) {
                e.vx = own + e.knockVx + run.machinery.push(e);
                e.move(run.layout(), dt);
                e.vx = own;
            }
            e.knockVx *= Math.exp(-9 * dt);
        }
    }
}
