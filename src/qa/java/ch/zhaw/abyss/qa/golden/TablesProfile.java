package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Supplier;

/**
 * Was ein Profil mit Freischaltungen in einen Tauchgang mitgibt, für die Solldatei der
 * Datentabellen: spielbare Klassen, Vorräte an Modulen und Waffen, Zugaben des Archivs, kaufbare
 * Einträge und die Bedingungen, unter denen sich die Skill-Bäume öffnen. Dazu die Wertegrenzen des
 * Profils. Diese Klasse ist die einzige Stelle der Tabellen-Ziele mit dem Positionskonstruktor des
 * Profils.
 *
 * <p>Verstärkungen aus der Laufbahn werden hier nie abgefragt: Die Laufbahnen dieser Tabelle
 * besitzen mehrere Knoten, und Summen über mehrere Knoten stehen bewusst in keinem Sollwert.
 */
final class TablesProfile {
    /** Stelle der Zähler eines Profils: Tauchgänge, Siege, bester Raum, bester Zyklus. */
    private static final int RUNS = 0, WINS = 1, BEST_ROOM = 2, BEST_CYCLE = 3;

    /** Stelle der Zähler eines Profils: Abschüsse, Datenkerne, höchste Druckstufe. */
    private static final int KILLS = 4, CORES = 5, MAX_PRESSURE = 6;

    /** Zahl der Zähler eines Profils. */
    private static final int COUNTERS = 7;

    /** Datenkerne des Profils mit Freischaltungen: reicht für die dritte Anzugverstärkung. */
    private static final int WEALTH = 15;

    /**
     * Gekaufte Einträge des Profils mit Freischaltungen, je Kategorie des Archivs mindestens einer.
     */
    private static final Set<String> UNLOCKS =
            Set.of(
                    Unlock.of(DiverClass.HARPOONER),
                    Unlock.of(Weapon.TORCH_LANCE),
                    Unlock.of(ActiveModule.ARC),
                    Unlock.of(Item.COMPASS),
                    "perk:hull1",
                    "perk:hull2",
                    "perk:kit",
                    "perk:scrap",
                    "cosmetic:suit:2");

    private final List<String> lines = new ArrayList<>();

    private TablesProfile() {}

    /**
     * @return Zeilen zum Profil mit Freischaltungen und zu den Wertegrenzen des Profils
     */
    static List<String> lines() {
        var table = new TablesProfile();
        table.lines.add(TablesText.section("profil mit freischaltungen"));
        table.ownership();
        table.treeGates();
        table.limits();
        return table.lines;
    }

    private static int[] counters(int index, int value) {
        int[] counters = new int[COUNTERS];
        counters[index] = value;
        return counters;
    }

    private static Profile profile(int[] counters, Set<String> unlocks, Career career) {
        return profile(counters, unlocks, career, Cosmetics.DEFAULT, Loadout.DEFAULT);
    }

    private static Profile profile(
            int[] counters, Set<String> unlocks, Career career, Cosmetics look, Loadout loadout) {
        return new Profile(
                counters[RUNS],
                counters[WINS],
                counters[BEST_ROOM],
                counters[BEST_CYCLE],
                counters[KILLS],
                counters[CORES],
                counters[MAX_PRESSURE],
                unlocks,
                Set.of(),
                Set.of(),
                look,
                loadout,
                Settings.DEFAULT,
                career);
    }

    /** Erster Knoten des Katalogs, der eine Waffe freischaltet. */
    private static SkillNode weaponNode() {
        for (SkillNode node : SkillNode.catalog()) if (node.weapon() != null) return node;
        throw new IllegalStateException("Kein Knoten schaltet eine Waffe frei");
    }

    private void ownership() {
        SkillNode weaponNode = weaponNode();
        Profile profile = profile(counters(CORES, WEALTH), UNLOCKS, Career.NEW.with(weaponNode));
        var divers = new StringJoiner(",");
        for (DiverClass diver : DiverClass.values())
            if (profile.owns(diver)) divers.add(diver.name());
        var modules = new StringJoiner(",");
        for (ActiveModule module : ActiveModule.values())
            if (profile.owns(module)) modules.add(module.name());
        var weapons = new StringJoiner(",");
        for (Weapon weapon : Weapon.values()) if (profile.owns(weapon)) weapons.add(weapon.name());
        lines.add("Profil klassen: " + divers + " aktive module: " + modules);
        lines.add(
                "Profil waffen: "
                        + weapons
                        + " davon aus der laufbahn: "
                        + weaponNode.weapon().name());
        pools(profile);
    }

