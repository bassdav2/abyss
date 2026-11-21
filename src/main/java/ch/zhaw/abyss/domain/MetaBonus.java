package ch.zhaw.abyss.domain;

import java.util.EnumMap;
import java.util.Map;

/**
 * Dauerhafte Verstärkungen aus der Laufbahn: Knoten der Skill-Bäume und Waffenmeisterschaft. Sie
 * gelten für jeden Tauchgang und wirken als Faktoren oder Zuschläge auf die Werte der Figur.
 *
 * @param damage Faktor auf Werkzeugschaden
 * @param attackSpeed Faktor auf das Angriffstempo
 * @param area Faktor auf den Wirkungsbereich von Schlägen und Explosionen
 * @param xpGain Faktor auf gesammelte Überladung
 * @param pickup Faktor auf den Sammelradius
 * @param crit zusätzliche kritische Trefferchance
 * @param choices zusätzliche Karten bei jedem Levelaufstieg
 * @param health zusätzliche maximale Integrität
 * @param armor Faktor auf erlittenen Schaden (kleiner ist besser)
 * @param move Faktor auf das Lauftempo
 * @param energy zusätzliche maximale Energie
 * @param cooldown Faktor auf Abklingzeiten (kleiner ist besser)
 * @param abilityDamage Faktor auf Modul- und Explosionsschaden
 * @param critDamage zusätzlicher kritischer Schaden
 * @param burn zusätzliche Brandchance
 * @param projectiles zusätzliche Geschosse
 * @param orbitals zusätzliche Kreiselmesser
 * @param kits zusätzliche Reparatursets beim Start
 * @param startLevel Levelaufstiege, die direkt zu Beginn gewählt werden
 * @param startWeaponLevel Werkstattstufe der Waffe zu Beginn
 * @param startRare Anzahl seltener Module zu Beginn
 * @param hordes Faktor auf die Grösse der Schwärme
 * @param mastery Meisterschaftsstufe je Waffe
 */
