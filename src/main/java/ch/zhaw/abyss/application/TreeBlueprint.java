package ch.zhaw.abyss.application;

import ch.zhaw.abyss.application.SkillTree.Perk;
import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.List;

/**
 * Baut die Knoten eines Skill-Baums aus seinen Ästen und dem Schlussknoten.
 *
 * <p>Alle Bäume haben dieselbe Form: Jeder Ast ist eine Zeile, deren Knoten von links nach rechts
 * aufeinander aufbauen. Der Schlussknoten steht in der mittleren Zeile rechts neben dem längsten
 * Ast und setzt den letzten Knoten jedes Asts voraus. Der Erbauer leitet daraus Spalte, Zeile und
 * Voraussetzungen ab; die Tabellen nennen nur Kennung, Texte, Punkte und Wirkung. Die Knoten
 * entstehen in der Reihenfolge der Aufrufe; sie ist die Reihenfolge im Katalog.
 *
 * <p>Nicht zuständig für die Reihenfolge der Bäume ({@link SkillCatalog}).
 *
 * <p>Muster: Erbauer (Erbauer), Mitspieler {@link SkillTree.SkillNode} (Produkt).
 */
final class TreeBlueprint {
    /** Zeile des Schlussknotens in der Darstellung: die mittlere der drei Astzeilen. */
    private static final int CAPSTONE_ROW = 1;

    /** Stärke eines Waffenknotens; seine Wirkung ist die Waffe selbst. */
    private static final int WEAPON_AMOUNT = 1;

    /** Baum, dem alle Knoten dieses Bauplans gehören. */
    private final SkillTree tree;

    /** Bisher gebaute Knoten in Katalogfolge. */
    private final List<SkillNode> nodes = new ArrayList<>();

    /** Kennung des letzten Knotens je Ast, in der Reihenfolge der Äste; Index ist die Zeile. */
    private final List<String> branchEnds = new ArrayList<>();

    /** Knotenzahl des längsten bisherigen Asts; zugleich die Spalte des Schlussknotens. */
    private int longestBranch;

    /**
     * Legt einen leeren Bauplan an.
     *
     * @param tree Baum, dem alle Knoten gehören
     */
    private TreeBlueprint(SkillTree tree) {
        this.tree = tree;
    }

    /**
     * Beginnt den Bauplan eines Baums.
     *
     * @param tree Baum, dem alle Knoten gehören
     * @return leerer Bauplan
     */
    static TreeBlueprint create(SkillTree tree) {
        return new TreeBlueprint(tree);
    }

    /**
     * Fügt den nächsten Ast an. Der Ast belegt die nächste freie Zeile, seine Knoten die Spalten ab
     * 0; jeder Knoten ausser dem ersten setzt seinen linken Nachbarn voraus.
     *
     * @param specs Knoten des Asts von links nach rechts, mindestens einer
     * @return dieser Bauplan
     * @throws IllegalArgumentException wenn der Ast leer ist
     */
    TreeBlueprint branch(NodeSpec... specs) {
        if (specs.length == 0) throw new IllegalArgumentException("Ast ohne Knoten");
        int row = branchEnds.size();
        String previous = null;
        for (int column = 0; column < specs.length; column++) {
            add(specs[column], column, row, previous == null ? List.of() : List.of(previous));
            previous = specs[column].id();
        }
        branchEnds.add(previous);
        longestBranch = Math.max(longestBranch, specs.length);
        return this;
    }

    /**
     * Fügt den Schlussknoten an: mittlere Zeile, erste Spalte rechts des längsten Asts,
     * Voraussetzung ist der letzte Knoten jedes Asts in der Reihenfolge der Äste.
     *
     * @param spec Schlussknoten
     * @return dieser Bauplan
     */
    TreeBlueprint capstone(NodeSpec spec) {
        add(spec, longestBranch, CAPSTONE_ROW, List.copyOf(branchEnds));
        return this;
    }

    /**
     * Fügt einen Schlussknoten an, der eine Waffe freischaltet. Name und Wirkungstext stammen von
     * der Waffe; Lage und Voraussetzungen wie bei {@link #capstone(NodeSpec)}.
     *
     * @param id eindeutige Kennung
     * @param weapon freigeschaltete Waffe
     * @param cost Punkte
     * @return dieser Bauplan
     */
    TreeBlueprint weaponCapstone(String id, Weapon weapon, int cost) {
        nodes.add(
                new SkillNode(
                        id,
                        tree,
                        weapon.title(),
                        "Neue Waffe: " + weapon.description(),
                        cost,
                        List.copyOf(branchEnds),
                        longestBranch,
                        CAPSTONE_ROW,
                        Perk.WEAPON,
                        WEAPON_AMOUNT,
                        weapon));
        return this;
    }

    /**
     * Schliesst den Bauplan ab.
     *
     * @return Knoten des Baums in Katalogfolge, unveränderlich
     */
    List<SkillNode> build() {
        return List.copyOf(nodes);
    }

    /**
     * Baut einen Knoten aus seinen Angaben und seiner Lage und hängt ihn an.
     *
     * @param spec Angaben zum Knoten
     * @param column Spalte in der Darstellung, ab 0
     * @param row Zeile in der Darstellung, ab 0
     * @param requires Kennungen, die vorher gekauft sein müssen
     */
    private void add(NodeSpec spec, int column, int row, List<String> requires) {
        nodes.add(
                new SkillNode(
                        spec.id(),
                        tree,
                        spec.title(),
                        spec.effect(),
                        spec.cost(),
                        requires,
                        column,
                        row,
                        spec.perk(),
                        spec.amount(),
                        null));
    }

    /**
     * Angaben zu einem Knoten ohne seine Lage im Baum.
     *
     * @param id eindeutige Kennung; steht in Spielständen
     * @param title Name
     * @param effect Wirkung in einem Satz
     * @param cost Punkte
     * @param perk Art der Wirkung
     * @param amount Stärke der Wirkung in der Einheit der Art (Anteil, Anzahl oder Punkte)
     */
    record NodeSpec(String id, String title, String effect, int cost, Perk perk, double amount) {}
}
