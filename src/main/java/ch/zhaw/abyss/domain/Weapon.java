package ch.zhaw.abyss.domain;

import static ch.zhaw.abyss.domain.Swing.Style.AIR_SLASH;
import static ch.zhaw.abyss.domain.Swing.Style.OVERHEAD;
import static ch.zhaw.abyss.domain.Swing.Style.PUNCH;
import static ch.zhaw.abyss.domain.Swing.Style.SLAM;
import static ch.zhaw.abyss.domain.Swing.Style.SLASH;
import static ch.zhaw.abyss.domain.Swing.Style.THRUST;
import static ch.zhaw.abyss.domain.Swing.Style.UPPERCUT;
import static ch.zhaw.abyss.domain.Swing.hit;
import static ch.zhaw.abyss.domain.Swing.shot;
import static ch.zhaw.abyss.domain.Swing.strike;
import static ch.zhaw.abyss.domain.Swing.time;
import static ch.zhaw.abyss.domain.Swing.zone;

import java.util.List;

/**
 * Katalog der Primärwaffen mit Kombinationsschlägen, Luftangriff, Krit- und Brandzuschlag sowie den
 * Werkstattregeln.
 *
 * <p>Nicht zuständig für die Sonderfälle einzelner Waffen im Kampf (Bodenwellen, Rundumschwung,
 * grosse Ladung); sie fragt {@link Arsenal} mit seinen Mitarbeitern ab. Die Konstantennamen stehen
 * im Spielstand und werden nie umbenannt.
 *
 * <p>Datentabelle: Je Zeile Titel, Beschreibung, Bodenkombination, Luftangriff, Krit-Zuschlag,
 * Brandchance, frei ab Start und optional «nur über die Laufbahn». Jeder Schlag entsteht über
 * {@link Swing#strike} mit Zeitfenstern ({@code time}: Ausholen, Trefferfenster, Nachlauf in
 * Sekunden), Trefferzone ({@code zone}: Reichweite, Höhe in Welteinheiten) und Wirkung ({@code
 * hit}: Grundschaden, Rückstoss, Vorwärtsschub), ein Schuss über {@link Swing#shot} ohne
 * Trefferzone.
 */
