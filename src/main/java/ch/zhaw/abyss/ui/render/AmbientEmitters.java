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
    private final Effects fx;
    private final MachinePainter machines;
    private final Camera camera;
    private final ActorEmitters actorSources;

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

    private void emitLeak(GameRun run, double dt, Random r) {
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
                    camera.left() + r.nextInt(WIDTH_PX),
                    26 + r.nextInt(12),
                    1,
                    8,
                    Math.PI / 2,
                    .2,
                    0xFF7FB8D8);
    }

    private void emitFromHazard(Hazard h, double dt, Random r) {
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

    private void emitFromSteamProps(RoomArt room, double dt, Random r) {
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
}
