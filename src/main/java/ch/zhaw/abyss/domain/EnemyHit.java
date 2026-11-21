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
    record Hit(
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
    private final DamageFactors factors;

    EnemyHit(GameRun run, Combat combat, HitReactions reactions, EnemyDefeat defeat) {
        this.run = run;
        this.combat = combat;
        this.reactions = reactions;
        this.defeat = defeat;
        this.factors = new DamageFactors(run);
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
        damage = DamageFactors.scaleBySource(hit, damage);
        int tier =
                direct || source == Source.DRONE
                        ? StatSheet.critTier(s.critChance(), run.rng.nextDouble())
                        : 0;
        boolean crit = tier > 0;
        damage = DamageFactors.scaleByCrit(hit, damage, tier, crit);
        damage = factors.scaleByAttackBonuses(hit, damage);
        damage = factors.reduceByBlockAndArmor(hit, damage, crit);
        damage = DamageFactors.scaleByTargetState(hit, damage);
        if (e.kind.guarded() && source != Source.MACHINE) {
            damage = factors.throughGuard(hit, damage);
            if (damage <= 0) return 0;
        }
        book(hit, damage, tier, crit);
        applyConsequences(hit, damage, crit);
        if (!e.alive()) defeat.apply(e);
        return damage;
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
}