public enum Weapon {
    WRENCH(
            "Rohrzange",
            "Ausgewogene Dreierkombination. Der dritte Schlag schleudert Gegner zurück.",
            List.of(
                    strike(SLASH, time(.07, .10, .16), zone(165, 140), hit(20, 180, 70)),
                    strike(SLASH, time(.06, .10, .16), zone(165, 140), hit(20, 180, 70)),
                    strike(OVERHEAD, time(.12, .12, .24), zone(185, 175), hit(31, 430, 95))),
            strike(AIR_SLASH, time(.05, .14, .14), zone(165, 175), hit(19, 160, 0)),
            0,
            0,
            true),
    KNIVES(
            "Bergungsmesser",
            "Vier blitzschnelle Schnitte. Deutlich höhere Krit-Chance.",
            List.of(
                    strike(SLASH, time(.03, .07, .09), zone(135, 120), hit(10, 70, 50)),
                    strike(SLASH, time(.03, .07, .09), zone(135, 120), hit(10, 70, 50)),
                    strike(SLASH, time(.03, .07, .09), zone(135, 120), hit(11, 70, 50)),
                    strike(THRUST, time(.06, .09, .16), zone(175, 120), hit(18, 240, 120))),
            strike(AIR_SLASH, time(.03, .10, .10), zone(140, 150), hit(11, 80, 0)),
            .15,
            0,
            true),
    TORCH_LANCE(
            "Schweisslanze",
            "Lange Plasmastösse. Treffer entzünden Gegner häufig.",
            List.of(
                    strike(THRUST, time(.08, .09, .18), zone(245, 120), hit(16, 120, 80)),
                    strike(THRUST, time(.08, .09, .18), zone(245, 120), hit(16, 120, 80)),
                    strike(THRUST, time(.14, .12, .24), zone(275, 125), hit(26, 280, 130))),
            strike(THRUST, time(.06, .12, .14), zone(225, 130), hit(16, 120, 0)),
            0,
            .3,
            false),
    ANCHOR(
            "Ankerhammer",
            "Langsam und verheerend. Der zweite Schlag erzeugt Bodenwellen, in der Luft stampfst du"
                    + " auf.",
            List.of(
                    strike(OVERHEAD, time(.17, .12, .26), zone(200, 190), hit(44, 520, 55)),
                    strike(OVERHEAD, time(.21, .14, .32), zone(220, 200), hit(60, 700, 75))),
            strike(SLAM, time(.04, .9, .18), zone(170, 160), hit(45, 420, 0)),
            0,
            0,
            false),
    HARPOON(
            "Harpunenwerfer",
            "Durchschlagende Harpunen auf Distanz. Jeder dritte Schuss trifft mehrere Gegner.",
            List.of(
                    shot(time(.10, .04, .26), hit(24, 150, -45)),
                    shot(time(.10, .04, .26), hit(24, 150, -45)),
                    shot(time(.16, .04, .32), hit(34, 260, -80))),
            shot(time(.08, .04, .22), hit(20, 120, 0)),
            .05,
            0,
            false),
    TESLA(
            "Tesla-Handschuh",
            "Schnelle Schläge. Jeder Treffer springt als Blitz auf einen weiteren Gegner über.",
            List.of(
                    strike(PUNCH, time(.04, .07, .11), zone(125, 110), hit(12, 90, 45)),
                    strike(PUNCH, time(.04, .07, .11), zone(125, 110), hit(12, 90, 45)),
                    strike(UPPERCUT, time(.07, .09, .18), zone(130, 160), hit(18, 260, 55))),
            strike(PUNCH, time(.04, .08, .12), zone(125, 130), hit(12, 90, 0)),
            0,
            0,
            false),
    GRAPPLE(
            "Enterhaken",
            "Weite Hakenstösse. Der dritte Stoss zieht getroffene Gegner zu dir heran.",
            List.of(
                    strike(THRUST, time(.08, .09, .19), zone(265, 115), hit(15, 140, 40)),
                    strike(THRUST, time(.08, .09, .19), zone(265, 115), hit(15, 140, 40)),
                    strike(THRUST, time(.12, .11, .24), zone(330, 125), hit(22, -1, -20))),
            strike(THRUST, time(.06, .12, .14), zone(240, 130), hit(14, 110, 0)),
            .03,
            0,
            false),
    DRILL(
            "Tiefenbohrer",
            "Fünf rasende Bohrstösse mit wenig Rückstoss. Zerlegt dichte Schwärme im Sekundentakt.",
            List.of(
                    strike(THRUST, time(.02, .06, .08), zone(195, 115), hit(8, 40, 30)),
                    strike(THRUST, time(.02, .06, .08), zone(195, 115), hit(8, 40, 30)),
                    strike(THRUST, time(.02, .06, .08), zone(195, 115), hit(8, 40, 30)),
                    strike(THRUST, time(.02, .06, .08), zone(195, 115), hit(9, 40, 30)),
                    strike(THRUST, time(.05, .08, .15), zone(225, 125), hit(16, 200, 80))),
            strike(THRUST, time(.03, .08, .10), zone(185, 125), hit(8, 40, 0)),
            .05,
            0,
            false,
            true),
    PLASMA(
            "Plasmawerfer",
            "Plasmakugeln, die beim Aufprall explodieren. Der dritte Schuss ist eine grosse"
                    + " Ladung.",
            List.of(
                    shot(time(.10, .04, .26), hit(20, 120, -40)),
                    shot(time(.10, .04, .26), hit(20, 120, -40)),
                    shot(time(.18, .04, .36), hit(34, 260, -90))),
            shot(time(.08, .04, .22), hit(18, 100, 0)),
            0,
            .15,
            false,
            true),
    SCYTHE(
            "Tiefseesense",
            "Weite Sensenschwünge. Der dritte Schwung mäht rundherum, auch hinter dir.",
            List.of(
                    strike(SLASH, time(.09, .12, .20), zone(235, 185), hit(24, 200, 60)),
                    strike(SLASH, time(.09, .12, .20), zone(235, 185), hit(24, 200, 60)),
                    strike(OVERHEAD, time(.15, .14, .28), zone(250, 205), hit(36, 380, 40))),
            strike(AIR_SLASH, time(.06, .15, .16), zone(220, 190), hit(22, 180, 0)),
            .08,
            0,
            false,
            true);

    /** Höchste Werkstattstufe einer Waffe. */
    public static final int MAX_LEVEL = 8;

    /** Kosten jeder Waffe in Kernen für die dauerhafte Freischaltung ({@value}). */
    private static final int UNLOCK_COST_CORES = 10;

    /** Schadenszuschlag je Werkstattstufe ({@value}). */
    private static final double DAMAGE_SHARE_PER_LEVEL = .2;

    /** Schrottpreis der ersten Werkstattstufe ({@value}). */
    private static final int BASE_UPGRADE_PRICE = 30;

    /** Aufpreis in Schrott je erreichter Werkstattstufe ({@value}). */
    private static final int UPGRADE_PRICE_PER_LEVEL = 20;

    private final String title, description;
    private final List<Swing> combo;
    private final Swing air;
    private final double critBonus, burnChance;
    private final boolean startsUnlocked, career;

