package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Combat.Source;

/**
 * Rechnet den Schaden eines Treffers auf einen Gegner Schritt für Schritt aus: Herkunft, Kritik,
 * Angriffsboni, Block und Panzer, Zustand des Ziels und Deckung.
 *
 * <p>Muster: Pure Fabrication (aus {@link EnemyHit} gelöst), Mitspieler {@link EnemyHit}.
 */
final class DamageFactors {
    private final GameRun run;

    DamageFactors(GameRun run) {
        this.run = run;
    }

    /**
     * Multipliziert den Schaden mit dem Wert der Figur, der zur Herkunft passt.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @return Schaden nach diesem Schritt
     */
    static double scaleBySource(EnemyHit.Hit hit, double damage) {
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
    static double scaleByCrit(EnemyHit.Hit hit, double damage, int tier, boolean crit) {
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
    double scaleByAttackBonuses(EnemyHit.Hit hit, double damage) {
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
    double reduceByBlockAndArmor(EnemyHit.Hit hit, double damage, boolean crit) {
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
    static double scaleByTargetState(EnemyHit.Hit hit, double damage) {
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
    double throughGuard(EnemyHit.Hit hit, double damage) {
        var e = hit.target();
        // Deckung: was über die offene Deckung hinausgeht, prallt ab. Eigene Torpedos und
        // Anlagen schlagen durch, das ist die Belohnung fürs Mitdenken.
        double allowed = Math.min(damage, Math.max(0, e.guard));
        e.guard -= allowed;
        if (allowed < damage * .5 && run.rng.nextInt(5) == 0)
            run.emit(GameEvent.at(GameEvent.Type.BLOCK, e.x, e.centerY()));
        return allowed;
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
