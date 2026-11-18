package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.application.SkillTree.Perk;
import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.Weapon;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Supplier;

/**
 * Tabellen der Regeln, die die Werte der Anwendungsschicht selbst durchsetzen: gültige Bereiche von
 * Vorbereitung, Aussehen, Einstellungen, Profil und Laufbahn, die Kopien mit geändertem Wert und
 * der Startwert des Tagestauchgangs. Jede Zeile probiert einen Wert knapp innerhalb oder knapp
 * ausserhalb einer Grenze und hält fest, ob er angenommen wird und mit welcher Meldung nicht.
 *
 * <p>Die Tabellen entstehen ohne Tauchgang und ohne Mathematikfunktionen; sie gelten auf jeder
 * Plattform.
 */
final class ApplicationValueRules {
    /** Klartext für einen abgelehnten Wert; die Meldung folgt in Anführungszeichen. */
    private static final String REJECTED = "abgelehnt ";

    /** Probewerte für Anteile zwischen 0 und 1: knapp ausserhalb, auf und zwischen den Grenzen. */
    private static final double[] SHARE_PROBES = {
        -.01, 0, .5, 1, 1.01, Double.NaN, Double.POSITIVE_INFINITY
    };

    /** Kalendertage für den Tagestauchgang: Alltag, Schalttag, Jahreswechsel, frühe Jahre. */
    private static final List<LocalDate> DAILY_DATES =
            List.of(
                    LocalDate.of(2026, 9, 25),
                    LocalDate.of(2026, 9, 26),
                    LocalDate.of(2024, 2, 29),
                    LocalDate.of(1999, 12, 31),
                    LocalDate.of(2000, 1, 1),
                    LocalDate.of(1, 1, 1),
                    LocalDate.of(-1, 12, 31));

    /** Kennung, Titel und Text der Knoten, die nur zur Probe angelegt werden. */
    private static final String PROBE_NODE = "probe";

    private ApplicationValueRules() {}

