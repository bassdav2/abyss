package ch.zhaw.abyss.domain;

/**
 * Wendet die Folgen eines Treffers auf einen Gegner an: Rückstoss, Zug, Taumeln und Zustände.
 *
 * <p>Muster: Pure Fabrication (aus {@link Combat} gelöst), Mitspieler {@link Combat}.
 */
final class HitReactions {
    private final GameRun run;

    HitReactions(GameRun run) {
        this.run = run;
    }

    /**
     * Negativer Rückstoss zieht den Gegner vor die Figur. Der Rückstoss klingt mit {@code e^-9t}
     * ab, daher legt ein Anfangstempo von 9 · d ungefähr die Strecke d zurück.
     */
    private void pull(Enemy e, double sourceX) {
        if (e.kind == EnemyKind.TURRET || e.state == Enemy.State.HIDDEN) return;
        double gap = Math.abs(e.x - sourceX) - e.width / 2 - 50;
        if (gap <= 0) return;
        e.knockVx = -Math.signum(e.x - sourceX) * 9 * gap * e.pullFactor();
        e.stun(.35);
    }

    void applyKnockback(Enemy e, double knockback, double sourceX, boolean direct) {
        if (knockback < 0) {
            pull(e, sourceX);
            return;
        }
        if (knockback <= 0 || e.kind == EnemyKind.TURRET || e.state == Enemy.State.HIDDEN) return;
        double direction = e.x == sourceX ? run.player.facing : Math.signum(e.x - sourceX);
        e.knockVx = direction * knockback * run.player.stats.knockback() * e.knockbackFactor();
        if (!e.staggerable()) return;
        if (e.state == Enemy.State.APPROACH || e.state == Enemy.State.RECOVER) e.stun(.2);
        else if (direct
                && e.state == Enemy.State.WINDUP
                && run.rng.nextDouble() < .25 * run.player.stacks(Item.BALLAST)) e.stun(.4);
    }

    void applyStatuses(Enemy e, double base) {
        var s = run.player.stats;
        if (s.burnChance() > 0 && run.rng.nextDouble() < s.burnChance())
            e.statuses.ignite(3, (5 + base * .15) * s.burnPower());
        if (s.chillChance() > 0 && run.rng.nextDouble() < s.chillChance()) {
            e.statuses.apply(Status.CHILL, 2.5);
            run.emit(GameEvent.at(GameEvent.Type.FREEZE, e.x, e.centerY()));
        }
    }
}