    /**
     * Legt eine Waffe an, die auch ohne Laufbahn erhältlich ist.
     *
     * @param title angezeigter Name
     * @param description Beschreibung für Auswahl und Inventar
     * @param combo Bodenkombination in Ausführungsreihenfolge
     * @param air Angriff in der Luft
     * @param critBonus zusätzliche kritische Trefferchance 0 bis 1
     * @param burnChance Grundchance 0 bis 1, Gegner zu entzünden
     * @param startsUnlocked {@code true}, wenn die Waffe ohne Freischaltung im Pool liegt
     */
    Weapon(
            String title,
            String description,
            List<Swing> combo,
            Swing air,
            double critBonus,
            double burnChance,
            boolean startsUnlocked) {
        this(title, description, combo, air, critBonus, burnChance, startsUnlocked, false);
    }

    /**
     * Legt eine Waffe an.
     *
     * @param title angezeigter Name
     * @param description Beschreibung für Auswahl und Inventar
     * @param combo Bodenkombination in Ausführungsreihenfolge
     * @param air Angriff in der Luft
     * @param critBonus zusätzliche kritische Trefferchance 0 bis 1
     * @param burnChance Grundchance 0 bis 1, Gegner zu entzünden
     * @param startsUnlocked {@code true}, wenn die Waffe ohne Freischaltung im Pool liegt
     * @param career {@code true}, wenn die Waffe nur über einen Skill-Baum der Laufbahn erhältlich
     *     ist
     */
    Weapon(
            String title,
            String description,
            List<Swing> combo,
            Swing air,
            double critBonus,
            double burnChance,
            boolean startsUnlocked,
            boolean career) {
        this.career = career;
        this.title = title;
        this.description = description;
        this.combo = List.copyOf(combo);
        this.air = air;
        this.critBonus = critBonus;
        this.burnChance = burnChance;
        this.startsUnlocked = startsUnlocked;
    }

    /**
     * Liefert den angezeigten Namen.
     *
     * @return angezeigter Name
     */
    public String title() {
        return title;
    }

    /**
     * Liefert die Beschreibung.
     *
     * @return Beschreibung für Auswahl und Inventar
     */
    public String description() {
        return description;
    }

    /**
     * Liefert die Schläge am Boden.
     *
     * @return Bodenkombination in Ausführungsreihenfolge, unveränderlich
     */
    public List<Swing> combo() {
        return combo;
    }

    /**
     * Liefert den Luftangriff.
     *
     * @return Angriff in der Luft
     */
    public Swing air() {
        return air;
    }

    /**
     * Liefert den Krit-Zuschlag der Waffe.
     *
     * @return zusätzliche kritische Trefferchance 0 bis 1
     */
    public double critBonus() {
        return critBonus;
    }

    /**
     * Liefert die Brandchance der Waffe.
     *
     * @return Grundchance 0 bis 1, Gegner zu entzünden
     */
    public double burnChance() {
        return burnChance;
    }

    /**
     * Fragt, ob die Waffe von Beginn an verfügbar ist.
     *
     * @return {@code true}, wenn die Waffe ohne Freischaltung im Pool liegt
     */
    public boolean startsUnlocked() {
        return startsUnlocked;
    }

    /**
     * Fragt, ob die Waffe bei jedem Treffer einen Kettenblitz auslöst; das gilt nur für den
     * Tesla-Handschuh.
     *
     * @return {@code true}, wenn jeder Treffer einen Kettenblitz auslöst
     */
    public boolean chains() {
        return this == TESLA;
    }

    /**
     * Fragt, ob die Waffe nur über die Laufbahn erhältlich ist.
     *
     * @return {@code true}, wenn die Waffe nur über einen Skill-Baum der Laufbahn erhältlich ist
     */
    public boolean career() {
        return career;
    }

    /**
     * Liefert die Kosten der dauerhaften Freischaltung; sie sind für alle Waffen gleich.
     *
     * @return Kosten in Kernen
     */
    public int unlockCost() {
        return UNLOCK_COST_CORES;
    }

    /**
     * Rechnet den Schadensfaktor einer Werkstattstufe; die Stufe wird auf 0 bis {@link #MAX_LEVEL}
     * begrenzt.
     *
     * @param level Werkstattstufe
     * @return Schadensfaktor der Stufe; 1 bei Stufe 0
     */
    public static double levelMultiplier(int level) {
        return 1 + DAMAGE_SHARE_PER_LEVEL * Math.max(0, Math.min(MAX_LEVEL, level));
    }

    /**
     * Rechnet den Preis der nächsten Werkstattstufe.
     *
     * @param level aktuelle Stufe
     * @return Schrottpreis für die nächste Stufe
     */
    public static int upgradePrice(int level) {
        return BASE_UPGRADE_PRICE + UPGRADE_PRICE_PER_LEVEL * level;
    }
}