public record MetaBonus(
        double damage,
        double attackSpeed,
        double area,
        double xpGain,
        double pickup,
        double crit,
        int choices,
        double health,
        double armor,
        double move,
        double energy,
        double cooldown,
        double abilityDamage,
        double critDamage,
        double burn,
        int projectiles,
        int orbitals,
        int kits,
        int startLevel,
        int startWeaponLevel,
        int startRare,
        double hordes,
        Map<Weapon, Integer> mastery) {
    /** Keine Verstärkung. */
    public static final MetaBonus NONE = builder().build();

    /** Höchste Meisterschaftsstufe einer Waffe. */
    public static final int MAX_MASTERY = 10;

    /** Schadenszuschlag der Meisterschaft je Stufe als Anteil. */
    private static final double MASTERY_DAMAGE_PER_LEVEL = .04;

    /** Zusätzliche Krit-Chance je erreichter Meisterschaftsschwelle als Anteil. */
    private static final double MASTERY_CRIT_BONUS = .05;

    /** Meisterschaftsstufe der ersten Krit-Schwelle. */
    private static final int MASTERY_FIRST_CRIT_LEVEL = 5;

    /** Meisterschaftsstufe der zweiten Krit-Schwelle; bewusst nicht aus MAX_MASTERY abgeleitet. */
    private static final int MASTERY_SECOND_CRIT_LEVEL = 10;

    /** Neutraler Faktor (1 = unverändert); auch Vorgabe im {@link MetaBonusBuilder}. */
    static final int NEUTRAL_FACTOR = 1;

    /** Neutraler Zuschlag oder neutrale Anzahl. */
    private static final int NO_BONUS = 0;

    /** Prüft die Werte und kopiert die Meisterschaften. */
    public MetaBonus {
        requirePositive(damage);
        requirePositive(attackSpeed);
        requirePositive(area);
        requirePositive(xpGain);
        requirePositive(pickup);
        requirePositive(armor);
        requirePositive(move);
        requirePositive(cooldown);
        requirePositive(abilityDamage);
        requirePositive(hordes);
        requireNotNegative(crit);
        requireNotNegative(choices);
        requireNotNegative(health);
        requireNotNegative(energy);
        requireNotNegative(critDamage);
        requireNotNegative(burn);
        requireNotNegative(projectiles);
        requireNotNegative(orbitals);
        requireNotNegative(kits);
        requireNotNegative(startLevel);
        requireNotNegative(startWeaponLevel);
        requireNotNegative(startRare);
        var copy = new EnumMap<Weapon, Integer>(Weapon.class);
        if (mastery != null)
            mastery.forEach(
                    (weapon, level) -> copy.put(weapon, Math.max(0, Math.min(MAX_MASTERY, level))));
        mastery = Map.copyOf(copy);
    }

    // Bitgenau (V31): «<= 0» und «< 0» lassen NaN durch; nie durch «!(wert > 0)» ersetzen.
    private static void requirePositive(double factor) {
        if (factor <= 0) throw new IllegalArgumentException("Ungültige Verstärkung");
    }

    private static void requireNotNegative(double bonus) {
        if (bonus < 0) throw new IllegalArgumentException("Ungültige Verstärkung");
    }

    private static void requireNotNegative(int count) {
        if (count < 0) throw new IllegalArgumentException("Ungültige Verstärkung");
    }

    /**
     * Kurzform mit den Grundwerten des Tiefenbaums; alle übrigen Verstärkungen sind neutral.
     *
     * @param damage Faktor auf Werkzeugschaden
     * @param attackSpeed Faktor auf das Angriffstempo
     * @param area Faktor auf den Wirkungsbereich
     * @param xpGain Faktor auf Überladung
     * @param pickup Faktor auf den Sammelradius
     * @param crit zusätzliche kritische Trefferchance
     * @param choices zusätzliche Karten
     */
    public MetaBonus(
            double damage,
            double attackSpeed,
            double area,
            double xpGain,
            double pickup,
            double crit,
            int choices) {
        this(
                damage,
                attackSpeed,
                area,
                xpGain,
                pickup,
                crit,
                choices,
                NO_BONUS,
                NEUTRAL_FACTOR,
                NEUTRAL_FACTOR,
                NO_BONUS,
                NEUTRAL_FACTOR,
                NEUTRAL_FACTOR,
                NO_BONUS,
                NO_BONUS,
                NO_BONUS,
                NO_BONUS,
                NO_BONUS,
                NO_BONUS,
                NO_BONUS,
                NO_BONUS,
                NEUTRAL_FACTOR,
                Map.of());
    }

    /**
     * Einstieg in den Erbauer; alle Komponenten beginnen neutral.
     *
     * @return Erbauer mit neutralen Vorgaben
     */
    public static MetaBonusBuilder builder() {
        return new MetaBonusBuilder();
    }

    /**
     * @param weapon Waffe
     * @return Meisterschaftsstufe 0 bis {@value #MAX_MASTERY}
     */
    public int mastery(Weapon weapon) {
        return mastery.getOrDefault(weapon, 0);
    }

    /**
     * @param weapon Waffe
     * @return Schadensfaktor der Meisterschaft: +4 % je Stufe
     */
    public double masteryDamage(Weapon weapon) {
        return 1 + MASTERY_DAMAGE_PER_LEVEL * mastery(weapon);
    }

    /**
     * @param weapon Waffe
     * @return zusätzliche kritische Trefferchance der Meisterschaft ab Stufe 5 und 10
     */
    public double masteryCrit(Weapon weapon) {
        int level = mastery(weapon);
        return (level >= MASTERY_FIRST_CRIT_LEVEL ? MASTERY_CRIT_BONUS : NO_BONUS)
                + (level >= MASTERY_SECOND_CRIT_LEVEL ? MASTERY_CRIT_BONUS : NO_BONUS);
    }
}
