package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.PostProcess;
import ch.zhaw.abyss.ui.pixel.Viewport;

/**
 * Zeichnet einen Tauchgang in die Pixelauflösung 480 x 270: Meer, Raumstreifen, Requisiten,
 * Figuren, Vorwarnungen, Geschosse und Effekte; danach Licht, Bloom, Farbstimmung und HUD. Liest
 * die Domäne ausschliesslich und übersetzt Ereignisse in Effekte.
 *
 * <p>Die Ebenen der Welt zeichnen eigene Mitarbeiter ({@link RoomPropPainter}, {@link
 * HazardPainter}, {@link ProjectilePainter} und weitere), das Licht {@link SceneLighting} und
 * {@link ActorLights}, die Partikelquellen {@link AmbientEmitters}, die Nachbearbeitung {@link
 * ScreenFinish}; Raumwechsel, Stromausfall und Trefferpausen führen {@link RoomTransition}, {@link
 * PowerSupply} und {@link HitStopBudget}. Die Fassade hält nur noch die Reihenfolge der Schritte
 * und die Uhr des Renderers. Je Exemplar gibt es genau einen Effektzufall ({@link Effects}) und
 * einen Zufall der Anlagen ({@link FixturePainters}). Den Effektzufall verbrauchen {@link #update}
 * und {@link #render}, den Zufall der Anlagen nur {@link #update}.
 *
 * <p>Muster: Fassade, Mitspieler {@link WorldCanvas}, {@link FrameView}, {@link EventEffects}.
 */
public final class WorldRenderer {
    /** Bildbreite in Pixeln. Leitet weiter an {@link Viewport#WIDTH_PX}. */
    public static final int W = Viewport.WIDTH_PX;

    /** Bildhöhe in Pixeln. Leitet weiter an {@link Viewport#HEIGHT_PX}. */
    public static final int H = Viewport.HEIGHT_PX;

    /**
     * Vergrösserung der Oberflächenebene gegenüber der Pixelwelt. Leitet weiter an {@link
     * Viewport#UI_SCALE}.
     */
    public static final int UI = Viewport.UI_SCALE;

    /**
     * Breite der Oberflächenebene für HUD und Menüs. Leitet weiter an {@link Viewport#WIDTH_UI_PX}.
     */
    public static final int UW = Viewport.WIDTH_UI_PX;

    /**
     * Höhe der Oberflächenebene für HUD und Menüs. Leitet weiter an {@link Viewport#HEIGHT_UI_PX}.
     */
    public static final int UH = Viewport.HEIGHT_UI_PX;

    /**
     * Verkleinerungsfaktor der Lichtkarte gegenüber der Pixelwelt; kein Massstab der
     * Oberflächenebene.
     */
    private static final int LIGHT_MAP_SCALE = 2;

    /** Zeitfaktor der Simulation während einer Zeitlupe. */
    private static final double SLOW_MOTION_TIME_FACTOR = .35;

    /** Zeitfaktor der Simulation ohne Zeitlupe. */
    private static final int NORMAL_TIME_FACTOR = 1;

    /** Anteil der Partikel, die Effekte bei ruhiger Darstellung noch erzeugen (0 bis 1). */
    private static final double REDUCED_MOTION_EFFECT_SHARE = .35;

    /** Anteil der Partikel, die Effekte im Normalfall erzeugen (alle). */
    private static final int FULL_EFFECT_SHARE = 1;

    /** Einträge je Kreiselmesser in der Lagenliste (x und y in Welteinheiten). */
    private static final int COORDINATES_PER_BLADE = 2;

    /** Drehtempo der Kreiselmesser in Bogenmass je Sekunde. */
    private static final int BLADE_SPIN_RADIANS_PER_SECOND = 16;

    /** Halbe Klingenlänge eines Kreiselmessers in Pixeln. */
    private static final int BLADE_HALF_LENGTH_PX = 3;

    /** Abstand von der Nabe in Pixeln, ab dem die Klinge in der hellen Spitzenfarbe erscheint. */
    private static final int BLADE_TIP_FROM_PX = 2;

