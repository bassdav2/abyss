package ch.zhaw.abyss.domain;

/**
 * Ausstattung der Figur: Klasse, Fähigkeit, Waffe, Upgrades mit Stufen, Waffenstufe, Lebensopfer
 * und die daraus berechneten Kampfwerte.
 *
 * <p>Muster: Information Expert (Ausstattung der Figur), Mitspieler {@link Player}, {@link
 * StatSheet}.
 */
final class Build {
    /** Zusätzliches Grundleben im Entdeckermodus. */
    private static final int EXPLORER_BONUS_HEALTH = 50;

    /** Dauerhafte Boni aus den Talenten. */
    final MetaBonus meta;

    /** Klasse der Figur; fest für den Tauchgang. */
    final DiverClass diver;

    /** Aktuelle Waffe; eine Waffe aus der Beute ersetzt sie mitten im Tauchgang. */
    Weapon weapon;

    /** Gewählte Fähigkeit; fest für den Tauchgang. */
    final ActiveModule module;

    /** {@code true} im Entdeckermodus mit mehr Leben und mehr Schaden. */
    final boolean explorer;

    /** Zusätzliches Grundleben aus Vorbereitung und Entdeckermodus. */
    final double bonusHealth;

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
}
