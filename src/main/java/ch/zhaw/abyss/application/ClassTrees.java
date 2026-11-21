package ch.zhaw.abyss.application;

import static ch.zhaw.abyss.application.SkillTree.Perk.ABILITY;
import static ch.zhaw.abyss.application.SkillTree.Perk.AREA;
import static ch.zhaw.abyss.application.SkillTree.Perk.ARMOR;
import static ch.zhaw.abyss.application.SkillTree.Perk.ATTACK_SPEED;
import static ch.zhaw.abyss.application.SkillTree.Perk.BURN;
import static ch.zhaw.abyss.application.SkillTree.Perk.CHOICE;
import static ch.zhaw.abyss.application.SkillTree.Perk.COOLDOWN;
import static ch.zhaw.abyss.application.SkillTree.Perk.CRIT;
import static ch.zhaw.abyss.application.SkillTree.Perk.CRIT_DAMAGE;
import static ch.zhaw.abyss.application.SkillTree.Perk.DAMAGE;
import static ch.zhaw.abyss.application.SkillTree.Perk.ENERGY;
import static ch.zhaw.abyss.application.SkillTree.Perk.HEALTH;
import static ch.zhaw.abyss.application.SkillTree.Perk.KITS;
import static ch.zhaw.abyss.application.SkillTree.Perk.MOVE;
import static ch.zhaw.abyss.application.SkillTree.Perk.ORBITAL;
import static ch.zhaw.abyss.application.SkillTree.Perk.PICKUP;
import static ch.zhaw.abyss.application.SkillTree.Perk.PROJECTILE;
import static ch.zhaw.abyss.application.SkillTree.Perk.XP;

import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.application.TreeBlueprint.NodeSpec;
import ch.zhaw.abyss.domain.Weapon;

import java.util.List;

/**
 * Knoten der fünf Klassenbäume.
 *
 * <p>Datentabelle: je Knoten eine Zeile aus Kennung, Name, Wirkungstext, Punkten, Art und Stärke
 * der Wirkung; je Ast eine Tabelle von links nach rechts, dazu der Schlussknoten. Jeder Klassenbaum
 * hat Äste mit drei, zwei und zwei Knoten; der Schlussknoten schaltet eine Waffe frei oder gibt
 * eine starke Wirkung. Die Reihenfolge der Zeilen ist die Reihenfolge im Katalog. Kennungen stehen
 * in Spielständen und ändern sich nie. Die Stärke hat die Einheit der Art: Anteil (.1 = 10 %),
 * Anzahl oder Lebenspunkte; die Ziffer im Wirkungstext nennt denselben Wert.
 *
 * <p>Nicht zuständig für Spalte, Zeile und Voraussetzungen ({@link TreeBlueprint}).
 */
final class ClassTrees {
    /** Punkte eines Schlussknotens, der eine Waffe freischaltet. */
    private static final int WEAPON_CAPSTONE_COST = 4;

    /** Mechanikerin, oberer Ast von links nach rechts. */
    private static final NodeSpec[] MECHANIC_UPPER = {
        new NodeSpec("m.1", "Werkzeugsatz", "+1 Medkit", 1, KITS, 1),
        new NodeSpec("m.2", "Servorotor", "+1 Kreiselmesser dauerhaft", 2, ORBITAL, 1),
        new NodeSpec("m.3", "Meisterzange", "+10 % Waffenschaden", 3, DAMAGE, .1),
    };

    /** Mechanikerin, mittlerer Ast von links nach rechts. */
    private static final NodeSpec[] MECHANIC_MIDDLE = {
        new NodeSpec("m.4", "Drehmoment", "+10 % Waffenschaden", 1, DAMAGE, .1),
        new NodeSpec("m.5", "Takt der Maschine", "+8 % Angriffstempo", 2, ATTACK_SPEED, .08),
    };

    /** Mechanikerin, unterer Ast von links nach rechts. */
    private static final NodeSpec[] MECHANIC_LOWER = {
        new NodeSpec("m.6", "Werkanzug", "+20 max. Leben", 1, HEALTH, 20),
        new NodeSpec("m.7", "Notreparatur", "−8 % erlittener Schaden", 2, ARMOR, .08),
    };

