package ch.zhaw.abyss.domain;

import java.util.Map;

/**
 * Hält die unveränderlichen, abgeleiteten Kampfwerte einer Figur. Sie werden nach jeder Änderung
 * der Ausstattung aus Klasse, Waffenstufe, Upgrades, Synergien und Talenten neu berechnet, damit
 * keine Werte schleichend auseinanderlaufen.
 *
 * <p>Nicht zuständig für die Rechnung selbst: Grundwerte liefern {@link StatCalculator} und {@link
 * AttackStatCalculator}, Synergien und Kappungen {@link StatAdjustments}.
 *
 * @param maxHealth Höchstleben in Lebenspunkten
 * @param maxEnergy Höchstenergie in Energiepunkten
 * @param damage Schadensfaktor für Waffe und Geschosse; 1 bedeutet unverändert
 * @param abilityDamage Schadensfaktor der Fähigkeit
 * @param attackSpeed Tempofaktor; 1.2 bedeutet 20 % schneller
 * @param reach Reichweitenfaktor
 * @param moveSpeed Lauftempofaktor
 * @param cooldown Faktor für Abklingzeiten; kleiner ist besser
 * @param moduleCooldown zusätzlicher Faktor nur für die Abklingzeit der Fähigkeit
 * @param damageTaken Faktor für erlittenen Schaden
 * @param critChance kritische Trefferchance 0 bis {@link #MAX_CRIT}; über 1 bedeutet Überkritik
 * @param critDamage kritischer Schadensfaktor
 * @param knockback Rückstossfaktor
 * @param lifesteal Anteil 0 bis 1 des Schadens, der heilt
 * @param extraJumps zusätzliche Sprünge in der Luft
 * @param energyRegen Energie je Sekunde, nie negativ
 * @param scrapGain Schrottfaktor
 * @param burnChance Brandchance 0 bis 1 je Treffer
 * @param chillChance Kältechance 0 bis 1 je Treffer
 * @param burnPower Faktor für Brandschaden
 * @param maxShield Höchstwert des Energieschilds in Schildpunkten
 * @param maxRepairKits Plätze für Medkits
 * @param magnetRadius Sammelradius für Schrott in Welteinheiten
 * @param area Faktor des Wirkungsbereichs von Schlägen und Explosionen, höchstens {@link #MAX_AREA}
 * @param xpGain Erfahrungsfaktor
 * @param extraProjectiles zusätzliche Geschosse je Schuss
 */
public record StatSheet(
        double maxHealth,
        double maxEnergy,
        double damage,
        double abilityDamage,
        double attackSpeed,
        double reach,
        double moveSpeed,
        double cooldown,
        double moduleCooldown,
        double damageTaken,
        double critChance,
        double critDamage,
        double knockback,
        double lifesteal,
        int extraJumps,
        double energyRegen,
        double scrapGain,
        double burnChance,
        double chillChance,
        double burnPower,
        double maxShield,
        int maxRepairKits,
        double magnetRadius,
        double area,
        double xpGain,
        int extraProjectiles) {

    /**
     * Berechnet die Werte einer Figur.
     *
     * @param diver gewählte Klasse
     * @param weapon aktuelle Waffe
     * @param weaponLevel Werkstattstufe der Waffe
     * @param items installierte Upgrades mit Stufen
     * @param bonusHealth dauerhaftes Zusatzleben aus den Talenten in Lebenspunkten
     * @return abgeleitete Werte
     */
    public static StatSheet compute(
            DiverClass diver,
            Weapon weapon,
            int weaponLevel,
            Map<Item, Integer> items,
            double bonusHealth) {
        return compute(diver, weapon, weaponLevel, items, bonusHealth, MetaBonus.NONE);
    }

    /**
     * Berechnet die Werte einschliesslich dauerhafter Verstärkungen. Gleichartige Upgrades stapeln
     * multiplikativ, damit sich ein spezialisierter Build deutlich stärker anfühlt.
     *
     * <p>Feste Folge: Grundwerte je Wert, dann die aktiven Synergien in Enum-Reihenfolge, dann die
     * Kappungen. Zieht keinen Zufall.
     *
     * @param diver Klasse
     * @param weapon Waffe
     * @param weaponLevel Werkstattstufe
     * @param items installierte Upgrades mit Stufen
     * @param bonusHealth Zusatzleben in Lebenspunkten
     * @param meta Verstärkungen aus den Talenten
     * @return Werte
     */
    public static StatSheet compute(
            DiverClass diver,
            Weapon weapon,
            int weaponLevel,
            Map<Item, Integer> items,
            double bonusHealth,
            MetaBonus meta) {
        var values = new StatCalculator(diver, items, meta);
        var attack = new AttackStatCalculator(diver, weapon, weaponLevel, items, meta);
        var adjustments = new StatAdjustments(values, attack);
        adjustments.applySynergies(Synergy.activeIn(items));
        return adjustments.sheet(values, attack, bonusHealth);
    }

    /** Höchste Stufe eines kritischen Treffers ({@value}). */
    private static final int MAX_CRIT_TIER = 3;

    /** Höchste kritische Chance ({@value}): drei volle Stufen Überkritik und ein halber Schritt. */
    public static final double MAX_CRIT = 3.5;

    /** Obergrenze des Flächenfaktors ({@value}), damit Novae nicht über mehrere Räume reichen. */
    public static final double MAX_AREA = 6;

    /** Obergrenze des Tempofaktors ({@value}); schneller werden Schläge nicht mehr lesbar. */
    public static final double MAX_ATTACK_SPEED = 4;

    /**
     * Würfelt die Stufe eines kritischen Treffers. Jede volle 100 % garantieren eine Stufe, der
     * Rest ist die Chance auf die nächste.
     *
     * @param chance kritische Chance, auch über 1
     * @param roll Zufallszahl 0 bis 1, vom Aufrufer gezogen
     * @return Stufe 0 (kein Kritischer) bis 3 ({@code MAX_CRIT_TIER})
     */
    public static int critTier(double chance, double roll) {
        int tier = (int) Math.floor(chance);
        if (roll < chance - tier) tier++;
        return Math.max(0, Math.min(MAX_CRIT_TIER, tier));
    }
}
