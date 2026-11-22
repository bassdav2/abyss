package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

import java.util.List;

/**
 * Bietet das HUD auf der Oberflächenebene in doppelter Auflösung (960 × 540) als einen Einstieg an:
 * Leben, Schild, Energie, Medkits sowie Stufe und XP oben links, Raum und Ressourcen oben rechts,
 * eine Statuszeile oben in der Mitte, Waffe und Fähigkeit unten links, die Upgrades unten rechts,
 * die Bossleiste unten in der Mitte sowie Kurzmeldungen, Banner, Raumkarten und Boss-Auftritte.
 * Gezeichnet wird nach der Nachbearbeitung der Welt, damit die Anzeige scharf und unbeleuchtet
 * bleibt.
 *
 * <p>Nicht zuständig für das Zeichnen selbst: Die Felder sind {@link HudElement}e, die Meldungen
 * verwaltet {@link HudMessages} und zeichnen {@link MessageOverlay} und {@link BossIntroOverlay}.
 *
 * <p>Muster: Fassade (einziger öffentlicher Einstieg vor den paketinternen Teilen des HUD),
 * Mitspieler {@link HudMessages}, {@link MessageOverlay}, {@link BossIntroOverlay}, {@link
 * HudWidgets}, {@link KeyPrompt}, {@link HudElement}.
 */
public final class HudRenderer {
    /**
     * Breite der Oberflächenebene in Oberflächenpixeln, gleich {@link WorldRenderer#UW}: {@value}.
     */
    public static final int W = WorldRenderer.UW;

    /**
     * Höhe der Oberflächenebene in Oberflächenpixeln, gleich {@link WorldRenderer#UH}: {@value}.
     */
    public static final int H = WorldRenderer.UH;

    /** Modell der Meldungen, geteilt mit Ansicht und Bossleiste. */
    private final HudMessages messages = new HudMessages();

    /** Zeichnet die Meldungen aus {@link #messages}. */
    private final MessageOverlay overlay;

    /** Zeichnet den Boss-Auftritt aus {@link #messages}. */
    private final BossIntroOverlay bossIntroOverlay;

    /** Bausteine der Felder; das Ausrüstungsfeld bekommt sie im Konstruktor. */
    private final HudWidgets widgets;

    /** Zeichnet Tastenhinweise über Objekten. */
    private final KeyPrompt keyPromptPainter;

    /** Feld oben rechts; die Fassade reicht ihm Beute und Zeitschritt weiter. */
    private final RunInfoPanel runInfo;

    /** Felder des HUD in Zeichenreihenfolge. */
    private final List<HudElement> elements;

    /**
     * Eigene Zeit des HUD in Sekunden; nur {@link #update} zählt sie weiter, die Felder blinken
     * danach.
     */
    private double time;