    /** Vorräte und Zugaben, die das Profil in einen Tauchgang mitgibt, und was es kaufen kann. */
    private void pools(Profile profile) {
        var gained = new StringJoiner(",");
        Set<Item> fresh = Profile.fresh().itemPool();
        for (Item item : Item.values())
            if (profile.itemPool().contains(item) && !fresh.contains(item)) gained.add(item.name());
        lines.add("Profil zusaetzliche module im vorrat: " + gained);
        lines.add(
                "Profil waffenvorrat der Funkerin: "
                        + TablesText.names(sorted(profile.weaponPool(DiverClass.SPARK))));
        lines.add(
                "Profil zugaben: zusatzleben="
                        + profile.bonusHealth()
                        + " zusatzsets="
                        + profile.bonusKits()
                        + " startschrott="
                        + profile.startSalvage()
                        + " besitzt_anzugfarbe="
                        + TablesText.yesNo(profile.owns(Cosmetics.unlockId("suit", 2))));
        lines.add("Profil kaufbar mit " + WEALTH + " kernen: " + buyable(profile));
    }

    /** Waffen in der Reihenfolge der Aufzählung, nie in der Reihenfolge der Menge. */
    private static List<Weapon> sorted(Set<Weapon> weapons) {
        var sorted = new ArrayList<Weapon>();
        for (Weapon weapon : Weapon.values()) if (weapons.contains(weapon)) sorted.add(weapon);
        return sorted;
    }

    private static String buyable(Profile profile) {
        var text = new StringJoiner(",");
        for (Unlock unlock : Unlock.catalog()) if (profile.canBuy(unlock)) text.add(unlock.id());
        return TablesText.orNothing(text.toString());
    }

    /**
     * Wann sich die Bäume öffnen: knapp unter und auf der Schwelle des Arsenals, ohne und mit Sieg.
     */
    private void treeGates() {
        var depth = SkillTree.DEPTH.nodes();
        for (int owned : new int[] {SkillTree.ARSENAL_GATE - 1, SkillTree.ARSENAL_GATE}) {
            var ids = new HashSet<String>();
            for (SkillNode node : depth.subList(0, owned)) ids.add(node.id());
            var career = new Career(0, Map.of(), Map.of(), ids);
            for (int wins = 0; wins <= 1; wins++) {
                Profile profile = profile(counters(WINS, wins), UNLOCKS, career);
                var open = new StringJoiner(",");
                for (SkillTree tree : SkillTree.values())
                    if (tree.open(profile)) open.add(tree.name());
                lines.add(
                        "Profil knoten_im_tiefenbaum="
                                + owned
                                + " siege="
                                + wins
                                + ": offen="
                                + open);
            }
        }
    }

    private void check(String label, Supplier<Object> construction) {
        lines.add(
                "Profil "
                        + label
                        + ": "
                        + TablesText.guarded(
                                () -> {
                                    construction.get();
                                    return "angenommen";
                                }));
    }

    private void limits() {
        String[] labels = {
            "tauchgaenge",
            "siege",
            "bester_raum",
            "bester_zyklus",
            "abschuesse",
            "kerne",
            "druckstufe"
        };
        for (int index = 0; index < COUNTERS; index++) {
            int counter = index;
            check(
                    labels[index] + "=-1",
                    () -> profile(counters(counter, -1), Set.of(), Career.NEW));
        }
        int rooms = RoomGenerator.ROOM_COUNT, pressure = RunSetup.MAX_PRESSURE;
        check("bester_raum=" + rooms, () -> profile(counters(BEST_ROOM, rooms), Set.of(), null));
        check(
                "bester_raum=" + (rooms + 1),
                () -> profile(counters(BEST_ROOM, rooms + 1), Set.of(), null));
        check(
                "druckstufe=" + pressure,
                () -> profile(counters(MAX_PRESSURE, pressure), Set.of(), null));
        check(
                "druckstufe=" + (pressure + 1),
                () -> profile(counters(MAX_PRESSURE, pressure + 1), Set.of(), null));
        int[] zero = new int[COUNTERS];
        check("ohne aussehen", () -> profile(zero, Set.of(), null, null, Loadout.DEFAULT));
        check("ohne vorbereitung", () -> profile(zero, Set.of(), null, Cosmetics.DEFAULT, null));
        lines.add("Profil ohne laufbahn: rang=" + profile(zero, Set.of(), null).career().rank());
    }
}
