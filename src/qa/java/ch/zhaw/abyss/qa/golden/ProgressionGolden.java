package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Sollwerte für Laufbahn und Freischaltungen als Tabellen: Erfahrung je Rang, Stufen der
 * Waffenmeisterschaft, Skill-Bäume mit Knoten und ihrer Wirkung im Tauchgang, Archiv mit Preisen
 * und Kaufbedingungen, Logbuch, ein vollständiges Kaufprotokoll über den Controller und die Regeln
 * der Werte der Anwendungsschicht.
 *
 * <p>Nichts davon braucht einen Tauchgang oder eine Mathematikfunktion; die Tabellen gelten auf
 * jeder Plattform. Summen einer Wirkung entstehen hier nie aus mehr als zwei Knoten, weil die Summe
 * sonst im letzten Bit von der Reihenfolge der Knotenmenge abhinge (siehe {@link
 * ApplicationDigest#requireStableSums(Career)}).
 */
public final class ProgressionGolden {
    /** Höchster Rang, der in der Rangtabelle einzeln steht. */
    private static final int LISTED_RANKS = 45;

    /** Erfahrung, bis zu der die Stufen der Waffenmeisterschaft gesucht werden. */
    private static final long MASTERY_SCAN_LIMIT = 12_000;

    /** Waffe, an der die Stufen der Meisterschaft abgelesen werden; sie gelten für jede Waffe. */
    private static final Weapon MASTERY_PROBE = Weapon.WRENCH;

    /** Klasse, mit der die Wirkung von Knoten der Kontobäume abgelesen wird. */
    private static final DiverClass ACCOUNT_PROBE = DiverClass.MECHANIC;

    private ProgressionGolden() {}

    /**
     * Erzeugt alle Tabellen.
     *
     * @return Sollzeilen in fester Reihenfolge, je Abschnitt mit einer Überschrift
     */
    public static List<String> tables() {
        var lines = new ArrayList<String>();
        lines.add("# Laufbahn und Freischaltungen als Tabellen");
        section(lines, "Laufbahnrang: Erfahrung je Rang", ranks());
        section(lines, "Waffenmeisterschaft: Erfahrung je Stufe", mastery());
        section(lines, "Laufbahn verbuchen", gains());
        section(lines, "Laufbahn als Wert", ApplicationValueRules.careers());
        section(lines, "Skill-Bäume und Knoten", ApplicationCatalogTables.trees());
        section(lines, "Knoten als Wert", ApplicationValueRules.nodes());
        section(lines, "Bäume öffnen und Knoten kaufen", treeRules());
        section(lines, "Wirkung der Knoten im Tauchgang", nodeEffects());
        section(
                lines,
                "Archiv: Freischaltungen und Kaufbedingungen",
                ApplicationCatalogTables.unlocks());
        section(lines, "Was Freischaltungen bewirken", unlockEffects());
        section(lines, "Kaufprotokoll über den Controller", purchases());
        section(lines, "Logbuch", ApplicationCatalogTables.achievements());
        section(lines, "Vorbereitung", ApplicationValueRules.loadouts());
        section(lines, "Aussehen", ApplicationValueRules.cosmetics());
        section(lines, "Einstellungen", ApplicationValueRules.settings());
        section(lines, "Profil als Wert", ApplicationValueRules.profiles());
        section(lines, "Tagestauchgang", ApplicationValueRules.dailySeeds());
        return lines;
    }

    private static void section(List<String> lines, String title, List<String> content) {
        lines.add("## " + title);
        lines.addAll(content);
    }

    // ---------------------------------------------------------------------------------------------
    // Rang und Meisterschaft
    // ---------------------------------------------------------------------------------------------

    private static List<String> ranks() {
        var lines = new ArrayList<String>();
        long threshold = 0;
        for (int rank = 0; rank <= LISTED_RANKS; rank++) {
            long need = Career.xpForRank(rank);
            var text = new StringJoiner(" ");
            text.add(String.format(Locale.ROOT, "rang=%02d", rank)).add("schwelle=" + threshold);
            text.add("bedarf_zum_naechsten=" + need);
            text.add("rang_eins_darunter=" + Career.rankFor(threshold - 1));
            text.add("rang_auf_schwelle=" + Career.rankFor(threshold));
            text.add("anteil_eins_darunter=" + Career.rankProgress(threshold - 1));
            text.add("anteil_auf_schwelle=" + Career.rankProgress(threshold));
            text.add("anteil_auf_halbem_weg=" + Career.rankProgress(threshold + need / 2));
            lines.add(text.toString());
            threshold += need;
        }
        lines.add(
                "obergrenze rang="
                        + Career.rankFor(Long.MAX_VALUE)
                        + " anteil="
                        + Career.rankProgress(Long.MAX_VALUE));
        return lines;
    }

    private static List<String> mastery() {
        var lines = new ArrayList<String>();
        int level = 0;
        long levelStart = 0;
        for (long xp = 1; xp <= MASTERY_SCAN_LIMIT; xp++) {
            if (masteryAt(xp).mastery(MASTERY_PROBE) == level) continue;
            lines.add(masteryText(level, levelStart, xp));
            level = masteryAt(xp).mastery(MASTERY_PROBE);
            levelStart = xp;
        }
        lines.add(masteryText(level, levelStart, MASTERY_SCAN_LIMIT));
        lines.add("andere waffe bleibt bei stufe=" + masteryAt(levelStart).mastery(Weapon.KNIVES));
        return lines;
    }

    private static Career masteryAt(long xp) {
        return new Career(0, Map.of(), Map.of(MASTERY_PROBE, xp), Set.of());
    }

    /** Zeile einer Stufe: Beginn, Ende und Anteil zur nächsten Stufe an beiden Rändern. */
    private static String masteryText(int level, long from, long next) {
        return String.format(Locale.ROOT, "stufe=%02d", level)
                + " ab="
                + from
                + " naechste_ab="
                + next
                + " anteil_am_anfang="
                + masteryAt(from).masteryProgress(MASTERY_PROBE)
                + " anteil_in_der_mitte="
                + masteryAt((from + next) / 2).masteryProgress(MASTERY_PROBE)
                + " anteil_eins_vor_der_naechsten="
                + masteryAt(next - 1).masteryProgress(MASTERY_PROBE);
    }

    // ---------------------------------------------------------------------------------------------
    // Verbuchen
    // ---------------------------------------------------------------------------------------------

    private static List<String> gains() {
        var lines = new ArrayList<String>();
        var kills = new EnumMap<Weapon, Integer>(Weapon.class);
        kills.put(Weapon.WRENCH, 1);
        kills.put(Weapon.KNIVES, 3);
        kills.put(Weapon.HARPOON, 150);
        lines.add("abschuesse je waffe: WRENCH=1 KNIVES=3 HARPOON=150");
        lines.add("ohne knoten: " + gainText(Career.NEW, 1_000, kills));
        var expert = new Career(0, Map.of(), Map.of(), Set.of("a.master"));
        lines.add("mit waffenkenner: " + gainText(expert, 1_000, kills));
        lines.add(
                "zweimal verbucht: "
                        + gainText(expert.gain(1_000, DiverClass.TITAN, kills), 1_000, kills));
        lines.add("negative erfahrung: " + gainText(Career.NEW, -50, kills));
        lines.add("ohne abschuesse: " + gainText(Career.NEW, 399, Map.of()));
        return lines;
    }

    private static String gainText(Career career, long gained, Map<Weapon, Integer> kills) {
        return String.join(
                " ; ", ApplicationDigest.careerText(career.gain(gained, DiverClass.TITAN, kills)));
    }

    // ---------------------------------------------------------------------------------------------
    // Bäume
    // ---------------------------------------------------------------------------------------------

    /** Wann sich Bäume öffnen und wann ein Knoten kaufbar ist, an konstruierten Profilen. */
    private static List<String> treeRules() {
        var lines = new ArrayList<String>();
        var rich = ApplicationProfileSketch.fresh().careerXp(1_000_000);
        lines.add("leeres profil: " + treeLine(ApplicationProfileSketch.fresh().build()));
        lines.add("nur erfahrung: " + treeLine(rich.build()));
        lines.add("ein sieg: " + treeLine(rich.wins(1).build()));
        lines.add(
                "vier knoten im tiefenbaum: "
                        + treeLine(rich.nodes("d.xp1", "d.magnet", "d.hp1", "d.armor1").build()));
        lines.add("fuenf knoten im tiefenbaum: " + treeLine(rich.nodes("d.dmg1").build()));
        var crew = rich.unlocks("diver:HARPOONER", "diver:TITAN");
        crew.classXp(DiverClass.HARPOONER, 400).classXp(DiverClass.SPARK, 400);
        lines.add("zwei klassen gekauft: " + treeLine(crew.build()));
        lines.add("kaufbar bei reichem profil: " + buyableText(crew.build()));
        lines.add("kaufbar bei leerem profil: " + buyableText(Profile.fresh()));
        return lines;
    }

    private static String treeLine(Profile profile) {
        return ApplicationDigest.derivedText(profile).getLast();
    }

    /**
     * Kennungen aller Knoten, die das Profil jetzt kaufen könnte, in der Reihenfolge des Katalogs.
     */
    private static String buyableText(Profile profile) {
        var ids = new ArrayList<String>();
        for (SkillNode node : SkillNode.catalog())
            if (profile.career().canBuy(node, profile)) ids.add(node.id());
        return ApplicationDigest.joined(ids);
    }

    // ---------------------------------------------------------------------------------------------
    // Wirkung der Knoten
    // ---------------------------------------------------------------------------------------------

    /**
     * Je Knoten die Verstärkungen eines Tauchgangs, wenn nur dieser Knoten gekauft ist, danach je
     * Wirkung jedes Paar von Knoten, das im selben Tauchgang zusammen wirken kann.
     */
    private static List<String> nodeEffects() {
        var lines = new ArrayList<String>();
        lines.add("ohne knoten " + bonusText(Set.of(), ACCOUNT_PROBE));
        for (SkillNode node : SkillNode.catalog()) lines.add(singleText(node));
        for (SkillTree.Perk perk : SkillTree.Perk.values()) {
            List<SkillNode> nodes = withPerk(perk);
            for (int first = 0; first < nodes.size(); first++)
                for (int second = first + 1; second < nodes.size(); second++)
                    if (combinable(nodes.get(first), nodes.get(second)))
                        lines.add(pairText(nodes.get(first), nodes.get(second)));
        }
        return lines;
    }

    private static String singleText(SkillNode node) {
        DiverClass own = diverOf(node);
        var text = new StringJoiner(" ");
        text.add("einzeln knoten=" + node.id()).add("klasse=" + own.name());
        text.add(bonusText(Set.of(node.id()), own));
        if (node.tree().classTree())
            text.add("| fremde_klasse " + bonusText(Set.of(node.id()), otherThan(own)));
        var career = new Career(0, Map.of(), Map.of(), Set.of(node.id()));
        text.add("| summe_ohne_klasse=" + career.sum(node.perk(), null));
        text.add("summe_mit_klasse=" + career.sum(node.perk(), own));
        return text.add("waffe_verfuegbar=" + weaponText(career)).toString();
    }

    private static String pairText(SkillNode first, SkillNode second) {
        DiverClass own = first.tree().classTree() ? diverOf(first) : diverOf(second);
        Set<String> ids = Set.of(first.id(), second.id());
        var career = new Career(0, Map.of(), Map.of(), ids);
        return "paar knoten="
                + first.id()
                + "+"
                + second.id()
                + " klasse="
                + own.name()
                + " "
                + bonusText(ids, own)
                + " | summe_mit_klasse="
                + career.sum(first.perk(), own);
    }

    private static String bonusText(Set<String> nodes, DiverClass diver) {
        var career = new Career(0, Map.of(), Map.of(), nodes);
        ApplicationDigest.requireStableSums(career);
        return ApplicationDigest.metaText(career.bonus(diver));
    }

    /** Waffen, die ein Profil mit dieser Laufbahn allein durch gekaufte Knoten besitzt. */
    private static String weaponText(Career career) {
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
                        fresh.cosmetics(),
                        fresh.loadout(),
                        fresh.settings(),
                        career);
        var names = new ArrayList<String>();
        for (Weapon weapon : Weapon.values())
            if (profile.owns(weapon) && !fresh.owns(weapon)) names.add(weapon.name());
        return ApplicationDigest.joined(names);
    }

    private static List<SkillNode> withPerk(SkillTree.Perk perk) {
        var nodes = new ArrayList<SkillNode>();
        for (SkillNode node : SkillNode.catalog()) if (node.perk() == perk) nodes.add(node);
        return nodes;
    }

    /** Zwei Knoten wirken zusammen, wenn sie nicht zu zwei verschiedenen Klassenbäumen gehören. */
    private static boolean combinable(SkillNode first, SkillNode second) {
        return !first.tree().classTree()
                || !second.tree().classTree()
                || first.tree() == second.tree();
    }

    private static DiverClass diverOf(SkillNode node) {
        return node.tree().classTree() ? node.tree().diver() : ACCOUNT_PROBE;
    }

    private static DiverClass otherThan(DiverClass diver) {
        return diver == DiverClass.MECHANIC ? DiverClass.HARPOONER : DiverClass.MECHANIC;
    }

    // ---------------------------------------------------------------------------------------------
    // Freischaltungen und Kaufprotokoll
    // ---------------------------------------------------------------------------------------------

    /** Vorräte und Startvorteile eines leeren Profils und nach einzelnen Freischaltungen. */
    private static List<String> unlockEffects() {
        var lines = new ArrayList<String>();
        addDerived(lines, "leer", ApplicationProfileSketch.fresh());
        var everything = ApplicationProfileSketch.fresh();
        for (Unlock unlock : Unlock.catalog()) everything.unlocks(unlock.id());
        addDerived(lines, "alles", everything);
        for (String[] perks :
                new String[][] {
                    {"perk:hull1"},
                    {"perk:hull1", "perk:hull2"},
                    {"perk:hull1", "perk:hull2", "perk:hull3"},
                    {"perk:hull3"},
                    {"perk:kit"},
                    {"perk:scrap"}
                }) {
            Profile profile = ApplicationProfileSketch.fresh().unlocks(perks).build();
            lines.add(String.join("+", perks) + ": " + startText(profile));
        }
        return lines;
    }

    private static void addDerived(
            List<String> lines, String label, ApplicationProfileSketch sketch) {
        for (String line : ApplicationDigest.derivedText(sketch.build()))
            lines.add(label + ": " + line);
    }

    private static String startText(Profile profile) {
        return "leben="
                + profile.bonusHealth()
                + " sets="
                + profile.bonusKits()
                + " schrott="
                + profile.startSalvage();
    }

    /** Das feste Drehbuch der Käufe über den Controller und das Profil, das daraus entsteht. */
    private static List<String> purchases() {
        var lines = new ArrayList<String>();
        var store = new ApplicationStore(ApplicationCareerScript.startingProfile());
        var service = new GameService(store);
        for (String line : ApplicationDigest.profileText(service.profile()))
            lines.add("vorher: " + line);
        ApplicationCareerScript.perform(service, lines);
        for (String line : ApplicationDigest.profileText(service.profile()))
            lines.add("nachher: " + line);
        for (String line : ApplicationDigest.derivedText(service.profile()))
            lines.add("nachher: " + line);
        lines.add("speicher: " + store.journalText());
        return lines;
    }
}
