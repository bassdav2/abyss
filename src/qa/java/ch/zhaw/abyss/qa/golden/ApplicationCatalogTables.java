package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.application.Unlock;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * Tabellen der festen Kataloge der Anwendungsschicht: Skill-Bäume mit ihren Knoten, Freischaltungen
 * des Archivs samt Kaufbedingungen und die Einträge des Logbuchs. Jede Zeile nennt einen Eintrag
 * mit allen Werten, die Verhalten tragen: Kennungen (sie stehen in Spielständen), Ordnungszahlen,
 * Kosten, Voraussetzungen, Stärken und die angezeigten Texte.
 *
 * <p>Die Tabellen entstehen ohne Tauchgang und ohne Mathematikfunktionen; sie gelten auf jeder
 * Plattform.
 */
final class ApplicationCatalogTables {
    /** Anführungszeichen um angezeigte Texte, damit Leerzeichen am Rand sichtbar bleiben. */
    private static final String QUOTE_OPEN = "«";

    private static final String QUOTE_CLOSE = "»";

    /** Ersatz für Zeilenumbrüche in angezeigten Texten; eine Sollzeile hat keinen Umbruch. */
    private static final String LINE_BREAK_MARK = " / ";

    /** Kennung, die es in keinem Katalog gibt. */
    private static final String UNKNOWN_ID = "unbekannt";

    private ApplicationCatalogTables() {}

    /**
     * @param text angezeigter Text
     * @return Text in Anführungszeichen, Zeilenumbrüche durch {@code /} ersetzt
     */
    static String quoted(String text) {
        if (text == null) return "-";
        return QUOTE_OPEN + text.replace("\n", LINE_BREAK_MARK) + QUOTE_CLOSE;
    }

    // ---------------------------------------------------------------------------------------------
    // Skill-Bäume
    // ---------------------------------------------------------------------------------------------

    /**
     * @return je Wirkung, Baum und Knoten eine Zeile
     */
    static List<String> trees() {
        var lines = new ArrayList<String>();
        var perks = new StringJoiner(",");
        for (SkillTree.Perk perk : SkillTree.Perk.values())
            perks.add(perk.ordinal() + ":" + perk.name());
        lines.add("wirkungen=" + perks);
        lines.add("arsenal oeffnet nach knoten im tiefenbaum=" + SkillTree.ARSENAL_GATE);
        for (SkillTree tree : SkillTree.values()) {
            lines.add(treeText(tree));
            for (SkillNode node : tree.nodes()) lines.add("  " + nodeText(node));
        }
        lines.add("knoten insgesamt=" + SkillNode.catalog().size());
        lines.add(
                "suche bekannt="
                        + ApplicationDigest.yesNo(
                                SkillNode.find(SkillNode.catalog().getFirst().id()).isPresent())
                        + " unbekannt="
                        + ApplicationDigest.yesNo(SkillNode.find(UNKNOWN_ID).isPresent()));
        return lines;
    }

    private static String treeText(SkillTree tree) {
        var text = new StringJoiner(" ");
        text.add("baum=" + tree.ordinal() + ":" + tree.name());
        text.add("reiter=" + quoted(tree.tab())).add("titel=" + quoted(tree.title()));
        text.add("klassenbaum=" + ApplicationDigest.yesNo(tree.classTree()));
        text.add("klasse=" + (tree.diver() == null ? "-" : tree.diver().name()));
        text.add("bedingung=" + quoted(tree.requirement()));
        return text.add("knoten=" + tree.nodes().size()).toString();
    }

    private static String nodeText(SkillNode node) {
        var text = new StringJoiner(" ");
        text.add("knoten=" + node.id()).add("baum=" + node.tree().name());
        text.add("kosten=" + node.cost()).add("spalte=" + node.column());
        text.add("zeile=" + node.row());
        text.add("wirkung=" + node.perk().ordinal() + ":" + node.perk().name());
        text.add("staerke=" + node.amount());
        text.add("waffe=" + (node.weapon() == null ? "-" : node.weapon().name()));
        text.add("braucht=" + ApplicationDigest.joined(node.requires()));
        return text.add("titel=" + quoted(node.title()))
                .add("text=" + quoted(node.effect()))
                .toString();
    }

