package ch.zhaw.abyss.domain;

import java.util.Map;

/**
 * Berechnet die Grundwerte der Figur selbst aus Klasse, Upgrades und Talenten: Leben, Energie,
 * Tempo, Abklingzeiten, Schutz, Lebensraub, Schrott, Medkits, Schild und Erfahrung.
 *
 * <p>Nicht zuständig für Angriffswerte ({@link AttackStatCalculator}) und für Synergien und
 * Kappungen ({@link StatAdjustments}). Ein Exemplar entsteht je Berechnung in {@link
 * StatSheet#compute(DiverClass, Weapon, int, java.util.Map, double, MetaBonus)}; jede Methode
 * rechnet genau einen Ausdruck in fester Folge der Operanden und zieht keinen Zufall.
 *
 * <p>Muster: Pure Fabrication (trennt die Rechnung der Grundwerte vom Wertobjekt {@link
 * StatSheet}), Mitspieler {@link StatAdjustments}.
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

    /** Sammelradius je Stufe des Schrottmagneten in Welteinheiten ({@value}). */
    private static final int MAGNET_RADIUS_PER_STACK = 90;

    /** Erfahrungs-Zuschlag je Stufe des Ladungsverstärkers ({@value}). */
    private static final double CHARGER_XP_SHARE_PER_STACK = .15;

    private final DiverClass diver;
    private final MetaBonus meta;
    private final Stacks s;

    /**
     * Legt den Rechner für eine Berechnung an.
     *
     * @param diver gewählte Klasse
     * @param items installierte Upgrades mit Stufen
     * @param meta Verstärkungen aus den Talenten
     */
    StatCalculator(DiverClass diver, Map<Item, Integer> items, MetaBonus meta) {
        this.diver = diver;
        this.meta = meta;
        this.s = new Stacks(items);
    }

    /**
     * Fragt, ob ein Upgrade installiert ist; dient der Kappung des Lebensraubs.
     *
     * @param item Upgrade
     * @return {@code true}, wenn das Upgrade mindestens einmal installiert ist
     */
    boolean has(Item item) {
        return s.has(item);
    }

    /**
     * Rechnet das Höchstleben aus Klasse, Talenten und Upgrades.
     *
     * @param bonusHealth dauerhaftes Zusatzleben aus den Talenten in Lebenspunkten
     * @return Höchstleben in Lebenspunkten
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
     * Rechnet die Höchstenergie.
     *
     * @return Höchstenergie in Energiepunkten, vor Synergien
     */
    double energy() {
        return BASE_ENERGY
                + meta.energy()
                + CAPACITOR_ENERGY_PER_STACK * s.of(Item.CAPACITOR)
                + (diver == DiverClass.SPARK ? SPARK_ENERGY_BONUS : 0);
    }

    /**
     * Rechnet den Lauftempofaktor.
     *
     * @return Lauftempofaktor vor Synergien
     */
    double moveSpeed() {
        return diver.speed()
                * (1 + THRUSTER_MOVE_SHARE_PER_STACK * s.of(Item.THRUSTER))
                * meta.move();
    }

    /**
     * Rechnet den Faktor aller Abklingzeiten.
     *
     * @return Faktor aller Abklingzeiten vor Synergien
     */
    double cooldown() {
        return Math.pow(COOLANT_COOLDOWN_FACTOR, s.of(Item.COOLANT)) * meta.cooldown();
    }

    /**
     * Liefert den Faktor der Singularitätszelle auf die Abklingzeit der Fähigkeit.
     *
     * @return zusätzlicher Faktor nur für die Abklingzeit der Fähigkeit (Komponente {@code
     *     moduleCooldown})
     */
    double abilityCooldown() {
        return Math.pow(SINGULARITY_COOLDOWN_FACTOR, s.of(Item.SINGULARITY));
    }

    /**
     * Rechnet den Faktor auf erlittenen Schaden.
     *
     * @return Faktor für erlittenen Schaden
     */
    double damageTaken() {
        return Math.pow(PLATING_DAMAGE_TAKEN_FACTOR, s.of(Item.PLATING))
                * (diver == DiverClass.TITAN ? TITAN_DAMAGE_TAKEN_FACTOR : 1)
                * meta.armor();
    }

    /**
     * Rechnet den Lebensraub.
     *
     * @return Anteil des Schadens, der heilt, vor Synergien und Kappung
     */
    double lifesteal() {
        return NANITES_LIFESTEAL_SHARE_PER_STACK * s.of(Item.NANITES)
                + (s.has(Item.BLOOD_PACT) ? BLOOD_PACT_LIFESTEAL_SHARE : 0);
    }

    /**
     * Rechnet die Energieladung je Sekunde.
     *
     * @return Energie je Sekunde vor Synergien und Kappung
     */
    double energyRegen() {
        return (BASE_ENERGY_REGEN_PER_SECOND + s.of(Item.SIPHON))
                        * (diver == DiverClass.SPARK ? SPARK_ENERGY_REGEN_FACTOR : 1)
                - (s.has(Item.FEVER) ? FEVER_ENERGY_REGEN_PENALTY_PER_SECOND : 0);
    }

    /**
     * Rechnet den Schrottfaktor.
     *
     * @return Schrottfaktor vor Synergien
     */
    double scrapGain() {
        return 1
                + MAGNET_SCRAP_SHARE_PER_STACK * s.of(Item.MAGNET)
                + (s.has(Item.GREED) ? GREED_SCRAP_SHARE : 0);
    }

    /**
     * Rechnet die Plätze für Medkits.
     *
     * @return Plätze für Medkits vor Synergien
     */
    int maxRepairKits() {
        return BASE_MEDKIT_COUNT
                + s.of(Item.TOOLBELT)
                + (diver == DiverClass.MECHANIC ? MECHANIC_MEDKIT_BONUS : 0)
                + meta.kits();
    }

    /**
     * Rechnet den Höchstwert des Energieschilds.
     *
     * @return Höchstwert des Energieschilds in Schildpunkten, vor Synergien
     */
    double maxShield() {
        return SHIELD_CELL_SHIELD_PER_STACK * s.of(Item.SHIELD_CELL)
                + (s.has(Item.BASTION) ? BASTION_SHIELD : 0);
    }

    /**
     * Zählt die zusätzlichen Sprünge aus der Druckluftdüse.
     *
     * @return zusätzliche Sprünge in der Luft
     */
    int extraJumps() {
        return s.of(Item.JETPACK);
    }

    /**
     * Rechnet den Sammelradius für Schrott.
     *
     * @return Sammelradius in Welteinheiten
     */
    double magnetRadius() {
        return (BASE_MAGNET_RADIUS + MAGNET_RADIUS_PER_STACK * s.of(Item.MAGNET)) * meta.pickup();
    }

    /**
     * Rechnet den Erfahrungsfaktor.
     *
     * @return Erfahrungsfaktor
     */
    double xpGain() {
        return (1 + CHARGER_XP_SHARE_PER_STACK * s.of(Item.CHARGER)) * meta.xpGain();
    }

    /**
     * Sicht auf die installierten Upgrades mit ihren Stufen.
     *
     * @param items installierte Upgrades mit Stufen
     */
    record Stacks(Map<Item, Integer> items) {
        /**
         * Liest die Stufe eines Upgrades.
         *
         * @param item Upgrade
         * @return Stufe, 0 wenn nicht installiert
         */
        int of(Item item) {
            return items.getOrDefault(item, 0);
        }

        /**
         * Fragt, ob ein Upgrade installiert ist.
         *
         * @param item Upgrade
         * @return {@code true} ab Stufe 1
         */
        boolean has(Item item) {
            return of(item) > 0;
        }
    }
}
