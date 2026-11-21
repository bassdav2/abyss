package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Hazard;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;

import java.util.Random;

/**
 * Lässt die Dauerquellen der Welt Partikel ausstossen: Anlagen, Druckleck, Figur, Gegner, Gefahren
 * und Dampf-Requisiten, dazu die Nachbilder beim Ausweichen. Zieht Zufall aus dem Effektzufall und,
 * über die Anlagen, aus dem Zufall von {@link MachinePainter}.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class AmbientEmitters {
    /** Spritzer je Sekunde an jedem Dampfaustritt im Druckleck. */
    private static final int LEAK_SPRAY_PER_SECOND = 14;

    /** Waagrechter Versatz der Spritzer zur Lage des Dampfaustritts in Pixeln. */
    private static final int LEAK_SPRAY_OFFSET_PX = 16;

    /** Partikel je Spritzer vor dem Budget. */
    private static final int LEAK_SPRAY_COUNT = 2;

    /** Grundtempo der Spritzer in Pixeln je Sekunde. */
    private static final int LEAK_SPRAY_SPEED = 40;

    /** Streuung der Spritzer in Bogenmass. */
    private static final double LEAK_SPRAY_SPREAD = 1.6;

    /** Wasserfarbe der Spritzer. */
    private static final int LEAK_SPRAY_WATER = 0xFF8FD4F0;

    /** Tropfen je Sekunde von der Decke im Druckleck. */
    private static final int LEAK_DRIP_PER_SECOND = 7;

    /** Oberste Höhe der Tropfen in Pixeln. */
    private static final int LEAK_DRIP_TOP_PX = 26;

    /** Höhenbereich, in dem Tropfen entstehen, in Pixeln (Grenze des Zufallszugs). */
    private static final int LEAK_DRIP_HEIGHT_RANGE_PX = 12;

    /** Grundtempo der Tropfen in Pixeln je Sekunde. */
    private static final int LEAK_DRIP_SPEED = 8;

    /** Streuung der Tropfen in Bogenmass. */
    private static final double LEAK_DRIP_SPREAD = .2;

    /** Wasserfarbe der Tropfen. */
    private static final int LEAK_DRIP_WATER = 0xFF7FB8D8;

    /**
     * Wahrscheinlichkeit je Bild, dass ein vorwarnender Dampfaustritt überhaupt pufft (0 bis 1).
     */
    private static final double STEAM_WARNING_PUFF_CHANCE = .2;

    /** Dampfstösse je Sekunde eines aktiven Dampfaustritts. */
    private static final int STEAM_ACTIVE_PER_SECOND = 60;

    /** Dampfstösse je Sekunde eines vorwarnenden Dampfaustritts. */
    private static final int STEAM_WARNING_PER_SECOND = 8;

    /** Breite des Bereichs, in dem Dampf austritt, in Pixeln (Grenze des Zufallszugs). */
    private static final int STEAM_RANGE_PX = 30;

    /** Halbe Breite des Dampfbereichs in Pixeln; zentriert den Zufallszug. */
    private static final int STEAM_HALF_RANGE_PX = 15;

    /** Höhe des Dampfaustritts über der Bodenkante in Pixeln. */
    private static final int STEAM_FLOOR_OFFSET_PX = 2;

    /** Grundtempo des Dampfs eines aktiven Austritts in Pixeln je Sekunde. */
    private static final int STEAM_ACTIVE_SPEED = 120;

    /** Grundtempo des Dampfs eines vorwarnenden Austritts in Pixeln je Sekunde. */
    private static final int STEAM_WARNING_SPEED = 30;

    /** Streuung des Dampfs in Bogenmass. */
    private static final double STEAM_SPREAD = .4;

    /** Farbe des Dampfs der Gefahr. */
    private static final int STEAM_COLOR = 0xFFC8D8DC;

    /** Flammen je Sekunde einer Feuergefahr. */
    private static final int FIRE_PER_SECOND = 30;

    /** Kleinste Breite des Flammenbereichs in Pixeln (Grenze des Zufallszugs). */
    private static final int FIRE_MIN_RANGE_PX = 2;

    /** Grundtempo der Flammen einer Feuergefahr in Pixeln je Sekunde. */
    private static final int FIRE_FLAME_SPEED = 40;

    /** Streuung der Flammen einer Feuergefahr in Bogenmass. */
    private static final double FIRE_FLAME_SPREAD = .6;

    /** Blasen je Sekunde einer Säuregefahr. */
    private static final int ACID_PER_SECOND = 10;

    /** Breite des Bereichs, in dem Säure blubbert, in Pixeln (Grenze des Zufallszugs). */
    private static final int ACID_RANGE_PX = 30;

    /** Halbe Breite des Säurebereichs in Pixeln; zentriert den Zufallszug. */
    private static final int ACID_HALF_RANGE_PX = 15;

    /** Grundtempo der Säureblasen in Pixeln je Sekunde. */
    private static final int ACID_BUBBLE_SPEED = 10;

    /** Streuung der Säureblasen in Bogenmass. */
    private static final int ACID_BUBBLE_SPREAD = 1;

    /** Dampfstösse je Sekunde einer Dampf-Requisite. */
    private static final int PROP_STEAM_PER_SECOND = 2;

    /** Waagrechter Versatz des Dampfs zur Lage der Requisite in Pixeln. */
    private static final int PROP_STEAM_OFFSET_PX = 2;

    /** Grundtempo des Dampfs einer Requisite in Pixeln je Sekunde. */
    private static final int PROP_STEAM_SPEED = 30;

    /** Streuung des Dampfs einer Requisite in Bogenmass. */
    private static final double PROP_STEAM_SPREAD = .5;

    /** Farbe des Dampfs einer Requisite. */
    private static final int PROP_STEAM_COLOR = 0xFFB0C0C4;

    private final Effects fx;
    private final MachinePainter machines;
    private final Camera camera;
    private final ActorEmitters actorSources;

    /**
     * Legt die Emitter an; die Quellen der Akteure ({@link ActorEmitters}) entstehen hier mit.
     *
     * @param fx Effekte, in die die Partikel gehen; liefert den Effektzufall
     * @param machines Anlagenzeichner mit eigenem Zufall für die Partikel der Anlagen
     * @param camera Kamera; ihre linke Bildkante bestimmt, wo Tropfen des Drucklecks fallen
     * @param actors Akteurzeichner; liefert das Bild der Figur für die Nachbilder
     * @param feel Bildwirkungen mit dem Takt der Nachbilder ({@code dashGhost})
     */
    AmbientEmitters(
            Effects fx,
            MachinePainter machines,
            Camera camera,
            ActorPainter actors,
            ScreenFeel feel) {
        this.fx = fx;
        this.machines = machines;
        this.camera = camera;
        this.actorSources = new ActorEmitters(fx, actors, feel);
    }

    /**
     * Legt zuerst ein fälliges Nachbild der ausweichenden Figur an, danach die Partikel aller
     * Dauerquellen. Zieht Zufall (siehe {@link #ambientParticles}); die Folge ist Verhalten.
     *
     * @param run laufender Tauchgang
     * @param dt reale Sekunden seit dem letzten Aufruf
     * @param room Raumbild mit den Requisiten
     */
    void update(GameRun run, double dt, RoomArt room) {
        actorSources.emitDashGhost(run, dt);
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
        emitLeak(run, dt, r);
        actorSources.emitFromPlayer(p, dt, r);
        for (var e : run.enemies()) {
            if (!e.alive()) continue;
            double ex = e.x() * PIXELS_PER_UNIT, ey = e.centerY() * PIXELS_PER_UNIT;
            actorSources.emitFromEnemyStatus(e, ex, ey, dt, r);
            actorSources.emitFromEnemyKind(e, ex, ey, dt, r);
        }
        for (var h : run.hazards()) emitFromHazard(h, dt, r);
        emitFromSteamProps(room, dt, r);
    }

    /**
     * Druckleck: Wasserstrahl an jeder Dampfgefahr und Tropfen von der Decke, nur im Raumzustand
     * LEAK. Zieht je Dampfgefahr einen Zug für die Ratenprüfung, dann die Züge in {@link
     * Effects#burst}; für die Tropfen einen Zug für die Ratenprüfung, dann die Lage in den
     * Argumenten (waagrecht, dann senkrecht) und die Züge in {@link Effects#burst}.
     *
     * @param run laufender Tauchgang
     * @param dt reale Sekunden seit dem letzten Aufruf
     * @param r Effektzufall
     */
    private void emitLeak(GameRun run, double dt, Random r) {
        if (run.room().condition() == RoomCondition.LEAK)
            for (var h : run.hazards())
                if (h.kind() == Hazard.Kind.STEAM && r.nextDouble() < dt * LEAK_SPRAY_PER_SECOND)
                    fx.burst(
                            Effects.Kind.GOO,
                            h.x() * PIXELS_PER_UNIT + LEAK_SPRAY_OFFSET_PX,
                            RoomArt.FLOOR - 1,
                            LEAK_SPRAY_COUNT,
                            LEAK_SPRAY_SPEED,
                            -Math.PI / 2,
                            LEAK_SPRAY_SPREAD,
                            LEAK_SPRAY_WATER);
        if (run.room().condition() == RoomCondition.LEAK
                && r.nextDouble() < dt * LEAK_DRIP_PER_SECOND)
            fx.burst(
                    Effects.Kind.GOO,
                    camera.left() + r.nextInt(WIDTH_PX),
                    LEAK_DRIP_TOP_PX + r.nextInt(LEAK_DRIP_HEIGHT_RANGE_PX),
                    1,
                    LEAK_DRIP_SPEED,
                    Math.PI / 2,
                    LEAK_DRIP_SPREAD,
                    LEAK_DRIP_WATER);
    }

    /**
     * Partikel einer Gefahr: Dampf, Flammen oder Säureblasen. Eine Dampfgefahr in der Warnphase
     * zieht zuerst einen Zug für den Warnstoss (Wahrscheinlichkeit {@value
     * #STEAM_WARNING_PUFF_CHANCE} je Aufruf), eine aktive nicht; danach zieht jede Art einen Zug
     * für die Ratenprüfung, dann die Lage in den Argumenten und die Züge in {@link Effects#burst}.
     *
     * @param h Gefahr
     * @param dt reale Sekunden seit dem letzten Aufruf
     * @param r Effektzufall
     */
    private void emitFromHazard(Hazard h, double dt, Random r) {
        double hx = h.x() * PIXELS_PER_UNIT;
        if (h.kind() == Hazard.Kind.STEAM
                && (h.active() || h.warning() && r.nextDouble() < STEAM_WARNING_PUFF_CHANCE)
                && r.nextDouble()
                        < dt * (h.active() ? STEAM_ACTIVE_PER_SECOND : STEAM_WARNING_PER_SECOND))
            fx.burst(
                    Effects.Kind.STEAM,
                    hx + r.nextInt(STEAM_RANGE_PX) - STEAM_HALF_RANGE_PX,
                    RoomArt.FLOOR - STEAM_FLOOR_OFFSET_PX,
                    1,
                    h.active() ? STEAM_ACTIVE_SPEED : STEAM_WARNING_SPEED,
                    -Math.PI / 2,
                    STEAM_SPREAD,
                    STEAM_COLOR);
        if (h.kind() == Hazard.Kind.FIRE && r.nextDouble() < dt * FIRE_PER_SECOND)
            fx.burst(
                    Effects.Kind.FLAME,
                    hx
                            + r.nextInt(
                                    (int) Math.max(FIRE_MIN_RANGE_PX, h.width() * PIXELS_PER_UNIT))
                            - h.width() * PIXELS_PER_UNIT / 2,
                    RoomArt.FLOOR - 1,
                    1,
                    FIRE_FLAME_SPEED,
                    -Math.PI / 2,
                    FIRE_FLAME_SPREAD,
                    Pal.RUST_6);
        if (h.kind() == Hazard.Kind.ACID && r.nextDouble() < dt * ACID_PER_SECOND)
            fx.burst(
                    Effects.Kind.BUBBLE,
                    hx + r.nextInt(ACID_RANGE_PX) - ACID_HALF_RANGE_PX,
                    RoomArt.FLOOR - 1,
                    1,
                    ACID_BUBBLE_SPEED,
                    -Math.PI / 2,
                    ACID_BUBBLE_SPREAD,
                    Pal.GREEN_4);
    }

    /**
     * Dampf der Dampf-Requisiten des Raumbilds. Zieht je Dampf-Requisite einen Zug für die
     * Ratenprüfung, dann die Züge in {@link Effects#burst}.
     *
     * @param room Raumbild mit den Requisiten
     * @param dt reale Sekunden seit dem letzten Aufruf
     * @param r Effektzufall
     */
    private void emitFromSteamProps(RoomArt room, double dt, Random r) {
        for (var prop : room.props())
            if (prop.kind() == RoomArt.PropKind.STEAM
                    && r.nextDouble() < dt * PROP_STEAM_PER_SECOND)
                fx.burst(
                        Effects.Kind.STEAM,
                        prop.x() + PROP_STEAM_OFFSET_PX,
                        prop.y(),
                        1,
                        PROP_STEAM_SPEED,
                        -Math.PI / 2,
                        PROP_STEAM_SPREAD,
                        PROP_STEAM_COLOR);
    }
}