    // ---------------------------------------------------------------------------------------------
    // Archiv
    // ---------------------------------------------------------------------------------------------

    /**
     * @return je Kategorie und Freischaltung eine Zeile, danach je Freischaltung die Probe der
     *     Kaufbedingungen
     */
    static List<String> unlocks() {
        var lines = new ArrayList<String>();
        for (Unlock.Category category : Unlock.Category.values())
            lines.add(
                    "kategorie="
                            + category.ordinal()
                            + ":"
                            + category.name()
                            + " titel="
                            + quoted(category.title()));
        for (Unlock unlock : Unlock.catalog()) lines.add(unlockText(unlock));
        lines.add("freischaltungen insgesamt=" + Unlock.catalog().size());
        lines.add(
                "suche bekannt="
                        + ApplicationDigest.yesNo(
                                Unlock.find(Unlock.catalog().getFirst().id()).isPresent())
                        + " unbekannt="
                        + ApplicationDigest.yesNo(Unlock.find(UNKNOWN_ID).isPresent()));
        for (Unlock unlock : Unlock.catalog()) lines.add(purchaseText(unlock));
        return lines;
    }

    private static String unlockText(Unlock unlock) {
        var text = new StringJoiner(" ");
        text.add("freischaltung=" + unlock.id());
        text.add("kategorie=" + unlock.category().name()).add("preis=" + unlock.cost());
        text.add("braucht=" + (unlock.requires() == null ? "-" : unlock.requires()));
        return text.add("titel=" + quoted(unlock.title()))
                .add("text=" + quoted(unlock.description()))
                .toString();
    }

    /**
     * Probiert die Kaufbedingungen einer Freischaltung am Controller aus: ein Kern zu wenig, genau
     * bezahlt, Doppelkauf und, falls es eine gibt, ohne die vorausgesetzte Freischaltung.
     */
    private static String purchaseText(Unlock unlock) {
        var text = new StringJoiner(" ");
        text.add("kaufprobe=" + unlock.id());
        var poor = buyer(unlock, unlock.cost() - 1, true);
        text.add("ein_kern_zu_wenig=" + ApplicationDigest.yesNo(poor.purchase(unlock)));
        var exact = buyer(unlock, unlock.cost(), true);
        text.add("genau_bezahlt=" + ApplicationDigest.yesNo(exact.purchase(unlock)));
        text.add("rest=" + exact.profile().cores());
        text.add("besitzt_danach=" + ApplicationDigest.yesNo(exact.profile().owns(unlock.id())));
        text.add("doppelkauf=" + ApplicationDigest.yesNo(exact.purchase(unlock)));
        if (unlock.requires() == null) return text.add("ohne_voraussetzung=-").toString();
        var unprepared = buyer(unlock, unlock.cost(), false);
        return text.add(
                        "ohne_voraussetzung="
                                + ApplicationDigest.yesNo(unprepared.purchase(unlock)))
                .toString();
    }

    private static GameService buyer(Unlock unlock, int cores, boolean prepared) {
        var sketch = ApplicationProfileSketch.fresh().cores(cores);
        if (prepared && unlock.requires() != null) sketch.unlocks(unlock.requires());
        Profile profile = sketch.build();
        return new GameService(new ApplicationStore(profile));
    }

    // ---------------------------------------------------------------------------------------------
    // Logbuch
    // ---------------------------------------------------------------------------------------------

    /**
     * @return je Eintrag des Logbuchs eine Zeile
     */
    static List<String> achievements() {
        var lines = new ArrayList<String>();
        for (Achievement entry : Achievement.values())
            lines.add(
                    "eintrag="
                            + entry.ordinal()
                            + ":"
                            + entry.name()
                            + " kerne="
                            + entry.reward()
                            + " titel="
                            + quoted(entry.title())
                            + " text="
                            + quoted(entry.description()));
        return lines;
    }
}
