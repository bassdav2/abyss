package ch.zhaw.abyss.domain;

import java.util.Map;

/**
 * Berechnet die Angriffswerte einer Figur: Schaden, Tempo, Reichweite, Kritik, Rückstoss, Brand,
 * Kälte, Fläche und Zusatzgeschosse.
 *
 * <p>Muster: Pure Fabrication (aus {@link StatCalculator} gelöst), Mitspieler {@link
 * StatAdjustments}.
 */
final class AttackStatCalculator {
    private final DiverClass diver;
    private final Weapon weapon;
    private final int weaponLevel;
    private final MetaBonus meta;
    private final StatCalculator.Stacks s;

    AttackStatCalculator(
            DiverClass diver,
            Weapon weapon,
            int weaponLevel,
            Map<Item, Integer> items,
            MetaBonus meta) {
        this.diver = diver;
        this.weapon = weapon;
        this.weaponLevel = weaponLevel;
        this.meta = meta;
        this.s = new StatCalculator.Stacks(items);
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
     * @return Faktor des Wirkungsbereichs vor der Kappung
     */
    double area() {
        return Math.pow(1.12, s.of(Item.AREA)) * meta.area();
    }

    /**
     * @return zusätzliche Geschosse je Schuss
     */
    int extraProjectiles() {
        return s.of(Item.MULTISHOT) + meta.projectiles();
    }
}