    /** Führt eine Probe aus und meldet eine Ablehnung als Klartext. */
    private static String attempt(Supplier<String> probe) {
        try {
            return probe.get();
        } catch (IllegalArgumentException rejected) {
            return REJECTED + ApplicationCatalogTables.quoted(rejected.getMessage());
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Vorbereitung
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Zeilen zu Druckstufen, fehlenden Angaben und den Kopien einer Vorbereitung
     */
    static List<String> loadouts() {
        var lines = new ArrayList<String>();
        lines.add("vorgabe " + ApplicationDigest.loadoutText(Loadout.DEFAULT));
        for (int pressure = -1; pressure <= RunSetup.MAX_PRESSURE + 1; pressure++) {
            int probe = pressure;
            lines.add(
                    "druckstufe="
                            + probe
                            + " "
                            + attempt(() -> loadoutText(Loadout.DEFAULT.withPressure(probe))));
        }
        lines.add("ohne klasse " + attempt(() -> loadoutText(custom(null, Weapon.WRENCH))));
        lines.add("ohne waffe " + attempt(() -> loadoutText(custom(DiverClass.MECHANIC, null))));
        lines.add(
                "ohne modul "
                        + attempt(
                                () ->
                                        loadoutText(
                                                new Loadout(
                                                        DiverClass.MECHANIC,
                                                        Weapon.WRENCH,
                                                        null,
                                                        0,
                                                        false))));
        var odd = Loadout.DEFAULT.withWeapon(Weapon.KNIVES).withModule(ActiveModule.CRYO);
        lines.add("andere waffe und modul " + loadoutText(odd.withExplorer(true)));
        for (DiverClass diver : DiverClass.values())
            lines.add("klassenwechsel " + loadoutText(odd.withPressure(1).withDiver(diver)));
        return lines;
    }

    private static Loadout custom(DiverClass diver, Weapon weapon) {
        return new Loadout(diver, weapon, ActiveModule.PULSE, 0, false);
    }

    private static String loadoutText(Loadout loadout) {
        return ApplicationDigest.loadoutText(loadout);
    }

    // ---------------------------------------------------------------------------------------------
    // Aussehen
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Zeilen zu den Grenzen der vier Indizes, den Kennungen der Optionen und dazu, welche
     *     Optionen ein leeres Profil und ein Profil mit allen Freischaltungen wählen darf
     */
    static List<String> cosmetics() {
        var lines = new ArrayList<String>();
        lines.add("vorgabe " + ApplicationDigest.cosmeticsText(Cosmetics.DEFAULT));
        lines.add("anzug " + boundsText(Cosmetics.SUITS, index -> new Cosmetics(index, 0, 0, 0)));
        lines.add("helm " + boundsText(Cosmetics.HELMETS, index -> new Cosmetics(0, index, 0, 0)));
        lines.add("visier " + boundsText(Cosmetics.VISORS, index -> new Cosmetics(0, 0, index, 0)));
        lines.add("metall " + boundsText(Cosmetics.TRIMS, index -> new Cosmetics(0, 0, 0, index)));
        lines.add("kennungen anzug " + idsText("suit", Cosmetics.SUITS));
        lines.add("kennungen helm " + idsText("helmet", Cosmetics.HELMETS));
        lines.add("kennungen visier " + idsText("visor", Cosmetics.VISORS));
        lines.add("kennungen metall " + idsText("trim", Cosmetics.TRIMS));
        lines.add("wahl mit leerem profil " + choicesText(ApplicationProfileSketch.fresh()));
        lines.add("wahl mit allen freischaltungen " + choicesText(everythingUnlocked()));
        return lines;
    }

    /** Baut ein Aussehen aus einem Index. */
    @FunctionalInterface
    private interface Look {
        Cosmetics with(int index);
    }

    /** Probiert die Indizes −1, 0, den höchsten gültigen und den ersten ungültigen. */
    private static String boundsText(int count, Look look) {
        var text = new StringJoiner(" ");
        text.add("anzahl=" + count);
        for (int index : new int[] {-1, 0, count - 1, count}) {
            String result =
                    attempt(() -> ApplicationDigest.cosmeticsText(look.with(index)))
                            .replace(' ', '_');
            text.add("index" + index + "=" + result);
        }
        return text.toString();
    }

    private static String idsText(String category, int count) {
        var ids = new ArrayList<String>();
        for (int index = 0; index < count; index++) {
            String id = Cosmetics.unlockId(category, index);
            ids.add(id == null ? "frei" : id);
        }
        return ApplicationDigest.joined(ids);
    }

    private static ApplicationProfileSketch everythingUnlocked() {
        var sketch = ApplicationProfileSketch.fresh();
        for (Unlock unlock : Unlock.catalog()) sketch.unlocks(unlock.id());
        return sketch;
    }

    /** Je Option, ob der Controller sie als Aussehen annimmt: {@code j} oder {@code n}. */
    private static String choicesText(ApplicationProfileSketch sketch) {
        var text = new StringJoiner(" ");
        text.add("anzug=" + accepted(sketch, Cosmetics.SUITS, i -> new Cosmetics(i, 0, 0, 0)));
        text.add("helm=" + accepted(sketch, Cosmetics.HELMETS, i -> new Cosmetics(0, i, 0, 0)));
        text.add("visier=" + accepted(sketch, Cosmetics.VISORS, i -> new Cosmetics(0, 0, i, 0)));
        text.add("metall=" + accepted(sketch, Cosmetics.TRIMS, i -> new Cosmetics(0, 0, 0, i)));
        return text.toString();
    }

    private static String accepted(ApplicationProfileSketch sketch, int count, Look look) {
        var marks = new StringBuilder();
        for (int index = 0; index < count; index++) {
            var service = new GameService(new ApplicationStore(sketch.build()));
            boolean taken = service.cosmetics(look.with(index));
            boolean stored = service.profile().cosmetics().equals(look.with(index));
            marks.append(taken ? 'j' : 'n').append(taken == stored ? "" : "!");
        }
        return marks.toString();
    }

    // ---------------------------------------------------------------------------------------------
    // Einstellungen
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Zeilen zu den Grenzen der drei Anteile und zur Kopie mit geändertem Entdeckermodus
     */
    static List<String> settings() {
        var lines = new ArrayList<String>();
        Settings base = Settings.DEFAULT;
        lines.add("vorgabe " + ApplicationDigest.settingsText(base));
        for (double share : SHARE_PROBES) {
            lines.add("lautstaerke=" + share + " " + attempt(() -> volumeText(share, .5, .5)));
            lines.add("musik=" + share + " " + attempt(() -> volumeText(.5, share, .5)));
            lines.add("wackeln=" + share + " " + attempt(() -> volumeText(.5, .5, share)));
        }
        var custom = new Settings(.1, .2, true, true, false, .3, false, false);
        lines.add("entdecker an " + ApplicationDigest.settingsText(custom.withExplorer(true)));
        lines.add("entdecker aus " + ApplicationDigest.settingsText(custom.withExplorer(false)));
        return lines;
    }

    private static String volumeText(double master, double music, double shake) {
        return ApplicationDigest.settingsText(
                new Settings(master, music, false, false, false, shake, true, true));
    }

    // ---------------------------------------------------------------------------------------------
    // Profil und Laufbahn
    // ---------------------------------------------------------------------------------------------

    /**
     * Eine Probe der Zählwerte eines Profils.
     *
     * @param label Beschriftung der Zeile
     * @param runs begonnene Tauchgänge
     * @param wins Siege
     * @param bestRoom weitester Raum
     * @param bestCycle höchster Zyklus
     * @param kills Abschüsse
     * @param cores Datenkerne
     * @param pressure höchste Druckstufe
     */
    private record CountProbe(
            String label,
            int runs,
            int wins,
            int bestRoom,
            int bestCycle,
            int kills,
            int cores,
            int pressure) {}

    private static List<CountProbe> countProbes() {
        int rooms = RoomGenerator.ROOM_COUNT;
        int pressures = RunSetup.MAX_PRESSURE;
        return List.of(
                new CountProbe("leer", 0, 0, 0, 0, 0, 0, 0),
                new CountProbe("tauchgaenge=-1", -1, 0, 0, 0, 0, 0, 0),
                new CountProbe("siege=-1", 0, -1, 0, 0, 0, 0, 0),
                new CountProbe("raum_max=-1", 0, 0, -1, 0, 0, 0, 0),
                new CountProbe("raum_max=" + rooms, 0, 0, rooms, 0, 0, 0, 0),
                new CountProbe("raum_max=" + (rooms + 1), 0, 0, rooms + 1, 0, 0, 0, 0),
                new CountProbe("zyklus_max=-1", 0, 0, 0, -1, 0, 0, 0),
                new CountProbe("abschuesse=-1", 0, 0, 0, 0, -1, 0, 0),
                new CountProbe("kerne=-1", 0, 0, 0, 0, 0, -1, 0),
                new CountProbe("druckstufe_max=-1", 0, 0, 0, 0, 0, 0, -1),
                new CountProbe("druckstufe_max=" + pressures, 0, 0, 0, 0, 0, 0, pressures),
                new CountProbe(
                        "druckstufe_max=" + (pressures + 1), 0, 0, 0, 0, 0, 0, pressures + 1));
    }

    /**
     * @return Zeilen zu den Grenzen der Zählwerte eines Profils und zu fehlenden Bestandteilen
     */
    static List<String> profiles() {
        var lines = new ArrayList<String>();
        for (CountProbe probe : countProbes())
            lines.add(probe.label() + " " + attempt(() -> countText(probe)));
        lines.add("ohne aussehen " + attempt(() -> partsText(null, Loadout.DEFAULT, true)));
        lines.add("ohne vorbereitung " + attempt(() -> partsText(Cosmetics.DEFAULT, null, true)));
        lines.add(
                "ohne einstellungen "
                        + attempt(() -> partsText(Cosmetics.DEFAULT, Loadout.DEFAULT, false)));
        lines.add("ohne laufbahn " + careerLine(profile(countProbes().getFirst(), null).career()));
        return lines;
    }

    private static String countText(CountProbe probe) {
        return ApplicationDigest.progressText(profile(probe, Career.NEW));
    }

    private static Profile profile(CountProbe probe, Career career) {
        return new Profile(
                probe.runs(),
                probe.wins(),
                probe.bestRoom(),
                probe.bestCycle(),
                probe.kills(),
                probe.cores(),
                probe.pressure(),
                Set.of(),
                Set.of(),
                Set.of(),
                Cosmetics.DEFAULT,
                Loadout.DEFAULT,
                Settings.DEFAULT,
                career);
    }

    private static String partsText(Cosmetics cosmetics, Loadout loadout, boolean withSettings) {
        Profile fresh = Profile.fresh();
        var profile =
                new Profile(
                        fresh.runs(),
                        fresh.wins(),
                        fresh.bestRoom(),
                        fresh.bestCycle(),
                        fresh.totalKills(),
                        fresh.cores(),
                        fresh.maxPressure(),
                        fresh.unlocks(),
                        fresh.discovered(),
                        fresh.achievements(),
                        cosmetics,
                        loadout,
                        withSettings ? Settings.DEFAULT : null,
                        fresh.career());
        return ApplicationDigest.progressText(profile);
    }

    /**
     * @return Zeilen dazu, was eine Laufbahn beim Anlegen annimmt, verwirft und ablehnt
     */
    static List<String> careers() {
        var lines = new ArrayList<String>();
        lines.add("leer " + careerLine(Career.NEW));
        lines.add("erfahrung=-1 " + attempt(() -> careerLine(career(-1, Set.of()))));
        lines.add("ohne abbildungen und knoten " + careerLine(new Career(7, null, null, null)));
        lines.add("unbekannter knoten " + careerLine(career(7, Set.of("d.xp1", "x.unbekannt"))));
        var zeroes =
                new Career(
                        7,
                        Map.of(DiverClass.TITAN, 0L, DiverClass.SPARK, -5L, DiverClass.WELDER, 9L),
                        Map.of(Weapon.DRILL, 0L, Weapon.TESLA, -5L, Weapon.SCYTHE, 9L),
                        Set.of());
        lines.add("werte bis null entfallen " + careerLine(zeroes));
        return lines;
    }

    private static Career career(long xp, Set<String> nodes) {
        return new Career(xp, Map.of(), Map.of(), nodes);
    }

    private static String careerLine(Career career) {
        return String.join(" ; ", ApplicationDigest.careerText(career));
    }

    // ---------------------------------------------------------------------------------------------
    // Knoten
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Zeilen dazu, welche Knoten sich anlegen lassen: Kosten, Lage und das Paar aus
     *     Waffenwirkung und Waffe
     */
    static List<String> nodes() {
        var lines = new ArrayList<String>();
        lines.add("gewoehnlich " + attempt(() -> nodeText(1, 0, 0, Perk.DAMAGE, null)));
        lines.add("kosten=0 " + attempt(() -> nodeText(0, 0, 0, Perk.DAMAGE, null)));
        lines.add("spalte=-1 " + attempt(() -> nodeText(1, -1, 0, Perk.DAMAGE, null)));
        lines.add("zeile=-1 " + attempt(() -> nodeText(1, 0, -1, Perk.DAMAGE, null)));
        lines.add("waffenknoten " + attempt(() -> nodeText(1, 0, 0, Perk.WEAPON, Weapon.DRILL)));
        lines.add("waffenknoten ohne waffe " + attempt(() -> nodeText(1, 0, 0, Perk.WEAPON, null)));
        lines.add(
                "waffe ohne waffenknoten "
                        + attempt(() -> nodeText(1, 0, 0, Perk.DAMAGE, Weapon.DRILL)));
        return lines;
    }

    private static String nodeText(int cost, int column, int row, Perk perk, Weapon weapon) {
        var node =
                new SkillNode(
                        PROBE_NODE,
                        SkillTree.DEPTH,
                        PROBE_NODE,
                        PROBE_NODE,
                        cost,
                        List.of(),
                        column,
                        row,
                        perk,
                        1,
                        weapon);
        return "angenommen kosten=" + node.cost() + " wirkung=" + node.perk().name();
    }

    // ---------------------------------------------------------------------------------------------
    // Tagestauchgang
    // ---------------------------------------------------------------------------------------------

    /**
     * @return je Kalendertag der Startwert des Tagestauchgangs
     */
    static List<String> dailySeeds() {
        var lines = new ArrayList<String>();
        for (LocalDate date : DAILY_DATES)
            lines.add(
                    "jahr="
                            + date.getYear()
                            + " monat="
                            + date.getMonthValue()
                            + " tag="
                            + date.getDayOfMonth()
                            + " startwert="
                            + GameService.dailySeed(date));
        return lines;
    }
}
