package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Combat.Source;

/**
 * Berechnet und bucht den Schaden eines Treffers der Figur auf einen Gegner in fester Reihenfolge
 * der Faktoren.
 *
 * <p>Muster: Pure Fabrication (aus {@link Combat} gelöst), Mitspieler {@link Combat}, {@link
 * HitReactions}, {@link EnemyDefeat}.
 */
final class EnemyHit {
    private final GameRun run;
    private final Combat combat;
    private final HitReactions reactions;
    private final EnemyDefeat defeat;

    EnemyHit(GameRun run, Combat combat, HitReactions reactions, EnemyDefeat defeat) {
        this.run = run;
        this.combat = combat;
        this.reactions = reactions;
        this.defeat = defeat;
    }

    /**
     * Fügt einem Gegner Schaden der spielenden Figur zu.
     *
     * @param e Ziel
     * @param base Grundschaden vor Faktoren
     * @param source Herkunft
     * @param knockback Rückstoss in Einheiten pro Sekunde
     * @param sourceX Herkunft des Treffers für Richtung und Frontalblock
     * @return tatsächlich zugefügter Schaden
     */
    double apply(Enemy e, double base, Source source, double knockback, double sourceX) {
        if (!e.alive() || e.untargetable() || base <= 0) return 0;
        var p = run.player;
        var s = p.stats;
        boolean direct = source == Source.MELEE || source == Source.PROJECTILE;
        double damage = base;
        switch (source) {
            case MELEE, PROJECTILE, CHAIN, DASH, ORBIT ->
                    damage *= s.damage() * (p.explorer ? 1.2 : 1);
            case ABILITY, EXPLOSION, DRONE -> damage *= s.abilityDamage();
            case BURN, MACHINE -> {}
        }
        int tier =
                direct || source == Source.DRONE
                        ? StatSheet.critTier(s.critChance(), run.rng.nextDouble())
                        : 0;
        boolean crit = tier > 0;
        if (crit) {
            // Überkritik: jede weitere Stufe legt 60 % des kritischen Schadens drauf.
            damage *= s.critDamage() * (1 + .6 * (tier - 1));
            if (tier > 1 && p.stacks(Item.DEATH_EYE) > 0) damage *= 1.5;
        }
        if (direct && p.afterburner) {
            damage *= 1.6;
            p.afterburner = false;
        }
        if (source != Source.BURN) damage *= situational(e);
        if (e.statuses.active(Status.MARK)) damage *= 1.5;
        if (source != Source.BURN && source != Source.MACHINE && blocksFront(e, sourceX)) {
            damage *= .15;
            run.emit(GameEvent.at(GameEvent.Type.BLOCK, e.x, e.centerY()));
        }
        if (e.armored() && source != Source.MACHINE) damage *= e.kind.armor();
        boolean plain =
                !crit
                        && (source == Source.MELEE
                                || source == Source.PROJECTILE
                                || source == Source.ORBIT
                                || source == Source.DASH
                                || source == Source.DRONE);
        if (e.plated && plain) damage *= .35;
        // Im Panzerschwarm ersetzt der Panzer die Schale, sonst wären Krabben fast unverwundbar.
        if (e.kind == EnemyKind.CRAB && plain && !e.plated && shellFront(e, sourceX)) {
            damage *= .2;
            if (run.rng.nextInt(4) == 0)
                run.emit(GameEvent.at(GameEvent.Type.BLOCK, e.x, e.centerY()));
        }
        if (p.stacks(Item.ABSOLUTE_ZERO) > 0 && e.statuses.active(Status.FREEZE)) damage *= 2;
        if (e.affix == Affix.ARMORED) damage *= .6;
        if (e.eliteShield > 0) {
            double absorbed = Math.min(e.eliteShield, damage);
            e.eliteShield -= absorbed;
            damage -= absorbed;
        }
        damage = e.limitDamage(damage);
        if (e.kind.guarded() && source != Source.MACHINE) {
            // Deckung: was über die offene Deckung hinausgeht, prallt ab. Eigene Torpedos und
            // Anlagen schlagen durch, das ist die Belohnung fürs Mitdenken.
            double allowed = Math.min(damage, Math.max(0, e.guard));
            e.guard -= allowed;
            if (allowed < damage * .5 && run.rng.nextInt(5) == 0)
                run.emit(GameEvent.at(GameEvent.Type.BLOCK, e.x, e.centerY()));
            damage = allowed;
            if (damage <= 0) return 0;
        }
        e.health = Math.max(0, e.health - damage);
        e.regenDelay = 4;
        if (source != Source.BURN) e.hurtTime = .14;
        run.emit(
                new GameEvent(
                        crit ? GameEvent.Type.CRIT : GameEvent.Type.HIT,
                        e.x,
                        e.y - e.height * .6,
                        damage,
                        tier > 1 ? source.name() + "#" + tier : source.name()));
        reactions.applyKnockback(e, knockback, sourceX, direct);
        if (direct) reactions.applyStatuses(e, base);
        if (direct && s.lifesteal() > 0) p.heal(damage * s.lifesteal());
        if (direct && p.overdriveTime > 0) p.addEnergy(2);
        if (crit && p.stacks(Item.LEVIATHAN_TOOTH) > 0) {
            p.heal(2);
            combat.chain(e, 15, 300);
        }
        if (crit && p.stacks(Item.DEATH_EYE) > 0 && p.deathEyeTime <= 0) {
            p.deathEyeTime = .08;
            // Ohne erneute Faktoren: der kritische Schaden ist schon eingerechnet, Panzer wirkt.
            combat.explode(
                    e.x, e.centerY(), 70 * s.area(), damage * .3, false, true, null, Source.BURN);
        }
        if (!e.alive()) defeat.apply(e);
        return damage;
    }

    private double situational(Enemy e) {
        var p = run.player;
        double factor = 1 + .03 * p.rushStacks;
        if (p.health < p.maxHealth * .35) factor *= 1 + .3 * p.stacks(Item.ADRENALINE);
        boolean behind = e.facing == (int) Math.signum(e.x - p.x);
        if (behind) factor *= 1 + .35 * p.stacks(Item.AMBUSH);
        boolean lit =
                (e.x - p.x) * p.facing > 0
                        && Math.abs(e.x - p.x) < 340
                        && Math.abs(e.centerY() - (p.y - 100)) < 130;
        if (lit) factor *= 1 + .2 * p.stacks(Item.LANTERN);
        return factor;
    }

    /** Die Schale der Panzerkrabbe schützt vorn, solange sie nicht ausholt. */
    private static boolean shellFront(Enemy e, double sourceX) {
        return e.state != Enemy.State.STRIKE
                && e.state != Enemy.State.STUNNED
                && Math.signum(sourceX - e.x) == e.facing;
    }

    private static boolean blocksFront(Enemy e, double sourceX) {
        return e.kind == EnemyKind.SHIELDBEARER
                && e.state != Enemy.State.RECOVER
                && e.state != Enemy.State.STUNNED
                && Math.signum(sourceX - e.x) == e.facing;
    }
}
