package ch.zhaw.abyss.domain;

import java.util.Map;

/**
 * Berechnet die Angriffswerte einer Figur: Schaden, Tempo, Reichweite, Kritik, Rückstoss, Brand,
 * Kälte, Fläche und Zusatzgeschosse.
 *
 * <p>Nicht zuständig für Synergien und Kappungen ({@link StatAdjustments}). Ein Exemplar entsteht
 * je Berechnung; jede Methode rechnet genau einen Ausdruck in fester Folge der Faktoren und zieht
 * keinen Zufall.
 *
 * <p>Muster: Pure Fabrication (trennt die Rechnung der Angriffswerte vom Wertobjekt {@link
 * StatSheet}), Mitspieler {@link StatAdjustments}.
 */
final class AttackStatCalculator {
    /** Schadensfaktor je Stufe des Servoverstärkers ({@value}). */
    private static final double SERVO_DAMAGE_FACTOR = 1.15;

    /** Schadensfaktor des gläsernen Rumpfs ({@value}). */
    private static final double GLASS_HULL_DAMAGE_FACTOR = 1.4;

    /** Schadensfaktor je Stufe des Überladungskerns ({@value}). */
    private static final double OVERCHARGE_DAMAGE_FACTOR = 1.06;

    /** Fähigkeitsschaden-Faktor je Stufe des Kondensators ({@value}). */
    private static final double CAPACITOR_ABILITY_FACTOR = 1.15;

    /** Fähigkeitsschaden-Zuschlag je Stufe der Singularitätszelle ({@value}). */
    private static final double SINGULARITY_ABILITY_SHARE_PER_STACK = .25;

    /** Teiler der Werkstattstufe für den Fähigkeitsschaden (ganzzahlig, halbe Stufe) ({@value}). */
    private static final int ABILITY_LEVEL_DIVISOR = 2;

    /** Tempofaktor je Stufe des Übertakters ({@value}). */
    private static final double OVERCLOCK_SPEED_FACTOR = 1.1;

    /** Tempofaktor des Druckfiebers ({@value}). */
    private static final double FEVER_SPEED_FACTOR = 1.25;

    /** Tempofaktor je Stufe des Überladungskerns ({@value}). */
    private static final double OVERCHARGE_SPEED_FACTOR = 1.06;

    /** Reichweiten-Zuschlag je Stufe der Teleskopstange ({@value}). */
    private static final double LANCE_REACH_SHARE_PER_STACK = .15;

    /** Kritische Trefferchance ohne Upgrades ({@value}). */
    private static final double BASE_CRIT_CHANCE = .05;

    /** Kritische Chance je Stufe der Glasfaserlinse ({@value}). */
    private static final double LENS_CRIT_CHANCE_PER_STACK = .07;

    /** Zusätzliche kritische Chance des Harpuniers ({@value}). */
    private static final double HARPOONER_CRIT_CHANCE = .10;

    /** Zusätzliche kritische Chance des Todesblicks ({@value}). */
    private static final double DEATH_EYE_CRIT_CHANCE = .25;

    /** Kritischer Schadensfaktor ohne Upgrades ({@value}). */
    private static final int BASE_CRIT_DAMAGE_FACTOR = 2;

    /** Zuschlag auf den kritischen Schaden je Stufe der Hohlspitzen ({@value}). */
    private static final double CRIT_DAMAGE_SHARE_PER_STACK = .4;

    /** Rückstoss-Zuschlag je Stufe des Ballastgurts ({@value}). */
    private static final double BALLAST_KNOCKBACK_SHARE_PER_STACK = .35;

    /** Brandchance je Stufe der Zündkerze ({@value}). */
    private static final double IGNITER_BURN_CHANCE_PER_STACK = .15;

    /** Zusätzliche Brandchance der Schweisserin ({@value}). */
    private static final double WELDER_BURN_CHANCE = .20;

    /** Zusätzliche Brandchance der Höllenglut ({@value}). */
    private static final double INFERNO_BURN_CHANCE = .4;

    /** Kältechance je Stufe der Kälteschlange ({@value}). */
    private static final double CRYO_COIL_CHILL_CHANCE_PER_STACK = .15;

    /** Faktor auf den Brandschaden der Schweisserin ({@value}). */
    private static final int WELDER_BURN_POWER_FACTOR = 2;

    /** Faktor auf den Brandschaden der Höllenglut ({@value}). */
    private static final int INFERNO_BURN_POWER_FACTOR = 3;

    /** Flächenfaktor je Stufe der Druckkammer ({@value}). */
    private static final double AREA_FACTOR_PER_STACK = 1.12;

    private final DiverClass diver;
    private final Weapon weapon;
    private final int weaponLevel;
    private final MetaBonus meta;
    private final StatCalculator.Stacks s;