    /** Harpunier, oberer Ast von links nach rechts. */
    private static final NodeSpec[] HARPOONER_UPPER = {
        new NodeSpec("h.1", "Ruhige Hand", "+5 % Krit-Chance", 1, CRIT, .05),
        new NodeSpec("h.2", "Widerhaken", "+30 % Krit-Schaden", 2, CRIT_DAMAGE, .3),
        new NodeSpec(
                "h.3", "Doppelschuss", "+1 Geschoss für alle Fernkampfwaffen", 3, PROJECTILE, 1),
    };

    /** Harpunier, mittlerer Ast von links nach rechts. */
    private static final NodeSpec[] HARPOONER_MIDDLE = {
        new NodeSpec("h.4", "Schnelles Nachladen", "+10 % Angriffstempo", 1, ATTACK_SPEED, .1),
        new NodeSpec("h.5", "Weitsicht", "+30 % Sammelradius", 2, PICKUP, .3),
    };

    /** Harpunier, unterer Ast von links nach rechts. */
    private static final NodeSpec[] HARPOONER_LOWER = {
        new NodeSpec("h.6", "Flossen", "+8 % Lauftempo", 1, MOVE, .08),
        new NodeSpec("h.7", "Hakenschlag", "−10 % Abklingzeiten", 2, COOLDOWN, .1),
    };

    /** Harpunier, Schlussknoten. */
    private static final NodeSpec HARPOONER_CAPSTONE =
            new NodeSpec(
                    "h.cap",
                    "Sturmharpune",
                    "+1 Geschoss für alle Fernkampfwaffen",
                    4,
                    PROJECTILE,
                    1);

    /** Schweisserin, oberer Ast von links nach rechts. */
    private static final NodeSpec[] WELDER_UPPER = {
        new NodeSpec("w.1", "Brennstoff", "+10 % Brandchance", 1, BURN, .1),
        new NodeSpec(
                "w.2", "Weissglut", "+15 % Fähigkeits- und Explosionsschaden", 2, ABILITY, .15),
        new NodeSpec("w.3", "Flammenkegel", "+10 % Fläche", 3, AREA, .1),
    };

    /** Schweisserin, mittlerer Ast von links nach rechts. */
    private static final NodeSpec[] WELDER_MIDDLE = {
        new NodeSpec("w.4", "Schutzmaske", "−6 % erlittener Schaden", 1, ARMOR, .06),
        new NodeSpec("w.5", "Ruhige Naht", "+10 % Waffenschaden", 2, DAMAGE, .1),
    };

    /** Schweisserin, unterer Ast von links nach rechts. */
    private static final NodeSpec[] WELDER_LOWER = {
        new NodeSpec("w.6", "Hitzekern", "+20 max. Leben", 1, HEALTH, 20),
        new NodeSpec("w.7", "Aufladung", "+30 maximale Energie", 2, ENERGY, 30),
    };

    /** Koloss, oberer Ast von links nach rechts. */
    private static final NodeSpec[] TITAN_UPPER = {
        new NodeSpec("t.1", "Dicke Platten", "+30 max. Leben", 1, HEALTH, 30),
        new NodeSpec("t.2", "Standfest", "−8 % erlittener Schaden", 2, ARMOR, .08),
        new NodeSpec("t.3", "Wucht", "+12 % Waffenschaden", 3, DAMAGE, .12),
    };

    /** Koloss, mittlerer Ast von links nach rechts. */
    private static final NodeSpec[] TITAN_MIDDLE = {
        new NodeSpec("t.4", "Stampfer", "+12 % Fläche", 1, AREA, .12),
        new NodeSpec("t.5", "Marschtritt", "+6 % Lauftempo", 2, MOVE, .06),
    };

