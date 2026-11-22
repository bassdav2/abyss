package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.CareerScreen.PAGE_WIDTH_UI_PX;
import static ch.zhaw.abyss.ui.CareerScreen.PAGE_X_UI_PX;
import static ch.zhaw.abyss.ui.CareerScreen.PAGE_Y_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.BIG_TEXT_SCALE;
import static ch.zhaw.abyss.ui.ScreenChrome.CX;
import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.ICON_SCALE;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.domain.MetaBonus;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.Frame;

/** Zeichnet die Seite Waffenmeisterschaft der Talente: Stufe, Fortschritt und Bonus je Waffe. */
final class MasteryPage {
    /** Höhe der Platte der Waffenmeisterschaft in Oberflächenpixeln: {@value}. */
    private static final int PANEL_HEIGHT_UI_PX = 374;

    /** Zahl der Spalten mit Waffen: {@value}. */
    private static final int COLUMNS = 2;

    /** Linke Kante der ersten Spalte in Oberflächenpixeln: {@value}. */
    private static final int ROW_X_UI_PX = 24;

    /** Oberkante der ersten Zeile in Oberflächenpixeln: {@value}. */
    private static final int ROW_Y_UI_PX = 120;

    /** Abstand von Spalte zu Spalte in Oberflächenpixeln: {@value}. */
    private static final int COLUMN_STEP_UI_PX = 468;

    /** Abstand von Zeile zu Zeile in Oberflächenpixeln: {@value}. */
    private static final int ROW_STEP_UI_PX = 70;

    /** Versatz des Waffensymbols unter die Zeilenoberkante in Oberflächenpixeln: {@value}. */
    private static final int ICON_OFFSET_Y_UI_PX = 4;

    /** Lage von Name, Balken und Bonus rechts neben dem Symbol in Oberflächenpixeln: {@value}. */
    private static final int TEXT_X_UI_PX = 44;

    /** Versatz des Waffennamens unter die Zeilenoberkante in Oberflächenpixeln: {@value}. */
    private static final int TITLE_OFFSET_Y_UI_PX = 2;

    /** Rechte Kante der Stufenanzeige ab der linken Zeilenkante in Oberflächenpixeln: {@value}. */
    private static final int LEVEL_RIGHT_X_UI_PX = 440;

    /** Versatz der Stufenanzeige unter die Zeilenoberkante in Oberflächenpixeln: {@value}. */
    private static final int LEVEL_OFFSET_Y_UI_PX = 6;

    /**
     * Höchste Meisterschaftsstufe aus {@link MetaBonus#MAX_MASTERY}; zugleich Stufe des grossen
     * Krit-Bonus: {@value}.
     */
    private static final int MAX_LEVEL = MetaBonus.MAX_MASTERY;

    /**
     * Schadensbonus je Stufe im Bonustext in Prozent, aus {@link
     * MetaBonus#MASTERY_DAMAGE_PERCENT_PER_LEVEL}: {@value}.
     */
    private static final int DAMAGE_PERCENT_PER_LEVEL = MetaBonus.MASTERY_DAMAGE_PERCENT_PER_LEVEL;

    /**
     * Stufe, ab der der Bonustext einen Krit-Bonus nennt; Kopie von {@code
     * MetaBonus.MASTERY_FIRST_CRIT_LEVEL}, das dort privat ist: {@value}.
     */
    private static final int CRIT_LEVEL = 5;

    /**
     * Krit-Bonus ab {@link #CRIT_LEVEL} im Bonustext in Prozent, aus {@link
     * MetaBonus#MASTERY_CRIT_PERCENT}: {@value}.
     */
    private static final int CRIT_PERCENT = MetaBonus.MASTERY_CRIT_PERCENT;

    /**
     * Krit-Bonus im Bonustext, wenn beide Krit-Schwellen erreicht sind ({@link #MAX_LEVEL}), in
     * Prozent: {@value}.
     */
    private static final int MAX_CRIT_PERCENT = 2 * MetaBonus.MASTERY_CRIT_PERCENT;

    /** Versatz des Bonustexts unter die Zeilenoberkante in Oberflächenpixeln: {@value}. */
    private static final int NOTE_OFFSET_Y_UI_PX = 40;

    /** Versatz der Hinweiszeile rechts der Bildmitte in Oberflächenpixeln: {@value}. */
    private static final int HINT_RIGHT_OF_CENTER_UI_PX = 80;

    /** Abstand der Hinweiszeile über der Fusszeile in Oberflächenpixeln: {@value}. */
    private static final int HINT_ABOVE_FOOT_UI_PX = 22;

    /** Versatz des Fortschrittsbalkens unter die Zeilenoberkante in Oberflächenpixeln: {@value}. */
    private static final int BAR_OFFSET_Y_UI_PX = 24;