    /** Radius des Leuchtens der Nabe in Pixeln. */
    private static final int HUB_GLOW_RADIUS = 4;

    /** Stärke des Leuchtens der Nabe. */
    private static final double HUB_GLOW_INTENSITY = .45;

    /** Farbebene der Pixelwelt in 480 × 270; geteilt mit allen Zeichnern und der Bootsszene. */
    private final Frame frame = new Frame(W, H);

    /** Oberflächenebene: die vergrösserte Welt plus HUD, Schrift und Menüs in feinem Raster. */
    private final Frame ui = new Frame(UW, UH);

    /** Leuchtebene der Pixelwelt; Quelle für Bloom und die Lichtkarte. */
    private final Frame emissive = new Frame(W, H);

    private final WorldCanvas canvas = new WorldCanvas(frame, emissive);
    private final RoomPropPainter roomProps = new RoomPropPainter(canvas);
    private final WaterPainter water = new WaterPainter(canvas);
    private final FixturePainters machines = new FixturePainters(frame, emissive);
    private final LightMap lights = new LightMap(W, H, LIGHT_MAP_SCALE);
    private final ActorLights actorLights = new ActorLights(lights, machines);
    private final PostProcess post = new PostProcess(W, H);
    private final RoomTransition transition = new RoomTransition(frame, post);
    private final PixelFont font;
    private final SpriteBank bank;
    private final Effects fx = new Effects();
    private final Camera camera = new Camera();
    private final HazardPainter hazards = new HazardPainter(canvas, fx, camera);
    private final StationPainter stations = new StationPainter(canvas, fx);
    private final LootPainter loot = new LootPainter(canvas);
    private final TelegraphPainter telegraphs = new TelegraphPainter(canvas);
    private final BeamPainter beams = new BeamPainter(canvas);
    private final EmpressAuraPainter empressAura = new EmpressAuraPainter(canvas);
    private final ForegroundPainter foreground = new ForegroundPainter(canvas);
    private final Ocean ocean = new Ocean(W, H);
    private final HudRenderer hud;
    private final PowerSupply supply;
    private final SceneLighting sceneLights;
    private final SubmarineScene submarine;
    private final EventEffects events;
    private final ActorPainter actors;
    private final AmbientEmitters emitters;
    private final ProjectilePainter projectiles;
    private final WorldOverlay overlay;
    private Cosmetics look = Cosmetics.DEFAULT;

    /** Uhr des Renderers in Sekunden; läuft auch ohne Tauchgang und bei ruhiger Darstellung. */
    private double time;

    private final ScreenFeel feel = new ScreenFeel();
    private final ScreenFinish finish = new ScreenFinish(canvas, post, feel);
    private final HitStopBudget hitStops = new HitStopBudget();

    /**
     * @param font Pixelschrift
     * @param bank Grafikspeicher
     */
    public WorldRenderer(PixelFont font, SpriteBank bank) {
        this.font = font;
        this.bank = bank;
        this.hud = new HudRenderer(font);
        this.supply = new PowerSupply(hud);
        this.sceneLights = new SceneLighting(lights, emissive, supply, fx);
        this.overlay = new WorldOverlay(ui, hud);
        this.submarine = new SubmarineScene(frame, emissive, lights, post, ocean, font);
        this.events = new EventEffects(fx, camera, hud, feel);
        this.actors = new ActorPainter(frame, emissive, bank, font);
        this.emitters = new AmbientEmitters(fx, machines, camera, actors, feel);
        this.projectiles = new ProjectilePainter(canvas, fx, actors);
    }

    /**
     * Zeichnet den Titelbildschirm mit dem gleitenden Boot.
     *
     * @param settings Einstellungen
     * @param showTitle Schriftzug zeichnen
     */
    public void renderTitle(Settings settings, boolean showTitle) {
        submarine.title(time, settings.reducedMotion(), showTitle);
        compose();
    }

