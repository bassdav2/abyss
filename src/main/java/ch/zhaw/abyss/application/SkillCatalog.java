package ch.zhaw.abyss.application;

import static ch.zhaw.abyss.application.SkillTree.HARPOONER;
import static ch.zhaw.abyss.application.SkillTree.MECHANIC;
import static ch.zhaw.abyss.application.SkillTree.SPARK;
import static ch.zhaw.abyss.application.SkillTree.SkillNode.node;
import static ch.zhaw.abyss.application.SkillTree.SkillNode.weapon;
import static ch.zhaw.abyss.application.SkillTree.TITAN;
import static ch.zhaw.abyss.application.SkillTree.WELDER;

import ch.zhaw.abyss.application.SkillTree.Perk;
import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.domain.Weapon;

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

        classTree(
                list,
                MECHANIC,
                "m",
                new String[][] {
                    {"Werkzeugsatz", "+1 Medkit", "KITS", "1"},
                    {"Servorotor", "+1 Kreiselmesser dauerhaft", "ORBITAL", "1"},
                    {"Meisterzange", "+10 % Waffenschaden", "DAMAGE", ".1"},
                    {"Drehmoment", "+10 % Waffenschaden", "DAMAGE", ".1"},
                    {"Takt der Maschine", "+8 % Angriffstempo", "ATTACK_SPEED", ".08"},
                    {"Werkanzug", "+20 max. Leben", "HEALTH", "20"},
                    {"Notreparatur", "−8 % erlittener Schaden", "ARMOR", ".08"}
                },
                Weapon.DRILL);
        classTree(
                list,
                HARPOONER,
                "h",
                new String[][] {
                    {"Ruhige Hand", "+5 % Krit-Chance", "CRIT", ".05"},
                    {"Widerhaken", "+30 % Krit-Schaden", "CRIT_DAMAGE", ".3"},
                    {"Doppelschuss", "+1 Geschoss für alle Fernkampfwaffen", "PROJECTILE", "1"},
                    {"Schnelles Nachladen", "+10 % Angriffstempo", "ATTACK_SPEED", ".1"},
                    {"Weitsicht", "+30 % Sammelradius", "PICKUP", ".3"},
                    {"Flossen", "+8 % Lauftempo", "MOVE", ".08"},
                    {"Hakenschlag", "−10 % Abklingzeiten", "COOLDOWN", ".1"}
                },
                null);
        classTree(
                list,
                WELDER,
                "w",
                new String[][] {
                    {"Brennstoff", "+10 % Brandchance", "BURN", ".1"},
                    {"Weissglut", "+15 % Fähigkeits- und Explosionsschaden", "ABILITY", ".15"},
                    {"Flammenkegel", "+10 % Fläche", "AREA", ".1"},
                    {"Schutzmaske", "−6 % erlittener Schaden", "ARMOR", ".06"},
                    {"Ruhige Naht", "+10 % Waffenschaden", "DAMAGE", ".1"},
                    {"Hitzekern", "+20 max. Leben", "HEALTH", "20"},
                    {"Aufladung", "+30 maximale Energie", "ENERGY", "30"}
                },
                Weapon.PLASMA);
        classTree(
                list,
                TITAN,
                "t",
                new String[][] {
                    {"Dicke Platten", "+30 max. Leben", "HEALTH", "30"},
                    {"Standfest", "−8 % erlittener Schaden", "ARMOR", ".08"},
                    {"Wucht", "+12 % Waffenschaden", "DAMAGE", ".12"},
                    {"Stampfer", "+12 % Fläche", "AREA", ".12"},
                    {"Marschtritt", "+6 % Lauftempo", "MOVE", ".06"},
                    {"Eisenwille", "+1 Medkit", "KITS", "1"},
                    {"Zorn", "+8 % Angriffstempo", "ATTACK_SPEED", ".08"}
                },
                Weapon.SCYTHE);
        classTree(
                list,
                SPARK,
                "s",
                new String[][] {
                    {"Zusatzzellen", "+30 maximale Energie", "ENERGY", "30"},
                    {"Energiefluss", "−10 % Abklingzeiten", "COOLDOWN", ".1"},
                    {"Fokus", "+20 % Fähigkeits- und Explosionsschaden", "ABILITY", ".2"},
                    {"Statik", "+4 % Krit-Chance", "CRIT", ".04"},
                    {"Datenstrom", "+15 % XP", "XP", ".15"},
                    {"Relais", "+1 Karte bei jedem Level-Up", "CHOICE", "1"},
                    {"Feldschild", "−6 % erlittener Schaden", "ARMOR", ".06"}
                },
                null);
        return List.copyOf(list);
    }

    /**
     * Klassenbaum: drei Äste mit 3, 2 und 2 Knoten und ein Schlussknoten, der eine Waffe
     * freischaltet oder eine starke Wirkung gibt.
     */
    private static void classTree(
            List<SkillNode> list, SkillTree tree, String prefix, String[][] rows, Weapon capstone) {
        int[][] layout = {{0, 0}, {1, 0}, {2, 0}, {0, 1}, {1, 1}, {0, 2}, {1, 2}};
        int[] costs = {1, 2, 3, 1, 2, 1, 2};
        String[] ids = new String[rows.length];
        for (int i = 0; i < rows.length; i++) {
            ids[i] = prefix + "." + (i + 1);
            boolean chained = i != 0 && i != 3 && i != 5;
            list.add(
                    node(
                            ids[i],
                            tree,
                            rows[i][0],
                            rows[i][1],
                            costs[i],
                            layout[i][0],
                            layout[i][1],
                            Perk.valueOf(rows[i][2]),
                            Double.parseDouble(rows[i][3]),
                            chained ? new String[] {ids[i - 1]} : new String[0]));
        }
        String[] gate = {ids[2], ids[4], ids[6]};
        if (capstone != null) list.add(weapon(prefix + ".cap", tree, capstone, 4, gate));
        else if (tree == HARPOONER)
            list.add(
                    node(
                            prefix + ".cap",
                            tree,
                            "Sturmharpune",
                            "+1 Geschoss für alle Fernkampfwaffen",
                            4,
                            3,
                            1,
                            Perk.PROJECTILE,
                            1,
                            gate));
        else
            list.add(
                    node(
                            prefix + ".cap",
                            tree,
                            "Funkenkrone",
                            "+2 Kreiselmesser dauerhaft",
                            4,
                            3,
                            1,
                            Perk.ORBITAL,
                            2,
                            gate));
    }
}
