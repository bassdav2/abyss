package ch.zhaw.abyss.domain;

import java.util.Map;

/**
 * Sammelt die 23 Komponenten einer {@link MetaBonus} über sprechende Setzer; nicht gesetzte
 * Komponenten bleiben neutral (Faktoren 1, Zuschläge und Anzahlen 0, keine Meisterschaft).
 *
 * <p>Nicht zuständig für die Prüfung der Werte; sie bleibt im Konstruktor von {@link MetaBonus}.
 *
 * <p>Muster: Erbauer, Produkt {@link MetaBonus}.
 */
public final class MetaBonusBuilder {
    // Felder entsprechen den Komponenten von MetaBonus; Bedeutung und Einheit stehen dort.
    private double damage = MetaBonus.NEUTRAL_FACTOR;
    private double attackSpeed = MetaBonus.NEUTRAL_FACTOR;
    private double area = MetaBonus.NEUTRAL_FACTOR;
    private double xpGain = MetaBonus.NEUTRAL_FACTOR;
    private double pickup = MetaBonus.NEUTRAL_FACTOR;
    private double armor = MetaBonus.NEUTRAL_FACTOR;
    private double move = MetaBonus.NEUTRAL_FACTOR;
    private double cooldown = MetaBonus.NEUTRAL_FACTOR;
    private double abilityDamage = MetaBonus.NEUTRAL_FACTOR;
    private double hordes = MetaBonus.NEUTRAL_FACTOR;
    private double crit;
    private int choices;
    private double health;
    private double energy;
    private double critDamage;
    private double burn;
    private int projectiles;
    private int orbitals;
    private int kits;
    private int startLevel;
    private int startWeaponLevel;
    private int startRare;
    private Map<Weapon, Integer> mastery = Map.of();

    /** Entsteht über {@link MetaBonus#builder()}. */
    MetaBonusBuilder() {}

    /** Setzt den Faktor auf Werkzeugschaden (1 = unverändert) und gibt den Erbauer zurück. */
    public MetaBonusBuilder damage(double factor) {
        damage = factor;
        return this;
    }

    /** Setzt den Faktor auf das Angriffstempo (1 = unverändert) und gibt den Erbauer zurück. */
    public MetaBonusBuilder attackSpeed(double factor) {
        attackSpeed = factor;
        return this;
    }

    /**
     * Setzt den Faktor auf den Wirkungsbereich von Schlägen und Explosionen (1 = unverändert) und
     * gibt den Erbauer zurück.
     */
    public MetaBonusBuilder area(double factor) {
        area = factor;
        return this;
    }

    /** Setzt den Faktor auf gesammelte XP (1 = unverändert) und gibt den Erbauer zurück. */
    public MetaBonusBuilder xpGain(double factor) {
        xpGain = factor;
        return this;
    }

    /** Setzt den Faktor auf den Sammelradius (1 = unverändert) und gibt den Erbauer zurück. */
    public MetaBonusBuilder pickup(double factor) {
        pickup = factor;
        return this;
    }

    /** Setzt die zusätzliche kritische Trefferchance (Anteil, ab 0) und gibt den Erbauer zurück. */
    public MetaBonusBuilder crit(double bonus) {
        crit = bonus;
        return this;
    }

    /** Setzt die zusätzlichen Karten bei jedem Level-Up (ab 0) und gibt den Erbauer zurück. */
    public MetaBonusBuilder choices(int count) {
        choices = count;
        return this;
    }

    /** Setzt das zusätzliche maximale Leben in Lebenspunkten (ab 0) und gibt den Erbauer zurück. */
    public MetaBonusBuilder health(double bonus) {
        health = bonus;
        return this;
    }

    /**
     * Setzt den Faktor auf erlittenen Schaden (1 = unverändert, kleiner ist besser) und gibt den
     * Erbauer zurück.
     */
    public MetaBonusBuilder armor(double factor) {
        armor = factor;
        return this;
    }

