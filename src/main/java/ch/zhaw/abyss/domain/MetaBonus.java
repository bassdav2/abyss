package ch.zhaw.abyss.domain;

import java.util.EnumMap;
import java.util.Map;

/**
 * Dauerhafte Verstärkungen aus den Talenten: Knoten der Skill-Bäume und Waffenmeisterschaft. Sie
 * gelten für jeden Tauchgang und wirken als Faktoren oder Zuschläge auf die Werte der Figur.
 *
 * <p>Muster: Erbauer (Produkt) und Null-Objekt (neutrales Exemplar {@link #NONE}), Mitspieler
 * {@link MetaBonusBuilder}.
 *
 * @param damage Faktor auf Werkzeugschaden (1 = unverändert)
 * @param attackSpeed Faktor auf das Angriffstempo (1 = unverändert)
 * @param area Faktor auf den Wirkungsbereich von Schlägen und Explosionen (1 = unverändert)
 * @param xpGain Faktor auf gesammelte XP (1 = unverändert)
 * @param pickup Faktor auf den Sammelradius (1 = unverändert)
 * @param crit zusätzliche kritische Trefferchance als Anteil, ab 0
 * @param choices zusätzliche Karten bei jedem Level-Up, ab 0
 * @param health zusätzliches maximales Leben in Lebenspunkten, ab 0
 * @param armor Faktor auf erlittenen Schaden (1 = unverändert, kleiner ist besser)
 * @param move Faktor auf das Lauftempo (1 = unverändert)
 * @param energy zusätzliche maximale Energie, ab 0
 * @param cooldown Faktor auf Abklingzeiten (1 = unverändert, kleiner ist besser)
 * @param abilityDamage Faktor auf Fähigkeits- und Explosionsschaden (1 = unverändert)
 * @param critDamage zusätzlicher kritischer Schaden als Anteil, ab 0
 * @param burn zusätzliche Brandchance als Anteil, ab 0
 * @param projectiles zusätzliche Geschosse, ab 0
 * @param orbitals zusätzliche Kreiselmesser, ab 0
 * @param kits zusätzliche Medkits, ab 0; zählt doppelt, als zusätzliche Medkit-Plätze und als
 *     zusätzlicher Vorrat beim Start
 * @param startLevel Level-Ups, die direkt zu Beginn gewählt werden, ab 0
 * @param startWeaponLevel Werkstattstufe der Waffe zu Beginn, ab 0
 * @param startRare Anzahl seltener Upgrades zu Beginn, ab 0
 * @param hordes Faktor auf die Grösse der Schwärme (1 = unverändert)
 * @param mastery Meisterschaftsstufe je Waffe; wird auf 0 bis {@value #MAX_MASTERY} geklemmt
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
    /** Keine Verstärkung: alle Faktoren 1, alle Zuschläge 0, keine Meisterschaft. */
    public static final MetaBonus NONE = builder().build();

    /** Höchste Meisterschaftsstufe einer Waffe. */
    public static final int MAX_MASTERY = 10;

    /** Schadenszuschlag der Meisterschaft je Stufe in Prozent: {@value}. */
    public static final int MASTERY_DAMAGE_PERCENT_PER_LEVEL = 4;

    /** Zusätzliche Krit-Chance je erreichter Meisterschaftsschwelle in Prozent: {@value}. */
    public static final int MASTERY_CRIT_PERCENT = 5;

    /** Schadenszuschlag der Meisterschaft je Stufe als Anteil. */
    private static final double MASTERY_DAMAGE_PER_LEVEL = MASTERY_DAMAGE_PERCENT_PER_LEVEL / 100.0;

    /** Zusätzliche Krit-Chance je erreichter Meisterschaftsschwelle als Anteil. */
    private static final double MASTERY_CRIT_BONUS = MASTERY_CRIT_PERCENT / 100.0;

    /** Meisterschaftsstufe der ersten Krit-Schwelle. */
    private static final int MASTERY_FIRST_CRIT_LEVEL = 5;

    /** Meisterschaftsstufe der zweiten Krit-Schwelle; bewusst nicht aus MAX_MASTERY abgeleitet. */
    private static final int MASTERY_SECOND_CRIT_LEVEL = 10;

    /** Neutraler Faktor (1 = unverändert); auch Vorgabe im {@link MetaBonusBuilder}. */
    static final int NEUTRAL_FACTOR = 1;

    /** Neutraler Zuschlag oder neutrale Anzahl. */
    private static final int NO_BONUS = 0;

    /**
     * Prüft die Werte und kopiert die Meisterschaften geklemmt und unveränderlich.
     *
     * @throws IllegalArgumentException wenn ein Faktor nicht positiv oder ein Zuschlag negativ ist
     */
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

    /** Lehnt einen Faktor ab, der nicht positiv ist. */
    // Bitgenau: «<= 0» und «< 0» lassen NaN durch; nie durch «!(wert > 0)» ersetzen.
    private static void requirePositive(double factor) {
        if (factor <= 0) throw new IllegalArgumentException("Ungültige Verstärkung");
    }

    /** Lehnt einen negativen Gleitkomma-Zuschlag ab. */
    private static void requireNotNegative(double bonus) {
        if (bonus < 0) throw new IllegalArgumentException("Ungültige Verstärkung");
    }

    /** Lehnt eine negative Anzahl ab; Ganzzahlvergleich wie im Bestand. */
    private static void requireNotNegative(int count) {
        if (count < 0) throw new IllegalArgumentException("Ungültige Verstärkung");
    }

    /**
     * Kurzform mit den Grundwerten der Talente; alle übrigen Verstärkungen sind neutral. Ohne
     * Aufrufer in der Produktion; bleibt wegen des öffentlichen Vertrags.
     *
     * @param damage Faktor auf Werkzeugschaden
     * @param attackSpeed Faktor auf das Angriffstempo
     * @param area Faktor auf den Wirkungsbereich
     * @param xpGain Faktor auf XP
     * @param pickup Faktor auf den Sammelradius
     * @param crit zusätzliche kritische Trefferchance
     * @param choices zusätzliche Karten
     * @throws IllegalArgumentException wie der kanonische Konstruktor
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
     * Meisterschaftsstufe einer Waffe; ohne Eintrag 0.
     *
     * @param weapon Waffe
     * @return Meisterschaftsstufe 0 bis {@value #MAX_MASTERY}
     */
    public int mastery(Weapon weapon) {
        return mastery.getOrDefault(weapon, 0);
    }

    /**
     * Schadensfaktor der Meisterschaft einer Waffe.
     *
     * @param weapon Waffe
     * @return Schadensfaktor der Meisterschaft: +4 % je Stufe
     */
    public double masteryDamage(Weapon weapon) {
        return 1 + MASTERY_DAMAGE_PER_LEVEL * mastery(weapon);
    }

    /**
     * Zusätzliche kritische Trefferchance der Meisterschaft einer Waffe; je erreichter
     * Krit-Schwelle kommt ein fester Zuschlag hinzu.
     *
     * @param weapon Waffe
     * @return zusätzliche kritische Trefferchance der Meisterschaft ab Stufe 5 und 10
     */
    public double masteryCrit(Weapon weapon) {
        int level = mastery(weapon);
        return (level >= MASTERY_FIRST_CRIT_LEVEL ? MASTERY_CRIT_BONUS : NO_BONUS)
                + (level >= MASTERY_SECOND_CRIT_LEVEL ? MASTERY_CRIT_BONUS : NO_BONUS);
    }
}
