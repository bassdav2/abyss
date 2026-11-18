package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.StatSheet;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.CampaignGolden.Scenario;
import ch.zhaw.abyss.qa.golden.CampaignGolden.Start;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Referenzläufe ab einem festen Raumeingang. Der Testspieler wählt Module nach einer festen
 * Rangfolge und stirbt tief im Endgame; manches Verhalten erreicht er deshalb aus eigener Kraft
 * selten oder nie. Diese Läufe beginnen mit einer vorgegebenen Raum-Sicherung, wie beim Fortsetzen
 * eines gespeicherten Tauchgangs, und stellen die Figur genau dorthin:
 *
 * <ul>
 *   <li><b>Entfesselungen:</b> je Entfesselung ein Lauf, in dem das Rezept gerade erfüllt ist
 *       (Grundmodul ausgereizt, Partnermodul einmal installiert). Der erste Levelaufstieg bietet
 *       die Entfesselung an, der Testspieler nimmt sie, und sie wirkt den ganzen Tauchgang lang.
 *   <li><b>Leerer Vorrat:</b> kein Modul und keine Waffe im Vorrat, der Grenzbrecher kurz vor der
 *       Höchststufe: Levelaufstiege bieten erst den Grenzbrecher, dann nur noch den
 *       Überladungskern.
 *   <li><b>Dauerlauf:</b> eine schwache Figur mit riesiger Integrität hält auf der Brücke des
 *       zweiten Zyklus so lange durch, bis die Wächterin in Raserei verfällt.
 *   <li><b>Schwarmflut:</b> eine Flutwelle im zweiten Zyklus gegen eine Figur, die selten, aber
 *       raumweit zuschlägt: Der Schwarm füllt den Raum bis zur Obergrenze, eine Nova räumt ihn in
 *       einem Schritt ab, und der Nachschub stösst an seine Grenze je Schritt.
 *   <li><b>Abgrund:</b> Raumeingänge weit jenseits des Mehrzyklenlaufs, an denen alle Deckel der
 *       Eskalation und der Zyklusformeln greifen.
 * </ul>
 */
final class CampaignGoldenEntrances {
    /** Erster Startwert der Entfesselungsläufe; jede zählt ihre Ordnungszahl dazu. */
    private static final long EVOLUTION_SEED = 82_003;

    /** Startwert des Laufs ohne Vorrat. */
    private static final long EXHAUSTED_SEED = 85_009;

    /** Stufen des Grenzbrechers, die im Lauf ohne Vorrat bis zur Höchststufe noch fehlen. */
    private static final int OPEN_LIMIT_BREAKS = 2;

    /** Startwert des Dauerlaufs auf der Brücke. */
    private static final long ENDURANCE_SEED = 95_003;

    /** Zyklus des Dauerlaufs: der zweite, in dem die Prismenkaiserin die Brücke hält. */
    private static final int ENDURANCE_CYCLE = 1;

    /** Raumnummer der Brücke. */
    private static final int BRIDGE = 23;

    /** Simulierte Sekunden des Dauerlaufs: länger, als die Wächterin bis zur Raserei braucht. */
    private static final double ENDURANCE_SECONDS = 300;

    /** Startwert der Schwarmflut; mit ihm ist Raum 6 des zweiten Zyklus eine Flutwelle. */
    private static final long FLOOD_SEED = 97_001;

    /** Zyklus der Schwarmflut. */
    private static final int FLOOD_CYCLE = 1;

    /** Raumnummer der Schwarmflut. */
    private static final int FLOOD_ROOM = 6;

    /** Simulierte Sekunden der Schwarmflut. */
    private static final double FLOOD_SECONDS = 40;

    /** Stufen des Grenzbrechers in der Schwarmflut: Sie heben den Wirkungsbereich an den Deckel. */
    private static final int FLOOD_LIMIT_BREAKS = 4;

    /** Zusätzliche Höchststufe eines Moduls je Stufe des Grenzbrechers. */
    private static final int STACKS_PER_LIMIT_BREAK = 2;

    /** Startwert der Szenen im Abgrund. */
    private static final long ABYSS_SEED = 97_001;

    /**
     * Zyklen der Szenen im Abgrund: der fünfte (jenseits aller Deckel der Eskalation) und der
     * letzte, den ein Tauchgang erreichen kann (jenseits der Deckel für Leben und Schaden).
     */
    private static final int[] ABYSS_CYCLES = {4, 99};

    /** Simulierte Sekunden einer Szene im Abgrund. */
    private static final double ABYSS_SECONDS = 20;

    /** Bonusintegrität, mit der eine Figur jede Szene übersteht. */
    private static final double ENDLESS_HEALTH = 1e9;

    /** Reparatursets an einem festen Raumeingang. */
    private static final int ENTRANCE_KITS = 1;

    private CampaignGoldenEntrances() {}

    /**
     * @return alle Läufe ab festem Raumeingang in der Reihenfolge der Solldatei
     */
    static List<Scenario> all() {
        var runs = new ArrayList<Scenario>();
        evolutions(runs);
        runs.add(exhausted());
        runs.add(endurance());
        runs.add(flood());
        abyss(runs);
        return runs;
    }

    private static void evolutions(List<Scenario> runs) {
        var divers = DiverClass.values();
        for (Item evolution : Item.evolutions()) {
            var diver = divers[evolution.ordinal() % divers.length];
            var items = new EnumMap<Item, Integer>(Item.class);
            items.put(evolution.base(), evolution.base().maxStacks());
            items.put(evolution.partner(), 1);
            var checkpoint = entrance(EVOLUTION_SEED + evolution.ordinal(), 0, 0, diver, items, 0);
            runs.add(
                    new Scenario(
                            "entfesselung-" + evolution.name(),
                            "Fester Raumeingang, Rezept der Entfesselung erfüllt",
                            restored(checkpoint, everyItem(), everyWeapon()),
                            Replay.Options.standard(),
                            Set.of()));
        }
    }

