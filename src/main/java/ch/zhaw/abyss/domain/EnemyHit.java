package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Combat.Source;

/**
 * Führt einen Treffer der Figur auf einen Gegner aus: Schaden in fester Reihenfolge der Faktoren
 * rechnen, buchen, Folgen auslösen und den Abschuss prüfen.
 *
 * <p>Nicht zuständig für die einzelnen Faktoren ({@link DamageFactors}) und die Rückstossregeln
 * ({@link HitReactions}).
 *
 * <p>Muster: Pure Fabrication (aus {@link Combat} gelöst), Mitspieler {@link Combat}, {@link
 * DamageFactors}, {@link HitReactions}, {@link EnemyDefeat}.
 */
final class EnemyHit {
    /** Regenerationssperre des Gegners nach einem Treffer in Sekunden ({@value}). */
    private static final int REGEN_DELAY_SECONDS = 4;

    /** Dauer des Trefferblinkens in Sekunden ({@value}). */
    private static final double HURT_FLASH_SECONDS = .14;

    /** Höhe der Trefferanzeige als Anteil der Gegnerhöhe über dem Fusspunkt ({@value}). */
    private static final double HIT_EVENT_HEIGHT_SHARE = .6;

    /** Energie je direktem Treffer während der Überlastung ({@value}). */
    private static final int OVERDRIVE_ENERGY_PER_HIT = 2;

    /** Heilung des Leviathanzahns je kritischem Treffer in Lebenspunkten ({@value}). */
    private static final int LEVIATHAN_HEAL = 2;

    /** Grundschaden des Kettenblitzes aus dem Leviathanzahn ({@value}). */
    private static final int LEVIATHAN_CHAIN_DAMAGE = 15;

    /** Sprungweite des Kettenblitzes aus dem Leviathanzahn in Welteinheiten ({@value}). */
    private static final int LEVIATHAN_CHAIN_RANGE = 300;

    /** Sperrzeit zwischen zwei Explosionen des Todesblicks in Sekunden ({@value}). */
    private static final double DEATH_EYE_COOLDOWN_SECONDS = .08;

    /** Grundradius der Explosion des Todesblicks in Welteinheiten ({@value}). */
    private static final int DEATH_EYE_RADIUS = 70;

    /** Schaden der Explosion des Todesblicks als Anteil des Treffers ({@value}). */
    private static final double DEATH_EYE_DAMAGE_SHARE = .3;

    /**
     * Unveränderliche Angaben eines laufenden Treffers. Entsteht je Aufruf von {@link
     * EnemyHit#apply}, damit verschachtelte Treffer einander nicht überschreiben.
     *
     * @param target getroffener Gegner
     * @param base Grundschaden vor Faktoren
     * @param source Herkunft
     * @param knockback Rückstoss in Einheiten pro Sekunde
     * @param sourceX x-Lage der Trefferquelle in Welteinheiten, für Richtung und Frontalblock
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

    /**
     * Merkt sich Tauchgang und Mitspieler und baut die Faktorkette.
     *
     * @param run laufender Tauchgang
     * @param combat Fassade für Kettenblitz und Explosion
     * @param reactions Rückstoss und Zustände nach dem Treffer
     * @param defeat Folgen eines Abschusses
     */
    EnemyHit(GameRun run, Combat combat, HitReactions reactions, EnemyDefeat defeat) {
        this.run = run;
        this.combat = combat;
        this.reactions = reactions;
        this.defeat = defeat;
        this.factors = new DamageFactors(run);
    }

    /**
     * Fügt einem Gegner Schaden der spielenden Figur zu. Direkte Treffer und Drohnentreffer ziehen
     * den Kritikwurf, auch bei Kritikchance 0. Wiedereintrittsfähig: Kettenblitz und Explosion aus
     * den Folgen rufen verschachtelt neue Treffer auf. Die Abschussprüfung steht hinter den Folgen.
     *
     * @param e Ziel
     * @param base Grundschaden vor Faktoren
     * @param source Herkunft
     * @param knockback Rückstoss in Einheiten pro Sekunde
     * @param sourceX x-Lage der Trefferquelle in Welteinheiten, für Richtung und Frontalblock
     * @return tatsächlich zugefügter Schaden
     */
    double apply(Enemy e, double base, Source source, double knockback, double sourceX) {
        if (!e.alive() || e.untargetable() || base <= 0) return 0;
        var p = run.player;
        var s = p.build.stats;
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
        e.regenDelay = REGEN_DELAY_SECONDS;
        if (source != Source.BURN) e.hurtTime = HURT_FLASH_SECONDS;
        run.emit(
                new GameEvent(
                        crit ? GameEvent.Type.CRIT : GameEvent.Type.HIT,
                        e.x,
                        e.y - e.height * HIT_EVENT_HEIGHT_SHARE,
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
        if (direct && p.abilities.overdriveTime > 0) p.supplies.addEnergy(OVERDRIVE_ENERGY_PER_HIT);
        if (crit && p.build.stacks(Item.LEVIATHAN_TOOTH) > 0) {
            p.heal(LEVIATHAN_HEAL);
            combat.chain(e, LEVIATHAN_CHAIN_DAMAGE, LEVIATHAN_CHAIN_RANGE);
        }
        if (crit && p.build.stacks(Item.DEATH_EYE) > 0 && p.abilities.deathEyeTime <= 0) {
            p.abilities.deathEyeTime = DEATH_EYE_COOLDOWN_SECONDS;
            // Ohne erneute Faktoren: der kritische Schaden ist schon eingerechnet, Panzer wirkt.
            combat.explode(
                    e.x,
                    e.centerY(),
                    DEATH_EYE_RADIUS * s.area(),
                    damage * DEATH_EYE_DAMAGE_SHARE,
                    false,
                    true,
                    null,
                    Source.BURN);
        }
    }
}
