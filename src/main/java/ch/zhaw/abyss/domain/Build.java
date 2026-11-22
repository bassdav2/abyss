package ch.zhaw.abyss.domain;

import java.util.EnumMap;
import java.util.Map;

/**
 * Ausstattung der Figur: Klasse, Fähigkeit, Waffe, Upgrades mit Stufen, Waffenstufe, Lebensopfer
 * und die daraus berechneten Kampfwerte.
 *
 * <p>Lesen und Schreiben sind durch die Sichtbarkeit getrennt: Oberfläche, Anwendung und Tests
 * sehen nur die öffentlichen Abfragen. Felder und Übergänge sind paketintern; die Mitarbeiter der
 * Domäne lesen und schreiben sie direkt. Je Figur ein Exemplar, das nie ersetzt wird.
 *
 * <p>Nicht zuständig für das Kappen von Leben, Energie, Schild und Medkits nach einer Änderung der
 * Ausstattung; das führt {@link Player#recompute()} aus, weil es mehrere Zustandsteile betrifft.
 *
 * <p>Muster: Information Expert (Ausstattung der Figur), Mitspieler {@link Player}, {@link
 * StatSheet}.
 */
public final class Build {
    /** Zusätzliches Grundleben im Entdeckermodus, in Leben. */
    private static final int EXPLORER_BONUS_HEALTH = 50;

    /** Zusätzliche Höchststufen je Grenzbrecher für Upgrades der Seltenheit Standard und Selten. */
    private static final int STACKS_PER_LIMIT_BREAK = 2;

    /**
     * Schadensfaktor im Entdeckermodus ({@value}); gilt für die Anzeige über {@link
     * Player#attackDamage()} und für jeden Treffer in {@link DamageFactors}.
     */
    static final double EXPLORER_DAMAGE_FACTOR = 1.2;

    /** Dauerhafte Boni aus den Talenten; fest für den Tauchgang. */
    final MetaBonus meta;

    /** Klasse der Figur; fest für den Tauchgang. */
    final DiverClass diver;

    /** Aktuelle Waffe; eine Waffe aus der Beute ersetzt sie mitten im Tauchgang. */
    Weapon weapon;

    /** Gewählte Fähigkeit; fest für den Tauchgang. */
    final ActiveModule module;

    /** {@code true} im Entdeckermodus mit mehr Leben und mehr Schaden. */
    final boolean explorer;

    /** Zusätzliches Grundleben aus Vorbereitung und Entdeckermodus, in Leben. */
    final double bonusHealth;

    /**
     * Eingebaute Upgrades mit ihrer Stufe, in fester Enum-Reihenfolge. Die Domäne liest dieses
     * Feld, nie die ungeordnete Kopie aus {@link #items()}.
     */
    final EnumMap<Item, Integer> items = new EnumMap<>(Item.class);

    /** Waffenstufe aus der Werkstatt, ab 0. */
    int weaponLevel;

    /** Abzug vom Grundleben durch Opfer am Schrein, in Leben. */
    double healthPenalty;

    /**
     * Abgeleitete Kampfwerte; {@link #recompute()} ersetzt das Objekt. Bitgenau (V3): Jede Stelle
     * liest das Feld im Moment der Verwendung; der Wert wird nie gemerkt oder gereicht.
     */
    StatSheet stats;

    /**
     * Legt die Ausstattung zum Start des Tauchgangs fest.
     *
     * @param diver Klasse
     * @param weapon Startwaffe
     * @param module Fähigkeit
     * @param explorer {@code true} im Entdeckermodus
     * @param bonus zusätzliches Grundleben aus der Vorbereitung
     * @param meta dauerhafte Boni aus den Talenten
     */
    Build(
            DiverClass diver,
            Weapon weapon,
            ActiveModule module,
            boolean explorer,
            double bonus,
            MetaBonus meta) {
        this.meta = meta;
        this.diver = diver;
        this.weapon = weapon;
        this.module = module;
        this.explorer = explorer;
        this.bonusHealth = bonus + (explorer ? EXPLORER_BONUS_HEALTH : 0);
    }

    /**
     * Berechnet die Kampfwerte aus der Ausstattung neu und ersetzt {@link #stats} durch ein neues
     * Objekt. Gerufen nur von {@link Player#recompute()}, das danach die Vorräte kappt.
     */
    void recompute() {
        stats =
                StatSheet.compute(
                        diver, weapon, weaponLevel, items, bonusHealth - healthPenalty, meta);
    }

