package ch.zhaw.abyss.application;

import static ch.zhaw.abyss.application.SkillTree.Perk.AREA;
import static ch.zhaw.abyss.application.SkillTree.Perk.ARMOR;
import static ch.zhaw.abyss.application.SkillTree.Perk.ATTACK_SPEED;
import static ch.zhaw.abyss.application.SkillTree.Perk.CHOICE;
import static ch.zhaw.abyss.application.SkillTree.Perk.CORES;
import static ch.zhaw.abyss.application.SkillTree.Perk.CRIT;
import static ch.zhaw.abyss.application.SkillTree.Perk.CRIT_DAMAGE;
import static ch.zhaw.abyss.application.SkillTree.Perk.DAMAGE;
import static ch.zhaw.abyss.application.SkillTree.Perk.HEALTH;
import static ch.zhaw.abyss.application.SkillTree.Perk.HORDES;
import static ch.zhaw.abyss.application.SkillTree.Perk.MASTERY_XP;
import static ch.zhaw.abyss.application.SkillTree.Perk.ORBITAL;
import static ch.zhaw.abyss.application.SkillTree.Perk.PICKUP;
import static ch.zhaw.abyss.application.SkillTree.Perk.PROJECTILE;
import static ch.zhaw.abyss.application.SkillTree.Perk.START_LEVEL;
import static ch.zhaw.abyss.application.SkillTree.Perk.START_RARE;
import static ch.zhaw.abyss.application.SkillTree.Perk.START_WEAPON;
import static ch.zhaw.abyss.application.SkillTree.Perk.XP;

import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.application.TreeBlueprint.NodeSpec;

import java.util.List;

/**
 * Knoten der drei Kontobäume Tiefe, Arsenal und Abgrund.
 *
 * <p>Datentabelle: je Knoten eine Zeile aus Kennung, Name, Wirkungstext, Punkten, Art und Stärke
 * der Wirkung; je Ast eine Tabelle von links nach rechts, dazu der Schlussknoten. Die Reihenfolge
 * der Zeilen ist die Reihenfolge im Katalog. Kennungen stehen in Spielständen und ändern sich nie.
 * Die Stärke hat die Einheit der Art: Anteil (.08 = 8 %), Anzahl oder Lebenspunkte; die Ziffer im
 * Wirkungstext nennt denselben Wert.
 *
 * <p>Nicht zuständig für Spalte, Zeile und Voraussetzungen ({@link TreeBlueprint}).
 */
final class AccountTrees {
    /** Tiefenbaum, oberer Ast von links nach rechts. */
    private static final NodeSpec[] DEPTH_UPPER = {
        new NodeSpec("d.dmg1", "Schneidwerk I", "+8 % Waffenschaden", 1, DAMAGE, .08),
        new NodeSpec("d.dmg2", "Schneidwerk II", "+8 % Waffenschaden", 1, DAMAGE, .08),
        new NodeSpec("d.speed", "Taktgeber", "+8 % Angriffstempo", 2, ATTACK_SPEED, .08),
        new NodeSpec("d.crit", "Zielsystem", "+5 % Krit-Chance", 2, CRIT, .05),
        new NodeSpec("d.dmg3", "Schneidwerk III", "+12 % Waffenschaden", 3, DAMAGE, .12),
    };

    /** Tiefenbaum, mittlerer Ast von links nach rechts. */
    private static final NodeSpec[] DEPTH_MIDDLE = {
        new NodeSpec("d.xp1", "Datenlink I", "+12 % XP", 1, XP, .12),
        new NodeSpec("d.magnet", "Magnetspule", "+30 % Sammelradius", 1, PICKUP, .3),
        new NodeSpec("d.xp2", "Datenlink II", "+15 % XP", 2, XP, .15),
        new NodeSpec("d.choice", "Erweiterte Auswahl", "+1 Karte bei jedem Level-Up", 3, CHOICE, 1),
        new NodeSpec("d.start", "Frühstart", "2 Level-Ups direkt zu Beginn", 3, START_LEVEL, 2),
    };

    /** Tiefenbaum, unterer Ast von links nach rechts. */
    private static final NodeSpec[] DEPTH_LOWER = {
        new NodeSpec("d.hp1", "Verstärkter Anzug", "+15 max. Leben", 1, HEALTH, 15),
        new NodeSpec("d.armor1", "Druckplatten", "−6 % erlittener Schaden", 1, ARMOR, .06),
        new NodeSpec("d.area", "Druckfeld", "+10 % Fläche", 2, AREA, .1),
        new NodeSpec("d.hp2", "Titanrippen", "+25 max. Leben", 2, HEALTH, 25),
        new NodeSpec("d.armor2", "Tiefenpanzer", "−10 % erlittener Schaden", 3, ARMOR, .1),
    };

    /** Tiefenbaum, Schlussknoten. */
    private static final NodeSpec DEPTH_CAPSTONE =
            new NodeSpec(
                    "d.eye",
                    "Abgrundblick",
                    "+1 Geschoss für alle Fernkampfwaffen",
                    4,
                    PROJECTILE,
                    1);

