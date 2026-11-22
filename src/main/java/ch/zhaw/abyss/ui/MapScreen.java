package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_TOP_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_WIDTH_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_TEXT_TOP_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;

import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.render.WorldRenderer;

import java.util.EnumMap;
import java.util.Map;

/**
 * Zeichnet die Bootskarte eines Tauchgangs: Sektoren mit ihren Wächtern und den aktuellen Raum.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}.
 */
final class MapScreen implements Screen {
    /**
     * Linke Kante des Rumpfs auf der Pixelwelt-Karte in Pixeln, wie in {@code SubmarineScene}:
     * {@value}.
     */
    private static final int HULL_LEFT_PX = 20;

    /**
     * Länge des Rumpfs auf der Pixelwelt-Karte in Pixeln, wie in {@code SubmarineScene}: {@value}.
     */
    private static final int HULL_LENGTH_PX = 440;

    /**
     * Teil der Rumpflänge ohne Raumfenster in Pixeln, wie in {@code SubmarineRoomWindows}:
     * {@value}.
     */
    private static final int HULL_WITHOUT_ROOMS_PX = 110;

    /**
     * Abstand des ersten Raumfensters vom Rumpfanfang in Pixeln, wie in {@code
     * SubmarineRoomWindows}: {@value}.
     */
    private static final int FIRST_ROOM_OFFSET_PX = 40;

    /** Raumfenster vom Anfang einer Sektion bis zu ihrer Mitte: {@value}. */
    private static final int SECTOR_CENTER_ROOMS = 3;

    /** Oberkante der Sektionsnamen in Oberflächenpixeln: {@value}. */
    private static final int SECTOR_NAME_Y_UI_PX = 136;

    /** Vergrösserung der Sektionsnamen: {@value}. */
    private static final int SECTOR_NAME_SCALE = 2;

    /** Halbe Länge der Linie unter einem Sektionsnamen in Oberflächenpixeln: {@value}. */
    private static final int SECTOR_RULE_HALF_UI_PX = 60;

    /** Oberkante der Linie unter einem Sektionsnamen in Oberflächenpixeln: {@value}. */
    private static final int SECTOR_RULE_Y_UI_PX = 160;

    /** Länge der Linie unter einem Sektionsnamen in Oberflächenpixeln: {@value}. */
    private static final int SECTOR_RULE_LENGTH_UI_PX = 120;

    /** Dicke der Linie unter einem Sektionsnamen in Oberflächenpixeln: {@value}. */
    private static final int SECTOR_RULE_THICKNESS_UI_PX = 2;

    /** Linie unter einer Sektion, in der das Boot gerade nicht ist (ARGB). */
    private static final int SECTOR_RULE_IDLE = 0xFF2A3440;

    /** Oberkante der Wächternamen in der oberen Reihe in Oberflächenpixeln: {@value}. */
    private static final int BOSS_NAME_Y_UI_PX = 372;

    /** Versatz der Wächternamen jeder zweiten Sektion nach unten in Oberflächenpixeln: {@value}. */
    private static final int BOSS_NAME_STAGGER_UI_PX = 18;

    /** Oberkante der Tafel mit Raum und Durchlauf in Oberflächenpixeln: {@value}. */
    private static final int INFO_PANEL_Y_UI_PX = 412;

    /** Breite der Tafel mit Raum und Durchlauf in Oberflächenpixeln: {@value}. */
    private static final int INFO_PANEL_WIDTH_UI_PX = 928;

    /** Höhe der Tafel mit Raum und Durchlauf in Oberflächenpixeln: {@value}. */
    private static final int INFO_PANEL_HEIGHT_UI_PX = 52;

    /** Oberkante der Zeile zum aktuellen Raum in Oberflächenpixeln: {@value}. */
    private static final int ROOM_LINE_Y_UI_PX = 422;

    /** Oberkante der Zeile zu Durchlauf, Eskalation und Gegnern in Oberflächenpixeln: {@value}. */
    private static final int RUN_LINE_Y_UI_PX = 440;

    /** Kurzname des Wächters je Art auf der Bootskarte. */
    private static final Map<EnemyKind, String> BOSS_NAMES =
            new EnumMap<>(
                    Map.of(
                            EnemyKind.WARDEN, "SCHOTTMEISTER",
                            EnemyKind.REACTOR, "REAKTORKERN",
                            EnemyKind.BROOD, "BRUTMUTTER",
                            EnemyKind.CAPTAIN, "LOTSE",
                            EnemyKind.EMPRESS, "PRISMENKAISERIN"));

    private final ScreenNavigation navigation;
    private final ScreenServices services;

