package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.gui.GuiMetrics;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.List;
import java.util.Map;

/**
 * Zeichnet den Spiegel des Bildschirms Aussehen: die grosse Figur im Entwurf des Aussehens und
 * darunter Vorschauen für Angriff, Laufen und Springen.
 *
 * <p>Teil des Bildschirms {@link WardrobeScreen}.
 */
final class WardrobeMirror {
    /** Oberkante der Platte mit dem Spiegel unter der Kopfzeile in Oberflächenpixeln: {@value}. */
    private static final int MIRROR_PANEL_Y_UI_PX = 68;

    /** Breite der Platte mit dem Spiegel in Oberflächenpixeln: {@value}. */
    private static final int MIRROR_PANEL_WIDTH_UI_PX = 336;

    /** Höhe der Platte mit dem Spiegel in Oberflächenpixeln: {@value}. */
    private static final int MIRROR_PANEL_HEIGHT_UI_PX = 412;

    /** Linke Kante des Spiegels in Oberflächenpixeln: {@value}. */
    private static final int MIRROR_X_UI_PX = 28;

    /** Oberkante des Spiegels in Oberflächenpixeln: {@value}. */
    private static final int MIRROR_Y_UI_PX = 80;

    /** Breite des Spiegels in Oberflächenpixeln: {@value}. */
    private static final int MIRROR_WIDTH_UI_PX = 312;

    /** Höhe des Spiegels in Oberflächenpixeln: {@value}. */
    private static final int MIRROR_HEIGHT_UI_PX = 284;

    /** Linke Kante des Glanzlichts im Spiegel in Oberflächenpixeln: {@value}. */
    private static final int GLASS_X_UI_PX = 80;

    /** Oberkante des Glanzlichts im Spiegel in Oberflächenpixeln: {@value}. */
    private static final int GLASS_Y_UI_PX = 96;

    /** Breite des Glanzlichts im Spiegel in Oberflächenpixeln: {@value}. */
    private static final int GLASS_WIDTH_UI_PX = 208;

    /** Höhe des Glanzlichts im Spiegel in Oberflächenpixeln: {@value}. */
    private static final int GLASS_HEIGHT_UI_PX = 256;

    /** Farbe des Glanzlichts im Spiegel (ARGB): {@value}. */
    private static final int GLASS_COLOR = 0xFFB8E0FF;

    /** Deckkraft des Glanzlichts im Spiegel: {@value}. */
    private static final double GLASS_ALPHA = .05;

    /**
     * Waagrechte Mitte des Spiegels für die grosse Figur und die Laufvorschau in Oberflächenpixeln:
     * {@value}.
     */
    private static final int MIRROR_CENTER_X_UI_PX = 184;

    /** Fusspunkt der grossen Figur im Spiegel in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_FOOT_Y_UI_PX = 352;

    /** Vergrösserung der grossen Figur im Spiegel: {@value}. */
    private static final int FIGURE_SCALE = 6;

    /**
     * Bildrate der Ruheanimation in Bildern pro Sekunde, aus {@link
     * DiverArt#IDLE_FRAMES_PER_SECOND}: {@value}.
     */
    private static final int IDLE_FRAMES_PER_SECOND = DiverArt.IDLE_FRAMES_PER_SECOND;

    /** Bildrate der Angriffsvorschau in Bildern pro Sekunde: {@value}. */
    private static final int ATTACK_FRAMES_PER_SECOND = 8;

    /** Bildrate der Laufvorschau in Bildern pro Sekunde: {@value}. */
    private static final int RUN_FRAMES_PER_SECOND = 10;

    /** Bildrate der Sprungvorschau in Bildern pro Sekunde: {@value}. */
    private static final int JUMP_FRAMES_PER_SECOND = 3;

    /** Mitte der Angriffsvorschau in Oberflächenpixeln: {@value}. */
    private static final int ATTACK_PREVIEW_X_UI_PX = 84;

    /** Mitte der Sprungvorschau in Oberflächenpixeln: {@value}. */
    private static final int JUMP_PREVIEW_X_UI_PX = 284;

    /** Fusspunkt der kleinen Vorschauen in Oberflächenpixeln: {@value}. */
    private static final int PREVIEW_FOOT_Y_UI_PX = 466;

    /** Vergrösserung der kleinen Vorschauen: {@value}. */
    private static final int PREVIEW_SCALE = 2;

    private final ScreenServices services;

    /**
     * Erzeugt den Spiegel des Aussehens.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    WardrobeMirror(ScreenServices services) {
        this.services = services;
    }

    /**
     * Zeichnet den Spiegel mit der grossen Figur und den drei Vorschauen.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param f Bildpuffer des laufenden Bildes
     * @param look Entwurf des Aussehens
     * @param diver Taucherklasse der Figur
     * @param weapon Waffe der Figur
     */
    void draw(Gui g, Frame f, Cosmetics look, DiverClass diver, Weapon weapon) {
        var anims = services.bank().diver(look, weapon, diver);
        // Spiegel
        g.panel(
                GuiMetrics.SCREEN_MARGIN_UI_PX,
                MIRROR_PANEL_Y_UI_PX,
                MIRROR_PANEL_WIDTH_UI_PX,
                MIRROR_PANEL_HEIGHT_UI_PX);
        g.screen(
                MIRROR_X_UI_PX, MIRROR_Y_UI_PX, MIRROR_WIDTH_UI_PX, MIRROR_HEIGHT_UI_PX, Tone.TEAL);
        f.addRect(
                GLASS_X_UI_PX,
                GLASS_Y_UI_PX,
                GLASS_WIDTH_UI_PX,
                GLASS_HEIGHT_UI_PX,
                GLASS_COLOR,
                GLASS_ALPHA);
        var idle = anims.get(DiverArt.Anim.IDLE);
        g.sprite(
                idle.get(((int) (g.time() * IDLE_FRAMES_PER_SECOND)) % idle.size()),
                MIRROR_CENTER_X_UI_PX,
                FIGURE_FOOT_Y_UI_PX,
                FIGURE_SCALE);
        previews(g, anims, weapon);
    }

    /** Zeichnet unter dem Spiegel die kleinen Vorschauen für Angriff, Laufen und Springen. */
    private static void previews(Gui g, Map<DiverArt.Anim, List<Sprite>> anims, Weapon weapon) {
        var attack = anims.get(DiverArt.of(weapon.combo().getFirst().style()));
        var run = anims.get(DiverArt.Anim.RUN);
        var jump = anims.get(DiverArt.Anim.JUMP);
        g.sprite(
                attack.get(((int) (g.time() * ATTACK_FRAMES_PER_SECOND)) % attack.size()),
                ATTACK_PREVIEW_X_UI_PX,
                PREVIEW_FOOT_Y_UI_PX,
                PREVIEW_SCALE);
        g.sprite(
                run.get(((int) (g.time() * RUN_FRAMES_PER_SECOND)) % run.size()),
                MIRROR_CENTER_X_UI_PX,
                PREVIEW_FOOT_Y_UI_PX,
                PREVIEW_SCALE);
        g.sprite(
                jump.get(((int) (g.time() * JUMP_FRAMES_PER_SECOND)) % jump.size()),
                JUMP_PREVIEW_X_UI_PX,
                PREVIEW_FOOT_Y_UI_PX,
                PREVIEW_SCALE);
    }
}
