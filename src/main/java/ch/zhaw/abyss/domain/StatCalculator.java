package ch.zhaw.abyss.domain;

import java.util.Map;

/**
 * Berechnet die Kampfwerte einer Figur aus Klasse, Waffe, Upgrades, Synergien und Talenten.
 *
 * <p>Muster: Pure Fabrication (aus {@link StatSheet} gelöst), Mitspieler {@link StatSheet}.
 */
final class StatCalculator {
    private final DiverClass diver;
    private final Weapon weapon;
    private final int weaponLevel;
    private final MetaBonus meta;
    private final Stacks s;

    private StatCalculator(
            DiverClass diver,
            Weapon weapon,
            int weaponLevel,
            Map<Item, Integer> items,
            MetaBonus meta) {
        this.diver = diver;
        this.weapon = weapon;
        this.weaponLevel = weaponLevel;
        this.meta = meta;
        this.s = new Stacks(items);
    }

    static StatSheet compute(
            DiverClass diver,
            Weapon weapon,
            int weaponLevel,
            Map<Item, Integer> items,
            double bonusHealth,
            MetaBonus meta) {
        var values = new StatCalculator(diver, weapon, weaponLevel, items, meta);
        var resonance = Synergy.activeIn(items);
        double health = values.health(bonusHealth);
        double energy = values.energy();
        double damage = values.damage();
        double ability = values.abilityDamage();
        double attackSpeed = values.attackSpeed();
        double reach = values.reach();
        double move = values.moveSpeed();
        double cooldown = values.cooldown();
        double moduleCooldown = values.abilityCooldown();
        double taken = values.damageTaken();
        double crit = values.critChance();
        double critDamage = values.critDamage();
        double knockback = values.knockback();
        double lifesteal = values.lifesteal();
        double regen = values.energyRegen();
        double scrap = values.scrapGain();
        double burn = values.burnChance();
        double chill = values.chillChance();
        double burnPower = values.burnPower();
        int kits = values.maxRepairKits();
        double shield = values.maxShield();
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
        return new StatSheet(
                health,
                energy,
                damage,
                ability,
                Math.min(StatSheet.MAX_ATTACK_SPEED, attackSpeed),
                reach,
                move,
                cooldown,
                moduleCooldown,
                taken,
                // Über 100 % hinaus wird Kritik zur Überkritik mit bis zu drei Stufen.
                Math.min(StatSheet.MAX_CRIT, crit),
                critDamage,
                knockback,
                Math.min(values.has(Item.BLOOD_PACT) ? .4 : .25, lifesteal),
                values.extraJumps(),
                Math.max(0, regen),
                scrap,
                Math.min(.9, burn),
                Math.min(.9, chill),
                burnPower,
                shield,
                kits,
                values.magnetRadius(),
                Math.min(StatSheet.MAX_AREA, values.area()),
                values.xpGain(),
                values.extraProjectiles());
    }

    /**
     * @param item Upgrade
     * @return {@code true}, wenn das Upgrade mindestens einmal installiert ist
     */
    boolean has(Item item) {
        return s.has(item);
    }

    /**
     * @param bonusHealth dauerhafte Bonusintegrität aus dem Archiv
     * @return Höchstleben vor Synergien
     */
    double health(double bonusHealth) {
        return (diver.health()
                        + bonusHealth
                        + meta.health()
                        + 20 * s.of(Item.MEDICAL)
                        + 6 * s.of(Item.OVERCHARGE))
                * (s.has(Item.GLASS_HULL) ? .7 : 1);
    }

    /**
     * @return Höchstenergie vor Synergien
     */
    double energy() {
        return 100
                + meta.energy()
                + 20 * s.of(Item.CAPACITOR)
                + (diver == DiverClass.SPARK ? 40 : 0);
    }

    /**
     * @return Schadensfaktor für Waffe und Geschosse vor Synergien
     */
    double damage() {
        return Math.pow(1.15, s.of(Item.SERVO))
                * (s.has(Item.GLASS_HULL) ? 1.4 : 1)
                * Weapon.levelMultiplier(weaponLevel)
                * meta.damage()
                * meta.masteryDamage(weapon)
                * Math.pow(1.06, s.of(Item.OVERCHARGE));
    }

    /**
     * @return Schadensfaktor der Fähigkeit
     */
    double abilityDamage() {
        return Math.pow(1.15, s.of(Item.CAPACITOR))
                * (s.has(Item.SINGULARITY) ? 1 + .25 * s.of(Item.SINGULARITY) : 1)
                * Weapon.levelMultiplier(weaponLevel / 2)
                * meta.damage()
                * meta.abilityDamage();
    }

    /**
     * @return Tempofaktor der Angriffe vor der Kappung
     */
    double attackSpeed() {
        return Math.pow(1.1, s.of(Item.OVERCLOCK))
                * (s.has(Item.FEVER) ? 1.25 : 1)
                * meta.attackSpeed()
                * Math.pow(1.06, s.of(Item.OVERCHARGE));
    }