    /**
     * Baut das HUD mit seinen Teilen; die Felder stehen in ihrer Zeichenreihenfolge in der Liste.
     *
     * @param font Pixelschrift für alle Teile
     */
    public HudRenderer(PixelFont font) {
        this.overlay = new MessageOverlay(font, messages);
        this.bossIntroOverlay = new BossIntroOverlay(font, messages);
        this.widgets = new HudWidgets(font);
        this.keyPromptPainter = new KeyPrompt(font);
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
     * Zeigt eine Kurzmeldung oben in der Mitte. Leitet weiter an {@link HudMessages#toast}.
     *
     * @param text Meldungstext; leer oder {@code null} wird übergangen, ein schon sichtbarer Text
     *     beginnt von vorn
     * @param color Farbe als ARGB
     */
    public void toast(String text, int color) {
        messages.toast(text, color);
    }

    /**
     * Zeigt ein grosses Banner in der Bildmitte. Leitet weiter an {@link HudMessages#banner(String,
     * String, int, double)}.
     *
     * @param text Titel
     * @param sub Untertitel, leer für keinen
     * @param color Farbe als ARGB
     * @param seconds Anzeigedauer in Sekunden
     */
    public void banner(String text, String sub, int color, double seconds) {
        messages.banner(text, sub, color, seconds);
    }

    /**
     * Zeigt die Raumkarte beim Betreten eines Raums. Leitet weiter an {@link HudMessages#roomCard}.
     *
     * @param room betretener Raum
     */
    public void roomCard(RoomPlan room) {
        messages.roomCard(room);
    }

    /**
     * Startet den filmischen Boss-Auftritt mit Kinobalken. Leitet weiter an {@link
     * HudMessages#bossIntro}.
     *
     * @param name Name des Wächters
     * @param subtitle Untertitel
     */
    public void bossIntro(String name, String subtitle) {
        messages.bossIntro(name, subtitle);
    }

    /**
     * Meldet eingesammelte Beute, damit die Schrottzahl kurz zuckt. Leitet weiter an {@link
     * RunInfoPanel#pickup}.
     *
     * @param kind Beuteart als Name; nur {@code "SCRAP"} wirkt
     * @param value Wert der Beute; wird nicht gelesen
     */
    public void pickup(String kind, double value) {
        runInfo.pickup(kind);
    }

    /** Entfernt alle Meldungen. Leitet weiter an {@link HudMessages#clear}. */
    public void clear() {
        messages.clear();
    }

    /**
     * Entfernt nur die Kurzmeldungen, etwa beim Wechsel in ein Menü ausserhalb des Spiels. Leitet
     * weiter an {@link HudMessages#clearToasts}.
     */
    public void clearToasts() {
        messages.clearToasts();
    }

    /**
     * Schreitet die eigene Zeit des HUD, das Zucken der Schrottzahl und die Meldungen in dieser
     * Reihenfolge fort.
     *
     * @param dt Schrittweite in Sekunden
     */
    public void update(double dt) {
        time += dt;
        runInfo.update(dt);
        messages.update(dt);
    }

    /**
     * Zeichnet alle Felder in Listenreihenfolge, danach Meldungen und Boss-Auftritt.
     *
     * @param f Ziel auf der Oberflächenebene (960 × 540)
     * @param run laufender Tauchgang
     * @param clock Zeit des Renderers in Sekunden; wird nicht gelesen, die Felder blinken nach der
     *     eigenen Zeit des HUD
     */
    public void draw(Frame f, GameRun run, double clock) {
        for (HudElement element : elements) element.draw(f, run, time);
        overlay.drawMessages(f);
        bossIntroOverlay.draw(f);
    }

    /**
     * Zeichnet nur die Kurzmeldungen, etwa über Menühintergründen. Leitet weiter an {@link
     * MessageOverlay#drawMessagesOnly}.
     *
     * @param f Ziel auf der Oberflächenebene
     */
    public void drawMessagesOnly(Frame f) {
        overlay.drawMessagesOnly(f);
    }

    /**
     * Zeichnet die neueste Kurzmeldung kompakt rechts in der Kopfzeile der Bordsysteme, damit sie
     * keine Karten oder Tasten verdeckt. Leitet weiter an {@link
     * MessageOverlay#drawMessagesCompact}.
     *
     * @param f Ziel auf der Oberflächenebene
     */
    public void drawMessagesCompact(Frame f) {
        overlay.drawMessagesCompact(f);
    }

    /**
     * Zeichnet einen Tastenhinweis über einem Objekt. Leitet weiter an {@link KeyPrompt#draw}.
     *
     * @param f Ziel auf der Oberflächenebene
     * @param key Beschriftung der Taste
     * @param label Beschriftung der Handlung darunter
     * @param x Mitte in Oberflächenpixeln
     * @param y Oberkante der Tastenkappe in Oberflächenpixeln
     */
    public void keyPrompt(Frame f, String key, String label, int x, int y) {
        keyPromptPainter.draw(f, key, label, x, y);
    }
}
