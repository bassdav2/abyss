package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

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
    private final UpgradeGrid upgrades;
    private final LoadoutPanel loadout;
    private final StatusLine status;
    private final RunInfoPanel runInfo;
    private final VitalsPanel vitals;
    private double time;

    /**
     * @param font Pixelschrift
     */
    public HudRenderer(PixelFont font) {
        this.font = font;
        this.overlay = new MessageOverlay(font, messages);
        this.widgets = new HudWidgets(font);
        this.upgrades = new UpgradeGrid(font);
        this.loadout = new LoadoutPanel(font, widgets);
        this.status = new StatusLine(font);
        this.runInfo = new RunInfoPanel(font);
        this.vitals = new VitalsPanel(font);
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
        vitals.draw(f, run, time);
        runInfo.draw(f, run, time);
        status.draw(f, run, time);
        loadout.draw(f, run, time);
        upgrades.draw(f, run, time);
        drawHints(f, run);
        drawBoss(f, run);
        overlay.drawMessages(f);
        overlay.drawBossIntro(f);
    }

    // --- Oben links: Integrität, Energie, Sets, Überladung ---------------------------------------

    // --- Oben rechts: Raum, Zyklus, Eskalation, Schrott, Kerne -----------------------------------

    // --- Oben Mitte: eine Statuszeile und die Bedrohung ------------------------------------------

    // --- Unten links: Waffe, Modul, Ausweichen ---------------------------------------------------

    // --- Unten rechts: Entfesselungen zuerst, dann die stärksten Module --------------------------

    private void drawHints(Frame f, GameRun run) {
        if (run.room().depth() != 0 || run.cycle() != 0) return;
        String[] lines;
        if (run.phase() == GameRun.Phase.RUNNING && run.roomTime() < 16)
            lines =
                    new String[] {
                        "A/D BEWEGEN  ·  LEERTASTE SPRINGEN  ·  J ANGREIFEN",
                        "SHIFT AUSWEICHEN  ·  K FÄHIGKEIT  ·  ROTE MARKIERUNGEN = ANGRIFF"
                    };
        else if (run.phase() == GameRun.Phase.ROOM_CLEARED)
            lines =
                    run.rewardAvailable()
                            ? new String[] {
                                "E AN DER BEUTEKAPSEL: UPGRADE WÄHLEN",
                                "DANACH RECHTS DURCH DIE TÜR"
                            }
                            : new String[] {"RECHTS DURCH DIE TÜR: E ÖFFNET DIE ROUTENWAHL"};
        else return;
        int y = 392;
        for (String line : lines) {
            int w = font.width(line, 2) + 20;
            f.fill(W / 2 - w / 2, y - 4, w, 22, 0x9005080E);
            font.drawCentered(f, line, W / 2, y, TEXT, SHADOW, 2);
            y += 24;
        }
    }

    private void drawBoss(Frame f, GameRun run) {
        var boss = run.boss();
        if (boss == null
                || boss.state() == ch.zhaw.abyss.domain.Enemy.State.SPAWNING
                        && messages.bossName() != null) return;
        int w = 480, x = W / 2 - w / 2, y = H - 74;
        font.drawCentered(
                f,
                boss.kind().title().toUpperCase(),
                W / 2,
                y - 20,
                boss.enraged() ? Pal.RED_4 : Pal.RUST_6,
                SHADOW,
                2);
        f.fill(x - 2, y - 2, w + 4, 14, Pal.OUTLINE);
        f.fill(x, y, w, 10, Pal.RED_0);
        int filled = (int) Math.round(w * boss.healthRatio());
        f.fill(x, y, filled, 10, boss.armored() ? Pal.RED_3 : Pal.RUST_6);
        f.fill(x, y, filled, 2, boss.armored() ? Pal.RED_4 : Pal.RUST_7);
        for (int k = 1; k < 3; k++) f.fill(x + w * k / 3, y, 1, 10, Pal.OUTLINE);
        String state =
                boss.kind().guarded()
                        ? boss.armored()
                                ? "DECKUNG · WEICH AUS, WARTE AUF SEINE PAUSE"
                                : "PAUSE · JETZT ZUSCHLAGEN"
                        : boss.armored() ? "PANZERUNG AKTIV" : "KERN OFFEN · JETZT ANGREIFEN";
        if (!boss.armored() || ((int) (time * 2)) % 2 == 0)
            font.drawCentered(
                    f, state, W / 2, y + 15, boss.armored() ? MUTED : Pal.RUST_7, SHADOW, 1);
    }

    // --- Meldungen -------------------------------------------------------------------------------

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