    /**
     * Zählt eine weitere Stufe eines Upgrades; die Kampfwerte rechnet erst {@link
     * Player#recompute()} neu.
     *
     * @param item Upgrade
     * @throws IllegalStateException wenn das Upgrade schon auf Höchststufe ist
     */
    void addStack(Item item) {
        int current = stacks(item);
        if (current >= maxStacks(item))
            throw new IllegalStateException("Upgrade bereits auf Höchststufe");
        items.put(item, current + 1);
    }

    /**
     * Ersetzt die Upgrades durch die gespeicherten und setzt Waffenstufe und Lebensopfer. Lehnt
     * eine ungültige Stufe ab, bevor das Upgrade eingesetzt wird; Stufe 0 wird nicht eingesetzt.
     * Die Kampfwerte rechnet erst {@link Player#recompute()} neu.
     *
     * @param saved Spielstand
     * @throws IllegalArgumentException bei einer ungültigen Stufe eines Upgrades
     */
    void restore(RunCheckpoint saved) {
        items.clear();
        int breaks = saved.items().getOrDefault(Item.LIMIT_BREAK, 0);
        for (var entry : saved.items().entrySet()) {
            CheckpointValidator.requireValidStacks(entry, breaks);
            if (entry.getValue() > 0) items.put(entry.getKey(), entry.getValue());
        }
        weaponLevel = saved.weaponLevel();
        healthPenalty = saved.healthPenalty();
    }

    /**
     * Liefert die Höchststufe eines Upgrades bei einer gegebenen Zahl Grenzbrecher; {@link GameRun}
     * prüft damit gespeicherte Stände.
     *
     * @param item Upgrade
     * @param breaks eingebaute Grenzbrecher
     * @return erlaubte Höchststufe
     */
    static int maxStacks(Item item, int breaks) {
        boolean breakable = item.rarity() == Rarity.COMMON || item.rarity() == Rarity.RARE;
        return item.maxStacks() + (breakable ? STACKS_PER_LIMIT_BREAK * breaks : 0);
    }

    /**
     * Liefert den Schaden eines Kombinationsschlags ohne Kritik, mit Schadenswert und
     * Entdeckerfaktor.
     *
     * @param comboStep Index des Kombinationsschlags, ab 0; läuft über die Länge der Kombination um
     * @return Schaden in Leben
     */
    double attackDamage(int comboStep) {
        var next = weapon.combo().get(comboStep % weapon.combo().size());
        return next.damage() * stats.damage() * (explorer ? EXPLORER_DAMAGE_FACTOR : 1);
    }

    /** Liefert die Klasse der Figur; fest für den Tauchgang. */
    public DiverClass diver() {
        return diver;
    }

    /** Liefert die aktuelle Waffe. */
    public Weapon weapon() {
        return weapon;
    }

    /** Liefert die Waffenstufe aus der Werkstatt, ab 0. */
    public int weaponLevel() {
        return weaponLevel;
    }

    /** Liefert die gewählte Fähigkeit; fest für den Tauchgang. */
    public ActiveModule module() {
        return module;
    }

    /** Sagt, ob der Tauchgang im Entdeckermodus läuft. */
    public boolean explorer() {
        return explorer;
    }

    /** Liefert die aktuellen Kampfwerte; jede Änderung der Ausstattung ersetzt das Objekt. */
    public StatSheet stats() {
        return stats;
    }

    /**
     * Liefert eine unveränderliche Kopie der eingebauten Upgrades mit ihrer Stufe. Ihre Reihenfolge
     * ist nicht festgelegt; die Domäne liest stattdessen das Feld {@link #items}.
     */
    public Map<Item, Integer> items() {
        return Map.copyOf(items);
    }

    /**
     * Liefert die eingebaute Stufe eines Upgrades.
     *
     * @param item Upgrade
     * @return Stufe, 0 wenn nicht eingebaut
     */
    public int stacks(Item item) {
        return items.getOrDefault(item, 0);
    }

    /**
     * Liefert die Höchststufe eines Upgrades in diesem Tauchgang; Grenzbrecher heben sie für die
     * Seltenheiten Standard und Selten.
     *
     * @param item Upgrade
     * @return erlaubte Höchststufe
     */
    public int maxStacks(Item item) {
        return maxStacks(item, stacks(Item.LIMIT_BREAK));
    }

    /**
     * Liefert die volle Abklingzeit der Fähigkeit nach den Upgrades.
     *
     * @return volle Abklingzeit in Sekunden
     */
    public double abilityCooldownTotal() {
        return module.cooldown() * stats.cooldown() * stats.moduleCooldown();
    }

    /**
     * Liefert die Reichweite des ersten Kombinationsschlags mit dem Reichweitenwert.
     *
     * @return Reichweite in Welteinheiten
     */
    public double attackReach() {
        return weapon.combo().getFirst().reach() * stats.reach();
    }
}