    /** Koloss, unterer Ast von links nach rechts. */
    private static final NodeSpec[] TITAN_LOWER = {
        new NodeSpec("t.6", "Eisenwille", "+1 Medkit", 1, KITS, 1),
        new NodeSpec("t.7", "Zorn", "+8 % Angriffstempo", 2, ATTACK_SPEED, .08),
    };

    /** Funkerin, oberer Ast von links nach rechts. */
    private static final NodeSpec[] SPARK_UPPER = {
        new NodeSpec("s.1", "Zusatzzellen", "+30 maximale Energie", 1, ENERGY, 30),
        new NodeSpec("s.2", "Energiefluss", "−10 % Abklingzeiten", 2, COOLDOWN, .1),
        new NodeSpec("s.3", "Fokus", "+20 % Fähigkeits- und Explosionsschaden", 3, ABILITY, .2),
    };

    /** Funkerin, mittlerer Ast von links nach rechts. */
    private static final NodeSpec[] SPARK_MIDDLE = {
        new NodeSpec("s.4", "Statik", "+4 % Krit-Chance", 1, CRIT, .04),
        new NodeSpec("s.5", "Datenstrom", "+15 % XP", 2, XP, .15),
    };

    /** Funkerin, unterer Ast von links nach rechts. */
    private static final NodeSpec[] SPARK_LOWER = {
        new NodeSpec("s.6", "Relais", "+1 Karte bei jedem Level-Up", 1, CHOICE, 1),
        new NodeSpec("s.7", "Feldschild", "−6 % erlittener Schaden", 2, ARMOR, .06),
    };

    /** Funkerin, Schlussknoten. */
    private static final NodeSpec SPARK_CAPSTONE =
            new NodeSpec("s.cap", "Funkenkrone", "+2 Kreiselmesser dauerhaft", 4, ORBITAL, 2);

    /** Nur statische Mitglieder. */
    private ClassTrees() {}

    /**
     * Baut die Knoten der Mechanikerin.
     *
     * @return Knoten in Katalogfolge
     */
    static List<SkillNode> mechanic() {
        return TreeBlueprint.create(SkillTree.MECHANIC)
                .branch(MECHANIC_UPPER)
                .branch(MECHANIC_MIDDLE)
                .branch(MECHANIC_LOWER)
                .weaponCapstone("m.cap", Weapon.DRILL, WEAPON_CAPSTONE_COST)
                .build();
    }

    /**
     * Baut die Knoten des Harpuniers.
     *
     * @return Knoten in Katalogfolge
     */
    static List<SkillNode> harpooner() {
        return TreeBlueprint.create(SkillTree.HARPOONER)
                .branch(HARPOONER_UPPER)
                .branch(HARPOONER_MIDDLE)
                .branch(HARPOONER_LOWER)
                .capstone(HARPOONER_CAPSTONE)
                .build();
    }

    /**
     * Baut die Knoten der Schweisserin.
     *
     * @return Knoten in Katalogfolge
     */
    static List<SkillNode> welder() {
        return TreeBlueprint.create(SkillTree.WELDER)
                .branch(WELDER_UPPER)
                .branch(WELDER_MIDDLE)
                .branch(WELDER_LOWER)
                .weaponCapstone("w.cap", Weapon.PLASMA, WEAPON_CAPSTONE_COST)
                .build();
    }

    /**
     * Baut die Knoten des Koloss.
     *
     * @return Knoten in Katalogfolge
     */
    static List<SkillNode> titan() {
        return TreeBlueprint.create(SkillTree.TITAN)
                .branch(TITAN_UPPER)
                .branch(TITAN_MIDDLE)
                .branch(TITAN_LOWER)
                .weaponCapstone("t.cap", Weapon.SCYTHE, WEAPON_CAPSTONE_COST)
                .build();
    }

    /**
     * Baut die Knoten der Funkerin.
     *
     * @return Knoten in Katalogfolge
     */
    static List<SkillNode> spark() {
        return TreeBlueprint.create(SkillTree.SPARK)
                .branch(SPARK_UPPER)
                .branch(SPARK_MIDDLE)
                .branch(SPARK_LOWER)
                .capstone(SPARK_CAPSTONE)
                .build();
    }
}