    private static Scenario exhausted() {
        var items = new EnumMap<Item, Integer>(Item.class);
        items.put(Item.LIMIT_BREAK, Item.LIMIT_BREAK.maxStacks() - OPEN_LIMIT_BREAKS);
        var checkpoint = entrance(EXHAUSTED_SEED, 0, 0, DiverClass.WELDER, items, 0);
        return new Scenario(
                "vorrat-leer",
                "Fester Raumeingang, kein Modul und keine Waffe im Vorrat",
                restored(checkpoint, Set.of(), Set.of()),
                Replay.Options.standard(),
                Set.of());
    }

    private static Scenario endurance() {
        var checkpoint =
                entrance(
                        ENDURANCE_SEED,
                        ENDURANCE_CYCLE,
                        BRIDGE,
                        DiverClass.TITAN,
                        Map.of(),
                        ENDLESS_HEALTH);
        return new Scenario(
                "dauerlauf-bruecke",
                "Fester Raumeingang, Brücke im zweiten Zyklus, schwache Figur, riesige Integrität",
                restored(checkpoint, Set.of(), Set.of()),
                Replay.Options.standard().withMaxSeconds(ENDURANCE_SECONDS),
                Set.of());
    }

    private static Scenario flood() {
        var items = new EnumMap<Item, Integer>(Item.class);
        items.put(Item.NOVA, 1);
        items.put(Item.LIMIT_BREAK, FLOOD_LIMIT_BREAKS);
        items.put(Item.AREA, Item.AREA.maxStacks() + STACKS_PER_LIMIT_BREAK * FLOOD_LIMIT_BREAKS);
        var checkpoint =
                entrance(
                        FLOOD_SEED,
                        FLOOD_CYCLE,
                        FLOOD_ROOM,
                        DiverClass.MECHANIC,
                        items,
                        ENDLESS_HEALTH);
        return new Scenario(
                "schwarmflut",
                "Fester Raumeingang, Flutwelle im zweiten Zyklus, raumweite Nova, riesige"
                        + " Integrität",
                restored(checkpoint, Set.of(), Set.of()),
                Replay.Options.standard().withMaxSeconds(FLOOD_SECONDS),
                Set.of());
    }

    private static void abyss(List<Scenario> runs) {
        for (int cycle : ABYSS_CYCLES) {
            var diver = DiverClass.MECHANIC;
            var checkpoint = entrance(ABYSS_SEED, cycle, 0, diver, lateBuild(), ENDLESS_HEALTH);
            runs.add(
                    new Scenario(
                            "abgrund-zyklus-" + cycle,
                            "Fester Raumeingang tief im Endgame, starke Figur, riesige Integrität",
                            restored(checkpoint, everyItem(), everyWeapon()),
                            Replay.Options.standard().withMaxSeconds(ABYSS_SECONDS),
                            Set.of()));
        }
    }

    /** Ausgereizte Module eines späten Tauchgangs. */
    private static Map<Item, Integer> lateBuild() {
        var items = new EnumMap<Item, Integer>(Item.class);
        var build =
                List.of(
                        Item.SERVO,
                        Item.PLATING,
                        Item.MEDICAL,
                        Item.OVERCLOCK,
                        Item.AREA,
                        Item.LENS,
                        Item.NANITES,
                        Item.ORBITAL,
                        Item.TESLA_FIELD,
                        Item.SHIELD_CELL,
                        Item.BLADE_WAVE);
        for (Item item : build) items.put(item, item.maxStacks());
        return items;
    }

    private static Set<Item> everyItem() {
        return EnumSet.allOf(Item.class);
    }

    private static Set<Weapon> everyWeapon() {
        return EnumSet.allOf(Weapon.class);
    }

    /**
     * Raum-Sicherung an einem Raumeingang mit vorgegebenen Modulen: Startausrüstung der Klasse,
     * volle Integrität und Energie, immer der erste Abzweig, sonst alles wie zu Beginn eines
     * Tauchgangs.
     */
    private static RunCheckpoint entrance(
            long seed,
            int cycle,
            int depth,
            DiverClass diver,
            Map<Item, Integer> items,
            double bonusHealth) {
        var stats = StatSheet.compute(diver, diver.weapon(), 0, items, bonusHealth);
        return new RunCheckpoint(
                seed,
                cycle,
                0, // Druckstufe
                depth,
                0, // Abzweig
                diver,
                diver.weapon(),
                0, // Werkstattstufe der Waffe
                diver.module(),
                false, // Entdeckermodus
                stats.maxHealth(),
                stats.maxEnergy(),
                0, // Schrott
                ENTRANCE_KITS,
                items,
                0, // Abschüsse
                0, // Tauchzeit in Sekunden
                Collections.nCopies(depth + 1, 0), // Weg: überall der erste Abzweig
                0, // Datenkerne
                false, // Notkapsel verbraucht
                0, // Stufen des Tiefenrauschs
                0, // geopferte Integrität
                bonusHealth,
                0, // Überladungsstufe
                0, // Überladung
                0); // offene Levelaufstiege
    }

    private static Start restored(RunCheckpoint checkpoint, Set<Item> items, Set<Weapon> weapons) {
        return () -> GameRun.restore(checkpoint, items, weapons);
    }
}
