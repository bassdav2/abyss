package ch.zhaw.abyss.domain;

import java.util.Map;

/**
 * Unveränderliche, abgeleitete Kampfwerte. Wird nach jeder Moduländerung aus Klasse, Waffenstufe
 * und Modulen neu berechnet, damit keine Werte schleichend auseinanderlaufen.
 *
 * @param maxHealth maximale Integrität
 * @param maxEnergy maximale Energie
 * @param damage Schadensfaktor für Werkzeug und Geschosse
 * @param abilityDamage Schadensfaktor für aktive Module
 * @param attackSpeed Tempofaktor; 1.2 bedeutet 20 % schneller
 * @param reach Reichweitenfaktor
 * @param moveSpeed Lauftempofaktor
 * @param cooldown Faktor für Abklingzeiten; kleiner ist besser
 * @param moduleCooldown zusätzlicher Faktor nur für das aktive Modul
 * @param damageTaken Faktor für erlittenen Schaden
 * @param critChance kritische Trefferchance; über 1 bedeutet Überkritik
 * @param critDamage kritischer Schadensfaktor
 * @param knockback Rückstossfaktor
 * @param lifesteal Anteil des Schadens, der heilt
 * @param extraJumps zusätzliche Sprünge in der Luft
 * @param energyRegen Energie pro Sekunde
 * @param scrapGain Schrottfaktor
 * @param burnChance Brandchance pro Treffer
 * @param chillChance Kältechance pro Treffer
 * @param burnPower Faktor für Brandschaden
 * @param maxShield Energieschild aus Schildzellen
 * @param maxRepairKits Kapazität für Reparatursets
 * @param magnetRadius Sammelradius für Schrott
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
     * @param items installierte Module mit Stufen
     * @param bonusHealth dauerhafte Bonusintegrität aus dem Archiv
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
     * Berechnet die Werte einschliesslich dauerhafter Verstärkungen. Gleichartige Module stapeln
     * multiplikativ, damit sich ein spezialisierter Build deutlich stärker anfühlt.
     *
     * @param diver Klasse
     * @param weapon Waffe
     * @param weaponLevel Werkstattstufe
     * @param items installierte Module mit Stufen
     * @param bonusHealth zusätzliche Integrität
     * @param meta Verstärkungen aus dem Tiefenbaum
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

    /** Höchste kritische Chance: drei volle Stufen Überkritik und ein halber Schritt darüber. */
    public static final double MAX_CRIT = 3.5;

    /** Obergrenze des Wirkungsbereichs, damit Novae nicht über mehrere Räume reichen. */
    public static final double MAX_AREA = 6;

    /** Obergrenze des Angriffstempos; schneller werden Schläge nicht mehr lesbar. */
    public static final double MAX_ATTACK_SPEED = 4;

    /**
     * Würfelt die Stufe eines kritischen Treffers. Jede volle 100 % garantieren eine Stufe, der
     * Rest ist die Chance auf die nächste.
     *
     * @param chance kritische Chance, auch über 1
     * @param roll Zufallszahl 0 bis 1
     * @return Stufe 0 (kein Kritischer) bis 3
     */
    public static int critTier(double chance, double roll) {
        int tier = (int) Math.floor(chance);
        if (roll < chance - tier) tier++;
        return Math.max(0, Math.min(MAX_CRIT_TIER, tier));
    }
}
