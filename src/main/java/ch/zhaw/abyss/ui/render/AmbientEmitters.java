package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;
import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Hazard;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.ui.art.RoomArt;

import java.util.Random;

/**
 * Lässt die Dauerquellen der Welt Partikel ausstossen: Anlagen, Druckleck, Figur, Gegner, Gefahren
 * und Dampf-Requisiten, dazu die Nachbilder beim Ausweichen. Zieht Zufall aus dem Effektzufall und,
 * über die Anlagen, aus dem Zufall von {@link FixturePainters}.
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
    private final FixturePainters machines;
    private final Camera camera;
    private final ActorEmitters actorSources;
    private final HazardEmitters hazardSources;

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
            FixturePainters machines,
            Camera camera,
            ActorPainter actors,
            ScreenFeel feel) {
        this.fx = fx;
        this.machines = machines;
        this.camera = camera;
        this.actorSources = new ActorEmitters(fx, actors, feel);
        this.hazardSources = new HazardEmitters(fx);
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
     * <p>Zieht Zufall: die Anlagen zuerst aus dem Zufall von {@link FixturePainters}, danach jede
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
        var p = run.view().player();
        emitLeak(run, dt, r);
        actorSources.emitFromPlayer(p, dt, r);
        for (var e : run.view().enemies()) {
            if (!e.alive()) continue;
            double ex = e.x() * PIXELS_PER_UNIT, ey = e.centerY() * PIXELS_PER_UNIT;
            actorSources.emitFromEnemyStatus(e, ex, ey, dt, r);
            actorSources.emitFromEnemyKind(e, ex, ey, dt, r);
        }
        for (var h : run.view().hazards()) hazardSources.emitFromHazard(h, dt, r);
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
        if (run.view().room().condition() == RoomCondition.LEAK)
            for (var h : run.view().hazards())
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
        if (run.view().room().condition() == RoomCondition.LEAK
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