    /**
     * Legt den Rechner für eine Berechnung an.
     *
     * @param diver gewählte Klasse
     * @param weapon aktuelle Waffe
     * @param weaponLevel Werkstattstufe der Waffe
     * @param items installierte Upgrades mit Stufen
     * @param meta Verstärkungen aus den Talenten
     */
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
     * Rechnet den Schadensfaktor als Produkt in fester Folge der Faktoren.
     *
     * @return Schadensfaktor für Waffe und Geschosse vor Synergien
     */
    double damage() {
        return Math.pow(SERVO_DAMAGE_FACTOR, s.of(Item.SERVO))
                * (s.has(Item.GLASS_HULL) ? GLASS_HULL_DAMAGE_FACTOR : 1)
                * Weapon.levelMultiplier(weaponLevel)
                * meta.damage()
                * meta.masteryDamage(weapon)
                * Math.pow(OVERCHARGE_DAMAGE_FACTOR, s.of(Item.OVERCHARGE));
    }

    /**
     * Rechnet den Schadensfaktor der Fähigkeit; sie wächst mit der halben Werkstattstufe.
     *
     * @return Schadensfaktor der Fähigkeit
     */
    double abilityDamage() {
        return Math.pow(CAPACITOR_ABILITY_FACTOR, s.of(Item.CAPACITOR))
                * (s.has(Item.SINGULARITY)
                        ? 1 + SINGULARITY_ABILITY_SHARE_PER_STACK * s.of(Item.SINGULARITY)
                        : 1)
                * Weapon.levelMultiplier(weaponLevel / ABILITY_LEVEL_DIVISOR)
                * meta.damage()
                * meta.abilityDamage();
    }

    /**
     * Rechnet den Tempofaktor der Angriffe.
     *
     * @return Tempofaktor der Angriffe vor der Kappung
     */
    double attackSpeed() {
        return Math.pow(OVERCLOCK_SPEED_FACTOR, s.of(Item.OVERCLOCK))
                * (s.has(Item.FEVER) ? FEVER_SPEED_FACTOR : 1)
                * meta.attackSpeed()
                * Math.pow(OVERCHARGE_SPEED_FACTOR, s.of(Item.OVERCHARGE));
    }

    /**
     * Rechnet den Reichweitenfaktor.
     *
     * @return Reichweitenfaktor
     */
    double reach() {
        return 1 + LANCE_REACH_SHARE_PER_STACK * s.of(Item.LANCE);
    }

    /**
     * Rechnet die kritische Trefferchance samt Zuschlag des Todesblicks.
     *
     * @return kritische Trefferchance samt Todesblick, vor Synergien und Kappung; über 1 ist
     *     Überkritik
     */
    double critChance() {
        double crit =
                BASE_CRIT_CHANCE
                        + LENS_CRIT_CHANCE_PER_STACK * s.of(Item.LENS)
                        + weapon.critBonus()
                        + (diver == DiverClass.HARPOONER ? HARPOONER_CRIT_CHANCE : 0)
                        + meta.crit()
                        + meta.masteryCrit(weapon);
        if (s.has(Item.DEATH_EYE)) crit += DEATH_EYE_CRIT_CHANCE;
        return crit;
    }

    /**
     * Rechnet den kritischen Schadensfaktor.
     *
     * @return kritischer Schadensfaktor
     */
    double critDamage() {
        return BASE_CRIT_DAMAGE_FACTOR
                + CRIT_DAMAGE_SHARE_PER_STACK * s.of(Item.CRIT_DAMAGE)
                + meta.critDamage();
    }

    /**
     * Rechnet den Rückstossfaktor.
     *
     * @return Rückstossfaktor
     */
    double knockback() {
        return 1 + BALLAST_KNOCKBACK_SHARE_PER_STACK * s.of(Item.BALLAST);
    }

    /**
     * Rechnet die Brandchance samt Zuschlag der Höllenglut.
     *
     * @return Brandchance je Treffer samt Höllenglut, vor der Kappung
     */
    double burnChance() {
        double burn =
                weapon.burnChance()
                        + IGNITER_BURN_CHANCE_PER_STACK * s.of(Item.IGNITER)
                        + (diver == DiverClass.WELDER ? WELDER_BURN_CHANCE : 0)
                        + meta.burn();
        if (s.has(Item.INFERNO)) burn += INFERNO_BURN_CHANCE;
        return burn;
    }

    /**
     * Rechnet die Kältechance.
     *
     * @return Kältechance je Treffer vor Synergien und Kappung
     */
    double chillChance() {
        return CRYO_COIL_CHILL_CHANCE_PER_STACK * s.of(Item.CRYO_COIL);
    }

    /**
     * Rechnet den Faktor für Brandschaden.
     *
     * @return Faktor für Brandschaden vor Synergien
     */
    double burnPower() {
        return (diver == DiverClass.WELDER ? WELDER_BURN_POWER_FACTOR : 1)
                * (s.has(Item.INFERNO) ? INFERNO_BURN_POWER_FACTOR : 1);
    }

    /**
     * Rechnet den Flächenfaktor von Schlägen und Explosionen.
     *
     * @return Faktor des Wirkungsbereichs vor der Kappung
     */
    double area() {
        return Math.pow(AREA_FACTOR_PER_STACK, s.of(Item.AREA)) * meta.area();
    }

    /**
     * Zählt die zusätzlichen Geschosse je Schuss.
     *
     * @return zusätzliche Geschosse je Schuss
     */
    int extraProjectiles() {
        return s.of(Item.MULTISHOT) + meta.projectiles();
    }
}
