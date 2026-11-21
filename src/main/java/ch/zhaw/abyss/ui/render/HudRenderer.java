package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

import java.util.List;

/**
 * HUD auf der Oberflächenebene in doppelter Auflösung (960 × 540): Integrität, Energie, Schild,
 * Reparatursets und Überladung oben links, Raum und Ressourcen oben rechts, eine einzige
 * Statuszeile oben in der Mitte, Waffe und Module unten, die Bossleiste unten in der Mitte sowie
 * Meldungen, Banner, Raumkarten und Boss-Auftritte. Zeichnet nach der Nachbearbeitung der Welt,
 * damit die Anzeige immer scharf und unbeleuchtet bleibt.
 */
public final class HudRenderer {
    /** Breite der Oberflächenebene. */
    public static final int W = WorldRenderer.UW;

    /** Höhe der Oberflächenebene. */
    public static final int H = WorldRenderer.UH;

    private final PixelFont font;
    private final HudMessages messages = new HudMessages();
    private final MessageOverlay overlay;
    private final HudWidgets widgets;
    private final RunInfoPanel runInfo;
    private final List<HudElement> elements;
    private double time;

    /**
     * @param font Pixelschrift
     */
    public HudRenderer(PixelFont font) {
        this.font = font;
        this.overlay = new MessageOverlay(font, messages);
        this.widgets = new HudWidgets(font);
        this.runInfo = new RunInfoPanel(font);
        this.elements =
                List.of(
                        new VitalsPanel(font),
                        runInfo,
                        new StatusLine(font),
                        new LoadoutPanel(font, widgets),
                        new UpgradeGrid(font),
                        new TutorialHints(font),
                        new BossBar(font, messages));
    }

    /**
     * Kurze Meldung oben in der Mitte.
     *
     * @param text Text
     * @param color Farbe
     */
    public void toast(String text, int color) {
        messages.toast(text, color);
    }

    /**
     * Grosses Banner in der Bildmitte.
     *
     * @param text Titel
     * @param sub Untertitel
     * @param color Farbe
     * @param seconds Dauer
     */
    public void banner(String text, String sub, int color, double seconds) {
        messages.banner(text, sub, color, seconds);
    }

    /**
     * Raumkarte beim Betreten.
     *
     * @param room Raum
     */
    public void roomCard(RoomPlan room) {
        messages.roomCard(room);
    }

    /**
     * Filmischer Boss-Auftritt mit Balken.
     *
     * @param name Name
     * @param subtitle Untertitel
     */
    public void bossIntro(String name, String subtitle) {
        messages.bossIntro(name, subtitle);
    }

    /**
     * Meldet eingesammelte Beute für den Zähler.
     *
     * @param kind Beuteart
     * @param value Wert
     */
    public void pickup(String kind, double value) {
        runInfo.pickup(kind);
    }

    /** Entfernt alle Meldungen. */
    public void clear() {
        messages.clear();
    }

    /** Entfernt nur die kurzen Meldungen, etwa beim Wechsel in ein Menü ausserhalb des Spiels. */
    public void clearToasts() {
        messages.clearToasts();
    }

    /**
     * @param dt Sekunden
     */
    public void update(double dt) {
        time += dt;
        runInfo.update(dt);
        messages.update(dt);
    }

    /**
     * Zeichnet das HUD auf die Oberflächenebene.
     *
     * @param f Ziel in 960 × 540
     * @param run Tauchgang
     * @param clock Zeit für Animationen
     */
    public void draw(Frame f, GameRun run, double clock) {
        for (HudElement element : elements) element.draw(f, run, time);
        overlay.drawMessages(f);
        overlay.drawBossIntro(f);
    }

    /**
     * Zeichnet nur Meldungen, etwa über Menühintergründen.
     *
     * @param f Ziel
     */
    public void drawMessagesOnly(Frame f) {
        overlay.drawMessagesOnly(f);
    }

    /**
     * Zeichnet die neuesten Meldungen kompakt rechts in der Kopfzeile der Bordsysteme, damit sie
     * keine Karten oder Tasten verdecken.
     *
     * @param f Ziel
     */
    public void drawMessagesCompact(Frame f) {
        overlay.drawMessagesCompact(f);
    }

    /**
     * Tastenhinweis über einem Objekt.
     *
     * @param f Ziel
     * @param key Taste
     * @param label Beschriftung
     * @param x Mitte
     * @param y Oberkante
     */
    public void keyPrompt(Frame f, String key, String label, int x, int y) {
        widgets.keyPrompt(f, key, label, x, y);
    }
}
