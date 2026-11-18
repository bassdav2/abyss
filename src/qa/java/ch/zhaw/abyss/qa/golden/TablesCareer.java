package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Regeln der Laufbahn für die Solldatei der Datentabellen: Erfahrung je Rang, Rang und Fortschritt
 * aus gesammelter Erfahrung, Stufen der Waffenmeisterschaft, Verbuchung eines Tauchgangs und die
 * Punkte der Skill-Bäume. Alles rechnet mit ganzen Zahlen und gilt auf jeder Plattform.
 *
 * <p>Die Laufbahnen dieser Tabelle besitzen höchstens einen gekauften Knoten. Verstärkungen aus
 * mehreren Knoten derselben Wirkung stehen bewusst in keinem Sollwert.
 */
final class TablesCareer {
    /** Höchster Rang, dessen Bedarf an Erfahrung in der Tabelle steht. */
    private static final int LISTED_RANKS = 12;

    /** Erfahrung für die ersten vier Ränge: 400 + 550 + 700 + 850. */
    private static final long FOUR_RANKS_XP = 2_500;

    /** Erfahrung für den ersten Rang einer Klasse. */
    private static final long ONE_RANK_XP = 400;

    /**
     * Gesammelte Erfahrung der Rangtabelle: je knapp unter und auf den ersten Rangschwellen, dazu
     * grosse Werte.
     */
    private static final long[] RANK_XP = {
        0, 399, 400, 949, 950, 1_649, 1_650, 100_000, 1_000_000_000L
    };

    /** Meisterschaftserfahrung: je knapp unter und auf jeder der zehn Schwellen. */
    private static final long[] MASTERY_XP = {
        0, 75, 149, 150, 399, 400, 799, 800, 1_399, 1_400, 2_199, 2_200, 3_199, 3_200, 4_499, 4_500,
        5_999, 6_000, 7_999, 8_000, 10_499, 10_500, 99_999
    };

    /** Erfahrung und Abschüsse des verbuchten Beispiel-Tauchgangs. */
    private static final long RUN_XP = 1_000;

    /** Abschüsse mit der Waffe im Beispiel-Tauchgang. */
    private static final int RUN_KILLS = 333;

    private final List<String> lines = new ArrayList<>();

    private TablesCareer() {}

    /**
     * @return Zeilen der Laufbahnregeln
     */
    static List<String> lines() {
        var career = new TablesCareer();
        career.lines.add(TablesText.section("laufbahn"));
        career.ranks();
        career.mastery();
        career.gains();
        career.trees();
        career.limits();
        return career.lines;
    }

    private void ranks() {
        for (int rank = 0; rank <= LISTED_RANKS; rank++)
            lines.add("Rang " + rank + " erfahrung_bis_zum_naechsten=" + Career.xpForRank(rank));
        for (long xp : RANK_XP)
            lines.add(
                    "Erfahrung "
                            + xp
                            + ": rang="
                            + Career.rankFor(xp)
                            + " fortschritt="
                            + Career.rankProgress(xp));
    }

    private void mastery() {
        for (long xp : MASTERY_XP) {
            var career = new Career(0, Map.of(), Map.of(Weapon.WRENCH, xp), Set.of());
            lines.add(
                    "Meisterschaft erfahrung="
                            + xp
                            + ": stufe="
                            + career.mastery(Weapon.WRENCH)
                            + " fortschritt="
                            + career.masteryProgress(Weapon.WRENCH)
                            + " andere_waffe="
                            + career.mastery(Weapon.KNIVES));
        }
    }

    /**
     * Verbuchung eines Tauchgangs, einmal ohne und einmal mit dem Knoten für mehr Meisterschaft.
     */
    private void gains() {
        lines.add("Verbuchung ohne knoten: " + gain(Career.NEW));
        for (SkillNode node : SkillNode.catalog())
            if (node.perk() == SkillTree.Perk.MASTERY_XP) {
                lines.add("Verbuchung mit " + node.id() + ": " + gain(Career.NEW.with(node)));
                break;
            }
        Career negative = Career.NEW.gain(-RUN_XP, DiverClass.SPARK, Map.of());
        lines.add("Verbuchung negativer erfahrung: laufbahn=" + negative.xp());
    }

    private static String gain(Career before) {
        Career after = before.gain(RUN_XP, DiverClass.TITAN, Map.of(Weapon.ANCHOR, RUN_KILLS));
        return "laufbahn="
                + after.xp()
                + " rang="
                + after.rank()
                + " klasse="
                + after.xp(DiverClass.TITAN)
                + " klassenrang="
                + after.rank(DiverClass.TITAN)
                + " andere_klasse="
                + after.xp(DiverClass.SPARK)
                + " meisterschaft="
                + after.mastery(Weapon.ANCHOR)
                + " fortschritt="
                + after.masteryProgress(Weapon.ANCHOR);
    }

    /** Punkte, Erreichbarkeit und Kaufbarkeit je Baum: Rang 4, erster Knoten gekauft. */
    private void trees() {
        SkillNode first = SkillNode.catalog().getFirst();
        var career =
                new Career(
                        FOUR_RANKS_XP,
                        Map.of(DiverClass.HARPOONER, ONE_RANK_XP),
                        Map.of(),
                        Set.of(first.id()));
        Profile fresh = Profile.fresh();
        for (SkillTree tree : SkillTree.values()) {
            var reachable = new StringJoiner(",");
            var buyable = new StringJoiner(",");
            for (SkillNode node : tree.nodes()) {
                if (career.reachable(node)) reachable.add(node.id());
                if (career.canBuy(node, fresh)) buyable.add(node.id());
            }
            lines.add(
                    "Baum "
                            + tree.name()
                            + ": punkte="
                            + career.points(tree)
                            + " gekauft="
                            + career.owned(tree)
                            + " erreichbar="
                            + TablesText.orNothing(reachable.toString())
                            + " kaufbar_im_neuen_profil="
                            + TablesText.orNothing(buyable.toString()));
        }
    }

    private void limits() {
        lines.add(
                "Laufbahn negative erfahrung: "
                        + TablesText.guarded(
                                () -> "rang=" + new Career(-1, null, null, null).rank()));
        String known = SkillNode.catalog().getFirst().id();
        var career =
                new Career(
                        0,
                        Map.of(DiverClass.MECHANIC, 0L),
                        Map.of(Weapon.WRENCH, -1L),
                        Set.of(known, "unbekannt"));
        lines.add(
                "Laufbahn bereinigt: knoten="
                        + career.nodes().size()
                        + " klassenwerte="
                        + career.diverXp().size()
                        + " waffenwerte="
                        + career.weaponXp().size());
        lines.add(
                "Laufbahn neu: rang="
                        + Career.NEW.rank()
                        + " knoten="
                        + Career.NEW.nodes().size()
                        + " punkte="
                        + Career.NEW.points(SkillTree.DEPTH));
    }
}
