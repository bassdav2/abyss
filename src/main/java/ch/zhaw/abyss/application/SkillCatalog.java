package ch.zhaw.abyss.application;

import ch.zhaw.abyss.application.SkillTree.SkillNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Alle Knoten aller Skill-Bäume in fester Reihenfolge samt der Suche nach einer Kennung.
 *
 * <p>Muster: Pure Fabrication (aus {@link SkillTree.SkillNode} gelöst).
 */
final class SkillCatalog {
    private static final List<SkillNode> CATALOG = build();

    private SkillCatalog() {}

    /**
     * @return alle Knoten aller Bäume
     */
    static List<SkillNode> nodes() {
        return CATALOG;
    }

    /**
     * @param id Kennung
     * @return Knoten oder leer
     */
    static Optional<SkillNode> find(String id) {
        return CATALOG.stream().filter(node -> node.id().equals(id)).findFirst();
    }

    private static List<SkillNode> build() {
        var list = new ArrayList<SkillNode>();
        list.addAll(AccountTrees.depth());
        list.addAll(AccountTrees.arsenal());
        list.addAll(AccountTrees.abyss());
        list.addAll(ClassTrees.mechanic());
        list.addAll(ClassTrees.harpooner());
        list.addAll(ClassTrees.welder());
        list.addAll(ClassTrees.titan());
        list.addAll(ClassTrees.spark());
        return List.copyOf(list);
    }
}
