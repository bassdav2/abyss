package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Weapon;

import java.util.List;
import java.util.Optional;

/**
 * Skill-Bäume der Laufbahn. Der Tiefenbaum steht allen offen; weitere Bäume öffnen sich durch
 * Fortschritt. Kontobäume werden mit Punkten aus dem Laufbahnrang bezahlt, Klassenbäume mit Punkten
 * aus dem Rang der jeweiligen Klasse und wirken nur, wenn diese Klasse taucht.
 */
public enum SkillTree {
    /** Grundlagen für jede Taucherin: Kraft, Überladung, Rumpf. */
    DEPTH("TIEFE", "Tiefenbaum", null),
    /** Waffen und Geschosse, öffnet sich nach fünf Knoten im Tiefenbaum. */
    ARSENAL("ARSENAL", "Arsenal", null),
    /** Endgame-Verstärkungen, öffnet sich nach dem ersten Sieg. */
    ABYSS("ABGRUND", "Abgrund", null),
    /** Klassenbaum der Mechanikerin. */
    MECHANIC("MECH", "Mechanikerin", DiverClass.MECHANIC),
    /** Klassenbaum des Harpuniers. */
    HARPOONER("HARP", "Harpunier", DiverClass.HARPOONER),
    /** Klassenbaum der Schweisserin. */
    WELDER("SCHW", "Schweisserin", DiverClass.WELDER),
    /** Klassenbaum des Koloss. */
    TITAN("KOLOSS", "Koloss", DiverClass.TITAN),
    /** Klassenbaum der Funkerin. */
    SPARK("FUNK", "Funkerin", DiverClass.SPARK);

    /** Knoten im Tiefenbaum, ab denen sich das Arsenal öffnet. */
    public static final int ARSENAL_GATE = 5;

    private final String tab, title;
    private final DiverClass diver;

    SkillTree(String tab, String title, DiverClass diver) {
        this.tab = tab;
        this.title = title;
        this.diver = diver;
    }

    /**
     * @return kurze Beschriftung des Reiters
     */
    public String tab() {
        return tab;
    }

    /**
     * @return Name des Baums
     */
    public String title() {
        return title;
    }

    /**
     * @return Klasse eines Klassenbaums, sonst {@code null}
     */
    public DiverClass diver() {
        return diver;
    }

    /**
     * @return {@code true} für Klassenbäume
     */
    public boolean classTree() {
        return diver != null;
    }

    /**
     * @param profile Profil
     * @return {@code true}, wenn der Baum geöffnet ist
     */
    public boolean open(Profile profile) {
        return switch (this) {
            case DEPTH -> true;
            case ARSENAL -> profile.career().owned(DEPTH) >= ARSENAL_GATE;
            case ABYSS -> profile.wins() >= 1;
            default -> profile.owns(diver);
        };
    }

    /**
     * @return Bedingung, unter der sich der Baum öffnet
     */
    public String requirement() {
        return switch (this) {
            case DEPTH -> "Immer offen.";
            case ARSENAL -> ARSENAL_GATE + " Knoten im Tiefenbaum freischalten.";
            case ABYSS -> "Einmal die Brücke erobern.";
            default -> diver.title() + " unter Freischalten kaufen.";
        };
    }

    /**
     * @return Knoten dieses Baums
     */
    public List<SkillNode> nodes() {
        return SkillNode.catalog().stream().filter(node -> node.tree() == this).toList();
    }

    /** Wirkung eines Knotens. */
    public enum Perk {
        /** Werkzeugschaden. */
        DAMAGE,
        /** Angriffstempo. */
        ATTACK_SPEED,
        /** Wirkungsbereich. */
        AREA,
        /** Überladung aus Splittern. */
        XP,
        /** Sammelradius. */
        PICKUP,
        /** Kritische Trefferchance. */
        CRIT,
        /** Zusätzliche Karte bei Levelaufstiegen. */
        CHOICE,
        /** Maximale Integrität. */
        HEALTH,
        /** Weniger erlittener Schaden. */
        ARMOR,
        /** Lauftempo. */
        MOVE,
        /** Maximale Energie. */
        ENERGY,
        /** Kürzere Abklingzeiten. */
        COOLDOWN,
        /** Modul- und Explosionsschaden. */
        ABILITY,
        /** Kritischer Schaden. */
        CRIT_DAMAGE,
        /** Brandchance. */
        BURN,
        /** Zusätzliche Geschosse. */
        PROJECTILE,
        /** Zusätzliche Kreiselmesser. */
        ORBITAL,
        /** Zusätzliche Reparatursets. */
        KITS,
        /** Levelaufstiege zu Beginn. */
        START_LEVEL,
        /** Werkstattstufe zu Beginn. */
        START_WEAPON,
        /** Seltene Module zu Beginn. */
        START_RARE,
        /** Grössere Schwärme. */
        HORDES,
        /** Mehr Datenkerne nach jedem Tauchgang. */
        CORES,
        /** Mehr Waffenmeisterschaft. */
        MASTERY_XP,
        /** Schaltet eine Waffe frei. */
        WEAPON
    }

    /**
     * Knoten eines Skill-Baums.
     *
     * @param id eindeutige Kennung
     * @param tree Baum
     * @param title Name
     * @param effect Wirkung in einem Satz
     * @param cost Punkte
     * @param requires Kennungen, die vorher gekauft sein müssen
     * @param column Spalte in der Darstellung
     * @param row Zeile in der Darstellung
     * @param perk Art der Wirkung
     * @param amount Stärke der Wirkung
     * @param weapon freigeschaltete Waffe oder {@code null}
     */
    public record SkillNode(
            String id,
            SkillTree tree,
            String title,
            String effect,
            int cost,
            List<String> requires,
            int column,
            int row,
            Perk perk,
            double amount,
            Weapon weapon) {
        /** Prüft und kopiert die Werte. */
        public SkillNode {
            requires = List.copyOf(requires);
            if (cost <= 0 || column < 0 || row < 0)
                throw new IllegalArgumentException("Ungültiger Knoten");
            if ((perk == Perk.WEAPON) != (weapon != null))
                throw new IllegalArgumentException("Waffenknoten ohne Waffe");
        }

        /**
         * @return alle Knoten aller Bäume
         */
        public static List<SkillNode> catalog() {
            return SkillCatalog.nodes();
        }

        /**
         * @param id Kennung
         * @return Knoten oder leer
         */
        public static Optional<SkillNode> find(String id) {
            return SkillCatalog.find(id);
        }

        static SkillNode node(
                String id,
                SkillTree tree,
                String title,
                String effect,
                int cost,
                int column,
                int row,
                Perk perk,
                double amount,
                String... requires) {
            return new SkillNode(
                    id,
                    tree,
                    title,
                    effect,
                    cost,
                    List.of(requires),
                    column,
                    row,
                    perk,
                    amount,
                    null);
        }

        static SkillNode weapon(
                String id, SkillTree tree, Weapon weapon, int cost, String... requires) {
            return new SkillNode(
                    id,
                    tree,
                    weapon.title(),
                    "Neue Waffe: " + weapon.description(),
                    cost,
                    List.of(requires),
                    3,
                    1,
                    Perk.WEAPON,
                    1,
                    weapon);
        }
    }
}
