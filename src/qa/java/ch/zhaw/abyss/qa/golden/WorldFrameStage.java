package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.HudRenderer;
import ch.zhaw.abyss.ui.render.SpriteBank;
import ch.zhaw.abyss.ui.render.WorldRenderer;

/**
 * Die Darstellung der Welt für die Golden-Master-Tests: ein eigener Renderer mit festen
 * Einstellungen und festem Aussehen der Figur, angesprochen in genau der Folge, in der die
 * Spielschleife des Fensters ihn anspricht. Jede Zeichenmethode entspricht einem Zweig dieser
 * Schleife: Tauchgang, Bordsystem über dem Tauchgang, Bootskarte, Titel, Auftakt und Abspann.
 *
 * <p>Die Klasse ist zugleich die {@link Replay.Stage} des gemeinsamen Treibers. Sie liest vom
 * Tauchgang nichts ausser der Lage der Figur für die Rückmeldung {@link #aimX(GameRun)}.
 */
public final class WorldFrameStage implements Replay.Stage {
    /** Abdunklung der Welt unter einem Bordsystem während des Tauchgangs. */
    public static final double PAUSE_DIM = .6;

    /** Abdunklung der Welt unter der Auswertung am Ende eines Tauchgangs. */
    public static final double OUTCOME_DIM = .78;

    /** Abdunklung des Titelbilds unter den Menüs ausserhalb eines Tauchgangs. */
    public static final double MENU_DIM = .62;

    /** Zahl der unabhängigen Hash-Ketten je Bildebene. */
    private static final int LANES = 4;

    private final WorldRenderer renderer;
    private final Settings settings;
    private final Cosmetics look;

    /**
     * @param font Pixelschrift, für alle Darstellungen eines Laufs dieselbe
     * @param bank Grafikspeicher, wie im Spiel über viele Räume hinweg derselbe
     * @param settings Einstellungen, die für alle Bilder dieser Darstellung gelten
     * @param look Aussehen der Figur
     */
    public WorldFrameStage(PixelFont font, SpriteBank bank, Settings settings, Cosmetics look) {
        this.renderer = new WorldRenderer(font, bank);
        this.settings = settings;
        this.look = look;
    }

    /**
     * Beginnt einen Tauchgang so, wie das Fenster es beim Start und beim Fortsetzen tut: Aussehen
     * setzen, alte Effekte entfernen, Raumkarte zeigen.
     *
     * @param run Tauchgang am Raumeingang
     */
    public void begin(GameRun run) {
        resume();
        renderer.hud().roomCard(run.view().room());
    }

    /**
     * Setzt das Aussehen und entfernt alte Effekte, ohne eine Raumkarte zu zeigen; für Szenen, die
     * mitten in einem Raum einsetzen.
     */
    public void resume() {
        renderer.look(look);
        renderer.clearEffects();
    }

    /**
     * @return Zeitfaktor der Darstellung für die Züge des nächsten Bildes
     */
    @Override
    public double timeScale() {
        return renderer.timeScale();
    }

    /**
     * Meldet der Darstellung ein Ereignis.
     *
     * @param run Tauchgang
     * @param event Ereignis in Entstehungsreihenfolge
     */
    @Override
    public void event(GameRun run, GameEvent event) {
        renderer.event(event, run, settings);
    }

    /**
     * @return verlangte Trefferpause in Sekunden; der Aufruf verbraucht sie
     */
    @Override
    public double takeHitStop() {
        return renderer.takeHitStop();
    }

    /**
     * Zeichnet ein Bild des laufenden Tauchgangs samt HUD.
     *
     * @param run Tauchgang
     * @param frameSeconds Dauer des Bildes in Sekunden
     */
    @Override
    public void draw(GameRun run, double frameSeconds) {
        renderer.update(frameSeconds, run, settings);
        renderer.render(run, settings, true);
    }

    /**
     * Zeichnet den Tauchgang abgedunkelt und ohne HUD, wie unter einem Bordsystem (Pause,
     * Ausrüstung, Auswertung), dazu die neueste Meldung in der Kopfzeile.
     *
     * @param run Tauchgang
     * @param frameSeconds Dauer des Bildes in Sekunden
     * @param dim Abdunklung von 0 bis 1
     */
    public void drawOverlay(GameRun run, double frameSeconds, double dim) {
        renderer.update(frameSeconds, run, settings);
        renderer.render(run, settings, false);
        renderer.dim(dim);
        renderer.hud().drawMessagesCompact(renderer.ui());
    }

