package ch.zhaw.abyss.application;

import java.util.function.BiPredicate;
import java.util.function.Function;

/**
 * Öffnungsbedingung eines Skill-Baums samt dem Text, der sie dem Spieler nennt.
 *
 * <p>Die vier Bedingungen sind geteilte Exemplare; jeder Baum hält eines davon. Regel und Text
 * werden bei jedem Aufruf neu ausgewertet, der Text der Klassenbäume also aus dem aktuellen Namen
 * der Klasse.
 *
 * <p>Muster: Strategie (konkrete Strategien als geteilte Exemplare), Kontext {@link SkillTree}.
 * Zustandslos.
 *
 * @param rule prüft für Baum und Profil, ob der Baum offen ist
 * @param text nennt für den Baum die Bedingung als Spieltext
 */
record TreeGate(BiPredicate<SkillTree, Profile> rule, Function<SkillTree, String> text) {
    /** Anzahl Siege, ab der sich der Abgrund öffnet ({@value}). */
    private static final int REQUIRED_WINS_COUNT = 1;

    /** Der Baum steht immer offen. */
    static final TreeGate ALWAYS = new TreeGate((tree, profile) -> true, tree -> "Immer offen.");

    /** Der Baum öffnet sich nach {@link SkillTree#ARSENAL_GATE} Knoten im Tiefenbaum. */
    static final TreeGate DEPTH_NODES =
            new TreeGate(
                    (tree, profile) ->
                            profile.career().owned(SkillTree.DEPTH) >= SkillTree.ARSENAL_GATE,
                    tree -> SkillTree.ARSENAL_GATE + " Knoten im Tiefenbaum freischalten.");

    /** Der Baum öffnet sich nach dem ersten Sieg. */
    static final TreeGate FIRST_VICTORY =
            new TreeGate(
                    (tree, profile) -> profile.wins() >= REQUIRED_WINS_COUNT,
                    tree -> "Einmal die Brücke erobern.");

    /** Der Baum öffnet sich, sobald die Klasse des Klassenbaums gekauft ist. */
    static final TreeGate CLASS_OWNED =
            new TreeGate(
                    (tree, profile) -> profile.owns(tree.diver()),
                    tree -> tree.diver().title() + " unter Freischalten kaufen.");

    /**
     * Prüft, ob der Baum für das Profil offen ist.
     *
     * @param tree Baum, dessen Bedingung geprüft wird
     * @param profile Profil
     * @return {@code true}, wenn der Baum geöffnet ist
     */
    boolean open(SkillTree tree, Profile profile) {
        return rule.test(tree, profile);
    }

    /**
     * Nennt die Bedingung als Spieltext.
     *
     * @param tree Baum, dessen Bedingung genannt wird
     * @return Bedingung, unter der sich der Baum öffnet
     */
    String requirement(SkillTree tree) {
        return text.apply(tree);
    }
}
