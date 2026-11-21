package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.Status;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;

import java.util.Random;

/**
 * Lässt Figur und Gegner Partikel ausstossen: Brand, Overdrive, Elite-Glut, Blasen des versteckten
 * Aals, Flamme des Schweissers und Rauch beschädigter Wächter, dazu die Nachbilder beim Ausweichen.
 * Die Reihenfolge der Quellen bestimmt {@link AmbientEmitters}.
 *
 * <p>Muster: Pure Fabrication (aus {@link AmbientEmitters} gelöst).
 */
final class ActorEmitters {
    private final Effects fx;
    private final ActorPainter actors;
    private final ScreenFeel feel;

    ActorEmitters(Effects fx, ActorPainter actors, ScreenFeel feel) {
        this.fx = fx;
        this.actors = actors;
        this.feel = feel;
    }

    void emitDashGhost(GameRun run, double dt) {
        var p = run.player();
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
    }

    void emitFromPlayer(Player p, double dt, Random r) {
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
    }

    void emitFromEnemyStatus(Enemy e, double ex, double ey, double dt, Random r) {
        if (e.statuses().active(Status.BURN) && r.nextDouble() < dt * 18)
            fx.burst(Effects.Kind.FLAME, ex, ey, 1, 20, -Math.PI / 2, 1, Pal.RUST_6);
        if (e.affix().elite() && r.nextDouble() < dt * 8)
            fx.burst(
                    Effects.Kind.EMBER, ex, ey, 1, 20, -Math.PI / 2, 2, ActorPainter.affixColor(e));
    }

    void emitFromEnemyKind(Enemy e, double ex, double ey, double dt, Random r) {
        if (e.kind() == EnemyKind.EEL && e.state() == Enemy.State.HIDDEN && r.nextDouble() < dt * 6)
            fx.burst(
                    Effects.Kind.BUBBLE, ex, RoomArt.FLOOR - 1, 1, 20, -Math.PI / 2, 1, Pal.TEAL_6);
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
}
