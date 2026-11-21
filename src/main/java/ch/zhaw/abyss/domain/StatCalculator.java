package ch.zhaw.abyss.domain;

import java.util.Map;

/**
 * Berechnet die Kampfwerte einer Figur aus Klasse, Waffe, Upgrades, Synergien und Talenten.
 *
 * <p>Muster: Pure Fabrication (aus {@link StatSheet} gelöst), Mitspieler {@link StatSheet}.
 */
final class StatCalculator {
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
     * @return Erfahrungsfaktor
     */
    double xpGain() {
        return (1 + .15 * s.of(Item.CHARGER)) * meta.xpGain();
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
