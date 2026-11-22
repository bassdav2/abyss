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

    /**
     * Setzt den Faktor auf Werkzeugschaden.
     *
     * @param factor Faktor auf Werkzeugschaden (1 = unverändert)
     * @return dieser Erbauer
     */
    public MetaBonusBuilder damage(double factor) {
        damage = factor;
        return this;
    }

    /**
     * Setzt den Faktor auf das Angriffstempo.
     *
     * @param factor Faktor auf das Angriffstempo (1 = unverändert)
     * @return dieser Erbauer
     */
    public MetaBonusBuilder attackSpeed(double factor) {
        attackSpeed = factor;
        return this;
    }

    /**
     * Setzt den Faktor auf den Wirkungsbereich.
     *
     * @param factor Faktor auf den Wirkungsbereich von Schlägen und Explosionen (1 = unverändert)
     * @return dieser Erbauer
     */
    public MetaBonusBuilder area(double factor) {
        area = factor;
        return this;
    }

    /**
     * Setzt den Faktor auf gesammelte XP.
     *
     * @param factor Faktor auf gesammelte XP (1 = unverändert)
     * @return dieser Erbauer
     */
    public MetaBonusBuilder xpGain(double factor) {
        xpGain = factor;
        return this;
    }

    /**
     * Setzt den Faktor auf den Sammelradius.
     *
     * @param factor Faktor auf den Sammelradius (1 = unverändert)
     * @return dieser Erbauer
     */
    public MetaBonusBuilder pickup(double factor) {
        pickup = factor;
        return this;
    }

    /**
     * Setzt die zusätzliche kritische Trefferchance.
     *
     * @param bonus zusätzliche kritische Trefferchance als Anteil, ab 0
     * @return dieser Erbauer
     */
    public MetaBonusBuilder crit(double bonus) {
        crit = bonus;
        return this;
    }

    /**
     * Setzt die zusätzlichen Karten je Level-Up.
     *
     * @param count zusätzliche Karten bei jedem Level-Up, ab 0
     * @return dieser Erbauer
     */
    public MetaBonusBuilder choices(int count) {
        choices = count;
        return this;
    }

    /**
     * Setzt das zusätzliche maximale Leben.
     *
     * @param bonus zusätzliches maximales Leben in Lebenspunkten, ab 0
     * @return dieser Erbauer
     */
    public MetaBonusBuilder health(double bonus) {
        health = bonus;
        return this;
    }

    /**
     * Setzt den Faktor auf erlittenen Schaden.
     *
     * @param factor Faktor auf erlittenen Schaden (1 = unverändert, kleiner ist besser)
     * @return dieser Erbauer
     */
    public MetaBonusBuilder armor(double factor) {
        armor = factor;
        return this;
    }

    /**
     * Setzt den Faktor auf das Lauftempo.
     *
     * @param factor Faktor auf das Lauftempo (1 = unverändert)
     * @return dieser Erbauer
     */
    public MetaBonusBuilder move(double factor) {
        move = factor;
        return this;
    }

    /**
     * Setzt die zusätzliche maximale Energie.
     *
     * @param bonus zusätzliche maximale Energie, ab 0
     * @return dieser Erbauer
     */
    public MetaBonusBuilder energy(double bonus) {
        energy = bonus;
        return this;
    }

    /**
     * Setzt den Faktor auf Abklingzeiten.
     *
     * @param factor Faktor auf Abklingzeiten (1 = unverändert, kleiner ist besser)
     * @return dieser Erbauer
     */
    public MetaBonusBuilder cooldown(double factor) {
        cooldown = factor;
        return this;
    }

    /**
     * Setzt den Faktor auf Fähigkeits- und Explosionsschaden.
     *
     * @param factor Faktor auf Fähigkeits- und Explosionsschaden (1 = unverändert)
     * @return dieser Erbauer
     */
    public MetaBonusBuilder abilityDamage(double factor) {
        abilityDamage = factor;
        return this;
    }

    /**
     * Setzt den zusätzlichen kritischen Schaden.
     *
     * @param bonus zusätzlicher kritischer Schaden als Anteil, ab 0
     * @return dieser Erbauer
     */
    public MetaBonusBuilder critDamage(double bonus) {
        critDamage = bonus;
        return this;
    }

    /**
     * Setzt die zusätzliche Brandchance.
     *
     * @param bonus zusätzliche Brandchance als Anteil, ab 0
     * @return dieser Erbauer
     */
    public MetaBonusBuilder burn(double bonus) {
        burn = bonus;
        return this;
    }

    /**
     * Setzt die Zahl zusätzlicher Geschosse.
     *
     * @param count zusätzliche Geschosse, ab 0
     * @return dieser Erbauer
     */
    public MetaBonusBuilder projectiles(int count) {
        projectiles = count;
        return this;
    }

    /**
     * Setzt die Zahl zusätzlicher Kreiselmesser.
     *
     * @param count zusätzliche Kreiselmesser, ab 0
     * @return dieser Erbauer
     */
    public MetaBonusBuilder orbitals(int count) {
        orbitals = count;
        return this;
    }

    /**
     * Setzt die zusätzlichen Medkit-Plätze samt Medkits beim Start.
     *
     * @param count zusätzliche Medkit-Plätze und Medkits beim Start, ab 0
     * @return dieser Erbauer
     */
    public MetaBonusBuilder kits(int count) {
        kits = count;
        return this;
    }

    /**
     * Setzt die Zahl der Level-Ups zu Beginn.
     *
     * @param count Level-Ups, die direkt zu Beginn gewählt werden, ab 0
     * @return dieser Erbauer
     */
    public MetaBonusBuilder startLevel(int count) {
        startLevel = count;
        return this;
    }

    /**
     * Setzt die Werkstattstufe der Waffe zu Beginn.
     *
     * @param count Werkstattstufe der Waffe zu Beginn, ab 0
     * @return dieser Erbauer
     */
    public MetaBonusBuilder startWeaponLevel(int count) {
        startWeaponLevel = count;
        return this;
    }

    /**
     * Setzt die Zahl seltener Upgrades zu Beginn.
     *
     * @param count Anzahl seltener Upgrades zu Beginn, ab 0
     * @return dieser Erbauer
     */
    public MetaBonusBuilder startRare(int count) {
        startRare = count;
        return this;
    }

    /**
     * Setzt den Faktor auf die Grösse der Schwärme.
     *
     * @param factor Faktor auf die Grösse der Schwärme (1 = unverändert)
     * @return dieser Erbauer
     */
    public MetaBonusBuilder hordes(double factor) {
        hordes = factor;
        return this;
    }

    /**
     * Setzt die Meisterschaftsstufen je Waffe.
     *
     * @param levels Meisterschaftsstufe je Waffe; Stufen ausserhalb 0 bis {@value
     *     MetaBonus#MAX_MASTERY} klemmt der Konstruktor
     * @return dieser Erbauer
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