    /**
     * @return Reichweitenfaktor
     */
    double reach() {
        return 1 + .15 * s.of(Item.LANCE);
    }

    /**
     * @return Lauftempofaktor vor Synergien
     */
    double moveSpeed() {
        return diver.speed() * (1 + .10 * s.of(Item.THRUSTER)) * meta.move();
    }

    /**
     * @return Faktor aller Abklingzeiten vor Synergien
     */
    double cooldown() {
        return Math.pow(.88, s.of(Item.COOLANT)) * meta.cooldown();
    }

    /**
     * @return zusätzlicher Faktor nur für die Abklingzeit der Fähigkeit (Komponente {@code
     *     moduleCooldown})
     */
    double abilityCooldown() {
        return Math.pow(.5, s.of(Item.SINGULARITY));
    }

    /**
     * @return Faktor für erlittenen Schaden
     */
    double damageTaken() {
        return Math.pow(.9, s.of(Item.PLATING))
                * (diver == DiverClass.TITAN ? .8 : 1)
                * meta.armor();
    }

    /**
     * @return kritische Trefferchance samt Todesblick, vor Synergien und Kappung
     */
    double critChance() {
        double crit =
                .05
                        + .07 * s.of(Item.LENS)
                        + weapon.critBonus()
                        + (diver == DiverClass.HARPOONER ? .10 : 0)
                        + meta.crit()
                        + meta.masteryCrit(weapon);
        if (s.has(Item.DEATH_EYE)) crit += .25;
        return crit;
    }

    /**
     * @return kritischer Schadensfaktor
     */
    double critDamage() {
        return 2 + .4 * s.of(Item.CRIT_DAMAGE) + meta.critDamage();
    }

    /**
     * @return Rückstossfaktor
     */
    double knockback() {
        return 1 + .35 * s.of(Item.BALLAST);
    }

    /**
     * @return Anteil des Schadens, der heilt, vor Synergien und Kappung
     */
    double lifesteal() {
        return .04 * s.of(Item.NANITES) + (s.has(Item.BLOOD_PACT) ? .08 : 0);
    }

    /**
     * @return Energie je Sekunde vor Synergien und Kappung
     */
    double energyRegen() {
        return (5.5 + s.of(Item.SIPHON)) * (diver == DiverClass.SPARK ? 2 : 1)
                - (s.has(Item.FEVER) ? 1 : 0);
    }

    /**
     * @return Schrottfaktor vor Synergien
     */
    double scrapGain() {
        return 1 + .3 * s.of(Item.MAGNET) + (s.has(Item.GREED) ? .6 : 0);
    }

    /**
     * @return Brandchance je Treffer samt Inferno, vor der Kappung
     */
    double burnChance() {
        double burn =
                weapon.burnChance()
                        + .15 * s.of(Item.IGNITER)
                        + (diver == DiverClass.WELDER ? .20 : 0)
                        + meta.burn();
        if (s.has(Item.INFERNO)) burn += .4;
        return burn;
    }

    /**
     * @return Kältechance je Treffer vor Synergien und Kappung
     */
    double chillChance() {
        return .15 * s.of(Item.CRYO_COIL);
    }

    /**
     * @return Faktor für Brandschaden vor Synergien
     */
    double burnPower() {
        return (diver == DiverClass.WELDER ? 2 : 1) * (s.has(Item.INFERNO) ? 3 : 1);
    }

    /**
     * @return Plätze für Medkits vor Synergien
     */
    int maxRepairKits() {
        return 3 + s.of(Item.TOOLBELT) + (diver == DiverClass.MECHANIC ? 1 : 0) + meta.kits();
    }

    /**
     * @return Energieschild vor Synergien
     */
    double maxShield() {
        return 20 * s.of(Item.SHIELD_CELL) + (s.has(Item.BASTION) ? 120 : 0);
    }

    /**
     * @return zusätzliche Sprünge in der Luft
     */
    int extraJumps() {
        return s.of(Item.JETPACK);
    }

    /**
     * @return Sammelradius für Schrott in Welteinheiten
     */
    double magnetRadius() {
        return (180 + 90 * s.of(Item.MAGNET)) * meta.pickup();
    }

    /**
     * @return Faktor des Wirkungsbereichs vor der Kappung
     */
    double area() {
        return Math.pow(1.12, s.of(Item.AREA)) * meta.area();
    }

    /**
     * @return Erfahrungsfaktor
     */
    double xpGain() {
        return (1 + .15 * s.of(Item.CHARGER)) * meta.xpGain();
    }

    /**
     * @return zusätzliche Geschosse je Schuss
     */
    int extraProjectiles() {
        return s.of(Item.MULTISHOT) + meta.projectiles();
    }

    private record Stacks(Map<Item, Integer> items) {
        int of(Item item) {
            return items.getOrDefault(item, 0);
        }

        boolean has(Item item) {
            return of(item) > 0;
        }
    }
}