    /**
     * Zeichnet den Auftakt vor dem ersten Tauchgang.
     *
     * @param seconds Sekunden seit Beginn der Szene
     * @param settings Einstellungen
     */
    public void renderIntro(double seconds, Settings settings) {
        submarine.intro(seconds, settings.reducedMotion());
        compose();
    }

    /**
     * Zeichnet die Siegesszene mit dem aufsteigenden Boot.
     *
     * @param seconds Sekunden seit Beginn der Szene
     * @param settings Einstellungen
     */
    public void renderEnding(double seconds, Settings settings) {
        submarine.ending(seconds, settings.reducedMotion());
        compose();
        hud.drawMessagesOnly(ui);
    }

    /**
     * Zeichnet die Bootskarte mit aktueller Position.
     *
     * @param run Tauchgang
     */
    public void renderMap(GameRun run) {
        submarine.map(time, run.room().depth(), true);
        compose();
    }

    /**
     * Dunkelt das zuletzt gezeichnete Bild für überlagernde Menüs ab.
     *
     * @param amount Stärke 0 bis 1
     */
    public void dim(double amount) {
        post.flash(ui, Pal.INK, amount);
    }

    /**
     * Liefert die Farbebene der Pixelwelt.
     *
     * @return Pixelwelt in 480 × 270 ohne HUD, etwa für Tests und Bildproben der Welt
     */
    public Frame frame() {
        return frame;
    }

    /**
     * Liefert das fertige Bild für das Fenster.
     *
     * @return fertiges Bild der Oberflächenebene in 960 × 540: Welt, HUD und Menüs
     */
    public Frame ui() {
        return ui;
    }

    /** Überträgt die fertige Pixelwelt vergrössert auf die Oberflächenebene. */
    private void compose() {
        ui.upscale(frame, UI);
    }

    /**
     * Rechnet eine waagrechte Weltposition mit der Kamera in eine Bildposition um.
     *
     * @param worldX Weltposition in Welteinheiten
     * @return Position im Bild in Pixeln der Pixelwelt, ohne Rundung
     */
    public double screenX(double worldX) {
        return worldX * PIXELS_PER_UNIT - camera.left();
    }

    /**
     * Liefert die Anzeige des Renderers.
     *
     * @return Anzeige für Meldungen und Banner
     */
    public HudRenderer hud() {
        return hud;
    }

    /**
     * Setzt das Aussehen der Spielfigur für die folgenden Bilder.
     *
     * @param value Aussehen der Spielfigur
     */
    public void look(Cosmetics value) {
        look = value;
    }

    /**
     * Liefert und verbraucht eine angeforderte Trefferpause. Die Anforderung verfällt auch dann,
     * wenn das Budget ({@link HitStopBudget}) sie ablehnt; geprüft wird mit der Uhr des Renderers.
     *
     * @return Pause in Sekunden, während der die Simulation ruht
     */
    public double takeHitStop() {
        double value = feel.hitStop;
        feel.hitStop = 0;
        return hitStops.take(value, time);
    }

    /**
     * Liefert den Zeitfaktor der Simulation.
     *
     * @return Zeitfaktor für Zeitlupe, 1 bedeutet normal
     */
    public double timeScale() {
        return feel.slowMotion > 0 ? SLOW_MOTION_TIME_FACTOR : NORMAL_TIME_FACTOR;
    }

    /**
     * Entfernt alle laufenden Effekte, Bildwirkungen und Meldungen. Das Budget der Trefferpausen
     * bleibt bestehen.
     */
    public void clearEffects() {
        fx.clear();
        feel.clear();
        hud.clear();
    }

    /**
     * Übersetzt ein Domänenereignis in Effekte.
     *
     * @param e Ereignis
     * @param run laufender Tauchgang
     * @param settings Einstellungen
     */
    public void event(GameEvent e, GameRun run, Settings settings) {
        events.apply(e, run, settings);
    }

