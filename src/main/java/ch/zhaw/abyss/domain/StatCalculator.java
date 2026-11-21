package ch.zhaw.abyss.domain;

import java.util.Map;

/**
 * Berechnet die Kampfwerte einer Figur aus Klasse, Waffe, Upgrades, Synergien und Talenten.
 *
 * <p>Muster: Pure Fabrication (aus {@link StatSheet} gelöst), Mitspieler {@link StatSheet}.
 */
final class StatCalculator {
    /** Höchstleben je Stufe der Notfallreserve ({@value}). */
    private static final int MEDICAL_HEALTH_PER_STACK = 20;

    /** Höchstleben je Stufe des Überladungskerns ({@value}). */
    private static final int OVERCHARGE_HEALTH_PER_STACK = 6;

    /** Faktor auf das Höchstleben mit gläsernem Rumpf ({@value}). */
    private static final double GLASS_HULL_HEALTH_FACTOR = .7;

    /** Höchstenergie ohne Upgrades ({@value}). */
    private static final int BASE_ENERGY = 100;

    /** Höchstenergie je Stufe des Kondensators ({@value}). */
    private static final int CAPACITOR_ENERGY_PER_STACK = 20;

    /** Zusätzliche Höchstenergie der Funkerin ({@value}). */
    private static final int SPARK_ENERGY_BONUS = 40;

    /** Lauftempo-Zuschlag je Stufe des Strömungsantriebs ({@value}). */
    private static final double THRUSTER_MOVE_SHARE_PER_STACK = .10;

    /** Abklingzeit-Faktor je Stufe des Kühlkreislaufs ({@value}). */
    private static final double COOLANT_COOLDOWN_FACTOR = .88;

    /** Faktor auf die Abklingzeit der Fähigkeit je Stufe der Singularitätszelle ({@value}). */
    private static final double SINGULARITY_COOLDOWN_FACTOR = .5;

    /** Faktor auf erlittenen Schaden je Stufe der Verbundpanzerung ({@value}). */
    private static final double PLATING_DAMAGE_TAKEN_FACTOR = .9;

    /** Faktor auf erlittenen Schaden des Kolosses ({@value}). */
    private static final double TITAN_DAMAGE_TAKEN_FACTOR = .8;

    /** Lebensraub je Stufe der Nanitenkultur ({@value}). */
    private static final double NANITES_LIFESTEAL_SHARE_PER_STACK = .04;

    /** Lebensraub des Blutsaugers ({@value}). */
    private static final double BLOOD_PACT_LIFESTEAL_SHARE = .08;

    /** Energie je Sekunde ohne Upgrades ({@value}). */
    private static final double BASE_ENERGY_REGEN_PER_SECOND = 5.5;

    /** Faktor auf die Energieladung der Funkerin ({@value}). */
    private static final int SPARK_ENERGY_REGEN_FACTOR = 2;

    /** Abzug an Energie je Sekunde durch das Druckfieber ({@value}). */
    private static final int FEVER_ENERGY_REGEN_PENALTY_PER_SECOND = 1;

    /** Schrott-Zuschlag je Stufe des Schrottmagneten ({@value}). */
    private static final double MAGNET_SCRAP_SHARE_PER_STACK = .3;

    /** Schrott-Zuschlag der Gier der Tiefe ({@value}). */
    private static final double GREED_SCRAP_SHARE = .6;

    /** Plätze für Medkits ohne Upgrades ({@value}). */
    private static final int BASE_MEDKIT_COUNT = 3;

    /** Zusätzliche Medkit-Plätze der Mechanikerin ({@value}). */
    private static final int MECHANIC_MEDKIT_BONUS = 1;

    /** Energieschild je Stufe der Schildzelle ({@value}). */
    private static final int SHIELD_CELL_SHIELD_PER_STACK = 20;

    /** Energieschild des Bollwerks ({@value}). */
    private static final int BASTION_SHIELD = 120;

    /** Sammelradius ohne Schrottmagnet in Welteinheiten ({@value}). */
    private static final int BASE_MAGNET_RADIUS = 180;

    /** Sammelradius je Stufe des Magneten in Welteinheiten ({@value}). */
    private static final int MAGNET_RADIUS_PER_STACK = 90;

    /** Erfahrungs-Zuschlag je Stufe des Ladungsverstärkers ({@value}). */
    private static final double CHARGER_XP_SHARE_PER_STACK = .15;

