package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Wendet die aktiven Synergien auf die berechneten Werte an und kappt sie zum fertigen {@link
 * StatSheet}.
 *
 * <p>Muster: Pure Fabrication (aus {@link StatSheet} gelöst), Mitspieler {@link StatCalculator}.
 */
final class StatAdjustments {
    private double energy;
    private double damage;
    private double move;
    private double cooldown;
    private double crit;
    private double lifesteal;
    private double regen;
    private double scrap;
    private double chill;
    private double burnPower;
    private int kits;
    private double shield;

    StatAdjustments(StatCalculator values) {
        energy = values.energy();
        damage = values.damage();
        move = values.moveSpeed();
        cooldown = values.cooldown();
        crit = values.critChance();
        lifesteal = values.lifesteal();
        regen = values.energyRegen();
        scrap = values.scrapGain();
        chill = values.chillChance();
        burnPower = values.burnPower();
        kits = values.maxRepairKits();
        shield = values.maxShield();
    }

    void applySynergies(List<Synergy> resonance) {
        for (var synergy : resonance)
            switch (synergy) {
                case FIRESTORM -> burnPower *= 1.5;
                case PERMAFROST -> chill += .15;
                case MARKSMAN -> crit += .08;
                case FORTRESS -> shield += 20;
                case BLOODLINE -> lifesteal += .03;
                case POWER_LOOP -> {
                    energy += 20;
                    regen += 2;
                }
                case SLIPSTREAM -> {
                    cooldown *= .9;
                    move *= 1.05;
                }
                case SCRAPPER -> {
                    scrap += .2;
                    kits += 1;
                }
                case HEAVYWEIGHT -> damage *= 1.1;
            }
    }

    StatSheet sheet(StatCalculator values, double bonusHealth) {
        return new StatSheet(
                values.health(bonusHealth),
                energy,
                damage,
                values.abilityDamage(),
                Math.min(StatSheet.MAX_ATTACK_SPEED, values.attackSpeed()),
                values.reach(),
                move,
                cooldown,
                values.abilityCooldown(),
                values.damageTaken(),
                // Über 100 % hinaus wird Kritik zur Überkritik mit bis zu drei Stufen.
                Math.min(StatSheet.MAX_CRIT, crit),
                values.critDamage(),
                values.knockback(),
                Math.min(values.has(Item.BLOOD_PACT) ? .4 : .25, lifesteal),
                values.extraJumps(),
                Math.max(0, regen),
                scrap,
                Math.min(.9, values.burnChance()),
                Math.min(.9, chill),
                burnPower,
                shield,
                kits,
                values.magnetRadius(),
                Math.min(StatSheet.MAX_AREA, values.area()),
                values.xpGain(),
                values.extraProjectiles());
    }
}
