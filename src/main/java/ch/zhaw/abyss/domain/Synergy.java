package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Katalog der neun Synergien: Paare von Upgrades, die zusammen einen zusätzlichen Bonus
 * freischalten. Hier stehen nur Bedingung und Text; die Werte rechnet {@code
 * StatAdjustments#applySynergies}.
 *
 * <p>Datentabelle: eine Zeile je Synergie aus Anzeigename, zwei Upgrades ({@link Item}) und
 * Bonustext.
 *
 * <p>Die Reihenfolge der Konstanten bestimmt die Folge der Synergie-Meldungen und der
 * Bonusanwendung und ändert sich nie.
 */
public enum Synergy {
    /** Brand und Angriffstempo. */
    FIRESTORM("Feuersturm", Item.IGNITER, Item.OVERCLOCK, "Brand wirkt 50 % stärker."),
    /** Kälte und Kettenblitz. */
    PERMAFROST("Permafrost", Item.CRYO_COIL, Item.ARC_COIL, "+15 % Kältechance."),
    /** Kritische Chance und kritischer Schaden. */
    MARKSMAN("Scharfschütze", Item.LENS, Item.CRIT_DAMAGE, "+8 % Krit-Chance."),
    /** Panzerung und Schild. */
    FORTRESS("Festung", Item.PLATING, Item.SHIELD_CELL, "+20 Schild."),
    /** Lebensraub und Heilung pro Abschuss. */
    BLOODLINE("Blutkreislauf", Item.NANITES, Item.RECOVERY, "+3 % Lebensraub."),
    /** Energie speichern und zurückgewinnen. */
    POWER_LOOP(
            "Energiekreislauf",
            Item.CAPACITOR,
            Item.SIPHON,
            "+20 Energie und +2 Energie pro Sekunde."),
    /** Tempo und Abklingzeiten. */
    SLIPSTREAM("Sturmläufer", Item.THRUSTER, Item.COOLANT, "−10 % Abklingzeiten, +5 % Tempo."),
    /** Schrott und Vorräte. */
    SCRAPPER("Schrotthändler", Item.MAGNET, Item.TOOLBELT, "+20 % Schrott und +1 Medkit-Platz."),
    /** Rückstoss und Schlagkraft. */
    HEAVYWEIGHT("Schwergewicht", Item.BALLAST, Item.SERVO, "+10 % Schaden.");

    private final String title;
    private final Item first, second;
    private final String effect;

    /**
     * @param title Anzeigename
     * @param first erstes beteiligtes Upgrade
     * @param second zweites beteiligtes Upgrade
     * @param effect Bonus in einem Satz
     */
    Synergy(String title, Item first, Item second, String effect) {
        this.title = title;
        this.first = first;
        this.second = second;
        this.effect = effect;
    }

    /** Anzeigename. */
    public String title() {
        return title;
    }

    /** Erstes beteiligtes Upgrade. */
    public Item first() {
        return first;
    }

    /** Zweites beteiligtes Upgrade. */
    public Item second() {
        return second;
    }

    /** Bonus in einem Satz; die Zahlen wiederholen die Werte in {@code StatAdjustments}. */
    public String effect() {
        return effect;
    }

    /**
     * Meldet, ob beide Upgrades der Synergie installiert sind.
     *
     * @param items installierte Upgrades mit Stufen
     * @return {@code true}, wenn beide Upgrades installiert sind
     */
    public boolean active(Map<Item, Integer> items) {
        return items.getOrDefault(first, 0) > 0 && items.getOrDefault(second, 0) > 0;
    }

    /**
     * Liefert alle aktiven Synergien in Katalogreihenfolge.
     *
     * @param items installierte Upgrades mit Stufen
     * @return alle aktiven Synergien in Katalogreihenfolge, unveränderlich
     */
    public static List<Synergy> activeIn(Map<Item, Integer> items) {
        var result = new ArrayList<Synergy>();
        for (var synergy : values()) if (synergy.active(items)) result.add(synergy);
        return List.copyOf(result);
    }

    /**
     * Synergien, die ein zusätzliches Upgrade neu vervollständigen würde.
     *
     * @param items installierte Upgrades mit Stufen
     * @param candidate angebotenes Upgrade
     * @return neu entstehende Synergien in Katalogreihenfolge, unveränderlich
     */
    public static List<Synergy> completedBy(Map<Item, Integer> items, Item candidate) {
        var result = new ArrayList<Synergy>();
        for (var synergy : values())
            if (!synergy.active(items)
                    && (synergy.first == candidate && items.getOrDefault(synergy.second, 0) > 0
                            || synergy.second == candidate
                                    && items.getOrDefault(synergy.first, 0) > 0))
                result.add(synergy);
        return List.copyOf(result);
    }
}