    /**
     * Erzeugt die Bootskarte.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    MapScreen(ScreenNavigation navigation, ScreenServices services) {
        this.navigation = navigation;
        this.services = services;
    }

    /**
     * Zeichnet Sektionen, Wächter und den aktuellen Raum über der Bootskarte der Pixelwelt.
     *
     * @param g Oberfläche des Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var run = services.run();
        var f = g.frame();
        g.header("BOOTSKARTE", "VIERUNDZWANZIG RÄUME.", Tone.TEAL);
        drawSectors(g, f, run);
        var room = run.view().room();
        g.panel(MARGIN_UI_PX, INFO_PANEL_Y_UI_PX, INFO_PANEL_WIDTH_UI_PX, INFO_PANEL_HEIGHT_UI_PX);
        g.center(
                CX,
                ROOM_LINE_Y_UI_PX,
                String.format(
                        "RAUM %02d/%d  ·  %s  ·  %s",
                        room.depth() + 1,
                        RoomGenerator.ROOM_COUNT,
                        room.title().toUpperCase(),
                        room.typeName().toUpperCase()),
                Pal.RUST_6);
        g.center(
                CX,
                RUN_LINE_Y_UI_PX,
                String.format(
                        "DURCHLAUF %d  ·  ESKALATION %d  ·  %d GEGNER BESIEGT",
                        run.view().cycle() + 1, run.view().escalation(), run.view().kills()),
                Gui.MUTED);
        g.prefer("resume");
        if (g.button(
                "resume",
                W - MARGIN_UI_PX - FOOT_BUTTON_WIDTH_UI_PX,
                FOOT + FOOT_BUTTON_TOP_UI_PX,
                FOOT_BUTTON_WIDTH_UI_PX,
                FOOT_BUTTON_HEIGHT_UI_PX,
                "WEITER  →",
                Tone.AMBER,
                true)) navigation.play();
        g.text(MARGIN_UI_PX, FOOT + FOOT_TEXT_TOP_UI_PX, "M · ZURÜCK", Gui.DIM);
    }

    /**
     * Zeichnet je Sektion Namen, Trennlinie und Wächter an der Lage der Pixelwelt-Karte; die
     * aktuelle Sektion ist hervorgehoben.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param run Tauchgang, am Anfang des Bildes gelesen
     */
    private static void drawSectors(Gui g, Frame f, GameRun run) {
        String[] sectors = {"HECK", "MASCHINEN", "FORSCHUNG", "KOMMANDO"};
        int roomW = (HULL_LENGTH_PX - HULL_WITHOUT_ROOMS_PX) / RoomGenerator.ROOM_COUNT;
        for (int i = 0; i < RoomGenerator.SECTORS; i++) {
            // Positionen der Pixelwelt-Karte, auf die feine Ebene übertragen
            int cx =
                    (HULL_LEFT_PX
                                    + FIRST_ROOM_OFFSET_PX
                                    + i * RoomGenerator.SECTOR_ROOMS * roomW
                                    + SECTOR_CENTER_ROOMS * roomW)
                            * WorldRenderer.UI;
            boolean here = i == run.view().room().sector();
            g.bigCenter(
                    cx,
                    SECTOR_NAME_Y_UI_PX,
                    sectors[i],
                    here ? Pal.RUST_6 : Pal.TEAL_5,
                    SECTOR_NAME_SCALE);
            f.fill(
                    cx - SECTOR_RULE_HALF_UI_PX,
                    SECTOR_RULE_Y_UI_PX,
                    SECTOR_RULE_LENGTH_UI_PX,
                    SECTOR_RULE_THICKNESS_UI_PX,
                    here ? Pal.RUST_4 : SECTOR_RULE_IDLE);
            String boss = BOSS_NAMES.get(RoomGenerator.boss(i, run.view().cycle()));
            g.center(cx, BOSS_NAME_Y_UI_PX + (i % 2) * BOSS_NAME_STAGGER_UI_PX, boss, Gui.DIM);
        }
    }

    /**
     * Dämpft die Musik wie unter der Pause.
     *
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden
     * @return Dämpfung von 0 (keine) bis 1
     */
    @Override
    public double musicDamping(boolean inGameModal) {
        return PAUSE_MUSIC_DAMPING_SHARE;
    }

    /**
     * Liegt immer über der angehaltenen Welt des Tauchgangs.
     *
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden
     * @return {@code true}, wenn der Bildschirm über der angehaltenen Welt liegt
     */
    @Override
    public boolean overPausedRun(boolean inGameModal) {
        return true;
    }

    /**
     * Kehrt ins Spiel zurück.
     *
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void escape(KeyContext context) {
        context.screens().play();
    }

    /**
     * Kehrt mit der Kartentaste ins Spiel zurück.
     *
     * @param key gedrückte Taste
     * @param digit vor dem Bordsystem gelesene Nummer, Index ab 0; negativ ohne Nummer
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void key(KeyRouter.Press key, int digit, KeyContext context) {
        if (key.togglesMap()) context.screens().play();
    }

    /** Ist die Bootskarte: immer {@code true}. */
    @Override
    public boolean showsMap() {
        return true;
    }
}