    /** Arsenal, oberer Ast von links nach rechts. */
    private static final NodeSpec[] ARSENAL_UPPER = {
        new NodeSpec("a.forge1", "Schmiede I", "Waffe startet auf Stufe 1", 1, START_WEAPON, 1),
        new NodeSpec("a.forge2", "Schmiede II", "+1 Waffenstufe zu Beginn", 2, START_WEAPON, 1),
        new NodeSpec("a.forge3", "Schmiede III", "+1 Waffenstufe zu Beginn", 3, START_WEAPON, 1),
    };

    /** Arsenal, mittlerer Ast von links nach rechts. */
    private static final NodeSpec[] ARSENAL_MIDDLE = {
        new NodeSpec("a.master", "Waffenkenner", "+50 % Waffenmeisterschaft", 1, MASTERY_XP, .5),
        new NodeSpec("a.hollow", "Hohlschliff", "+40 % Krit-Schaden", 2, CRIT_DAMAGE, .4),
        new NodeSpec("a.loot", "Beutekiste", "1 seltenes Upgrade zu Beginn", 3, START_RARE, 1),
    };

    /** Arsenal, unterer Ast von links nach rechts. */
    private static final NodeSpec[] ARSENAL_LOWER = {
        new NodeSpec("a.rotor", "Kreiselwerk", "+1 Kreiselmesser dauerhaft", 2, ORBITAL, 1),
        new NodeSpec("a.blast", "Sprengkunst", "+12 % Fläche", 2, AREA, .12),
        new NodeSpec(
                "a.double", "Doppellauf", "+1 Geschoss für alle Fernkampfwaffen", 4, PROJECTILE, 1),
    };

    /** Arsenal, Schlussknoten. */
    private static final NodeSpec ARSENAL_CAPSTONE =
            new NodeSpec(
                    "a.armory",
                    "Volles Arsenal",
                    "+1 seltenes Upgrade zu Beginn",
                    5,
                    START_RARE,
                    1);

    /** Abgrund, oberer Ast von links nach rechts. */
    private static final NodeSpec[] ABYSS_UPPER = {
        new NodeSpec(
                "b.cores1", "Kernsammler I", "+25 % Kerne nach jedem Tauchgang", 2, CORES, .25),
        new NodeSpec("b.cores2", "Kernsammler II", "+25 % Kerne", 3, CORES, .25),
        new NodeSpec("b.cores3", "Kernsammler III", "+50 % Kerne", 4, CORES, .5),
    };

    /** Abgrund, mittlerer Ast von links nach rechts. */
    private static final NodeSpec[] ABYSS_MIDDLE = {
        new NodeSpec("b.bait", "Schwarmköder", "+25 % grössere Schwärme", 2, HORDES, .25),
        new NodeSpec("b.hunger", "Schwarmgier", "+25 % XP", 3, XP, .25),
        new NodeSpec("b.rush", "Tiefenrausch", "+12 % Angriffstempo", 3, ATTACK_SPEED, .12),
    };

    /** Abgrund, unterer Ast von links nach rechts. */
    private static final NodeSpec[] ABYSS_LOWER = {
        new NodeSpec("b.press", "Überdruck", "+15 % Waffenschaden", 3, DAMAGE, .15),
        new NodeSpec("b.cards", "Endlose Wahl", "+1 Karte bei jedem Level-Up", 4, CHOICE, 1),
        new NodeSpec("b.rotor", "Abgrundrotor", "+1 Kreiselmesser dauerhaft", 4, ORBITAL, 1),
    };

    /** Abgrund, Schlussknoten. */
    private static final NodeSpec ABYSS_CAPSTONE =
            new NodeSpec(
                    "b.leviathan",
                    "Leviathan",
                    "+1 Geschoss für alle Fernkampfwaffen",
                    6,
                    PROJECTILE,
                    1);

    /** Nur statische Mitglieder. */
    private AccountTrees() {}

    /**
     * Baut die Knoten des Tiefenbaums.
     *
     * @return Knoten in Katalogfolge
     */
    static List<SkillNode> depth() {
        return TreeBlueprint.create(SkillTree.DEPTH)
                .branch(DEPTH_UPPER)
                .branch(DEPTH_MIDDLE)
                .branch(DEPTH_LOWER)
                .capstone(DEPTH_CAPSTONE)
                .build();
    }

    /**
     * Baut die Knoten des Arsenals.
     *
     * @return Knoten in Katalogfolge
     */
    static List<SkillNode> arsenal() {
        return TreeBlueprint.create(SkillTree.ARSENAL)
                .branch(ARSENAL_UPPER)
                .branch(ARSENAL_MIDDLE)
                .branch(ARSENAL_LOWER)
                .capstone(ARSENAL_CAPSTONE)
                .build();
    }

    /**
     * Baut die Knoten des Abgrunds.
     *
     * @return Knoten in Katalogfolge
     */
    static List<SkillNode> abyss() {
        return TreeBlueprint.create(SkillTree.ABYSS)
                .branch(ABYSS_UPPER)
                .branch(ABYSS_MIDDLE)
                .branch(ABYSS_LOWER)
                .capstone(ABYSS_CAPSTONE)
                .build();
    }
}