    /**
     * Zeichnet die Bootskarte mit der Position des Tauchgangs.
     *
     * @param run Tauchgang
     * @param frameSeconds Dauer des Bildes in Sekunden
     */
    public void drawMap(GameRun run, double frameSeconds) {
        renderer.update(frameSeconds, null, settings);
        renderer.renderMap(run);
        renderer.hud().drawMessagesCompact(renderer.ui());
    }

    /**
     * Zeichnet das Titelbild; ohne Schriftzug liegt es abgedunkelt unter einem Menü.
     *
     * @param frameSeconds Dauer des Bildes in Sekunden
     * @param showTitle {@code true} für den Titelbildschirm, {@code false} für ein Menü darüber
     */
    public void drawTitle(double frameSeconds, boolean showTitle) {
        renderer.update(frameSeconds, null, settings);
        renderer.renderTitle(settings, showTitle);
        if (showTitle) {
            renderer.hud().drawMessagesOnly(renderer.ui());
            return;
        }
        renderer.dim(MENU_DIM);
        renderer.hud().drawMessagesCompact(renderer.ui());
    }

    /**
     * Zeichnet den Auftakt vor dem ersten Tauchgang.
     *
     * @param frameSeconds Dauer des Bildes in Sekunden
     * @param sceneSeconds Sekunden seit Beginn der Szene
     */
    public void drawIntro(double frameSeconds, double sceneSeconds) {
        renderer.update(frameSeconds, null, settings);
        renderer.renderIntro(sceneSeconds, settings);
    }

    /**
     * Zeichnet den Abspann nach dem Sieg.
     *
     * @param frameSeconds Dauer des Bildes in Sekunden
     * @param sceneSeconds Sekunden seit Beginn der Szene
     */
    public void drawEnding(double frameSeconds, double sceneSeconds) {
        renderer.update(frameSeconds, null, settings);
        renderer.renderEnding(sceneSeconds, settings);
    }

    /**
     * Rückmeldung der Darstellung an die Eingabe: Aus dieser Bildposition der Figur leitet das
     * Fenster die Zielrichtung der Maus ab.
     *
     * @param run Tauchgang
     * @return Bildposition der Figur in Pixeln der Welt
     */
    public double aimX(GameRun run) {
        return renderer.screenX(run.view().player().x());
    }

    /**
     * @return Anzeige für Meldungen, Banner und Raumkarten
     */
    public HudRenderer hud() {
        return renderer.hud();
    }

    /**
     * @return fertiges Bild mit Welt, HUD und Meldungen
     */
    public Frame picture() {
        return renderer.ui();
    }

    /**
     * Hash des zuletzt gezeichneten Bildes: die Oberflächenebene mit HUD und die Pixelwelt
     * darunter. Jedes Pixel geht in genau eine von {@value #LANES} Hash-Ketten ein (Pixel {@code i}
     * in Kette {@code i mod 4}); die Ketten hängen nicht voneinander ab, der Prozessor rechnet sie
     * nebeneinander, und ein Bild ist rund viermal schneller gehasht als mit einer einzigen Kette.
     * Wert, Lage und Reihenfolge jedes Pixels bleiben erfasst.
     *
     * @return 64-Bit-Hash beider Ebenen
     */
    public long pictureHash() {
        var hash = new Hash64();
        lanes(hash, renderer.ui().pixels());
        lanes(hash, renderer.frame().pixels());
        return hash.value();
    }

    private static void lanes(Hash64 hash, int[] pixels) {
        var first = new Hash64();
        var second = new Hash64();
        var third = new Hash64();
        var fourth = new Hash64();
        int index = 0;
        int whole = pixels.length - pixels.length % LANES;
        for (; index < whole; index += LANES) {
            first.add(pixels[index]);
            second.add(pixels[index + 1]);
            third.add(pixels[index + 2]);
            fourth.add(pixels[index + 3]);
        }
        for (; index < pixels.length; index++) first.add(pixels[index]);
        hash.add(first.value()).add(second.value()).add(third.value()).add(fourth.value());
        hash.add(pixels.length);
    }
}