    /**
     * Lässt Effekte, Kamera und Anzeigen Zeit vergehen.
     *
     * @param dt reale Sekunden
     * @param run laufender Tauchgang oder {@code null}
     * @param settings Einstellungen
     */
    public void update(double dt, GameRun run, Settings settings) {
        time += dt;
        hitStops.update(dt);
        events.frame();
        actors.prepare(time, look);
        feel.update(dt);
        transition.update(dt);
        fx.budget(settings.reducedMotion() ? REDUCED_MOTION_EFFECT_SHARE : FULL_EFFECT_SHARE);
        fx.update(dt);
        ocean.update(dt);
        hud.update(dt);
        if (run == null) return;
        var room = bank.room(run.room(), run.seed());
        boolean dark = PowerSupply.blackout(run);
        if (transition.enter(run.room())) {
            camera.snap(run.player().x() * PIXELS_PER_UNIT, room.width(), W);
            fx.clear();
            transition.start();
            supply.reset(dark);
        }
        supply.update(dark, dt);
        var p = run.player();
        camera.follow(
                p.x() * PIXELS_PER_UNIT,
                p.facing(),
                room.width(),
                W,
                dt,
                settings.reducedMotion() ? 0 : settings.screenShake());
        finish.update(p, dt);
        emitters.update(run, dt, room);
    }

    /**
     * Zeichnet den Tauchgang samt HUD.
     *
     * <p>Zeichnen zieht Zufall und ändert die Effekte: Stromgefahren, Beutekapsel, Geschosse und
     * Blitze verbrauchen den Effektzufall, ein Sperrfeuer legt beim Einschlag Effekte an und lässt
     * die Kamera wackeln. Die Reihenfolge der Ebenen ist deshalb Verhalten.
     *
     * @param run laufender Tauchgang
     * @param settings Einstellungen
     * @param showHud HUD anzeigen
     */
    public void render(GameRun run, Settings settings, boolean showHud) {
        var room = bank.room(run.room(), run.seed());
        actors.prepare(time, look);
        boolean calm = settings.reducedMotion();
        int camX = camera.left(), camY = calm ? 0 : camera.offsetY();
        var view = new FrameView(camX, camY, time, calm);
        drawWorld(run, room, view);
        lightAndFinish(run, room, view);
        drawUiLayer(run, view, showHud);
    }

    /**
     * Zeichnet die Pixelwelt von hinten nach vorn: Meer, Raumstreifen, Requisiten, Flecken,
     * Gefahren, Lecks, Stationen, hintere Anlagenteile, Kisten, Vorwarnungen, Lanzen,
     * Kaiserin-Aura, Gegner, Figur, Kreiselmesser, Strahlen, Geschosse, Beute, Hiebspur, vordere
     * Anlagenteile, Flut und Effekte. Gefahren, Stationen, Geschosse und Effekte ziehen dabei
     * Effektzufall; die Folge ist Verhalten.
     *
     * @param run laufender Tauchgang
     * @param room Raumbild des aktuellen Raums
     * @param view Kamera, Uhr und ruhige Darstellung dieses Bildes
     */
    private void drawWorld(GameRun run, RoomArt room, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        boolean calm = view.calm();
        emissive.clear(0);
        ocean.draw(frame, emissive, camX, run.room().sector(), calm);
        frame.copyStrip(room.pixels(), room.width(), camX, camY, RoomArt.HEIGHT);
        roomProps.draw(room, view);
        fx.drawDecals(frame, camX, camY);
        for (var h : run.hazards()) hazards.draw(h, view);
        water.drawLeaks(run, view);
        stations.draw(run, view);
        machines.drawBack(run, camX, camY, calm ? 0 : time);
        loot.drawCrates(run, view);
        for (var e : run.enemies()) if (e.alive()) telegraphs.draw(e, view);
        beams.drawLances(run, view);
        for (var e : run.enemies())
            if (e.alive() && e.kind() == EnemyKind.EMPRESS) empressAura.draw(e, view);
        for (var e : run.enemies()) if (e.alive()) actors.drawEnemy(e, camX, camY);
        actors.drawPlayer(run, camX, camY);
        drawOrbitals(run, view);
        beams.drawBeams(run, view);
        for (var q : run.projectiles()) projectiles.draw(q, run, view);
        for (var pickup : run.pickups()) loot.drawPickup(pickup, view);
        actors.drawSmear(run.player(), camX, camY);
        machines.drawFront(run, camX, camY, time);
        water.drawFlood(run, view);
        fx.draw(frame, emissive, camX, camY);
    }