    private final DiverClass diver;
    private final MetaBonus meta;
    private final Stacks s;

    StatCalculator(DiverClass diver, Map<Item, Integer> items, MetaBonus meta) {
        this.diver = diver;
        this.meta = meta;
        this.s = new Stacks(items);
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
                        + MEDICAL_HEALTH_PER_STACK * s.of(Item.MEDICAL)
                        + OVERCHARGE_HEALTH_PER_STACK * s.of(Item.OVERCHARGE))
                * (s.has(Item.GLASS_HULL) ? GLASS_HULL_HEALTH_FACTOR : 1);
    }

    /**
     * @return Höchstenergie vor Synergien
     */
    double energy() {
        return BASE_ENERGY
                + meta.energy()
                + CAPACITOR_ENERGY_PER_STACK * s.of(Item.CAPACITOR)
                + (diver == DiverClass.SPARK ? SPARK_ENERGY_BONUS : 0);
    }

    /**
     * @return Lauftempofaktor vor Synergien
     */
    double moveSpeed() {
        return diver.speed()
                * (1 + THRUSTER_MOVE_SHARE_PER_STACK * s.of(Item.THRUSTER))
                * meta.move();
    }

    /**
     * @return Faktor aller Abklingzeiten vor Synergien
     */
    double cooldown() {
        return Math.pow(COOLANT_COOLDOWN_FACTOR, s.of(Item.COOLANT)) * meta.cooldown();
    }

    /**
     * @return zusätzlicher Faktor nur für die Abklingzeit der Fähigkeit (Komponente {@code
     *     moduleCooldown})
     */
    double abilityCooldown() {
        return Math.pow(SINGULARITY_COOLDOWN_FACTOR, s.of(Item.SINGULARITY));
    }

    /**
     * @return Faktor für erlittenen Schaden
     */
    double damageTaken() {
        return Math.pow(PLATING_DAMAGE_TAKEN_FACTOR, s.of(Item.PLATING))
                * (diver == DiverClass.TITAN ? TITAN_DAMAGE_TAKEN_FACTOR : 1)
                * meta.armor();
    }

    /**
     * @return Anteil des Schadens, der heilt, vor Synergien und Kappung
     */
    double lifesteal() {
        return NANITES_LIFESTEAL_SHARE_PER_STACK * s.of(Item.NANITES)
                + (s.has(Item.BLOOD_PACT) ? BLOOD_PACT_LIFESTEAL_SHARE : 0);
    }

    /**
     * @return Energie je Sekunde vor Synergien und Kappung
     */
    double energyRegen() {
        return (BASE_ENERGY_REGEN_PER_SECOND + s.of(Item.SIPHON))
                        * (diver == DiverClass.SPARK ? SPARK_ENERGY_REGEN_FACTOR : 1)
                - (s.has(Item.FEVER) ? FEVER_ENERGY_REGEN_PENALTY_PER_SECOND : 0);
    }

    /**
     * @return Schrottfaktor vor Synergien
     */
    double scrapGain() {
        return 1
                + MAGNET_SCRAP_SHARE_PER_STACK * s.of(Item.MAGNET)
                + (s.has(Item.GREED) ? GREED_SCRAP_SHARE : 0);
    }

    /**
     * @return Plätze für Medkits vor Synergien
     */
    int maxRepairKits() {
        return BASE_MEDKIT_COUNT
                + s.of(Item.TOOLBELT)
                + (diver == DiverClass.MECHANIC ? MECHANIC_MEDKIT_BONUS : 0)
                + meta.kits();
    }

    /**
     * @return Energieschild vor Synergien
     */
    double maxShield() {
        return SHIELD_CELL_SHIELD_PER_STACK * s.of(Item.SHIELD_CELL)
                + (s.has(Item.BASTION) ? BASTION_SHIELD : 0);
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
        return (BASE_MAGNET_RADIUS + MAGNET_RADIUS_PER_STACK * s.of(Item.MAGNET)) * meta.pickup();
    }

    /**
     * @return Erfahrungsfaktor
     */
    double xpGain() {
        return (1 + CHARGER_XP_SHARE_PER_STACK * s.of(Item.CHARGER)) * meta.xpGain();
    }

    record Stacks(Map<Item, Integer> items) {
        int of(Item item) {
            return items.getOrDefault(item, 0);
        }

        boolean has(Item item) {
            return of(item) > 0;
        }
    }
}
