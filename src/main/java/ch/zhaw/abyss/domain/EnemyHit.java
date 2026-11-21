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
    /**
     * Unveränderliche Angaben eines laufenden Treffers. Entsteht je Aufruf von {@link
     * EnemyHit#apply}, damit verschachtelte Treffer einander nicht überschreiben (V28).
     *
     * @param target getroffener Gegner
     * @param base Grundschaden vor Faktoren
     * @param source Herkunft
     * @param knockback Rückstoss in Einheiten pro Sekunde
     * @param sourceX Herkunft des Treffers für Richtung und Frontalblock
     * @param player Figur, einmal zu Beginn des Treffers gelesen
     * @param stats Werte der Figur, einmal zu Beginn des Treffers gelesen
     * @param direct {@code true} für Nahkampf und Geschoss
     */
    private record Hit(
            Enemy target,
            double base,
            Source source,
            double knockback,
            double sourceX,
            Player player,
            StatSheet stats,
            boolean direct) {}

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
        var hit = new Hit(e, base, source, knockback, sourceX, p, s, direct);
        double damage = base;
        damage = scaleBySource(hit, damage);
        int tier =
                direct || source == Source.DRONE
                        ? StatSheet.critTier(s.critChance(), run.rng.nextDouble())
                        : 0;
        boolean crit = tier > 0;
        damage = scaleByCrit(hit, damage, tier, crit);
        damage = scaleByAttackBonuses(hit, damage);
        damage = reduceByBlockAndArmor(hit, damage, crit);
        damage = scaleByTargetState(hit, damage);
        if (e.kind.guarded() && source != Source.MACHINE) {
            damage = throughGuard(hit, damage);
            if (damage <= 0) return 0;
        }
        book(hit, damage, tier, crit);
        applyConsequences(hit, damage, crit);
        if (!e.alive()) defeat.apply(e);
        return damage;
    }

    /**
     * Multipliziert den Schaden mit dem Wert der Figur, der zur Herkunft passt.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @return Schaden nach diesem Schritt
     */
    private static double scaleBySource(Hit hit, double damage) {
        var p = hit.player();
        var s = hit.stats();
        switch (hit.source()) {
            case MELEE, PROJECTILE, CHAIN, DASH, ORBIT ->
                    damage *= s.damage() * (p.explorer ? 1.2 : 1);
            case ABILITY, EXPLOSION, DRONE -> damage *= s.abilityDamage();
            case BURN, MACHINE -> {}
        }
        return damage;
    }

    /**
     * Rechnet den kritischen Schaden samt Überkritik und Todesblick ein.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @param tier gewürfelte Kritikstufe, 0 ohne Kritik
     * @param crit {@code true} bei kritischem Treffer
     * @return Schaden nach diesem Schritt
     */
    private static double scaleByCrit(Hit hit, double damage, int tier, boolean crit) {
        var p = hit.player();
        var s = hit.stats();
        if (crit) {
            // Überkritik: jede weitere Stufe legt 60 % des kritischen Schadens drauf.
            damage *= s.critDamage() * (1 + .6 * (tier - 1));
            if (tier > 1 && p.stacks(Item.DEATH_EYE) > 0) damage *= 1.5;
        }
        return damage;
    }

    /**
     * Rechnet Nachbrenner, Lagezuschläge und Markierung ein; verbraucht einen geladenen
     * Nachbrenner.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @return Schaden nach diesem Schritt
     */
    private double scaleByAttackBonuses(Hit hit, double damage) {
        var e = hit.target();
        var p = hit.player();
        if (hit.direct() && p.afterburner) {
            damage *= 1.6;
            p.afterburner = false;
        }
        if (hit.source() != Source.BURN) damage *= situational(e);
        if (e.statuses.active(Status.MARK)) damage *= 1.5;
        return damage;
    }

    /**
     * Rechnet Frontalblock, Bosspanzer, Panzerschwarm und Krabbenschale ein. Zieht bei der
     * Krabbenschale einen Zufallswert für das Blockereignis.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @param crit {@code true} bei kritischem Treffer
     * @return Schaden nach diesem Schritt
     */
    private double reduceByBlockAndArmor(Hit hit, double damage, boolean crit) {
        var e = hit.target();
        var source = hit.source();
        if (source != Source.BURN && source != Source.MACHINE && blocksFront(e, hit.sourceX())) {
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
        if (e.kind == EnemyKind.CRAB && plain && !e.plated && shellFront(e, hit.sourceX())) {
            damage *= .2;
            if (run.rng.nextInt(4) == 0)
                run.emit(GameEvent.at(GameEvent.Type.BLOCK, e.x, e.centerY()));
        }
        return damage;
    }

    /**
     * Rechnet Nullpunkt, das Affix Gepanzert, den Eliteschild und die Phasengrenze des Ziels ein.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @return Schaden nach diesem Schritt
     */
    private static double scaleByTargetState(Hit hit, double damage) {
        var e = hit.target();
        var p = hit.player();
        if (p.stacks(Item.ABSOLUTE_ZERO) > 0 && e.statuses.active(Status.FREEZE)) damage *= 2;
        if (e.affix == Affix.ARMORED) damage *= .6;
        if (e.eliteShield > 0) {
            double absorbed = Math.min(e.eliteShield, damage);
            e.eliteShield -= absorbed;
            damage -= absorbed;
        }
        damage = e.limitDamage(damage);
        return damage;
    }

    /**
     * Lässt nur so viel Schaden durch, wie die offene Deckung des Ziels erlaubt, und verbraucht
     * sie. Zieht einen Zufallswert für das Blockereignis, wenn mehr als die Hälfte abprallt.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @return durchgelassener Schaden
     */
    private double throughGuard(Hit hit, double damage) {
        var e = hit.target();
        // Deckung: was über die offene Deckung hinausgeht, prallt ab. Eigene Torpedos und
        // Anlagen schlagen durch, das ist die Belohnung fürs Mitdenken.
        double allowed = Math.min(damage, Math.max(0, e.guard));
        e.guard -= allowed;
        if (allowed < damage * .5 && run.rng.nextInt(5) == 0)
            run.emit(GameEvent.at(GameEvent.Type.BLOCK, e.x, e.centerY()));
        return allowed;
    }

    /**
     * Zieht den Schaden vom Leben ab, setzt Regenerationssperre und Trefferblinken und meldet den
     * Treffer.
     *
     * @param hit laufender Treffer
     * @param damage endgültiger Schaden
     * @param tier Kritikstufe, 0 ohne Kritik
     * @param crit {@code true} bei kritischem Treffer
     */
    private void book(Hit hit, double damage, int tier, boolean crit) {
        var e = hit.target();
        var source = hit.source();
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
    }

    /**
     * Löst die Folgen des gebuchten Treffers aus: Rückstoss, Zustände, Lebensraub, Energie,
     * Leviathanzahn und Todesblick. Kettenblitz und Explosion können verschachtelt weitere Treffer
     * auslösen.
     *
     * @param hit laufender Treffer
     * @param damage endgültiger Schaden
     * @param crit {@code true} bei kritischem Treffer
     */
    private void applyConsequences(Hit hit, double damage, boolean crit) {
        var e = hit.target();
        var p = hit.player();
        var s = hit.stats();
        boolean direct = hit.direct();
        reactions.applyKnockback(e, hit.knockback(), hit.sourceX(), direct);
        if (direct) reactions.applyStatuses(e, hit.base());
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
