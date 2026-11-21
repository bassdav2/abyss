package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Wendet die aktiven Synergien auf die berechneten Werte an und kappt sie zum fertigen {@link
 * StatSheet}.
 *
 * <p>Muster: Pure Fabrication (aus {@link StatSheet} gelöst), Mitspieler {@link StatCalculator},
 * {@link AttackStatCalculator}.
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

    StatAdjustments(StatCalculator values, AttackStatCalculator attack) {
        energy = values.energy();
        damage = attack.damage();
        move = values.moveSpeed();
        cooldown = values.cooldown();
        crit = attack.critChance();
        lifesteal = values.lifesteal();
        regen = values.energyRegen();
        scrap = values.scrapGain();
        chill = attack.chillChance();
        burnPower = attack.burnPower();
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

    StatSheet sheet(StatCalculator values, AttackStatCalculator attack, double bonusHealth) {
        return new StatSheet(
                values.health(bonusHealth),
                energy,
                damage,
                attack.abilityDamage(),
                Math.min(StatSheet.MAX_ATTACK_SPEED, attack.attackSpeed()),
                attack.reach(),
                move,
                cooldown,
                values.abilityCooldown(),
                values.damageTaken(),
                // Über 100 % hinaus wird Kritik zur Überkritik mit bis zu drei Stufen.
                Math.min(StatSheet.MAX_CRIT, crit),
                attack.critDamage(),
                attack.knockback(),
                Math.min(values.has(Item.BLOOD_PACT) ? .4 : .25, lifesteal),
                values.extraJumps(),
                Math.max(0, regen),
                scrap,
                Math.min(.9, attack.burnChance()),
                Math.min(.9, chill),
                burnPower,
                shield,
                kits,
                values.magnetRadius(),
                Math.min(StatSheet.MAX_AREA, attack.area()),
                values.xpGain(),
                attack.extraProjectiles());
    }
}
