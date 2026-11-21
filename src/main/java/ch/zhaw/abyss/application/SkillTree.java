package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Weapon;

import java.util.List;
import java.util.Optional;

/**
 * Skill-Bäume der Laufbahn. Der Tiefenbaum steht allen offen; weitere Bäume öffnen sich durch
 * Fortschritt. Kontobäume werden mit Punkten aus dem Laufbahnrang bezahlt, Klassenbäume mit Punkten
 * aus dem Rang der jeweiligen Klasse und wirken nur, wenn diese Klasse taucht.
 *
 * <p>Nicht zuständig für die Knoten selbst; sie stehen in fester Reihenfolge im Katalog ({@code
 * SkillCatalog}) und werden je Baum aus Tabellen gebaut. Die Namen der Bäume werden nicht
 * gespeichert; Spielstände führen nur die Kennungen der Knoten.
 *
 * <p>Muster: Strategie (Kontext), Mitspieler {@code TreeGate} mit der Öffnungsbedingung je Baum.
 */
public enum SkillTree {
    /** Grundlagen für jede Taucherin: Kraft, Überladung, Rumpf. */
    DEPTH("TIEFE", "Tiefenbaum", null, TreeGate.ALWAYS),
    /** Waffen und Geschosse, öffnet sich nach fünf Knoten im Tiefenbaum. */
    ARSENAL("ARSENAL", "Arsenal", null, TreeGate.DEPTH_NODES),
    /** Endgame-Verstärkungen, öffnet sich nach dem ersten Sieg. */
    ABYSS("ABGRUND", "Abgrund", null, TreeGate.FIRST_VICTORY),
    /** Klassenbaum der Mechanikerin. */
    MECHANIC("MECH", "Mechanikerin", DiverClass.MECHANIC, TreeGate.CLASS_OWNED),
    /** Klassenbaum des Harpuniers. */
    HARPOONER("HARP", "Harpunier", DiverClass.HARPOONER, TreeGate.CLASS_OWNED),
    /** Klassenbaum der Schweisserin. */
    WELDER("SCHW", "Schweisserin", DiverClass.WELDER, TreeGate.CLASS_OWNED),
    /** Klassenbaum des Koloss. */
    TITAN("KOLOSS", "Koloss", DiverClass.TITAN, TreeGate.CLASS_OWNED),
    /** Klassenbaum der Funkerin. */
    SPARK("FUNK", "Funkerin", DiverClass.SPARK, TreeGate.CLASS_OWNED);

    /** Knoten im Tiefenbaum, ab denen sich das Arsenal öffnet. */
    public static final int ARSENAL_GATE = 5;

    private final String tab, title;

    /** Klasse eines Klassenbaums; {@code null} für die drei Kontobäume. */
    private final DiverClass diver;

    /** Öffnungsbedingung samt Spieltext; geteiltes Exemplar. */
    private final TreeGate gate;

    /**
     * Legt einen Baum an.
     *
     * @param tab kurze Beschriftung des Reiters
     * @param title Name des Baums
     * @param diver Klasse eines Klassenbaums, {@code null} für Kontobäume
     * @param gate Öffnungsbedingung
     */
    SkillTree(String tab, String title, DiverClass diver, TreeGate gate) {
        this.tab = tab;
        this.title = title;
        this.diver = diver;
        this.gate = gate;
    }

    /**
     * Liefert die kurze Beschriftung des Reiters. Ohne Aufrufer; bleibt wegen des öffentlichen
     * Vertrags der Anwendungsschicht.
     *
     * @return kurze Beschriftung des Reiters
     */
    public String tab() {
        return tab;
    }

    /**
     * Liefert den Namen, den die Oberfläche zeigt.
     *
     * @return Name des Baums
     */
    public String title() {
        return title;
    }

    /**
     * Liefert die Klasse, für die ein Klassenbaum gilt.
     *
     * @return Klasse eines Klassenbaums, sonst {@code null}
     */
    public DiverClass diver() {
        return diver;
    }

    /**
     * Sagt, ob der Baum ein Klassenbaum ist und mit Punkten aus dem Klassenrang bezahlt wird.
     *
     * @return {@code true} für Klassenbäume
     */
    public boolean classTree() {
        return diver != null;
    }

    /**
     * Prüft die Öffnungsbedingung des Baums.
     *
     * @param profile Profil
     * @return {@code true}, wenn der Baum geöffnet ist
     */
    public boolean open(Profile profile) {
        return gate.open(this, profile);
    }

    /**
     * Nennt die Öffnungsbedingung als Spieltext.
     *
     * @return Bedingung, unter der sich der Baum öffnet
     */
    public String requirement() {
        return gate.requirement(this);
    }

    /**
     * Filtert bei jedem Aufruf die Knoten dieses Baums aus dem Katalog.
     *
     * @return Knoten dieses Baums in Katalogfolge, unveränderlich
     */
    public List<SkillNode> nodes() {
        return SkillNode.catalog().stream().filter(node -> node.tree() == this).toList();
    }

    /**
     * Wirkung eines Knotens. Die Laufbahn summiert die Stärken je Wirkung; die Namen der Konstanten
     * werden nicht gespeichert.
     */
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
     * @param cost Punkte, mindestens 1
     * @param requires Kennungen, die vorher gekauft sein müssen
     * @param column Spalte in der Darstellung, ab 0
     * @param row Zeile in der Darstellung, ab 0
     * @param perk Art der Wirkung
     * @param amount Stärke der Wirkung in der Einheit der Art (Anteil, Anzahl oder Punkte)
     * @param weapon freigeschaltete Waffe, nur bei {@link Perk#WEAPON}, sonst {@code null}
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
        /**
         * Prüft und kopiert die Werte.
         *
         * @throws IllegalArgumentException wenn Punkte, Spalte oder Zeile ausserhalb des Bereichs
         *     liegen oder Waffe und Wirkung nicht zusammenpassen
         */
        public SkillNode {
            requires = List.copyOf(requires);
            if (cost <= 0 || column < 0 || row < 0)
                throw new IllegalArgumentException("Ungültiger Knoten");
            if ((perk == Perk.WEAPON) != (weapon != null))
                throw new IllegalArgumentException("Waffenknoten ohne Waffe");
        }

        /**
         * Leitet weiter an den Katalog ({@code SkillCatalog.nodes()}).
         *
         * @return alle Knoten aller Bäume in fester Reihenfolge, unveränderlich
         */
        public static List<SkillNode> catalog() {
            return SkillCatalog.nodes();
        }

        /**
         * Leitet weiter an den Katalog ({@code SkillCatalog.find(String)}).
         *
         * @param id Kennung; {@code null} ergibt leer
         * @return Knoten oder leer
         */
        public static Optional<SkillNode> find(String id) {
            return SkillCatalog.find(id);
        }
    }
}
