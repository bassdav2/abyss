package ch.zhaw.abyss.domain;

import java.util.Map;

/**
 * Lehnt unplausible oder manipulierte Spielstände ab, bevor und während {@link GameRun} sie
 * wiederherstellt.
 *
 * <p>Die sechs Prüfungen sind gestuft: {@code GameRun.restore} ruft jede an der Stelle, an der ihre
 * Eingaben bereitstehen (rohe Werte, Stufe je Upgrade, Figur nach dem Neuberechnen, Raumgenerator),
 * und in dieser Folge. Jede lehnt mit ihrer eigenen Meldung ab.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link RunCheckpoint}.
 * Zustandslos.
 */
final class CheckpointValidator {
    /** Höchster Abzweig einer Route; an Wahlpositionen gibt es die Abzweige 0 und 1. */
    private static final int MAX_BRANCH = 1;

    /** Höchster Schrottbestand, den ein Spielstand nennen darf. */
    private static final int MAX_SALVAGE = 9999;

    /** Höchstes Level, das ein Spielstand nennen darf. */
    private static final int MAX_LEVEL = 999;

    /** Spielraum beim Vergleich von Leben und Energie mit ihren Höchstwerten (Rundung). */
    private static final double RESOURCE_TOLERANCE = 1e-6;

    private CheckpointValidator() {}

    /**
     * Prüft die rohen Werte eines Spielstands, bevor daraus ein Tauchgang entsteht: Klasse, Waffe
     * und Fähigkeit vorhanden, jede Zahl endlich und in ihrem Bereich.
     *
     * @param saved Spielstand; {@code null} wird abgelehnt
     * @throws IllegalArgumentException mit «Ungültiger Spielstand», wenn ein Wert fehlt oder
     *     ausserhalb seines Bereichs liegt
     */
    static void requirePlausibleValues(RunCheckpoint saved) {
        // Bitgenau (V7): eine Bedingungskette; die Folge der Operanden bleibt.
        if (saved == null
                || saved.diver() == null
                || saved.weapon() == null
                || saved.module() == null
                || saved.cycle() < 0
                || saved.pressure() < 0
                || saved.pressure() > RunSetup.MAX_PRESSURE
                || saved.depth() < 0
                || saved.depth() >= RoomGenerator.ROOM_COUNT
                || saved.branch() < 0
                || saved.branch() > MAX_BRANCH
                || saved.kills() < 0
                || saved.cores() < 0
                || saved.weaponLevel() < 0
                || saved.weaponLevel() > Weapon.MAX_LEVEL
                || !Double.isFinite(saved.health())
                || !Double.isFinite(saved.energy())
                || !Double.isFinite(saved.elapsed())
                || !Double.isFinite(saved.healthPenalty())
                || !Double.isFinite(saved.bonusHealth())
                || saved.healthPenalty() < 0
                || saved.bonusHealth() < 0
                || saved.elapsed() < 0
                || saved.salvage() < 0
                || saved.salvage() > MAX_SALVAGE
                || saved.repairKits() < 0
                || saved.rushStacks() < 0
                || saved.level() < 0
                || saved.level() > MAX_LEVEL
                || saved.pendingLevelUps() < 0
                || saved.pendingLevelUps() > saved.level()
                || !Double.isFinite(saved.xp())
                || saved.xp() < 0) throw new IllegalArgumentException("Ungültiger Spielstand");
    }

    /**
     * Prüft die gespeicherte Stufe eines Upgrades gegen seine Höchststufe.
     *
     * @param entry Upgrade mit gespeicherter Stufe
     * @param breaks gespeicherte Stufen von {@link Item#LIMIT_BREAK}; sie heben die Höchststufe
     * @throws IllegalArgumentException mit «Ungültige Upgradestufe», wenn das Upgrade fehlt oder
     *     die Stufe negativ oder zu hoch ist
     */
    static void requireValidStacks(Map.Entry<Item, Integer> entry, int breaks) {
        if (entry.getKey() == null
                || entry.getValue() < 0
                || entry.getValue() > Player.maxStacks(entry.getKey(), breaks))
            throw new IllegalArgumentException("Ungültige Upgradestufe");
    }

    /**
     * Prüft Leben, Energie und Medkits gegen die Höchstwerte der wiederhergestellten Figur.
     *
     * @param saved Spielstand
     * @param player Figur nach dem Neuberechnen ihrer Werte aus Upgrades, Waffenstufe, Lebensopfer
     *     und Talenten
     * @throws IllegalArgumentException mit «Ungültige Ressourcen», wenn das Leben nicht positiv,
     *     die Energie negativ oder ein Wert über seinem Höchstwert ist
     */
    static void requireResourcesWithinLimits(RunCheckpoint saved, Player player) {
        if (saved.health() <= 0
                || saved.health() > player.maxHealth + RESOURCE_TOLERANCE
                || saved.energy() < 0
                || saved.energy() > player.maxEnergy() + RESOURCE_TOLERANCE
                || saved.repairKits() > player.stats.maxRepairKits())
            throw new IllegalArgumentException("Ungültige Ressourcen");
    }

    /**
     * Prüft, ob die gespeicherte Raumposition den gespeicherten Abzweig anbietet.
     *
     * @param saved Spielstand
     * @param generator Raumgenerator für Seed, Durchlauf und Schwierigkeit des Spielstands
     * @throws IllegalArgumentException mit «Nicht erreichbarer Raum», wenn der Abzweig an dieser
     *     Raumposition nicht zur Wahl steht
     */
    static void requireReachableRoom(RunCheckpoint saved, RoomGenerator generator) {
        if (saved.branch() >= generator.choices(saved.depth()).size())
            throw new IllegalArgumentException("Nicht erreichbarer Raum");
    }

    /**
     * Prüft die Form der Route: ein Abzweig je Raum bis zur Raumposition, jeder 0 oder 1, der
     * letzte gleich dem gespeicherten Abzweig.
     *
     * @param saved Spielstand
     * @throws IllegalArgumentException mit «Ungültige Route», wenn Länge, ein Eintrag oder der
     *     letzte Abzweig nicht passt
     */
    static void requireConsistentRoute(RunCheckpoint saved) {
        if (saved.route().size() != saved.depth() + 1
                || saved.route().stream()
                        .anyMatch(branch -> branch == null || branch < 0 || branch > MAX_BRANCH)
                || saved.route().getLast() != saved.branch())
            throw new IllegalArgumentException("Ungültige Route");
    }

    /**
     * Prüft jeden Eintrag der Route, indem der Generator den Raum erzeugt; die Räume selbst werden
     * verworfen.
     *
     * <p>Bitgenau (V14): Die Schleife ist die einzige Prüfung der früheren Routeneinträge und
     * bleibt, obwohl ihr Ergebnis verworfen wird.
     *
     * @param saved Spielstand
     * @param generator Raumgenerator für Seed, Durchlauf und Schwierigkeit des Spielstands
     * @throws IllegalArgumentException mit «Ungültiger Raum» aus {@link RoomGenerator#room(int,
     *     int)}, wenn die Route an einer Raumposition ohne Wahl den Abzweig 1 nennt
     */
    static void requireExistingRooms(RunCheckpoint saved, RoomGenerator generator) {
        for (int depth = 0; depth < saved.route().size(); depth++)
            generator.room(depth, saved.route().get(depth));
    }
}
