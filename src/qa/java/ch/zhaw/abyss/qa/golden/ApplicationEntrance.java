package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Bauplan einer Raum-Sicherung für konstruierte Ergebnisse. Die Golden-Läufe der Anwendungsschicht
 * legen damit einen Tauchgang an einen bestimmten Raumeingang, mit bestimmter Ausrüstung und
 * bestimmten Zählerständen, ohne ihn bis dorthin zu spielen. Der Controller setzt die Sicherung wie
 * einen echten Spielstand fort.
 *
 * <p>Die Vorgaben sind die einer frischen Mechanikerin am Raumeingang: Startwaffe und Startmodul
 * der Klasse, keine Module, keine Vorräte, alle Zähler null. Der Weg führt über den Hauptgang
 * (Abzweig 0) bis zum gewählten Raum.
 */
public final class ApplicationEntrance {
    /** Integrität der Vorgabe: liegt unter der Höchstintegrität jeder Klasse mit jeder Last. */
    private static final double DEFAULT_HEALTH = 50;

    /** Abzweig des Hauptgangs. */
    private static final int MAIN_BRANCH = 0;

    /** Stand aller Vorräte, Zähler und Zeiten, die der Bauplan nicht setzt. */
    private static final int NONE = 0;

    /** Entdeckermodus der Vorgabe: aus. */
    private static final boolean NOT_EXPLORER = false;

    /** Notfallkapsel der Vorgabe: noch nicht verbraucht. */
    private static final boolean REVIVE_UNUSED = false;

    private final long seed;
    private final int depth;
    private int cycle;
    private int pressure;
    private int branch = MAIN_BRANCH;
    private DiverClass diver = DiverClass.MECHANIC;
    private Weapon weapon = DiverClass.MECHANIC.weapon();
    private ActiveModule module = DiverClass.MECHANIC.module();
    private int weaponLevel;
    private double health = DEFAULT_HEALTH;
    private int salvage;
    private int kills;
    private int cores;
    private int level;
    private final Map<Item, Integer> items = new EnumMap<>(Item.class);

    private ApplicationEntrance(long seed, int depth) {
        this.seed = seed;
        this.depth = depth;
    }

    /**
     * @param seed Startwert der Route
     * @param depth Raumposition ab 0
     * @return Bauplan mit den Vorgaben einer frischen Mechanikerin
     */
    public static ApplicationEntrance at(long seed, int depth) {
        return new ApplicationEntrance(seed, depth);
    }

    /**
     * @param value Zyklus ab 0
     * @return dieser Bauplan
     */
    public ApplicationEntrance cycle(int value) {
        cycle = value;
        return this;
    }

    /**
     * @param value Druckstufe
     * @return dieser Bauplan
     */
    public ApplicationEntrance pressure(int value) {
        pressure = value;
        return this;
    }

    /**
     * @param value Abzweig des Raums selbst; der Weg davor bleibt im Hauptgang
     * @return dieser Bauplan
     */
    public ApplicationEntrance branch(int value) {
        branch = value;
        return this;
    }

    /**
     * Setzt die Klasse samt ihrer Startwaffe und ihrem Startmodul.
     *
     * @param value Klasse
     * @return dieser Bauplan
     */
    public ApplicationEntrance diver(DiverClass value) {
        diver = value;
        weapon = value.weapon();
        module = value.module();
        return this;
    }

    /**
     * @param value Werkstattstufe der Waffe
     * @return dieser Bauplan
     */
    public ApplicationEntrance weaponLevel(int value) {
        weaponLevel = value;
        return this;
    }

    /**
     * @param value Integrität am Raumeingang
     * @return dieser Bauplan
     */
    public ApplicationEntrance health(double value) {
        health = value;
        return this;
    }

    /**
     * @param value Schrott
     * @return dieser Bauplan
     */
    public ApplicationEntrance salvage(int value) {
        salvage = value;
        return this;
    }

    /**
     * @param value bisherige Abschüsse
     * @return dieser Bauplan
     */
    public ApplicationEntrance kills(int value) {
        kills = value;
        return this;
    }

    /**
     * @param value im Tauchgang gesammelte Datenkerne
     * @return dieser Bauplan
     */
    public ApplicationEntrance cores(int value) {
        cores = value;
        return this;
    }

    /**
     * @param value Überladungsstufe; eine hohe Stufe hält Levelaufstiege aus einem Raum heraus
     * @return dieser Bauplan
     */
    public ApplicationEntrance level(int value) {
        level = value;
        return this;
    }

    /**
     * Fügt ein Modul hinzu oder ersetzt seine Stufe.
     *
     * @param item Modul
     * @param stacks Stufe
     * @return dieser Bauplan
     */
    public ApplicationEntrance item(Item item, int stacks) {
        items.put(item, stacks);
        return this;
    }

    /**
     * Fügt mehrere Module hinzu oder ersetzt ihre Stufen.
     *
     * @param build Module mit Stufen
     * @return dieser Bauplan
     */
    public ApplicationEntrance items(Map<Item, Integer> build) {
        items.putAll(build);
        return this;
    }

    /**
     * @return Raum-Sicherung nach diesem Bauplan
     */
    public RunCheckpoint build() {
        List<Integer> route = new ArrayList<>();
        for (int room = 0; room < depth; room++) route.add(MAIN_BRANCH);
        route.add(branch);
        return new RunCheckpoint(
                seed,
                cycle,
                pressure,
                depth,
                branch,
                diver,
                weapon,
                weaponLevel,
                module,
                NOT_EXPLORER,
                health,
                NONE,
                salvage,
                NONE,
                items,
                kills,
                NONE,
                route,
                cores,
                REVIVE_UNUSED,
                NONE,
                NONE,
                NONE,
                level,
                NONE,
                NONE);
    }
}
