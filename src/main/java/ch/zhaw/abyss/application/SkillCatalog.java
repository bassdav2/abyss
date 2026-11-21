package ch.zhaw.abyss.application;

import ch.zhaw.abyss.application.SkillTree.SkillNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Alle Knoten aller Skill-Bäume in fester Reihenfolge samt der Suche nach einer Kennung.
 *
 * <p>Die Reihenfolge ist Tiefe, Arsenal, Abgrund, dann die fünf Klassenbäume in der Folge der
 * Klassen; innerhalb eines Baums zeilenweise, zuletzt der Schlussknoten. Die Reihenfolge ändert
 * sich nie.
 *
 * <p>Nicht zuständig für Lage und Voraussetzungen der Knoten ({@link TreeBlueprint}) und für ihre
 * Werte ({@link AccountTrees}, {@link ClassTrees}).
 *
 * <p>Muster: Pure Fabrication (aus {@link SkillTree.SkillNode} gelöst).
 */
final class SkillCatalog {
    /** Alle 76 Knoten in Katalogfolge, unveränderlich; einziges statisches Feld des Katalogs. */
    private static final List<SkillNode> CATALOG = build();

    /** Nur statische Mitglieder. */
    private SkillCatalog() {}

    /**
     * Liefert den ganzen Katalog.
     *
     * @return alle Knoten aller Bäume in Katalogfolge, unveränderlich
     */
    static List<SkillNode> nodes() {
        return CATALOG;
    }

    /**
     * Sucht der Reihe nach den ersten Knoten mit der Kennung.
     *
     * @param id Kennung; {@code null} ergibt leer
     * @return Knoten oder leer
     */
    static Optional<SkillNode> find(String id) {
        return CATALOG.stream().filter(node -> node.id().equals(id)).findFirst();
    }

    /**
     * Baut den Katalog aus den Tabellen der acht Bäume in Katalogfolge.
     *
     * @return alle Knoten, unveränderlich
     */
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