    /** Breite des Fortschrittsbalkens samt Rand in Oberflächenpixeln: {@value}. */
    private static final int BAR_WIDTH_UI_PX = 396;

    /** Höhe des Fortschrittsbalkens samt Rand in Oberflächenpixeln: {@value}. */
    private static final int BAR_HEIGHT_UI_PX = 8;

    /** Linke Kante der Balkenfüllung ab der linken Zeilenkante in Oberflächenpixeln: {@value}. */
    private static final int BAR_FILL_X_UI_PX = 45;

    /** Versatz der Balkenfüllung unter die Zeilenoberkante in Oberflächenpixeln: {@value}. */
    private static final int BAR_FILL_OFFSET_Y_UI_PX = 25;

    /** Breite der vollen Balkenfüllung in Oberflächenpixeln: {@value}. */
    private static final int BAR_FILL_WIDTH_UI_PX = 394;

    /** Höhe der Balkenfüllung in Oberflächenpixeln: {@value}. */
    private static final int BAR_FILL_HEIGHT_UI_PX = 6;

    private final ScreenServices services;

    /**
     * Erzeugt die Seite Waffenmeisterschaft.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    MasteryPage(ScreenServices services) {
        this.services = services;
    }

    /**
     * Zeichnet für jede Waffe Stufe, Fortschritt und Bonus der Waffenmeisterschaft.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param career Talentstand mit den Stufen der Waffenmeisterschaft
     */
    void draw(Gui g, Career career) {
        var profile = services.service().profile();
        var f = g.frame();
        g.panel(PAGE_X_UI_PX, PAGE_Y_UI_PX, PAGE_WIDTH_UI_PX, PANEL_HEIGHT_UI_PX);
        var weapons = Weapon.values();
        for (int i = 0; i < weapons.length; i++) {
            var weapon = weapons[i];
            int col = i % COLUMNS, row = i / COLUMNS;
            int x = ROW_X_UI_PX + col * COLUMN_STEP_UI_PX, y = ROW_Y_UI_PX + row * ROW_STEP_UI_PX;
            boolean owned = profile.owns(weapon);
            int level = career.mastery(weapon);
            g.icon(IconArt.weapon(weapon), x, y + ICON_OFFSET_Y_UI_PX, ICON_SCALE);
            g.big(
                    x + TEXT_X_UI_PX,
                    y + TITLE_OFFSET_Y_UI_PX,
                    weapon.title().toUpperCase(),
                    owned ? Gui.TEXT : Gui.DIM,
                    BIG_TEXT_SCALE);
            g.right(
                    x + LEVEL_RIGHT_X_UI_PX,
                    y + LEVEL_OFFSET_Y_UI_PX,
                    "STUFE " + level + "/10",
                    level >= MAX_LEVEL ? Pal.RUST_6 : Pal.VIOLET_5);
            masteryBar(f, career, weapon, x, y);
            String note = bonusNote(weapon, owned, level);
            g.text(x + TEXT_X_UI_PX, y + NOTE_OFFSET_Y_UI_PX, note, owned ? Gui.MUTED : Gui.DIM);
        }
        g.center(
                CX + HINT_RIGHT_OF_CENTER_UI_PX,
                FOOT - HINT_ABOVE_FOOT_UI_PX,
                "Abschüsse mit einer Waffe steigern ihre Meisterschaft.",
                Gui.DIM);
    }

    /** Bonustext einer Waffe: Bonus der Meisterschaft oder Weg zum Freischalten. */
    private static String bonusNote(Weapon weapon, boolean owned, int level) {
        String note =
                owned
                        ? "+"
                                + (DAMAGE_PERCENT_PER_LEVEL * level)
                                + " % Schaden"
                                + (level >= CRIT_LEVEL
                                        ? ", +"
                                                + (level >= MAX_LEVEL
                                                        ? MAX_CRIT_PERCENT
                                                        : CRIT_PERCENT)
                                                + " % Krit"
                                        : "")
                        : weapon.career()
                                ? "Talente: letzter Knoten eines Klassenbaums"
                                : "Freischalten: für Kerne";
        return note;
    }

    private static void masteryBar(Frame f, Career career, Weapon weapon, int x, int y) {
        f.fill(
                x + TEXT_X_UI_PX,
                y + BAR_OFFSET_Y_UI_PX,
                BAR_WIDTH_UI_PX,
                BAR_HEIGHT_UI_PX,
                Pal.OUTLINE);
        f.fill(
                x + BAR_FILL_X_UI_PX,
                y + BAR_FILL_OFFSET_Y_UI_PX,
                (int) Math.round(BAR_FILL_WIDTH_UI_PX * career.masteryProgress(weapon)),
                BAR_FILL_HEIGHT_UI_PX,
                Pal.VIOLET_4);
    }
}