    /** Setzt den Faktor auf das Lauftempo (1 = unverändert) und gibt den Erbauer zurück. */
    public MetaBonusBuilder move(double factor) {
        move = factor;
        return this;
    }

    /** Setzt die zusätzliche maximale Energie (ab 0) und gibt den Erbauer zurück. */
    public MetaBonusBuilder energy(double bonus) {
        energy = bonus;
        return this;
    }

    /**
     * Setzt den Faktor auf Abklingzeiten (1 = unverändert, kleiner ist besser) und gibt den Erbauer
     * zurück.
     */
    public MetaBonusBuilder cooldown(double factor) {
        cooldown = factor;
        return this;
    }

    /**
     * Setzt den Faktor auf Fähigkeits- und Explosionsschaden (1 = unverändert) und gibt den Erbauer
     * zurück.
     */
    public MetaBonusBuilder abilityDamage(double factor) {
        abilityDamage = factor;
        return this;
    }

    /** Setzt den zusätzlichen kritischen Schaden (Anteil, ab 0) und gibt den Erbauer zurück. */
    public MetaBonusBuilder critDamage(double bonus) {
        critDamage = bonus;
        return this;
    }

    /** Setzt die zusätzliche Brandchance (Anteil, ab 0) und gibt den Erbauer zurück. */
    public MetaBonusBuilder burn(double bonus) {
        burn = bonus;
        return this;
    }

    /** Setzt die Zahl zusätzlicher Geschosse (ab 0) und gibt den Erbauer zurück. */
    public MetaBonusBuilder projectiles(int count) {
        projectiles = count;
        return this;
    }

    /** Setzt die Zahl zusätzlicher Kreiselmesser (ab 0) und gibt den Erbauer zurück. */
    public MetaBonusBuilder orbitals(int count) {
        orbitals = count;
        return this;
    }

    /**
     * Setzt die zusätzlichen Medkit-Plätze samt Medkits beim Start (ab 0) und gibt den Erbauer
     * zurück.
     */
    public MetaBonusBuilder kits(int count) {
        kits = count;
        return this;
    }

    /**
     * Setzt die Zahl der Level-Ups, die direkt zu Beginn gewählt werden (ab 0), und gibt den
     * Erbauer zurück.
     */
    public MetaBonusBuilder startLevel(int count) {
        startLevel = count;
        return this;
    }

    /** Setzt die Werkstattstufe der Waffe zu Beginn (ab 0) und gibt den Erbauer zurück. */
    public MetaBonusBuilder startWeaponLevel(int count) {
        startWeaponLevel = count;
        return this;
    }

    /** Setzt die Zahl seltener Upgrades zu Beginn (ab 0) und gibt den Erbauer zurück. */
    public MetaBonusBuilder startRare(int count) {
        startRare = count;
        return this;
    }

    /** Setzt den Faktor auf die Schwarmgrösse (1 = unverändert) und gibt den Erbauer zurück. */
    public MetaBonusBuilder hordes(double factor) {
        hordes = factor;
        return this;
    }

    /**
     * Setzt die Meisterschaftsstufe je Waffe und gibt den Erbauer zurück; Stufen ausserhalb 0 bis
     * {@value MetaBonus#MAX_MASTERY} klemmt der Konstruktor.
     */
    public MetaBonusBuilder mastery(Map<Weapon, Integer> levels) {
        mastery = levels;
        return this;
    }

    /**
     * Baut die Verstärkung über den kanonischen Konstruktor, mit den Komponenten in
     * Record-Reihenfolge.
     *
     * @return geprüfte Verstärkung
     * @throws IllegalArgumentException wenn ein Faktor nicht positiv oder ein Zuschlag negativ ist
     */
    public MetaBonus build() {
        return new MetaBonus(
                damage,
                attackSpeed,
                area,
                xpGain,
                pickup,
                crit,
                choices,
                health,
                armor,
                move,
                energy,
                cooldown,
                abilityDamage,
                critDamage,
                burn,
                projectiles,
                orbitals,
                kits,
                startLevel,
                startWeaponLevel,
                startRare,
                hordes,
                mastery);
    }
}
