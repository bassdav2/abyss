package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;
import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Hazard;
import ch.zhaw.abyss.domain.Projectile;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.Status;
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
 * HazardPainter}, {@link ProjectilePainter} und weitere); Licht, Partikel-Emitter und
 * Nachbearbeitung stehen noch hier. Je Exemplar gibt es genau einen Effektzufall ({@link Effects})
 * und einen Zufall der Anlagen ({@link MachinePainter}). Den Effektzufall verbrauchen {@link
 * #update} und {@link #render}, den Zufall der Anlagen nur {@link #update}.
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

    /** Farbebene der Pixelwelt in 480 × 270; geteilt mit allen Zeichnern und der Bootsszene. */
    private final Frame frame = new Frame(W, H);

    /** Oberflächenebene: die vergrösserte Welt plus HUD, Schrift und Menüs in feinem Raster. */
    private final Frame ui = new Frame(UW, UH);

    /** Leuchtebene der Pixelwelt; Quelle für Bloom und die Lichtkarte. */
    private final Frame emissive = new Frame(W, H);

    private final WorldCanvas canvas = new WorldCanvas(frame, emissive);
    private final RoomPropPainter roomProps = new RoomPropPainter(canvas);
    private final WaterPainter water = new WaterPainter(canvas);
    private final MachinePainter machines = new MachinePainter(frame, emissive);
    private final LightMap lights = new LightMap(W, H, LIGHT_MAP_SCALE);
    private final PostProcess post = new PostProcess(W, H);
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
    private final SubmarineScene submarine;
    private final EventEffects events;
    private final ActorPainter actors;
    private final ProjectilePainter projectiles;
    private final WorldOverlay overlay;
    private Cosmetics look = Cosmetics.DEFAULT;
    private RoomPlan lastRoom;

    /** Uhr des Renderers in Sekunden; läuft auch ohne Tauchgang und bei ruhiger Darstellung. */
    private double time;

    /** Phase des Pulsierens bei niedriger Gesundheit in Bogenmass; steht bei voller Gesundheit. */
    private double lowHealthPulse;

    /** Restdauer der Schottblende nach einem Raumwechsel in Sekunden. */
    private double fadeIn;

    /** Stromversorgung im Raum: 0 bei Stromausfall, steigt nach dem Sichern wieder auf 1. */
    private double power = 1;

    private final ScreenFeel feel = new ScreenFeel();

    /**
     * @param font Pixelschrift
     * @param bank Grafikspeicher
     */
    public WorldRenderer(PixelFont font, SpriteBank bank) {
        this.font = font;
        this.bank = bank;
        this.hud = new HudRenderer(font);
        this.overlay = new WorldOverlay(ui, hud);
        this.submarine = new SubmarineScene(frame, emissive, lights, post, ocean, font);
        this.events = new EventEffects(fx, camera, hud, feel);
        this.actors = new ActorPainter(frame, emissive, bank, font);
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
     * wenn das Budget sie ablehnt.
     *
     * @return Pause in Sekunden, während der die Simulation ruht
     */
    public double takeHitStop() {
        double value = feel.hitStop;
        feel.hitStop = 0;
        // Trefferpausen geben Wucht, im Schwarm stünde aber fast jedes Bild still. Ein Budget
        // erlaubt im Dauerfeuer höchstens 3 % Stillstand; der erste Treffer eines Kampfes sitzt.
        if (value <= 0 || time < hitStopReady || hitStopBudget < value) return 0;
        hitStopBudget -= value;
        hitStopReady = time + .25;
        return value;
    }

    /** Höchster Anteil der Spielzeit, den Trefferpausen anhalten dürfen. */
    static final double HIT_STOP_SHARE = .03;

    /** Zeitpunkt der Uhr des Renderers in Sekunden, ab dem die nächste Trefferpause erlaubt ist. */
    private double hitStopReady;

    /** Verfügbares Budget an Trefferpausen in Sekunden; füllt sich mit der Spielzeit auf. */
    private double hitStopBudget = .12;

    /**
     * Liefert den Zeitfaktor der Simulation.
     *
     * @return Zeitfaktor für Zeitlupe, 1 bedeutet normal
     */
    public double timeScale() {
        return feel.slowMotion > 0 ? SLOW_MOTION_TIME_FACTOR : NORMAL_TIME_FACTOR;
    }

    /** Entfernt alle laufenden Effekte. */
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
        hitStopBudget = Math.min(.12, hitStopBudget + HIT_STOP_SHARE * dt);
        events.frame();
        actors.prepare(time, look);
        feel.update(dt);
        fadeIn = Math.max(0, fadeIn - dt);
        fx.budget(settings.reducedMotion() ? REDUCED_MOTION_EFFECT_SHARE : FULL_EFFECT_SHARE);
        fx.update(dt);
        ocean.update(dt);
        hud.update(dt);
        if (run == null) return;
        var room = bank.room(run.room(), run.seed());
        boolean dark =
                run.room().condition() == RoomCondition.BLACKOUT
                        && run.phase() == GameRun.Phase.RUNNING;
        if (run.room() != lastRoom) {
            lastRoom = run.room();
            camera.snap(run.player().x() * PIXELS_PER_UNIT, room.width(), W);
            fx.clear();
            fadeIn = .45;
            power = dark ? 0 : 1;
        }
        if (!dark && power < 1) {
            if (power == 0) hud.toast("Strom wiederhergestellt", Pal.RUST_6);
            power = Math.min(1, power + dt * .7);
        }
        var p = run.player();
        camera.follow(
                p.x() * PIXELS_PER_UNIT,
                p.facing(),
                room.width(),
                W,
                dt,
                settings.reducedMotion() ? 0 : settings.screenShake());
        lowHealthPulse += dt * (p.health() < p.maxHealth() * .3 ? 5 : 0);
        if (p.dashTime() > 0) {
            feel.dashGhost -= dt;
            if (feel.dashGhost <= 0) {
                feel.dashGhost = .03;
                fx.ghost(
                        actors.playerSprite(run),
                        (int) Math.round(p.x() * PIXELS_PER_UNIT),
                        (int) Math.round(p.y() * PIXELS_PER_UNIT),
                        p.facing() < 0,
                        Pal.TEAL_5,
                        .25);
            }
        }
        ambientParticles(run, dt, room);
    }

    /**
     * Lässt Anlagen, Raumzustand, Figur, Gegner, Gefahren und Requisiten Partikel ausstossen.
     *
     * <p>Zieht Zufall: die Anlagen zuerst aus dem Zufall von {@link MachinePainter}, danach jede
     * Quelle aus {@code Effects.random}, zuerst die Ratenprüfung, dann die Züge in den Argumenten
     * und in {@link Effects#burst}. Die Reihenfolge der Quellen ist Teil des Zufallsstroms.
     *
     * @param run laufender Tauchgang
     * @param dt reale Sekunden seit dem letzten Aufruf
     * @param room Raumbild mit den Requisiten
     */
    private void ambientParticles(GameRun run, double dt, RoomArt room) {
        var r = fx.random();
        machines.particles(run, fx, dt);
        var p = run.player();
        if (run.room().condition() == RoomCondition.LEAK)
            for (var h : run.hazards())
                if (h.kind() == Hazard.Kind.STEAM && r.nextDouble() < dt * 14)
                    fx.burst(
                            Effects.Kind.GOO,
                            h.x() * PIXELS_PER_UNIT + 16,
                            RoomArt.FLOOR - 1,
                            2,
                            40,
                            -Math.PI / 2,
                            1.6,
                            0xFF8FD4F0);
        if (run.room().condition() == RoomCondition.LEAK && r.nextDouble() < dt * 7)
            fx.burst(
                    Effects.Kind.GOO,
                    camera.left() + r.nextInt(W),
                    26 + r.nextInt(12),
                    1,
                    8,
                    Math.PI / 2,
                    .2,
                    0xFF7FB8D8);
        if (p.statuses().active(Status.BURN) && r.nextDouble() < dt * 25)
            fx.burst(
                    Effects.Kind.FLAME,
                    p.x() * PIXELS_PER_UNIT,
                    p.centerY() * PIXELS_PER_UNIT,
                    1,
                    20,
                    -Math.PI / 2,
                    1,
                    Pal.RUST_6);
        if (p.overdriveTime() > 0 && r.nextDouble() < dt * 20)
            fx.burst(
                    Effects.Kind.SPARK,
                    p.x() * PIXELS_PER_UNIT,
                    p.centerY() * PIXELS_PER_UNIT,
                    1,
                    60,
                    r.nextDouble() * 6.3,
                    1,
                    Pal.RUST_6);
        for (var e : run.enemies()) {
            if (!e.alive()) continue;
            double ex = e.x() * PIXELS_PER_UNIT, ey = e.centerY() * PIXELS_PER_UNIT;
            if (e.statuses().active(Status.BURN) && r.nextDouble() < dt * 18)
                fx.burst(Effects.Kind.FLAME, ex, ey, 1, 20, -Math.PI / 2, 1, Pal.RUST_6);
            if (e.affix().elite() && r.nextDouble() < dt * 8)
                fx.burst(
                        Effects.Kind.EMBER,
                        ex,
                        ey,
                        1,
                        20,
                        -Math.PI / 2,
                        2,
                        ActorPainter.affixColor(e));
            if (e.kind() == EnemyKind.EEL
                    && e.state() == Enemy.State.HIDDEN
                    && r.nextDouble() < dt * 6)
                fx.burst(
                        Effects.Kind.BUBBLE,
                        ex,
                        RoomArt.FLOOR - 1,
                        1,
                        20,
                        -Math.PI / 2,
                        1,
                        Pal.TEAL_6);
            if (e.kind() == EnemyKind.WELDER && e.state() == Enemy.State.STRIKE) {
                double nozzle = ex + e.facing() * 13;
                for (int i = 0; i < 3; i++)
                    fx.burst(
                            Effects.Kind.FLAME,
                            nozzle,
                            e.y() * PIXELS_PER_UNIT - 18,
                            1,
                            220,
                            e.facing() > 0 ? 0 : Math.PI,
                            .35,
                            Pal.RUST_6);
            }
            if (e.kind().boss() && e.healthRatio() < .5 && r.nextDouble() < dt * 6)
                fx.burst(
                        Effects.Kind.SMOKE,
                        ex + r.nextInt(20) - 10,
                        e.y() * PIXELS_PER_UNIT - e.height() * PIXELS_PER_UNIT,
                        1,
                        15,
                        -Math.PI / 2,
                        1,
                        0xFF2A2828);
        }
        for (var h : run.hazards()) {
            double hx = h.x() * PIXELS_PER_UNIT;
            if (h.kind() == Hazard.Kind.STEAM
                    && (h.active() || h.warning() && r.nextDouble() < .2)
                    && r.nextDouble() < dt * (h.active() ? 60 : 8))
                fx.burst(
                        Effects.Kind.STEAM,
                        hx + r.nextInt(30) - 15,
                        RoomArt.FLOOR - 2,
                        1,
                        h.active() ? 120 : 30,
                        -Math.PI / 2,
                        .4,
                        0xFFC8D8DC);
            if (h.kind() == Hazard.Kind.FIRE && r.nextDouble() < dt * 30)
                fx.burst(
                        Effects.Kind.FLAME,
                        hx
                                + r.nextInt((int) Math.max(2, h.width() * PIXELS_PER_UNIT))
                                - h.width() * PIXELS_PER_UNIT / 2,
                        RoomArt.FLOOR - 1,
                        1,
                        40,
                        -Math.PI / 2,
                        .6,
                        Pal.RUST_6);
            if (h.kind() == Hazard.Kind.ACID && r.nextDouble() < dt * 10)
                fx.burst(
                        Effects.Kind.BUBBLE,
                        hx + r.nextInt(30) - 15,
                        RoomArt.FLOOR - 1,
                        1,
                        10,
                        -Math.PI / 2,
                        1,
                        Pal.GREEN_4);
        }
        for (var prop : room.props())
            if (prop.kind() == RoomArt.PropKind.STEAM && r.nextDouble() < dt * 2)
                fx.burst(
                        Effects.Kind.STEAM,
                        prop.x() + 2,
                        prop.y(),
                        1,
                        30,
                        -Math.PI / 2,
                        .5,
                        0xFFB0C0C4);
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

        lightScene(run, room, camX, calm);
        lights.apply(frame, emissive, 0);
        foreground.draw(room, view);
        post.bloom(frame, emissive, .85);
        int sector = run.room().sector();
        int[] grade = grade(sector);
        // Eskalation: das Licht kippt mit jedem Raum weiter ins Violette des Abgrunds.
        double abyss = Math.min(.55, run.escalation() * .02);
        if (abyss > 0) {
            grade[0] = Pal.mix(grade[0], 0xFF2A0A30, abyss);
            grade[1] = Pal.mix(grade[1], 0xFFFFB8F0, abyss * .6);
        }
        post.grade(frame, grade[0], grade[1], .8, 0);
        double lowHealth =
                run.player().health() < run.player().maxHealth() * .3
                        ? .35 + .2 * Math.sin(lowHealthPulse)
                        : 0;
        post.vignette(frame, .55 + .35 * run.ink(), Pal.INK);
        if (lowHealth > 0) post.vignette(frame, lowHealth, Pal.RED_1);
        if (feel.aberration > 0 && !calm) post.aberration(frame, feel.aberration > .12 ? 2 : 1);
        if (feel.flash > 0) post.flash(frame, feel.flashColor, Math.min(.6, feel.flash));
        if (!calm) tilt(run.listTilt());
        if (fadeIn > 0) bulkhead(Math.min(1, fadeIn / .45), calm);
        compose();
        fx.drawTexts(ui, font, camX, camY, UI);
        overlay.drawPrompts(run, view);
        overlay.drawOffscreenMarkers(run, view);
        if (showHud) hud.draw(ui, run, time);
    }

    /** Zwischenspeicher der Schlagseite; wächst einmal auf die Grösse der Pixelwelt. */
    private int[] tiltBuffer = new int[0];

    /**
     * Schlagseite: verschiebt die Spalten gegeneinander, das Bild wirkt gekippt.
     *
     * @param amount Neigung -1 bis 1; am Bildrand verschiebt sie um bis zu sechs Pixel
     */
    private void tilt(double amount) {
        if (Math.abs(amount) < .02) return;
        int[] px = frame.pixels();
        if (tiltBuffer.length != px.length) tiltBuffer = new int[px.length];
        System.arraycopy(px, 0, tiltBuffer, 0, px.length);
        for (int x = 0; x < W; x++) {
            int offset = (int) Math.round(amount * 6 * (x - W / 2.0) / (W / 2.0));
            for (int y = 0; y < H; y++) {
                int sy = Math.max(0, Math.min(H - 1, y - offset));
                px[y * W + x] = tiltBuffer[sy * W + x];
            }
        }
    }

    /**
     * Raumwechsel: Zwei Schotthälften gleiten auseinander.
     *
     * @param closed 1 geschlossen, 0 offen
     * @param calm ruhige Darstellung ersetzt die Bewegung durch eine Blende
     */
    private void bulkhead(double closed, boolean calm) {
        if (calm) {
            post.flash(frame, Pal.INK, closed);
            return;
        }
        double ease = closed * closed * (3 - 2 * closed);
        int half = (int) Math.round(W / 2.0 * ease);
        if (half <= 0) return;
        for (int side = 0; side < 2; side++) {
            int x0 = side == 0 ? 0 : W - half;
            int edge = side == 0 ? half - 1 : W - half;
            frame.fill(x0, 0, half, H, 0xFF1C2530);
            for (int y = 0; y < H; y += 30) {
                frame.fill(x0, y, half, 1, 0xFF2E3A48);
                frame.fill(x0, y + 29, half, 1, 0xFF10161E);
                for (int x = x0 + 6; x < x0 + half - 3; x += 24) frame.pixel(x, y + 4, 0xFF4E6072);
            }
            // Warnstreifen an der Kante
            for (int y = 0; y < H; y++)
                for (int k = 0; k < 8; k++) {
                    int x = side == 0 ? edge - k : edge + k;
                    boolean stripe = ((y + (side == 0 ? k : -k)) / 6) % 2 == 0;
                    frame.pixel(x, y, stripe ? 0xFFE0A030 : 0xFF14100A);
                }
            frame.fill(side == 0 ? edge : edge - 1, 0, 2, H, Pal.OUTLINE);
        }
    }

    /**
     * Farbstimmung einer Sektion als Paar aus Schatten- und Lichtfarbe.
     *
     * @param sector Sektion des Raums; ab 3 gilt die Tiefsee-Stimmung
     * @return neues Feld je Aufruf, das der Aufrufer verändern darf (Abgrund-Tönung)
     */
    private static int[] grade(int sector) {
        return switch (sector) {
            case 0 -> new int[] {0xFF301808, 0xFFFFC890};
            case 1 -> new int[] {0xFF0A2A1A, 0xFFB0FFD0};
            case 2 -> new int[] {0xFF1A1036, 0xFFE0C8FF};
            default -> new int[] {0xFF0A1A36, 0xFFB8E0FF};
        };
    }

    /** Kreiselmesser: rotierende Stahlklingen auf ihrer Bahn um die Figur. */
    private void drawOrbitals(GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        var blades = run.orbitals();
        for (int i = 0; i < blades.length; i += 2) {
            int x = toPixels(blades[i]) - camX, y = toPixels(blades[i + 1]) + camY;
            double a = time * 16 + i;
            for (int k = -3; k <= 3; k++) {
                int bx = x + (int) Math.round(Math.cos(a) * k);
                int by = y + (int) Math.round(Math.sin(a) * k);
                frame.pixel(bx, by, Math.abs(k) >= 2 ? Pal.STEEL_7 : Pal.STEEL_5);
            }
            frame.pixel(x, y, Pal.RUST_6);
            emissive.glow(x, y, 4, Pal.RUST_5, .45);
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
        double ambient =
                room.ambientLevel() + (run.phase() == GameRun.Phase.ROOM_CLEARED ? .06 : 0);
        if (run.room().kind() == RoomPlan.Kind.BOSS || run.room().kind() == RoomPlan.Kind.BRIDGE)
            ambient -= .04;
        double t = calm ? 0 : time;
        boolean alarm =
                run.room().condition() == RoomCondition.ALARM
                        && run.phase() == GameRun.Phase.RUNNING;
        // Beim Wiederherstellen flackert das Licht, bevor es ruhig brennt.
        double lit = power < 1 && power > 0 && !calm && Math.sin(t * 31) < -.3 ? power * .3 : power;
        ambient *= .3 + .7 * lit;
        // Tintenwolke: fast alles Licht erlischt, nur Köder und Stirnlampe bleiben.
        double ink = run.ink();
        ambient *= 1 - .85 * ink;
        lit *= 1 - .9 * ink;
        int ambientColor = room.ambient();
        if (alarm) ambientColor = Pal.mix(ambientColor, 0xFFFF2A1A, .3 + .15 * Math.sin(t * 5));
        lights.ambient(ambientColor, ambient);
        var roomLights = room.lights();
        for (int i = 0; i < roomLights.size(); i++) {
            var l = roomLights.get(i);
            int x = l.x() - camX;
            if (x < -l.radius() || x > W + l.radius()) continue;
            if (lit < 1 && i % 3 == 0)
                lights.point(
                        x,
                        l.y(),
                        l.radius() * .6,
                        0xFFFF3A2A,
                        .45 * (1 - lit) * (.8 + .2 * Math.sin(t * 3 + i)));
            if (alarm && l.y() < 45 && i % 2 == 0) {
                double angle = t * 4.5 + i * 1.3;
                lights.cone(x, l.y() + 3, angle, .34, 170, 0xFFFF3020, .85);
                lights.point(x, l.y() + 3, 16, 0xFFFF3020, .9);
                emissive.glow(x, l.y() + 3, 2, Pal.RED_4, 1);
            }
            double intensity = l.intensity() * lit;
            switch (l.flicker()) {
                case 1 -> intensity *= .88 + .12 * Math.sin(t * 17 + l.x());
                case 2 -> intensity *= .7 + .3 * Math.sin(t * 2.2 + l.x());
                case 3 ->
                        intensity *=
                                (Math.sin(t * 23 + l.x()) > .2 || Math.sin(t * 3.1 + l.x()) > .6)
                                        ? 1
                                        : .15;
                default -> {}
            }
            lights.point(x, l.y(), l.radius(), l.color(), intensity);
            if (l.y() < 45)
                lights.cone(
                        x, l.y(), Math.PI / 2, .6, l.radius() * 1.6, l.color(), intensity * .45);
        }
        for (var w : room.windows()) {
            int x = w.x() - camX;
            if (x + w.w() < -40 || x > W + 40) continue;
            lights.point(
                    x + w.w() / 2.0,
                    w.y() + w.h() / 2.0,
                    Math.max(w.w(), w.h()) * 1.1,
                    0xFF4A9AB8,
                    .35 * (.6 + .4 * lit));
            lights.shaft(
                    x + w.w() * .2 + 8,
                    w.y() + w.h(),
                    w.w() * .6,
                    RoomArt.FLOOR - w.y() - w.h(),
                    0xFF5AA8C8,
                    .16);
        }
        var p = run.player();
        int px = toPixels(p.x()) - camX, py = toPixels(p.y());
        lights.point(px, py - 18, 72, 0xFFFFE0B0, .5);
        double headY = py - 32;
        lights.cone(
                px + p.facing() * 4,
                headY,
                p.facing() > 0 ? .08 : Math.PI - .08,
                .42,
                150,
                0xFFFFE6C0,
                .75);
        if (p.shieldTime() > 0) lights.point(px, py - 17, 40, Pal.TEAL_5, .6);
        int swarmLights = 0;
        for (var e : run.enemies()) {
            if (!e.alive() || e.state() == Enemy.State.HIDDEN) continue;
            int ex = toPixels(e.x()) - camX, ey = toPixels(e.y() - e.height() * .7);
            if (e.kind().swarm()) {
                // Schwärme: kleine Augenlichter, bei grossen Horden nur ein Teil davon
                if (ex < -20 || ex > W + 20 || ++swarmLights > 90) continue;
                int glow =
                        switch (e.kind()) {
                            case GLOWFISH, LANCER -> Pal.TEAL_5;
                            case PRISM -> Pal.prism(time * .2 + e.id() * .13);
                            case SPITTER -> Pal.GREEN_4;
                            case FUSE -> Pal.RUST_6;
                            default -> Pal.RED_4;
                        };
                lights.point(ex, ey, 11, glow, e.state() == Enemy.State.WINDUP ? .7 : .3);
                continue;
            }
            int color =
                    switch (e.kind()) {
                        case JELLY -> Pal.VIOLET_4;
                        case REACTOR -> Pal.GREEN_4;
                        case BROOD, HIVE -> Pal.TEAL_5;
                        case EMPRESS -> Pal.prism(time * .2);
                        default -> Pal.RED_4;
                    };
            double radius =
                    e.kind() == EnemyKind.EMPRESS
                            ? 130
                            : e.kind().boss() ? 70 : e.kind() == EnemyKind.JELLY ? 40 : 22;
            lights.point(ex, ey, radius, color, e.state() == Enemy.State.WINDUP ? .8 : .4);
            if (e.kind() == EnemyKind.SEEKER) {
                // Suchlicht: folgt der Figur, beim Zielen heller und enger
                boolean aiming = e.state() == Enemy.State.WINDUP;
                double angle = Math.atan2(py - 20 - ey, px - ex);
                lights.cone(
                        ex + e.facing() * 3,
                        ey,
                        angle,
                        aiming ? .14 : .24,
                        240,
                        0xFFFFF0C0,
                        aiming ? .95 : .5);
            }
        }
        machines.light(run, lights, camX);
        int shotLights = 0;
        for (var q : run.projectiles()) {
            int sx = toPixels(q.x()) - camX;
            if (sx < -30 || sx > W + 30 || ++shotLights > 160) continue;
            int color =
                    switch (q.kind()) {
                        case ARC, DRONE_SHOT, CRYO, BLADE -> Pal.TEAL_5;
                        case ACID, GLOB -> Pal.GREEN_4;
                        case AFTERIMAGE, PLASMA -> Pal.VIOLET_4;
                        case PRISM -> Pal.prism(q.hue() + time * .15);
                        case LANCE -> BeamPainter.lanceColor(q.style(), q.hue());
                        case SHOCKWAVE -> q.friendly() ? Pal.TEAL_5 : Pal.RUST_5;
                        default -> Pal.RUST_6;
                    };
            lights.point(
                    toPixels(q.x()) - camX,
                    toPixels(q.y()),
                    q.kind() == Projectile.Kind.ARC ? 50 : 24,
                    color,
                    .6);
        }
        for (var h : run.hazards()) {
            if (h.kind() == Hazard.Kind.ELECTRIC && h.active())
                lights.point(
                        toPixels(h.x()) - camX,
                        RoomArt.FLOOR - 6,
                        50,
                        Pal.TEAL_5,
                        .7 + .3 * Math.sin(time * 30));
            if (h.kind() == Hazard.Kind.FIRE || h.kind() == Hazard.Kind.ACID)
                lights.point(
                        toPixels(h.x()) - camX,
                        RoomArt.FLOOR - 6,
                        40,
                        h.kind() == Hazard.Kind.FIRE ? Pal.RUST_5 : Pal.GREEN_4,
                        .5);
        }
        for (var beam : run.beams())
            if (beam.live())
                for (int i = 1; i <= 4; i++) {
                    double along = i / 5.0;
                    lights.point(
                            toPixels(beam.x1() + (beam.x2() - beam.x1()) * along) - camX,
                            toPixels(beam.y1() + (beam.y2() - beam.y1()) * along),
                            40,
                            Pal.prism(beam.hue()),
                            .5);
                }
        if (run.phase() == GameRun.Phase.ROOM_CLEARED && run.rewardAvailable())
            lights.point(
                    toPixels(run.layout().rewardX()) - camX,
                    RoomArt.FLOOR - 16,
                    40,
                    Pal.TEAL_5,
                    .5);
        fx.light(lights, camX);
    }
}