    /**
     * Beleuchtet die gezeichnete Welt und bearbeitet sie nach: Lichtkarte füllen und anwenden,
     * Vordergrund-Silhouetten, Nachbearbeitung und zuletzt die Schottblende. Zieht keinen Zufall.
     *
     * @param run laufender Tauchgang
     * @param room Raumbild mit Lichtern, Fenstern und Vordergrund
     * @param view Kamera, Uhr und ruhige Darstellung dieses Bildes
     */
    private void lightAndFinish(GameRun run, RoomArt room, FrameView view) {
        int camX = view.camX();
        boolean calm = view.calm();
        lightScene(run, room, camX, calm);
        lights.apply(frame, emissive, 0);
        foreground.draw(room, view);
        finish.apply(run, calm);
        transition.draw(calm);
    }

    /**
     * Überträgt die fertige Welt auf die Oberflächenebene und zeichnet dort Schadenszahlen,
     * Tastenhinweise, Randmarken und auf Wunsch das HUD.
     *
     * @param run laufender Tauchgang
     * @param view Kamera, Uhr und ruhige Darstellung dieses Bildes
     * @param showHud HUD anzeigen
     */
    private void drawUiLayer(GameRun run, FrameView view, boolean showHud) {
        int camX = view.camX(), camY = view.camY();
        compose();
        fx.drawTexts(ui, font, camX, camY, UI);
        overlay.drawPrompts(run, view);
        overlay.drawOffscreenMarkers(run, view);
        if (showHud) hud.draw(ui, run, time);
    }

    /**
     * Kreiselmesser: rotierende Stahlklingen auf ihrer Bahn um die Figur. Zieht keinen Zufall.
     *
     * @param run laufender Tauchgang mit den Lagen der Klingen
     * @param view Kamera und Uhr dieses Bildes; die Drehung folgt der Uhr des Renderers
     */
    private void drawOrbitals(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        var blades = run.orbitals();
        for (int i = 0; i < blades.length; i += COORDINATES_PER_BLADE) {
            int x = toPixels(blades[i]) - camX, y = toPixels(blades[i + 1]) + camY;
            double a = time * BLADE_SPIN_RADIANS_PER_SECOND + i;
            for (int k = -BLADE_HALF_LENGTH_PX; k <= BLADE_HALF_LENGTH_PX; k++) {
                int bx = x + (int) Math.round(Math.cos(a) * k);
                int by = y + (int) Math.round(Math.sin(a) * k);
                frame.pixel(bx, by, Math.abs(k) >= BLADE_TIP_FROM_PX ? Pal.STEEL_7 : Pal.STEEL_5);
            }
            frame.pixel(x, y, Pal.RUST_6);
            emissive.glow(x, y, HUB_GLOW_RADIUS, Pal.RUST_5, HUB_GLOW_INTENSITY);
        }
    }

    /**
     * Füllt die Lichtkarte für das aktuelle Bild: Umgebung, Raumlichter, Fenster, Figur, Gegner,
     * Anlagen, Geschosse, Gefahren, Strahlen, Beutekapsel und Effektlichter in dieser Folge. Die
     * Lichtkarte summiert in {@code float}; die Folge ist deshalb Verhalten. Zieht keinen Zufall.
     *
     * @param run laufender Tauchgang
     * @param room Raumbild mit Umgebungslicht, Lichtern und Fenstern
     * @param camX linke Bildkante in Pixeln
     * @param calm ruhige Darstellung; hält Flackern und Alarmlicht an
     */
    private void lightScene(GameRun run, RoomArt room, int camX, boolean calm) {
        sceneLights.lightRoom(run, room, camX, calm, time);
        actorLights.light(run, camX, time);
        sceneLights.lightRewardAndEffects(run, camX);
    }
}
