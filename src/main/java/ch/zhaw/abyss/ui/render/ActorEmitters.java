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
 */
final class ActorEmitters {
    /** Abstand zweier Nachbilder beim Ausweichen in Sekunden. */
    private static final double GHOST_INTERVAL_SECONDS = .03;

    /** Lebensdauer eines Nachbilds beim Ausweichen in Sekunden. */
    private static final double GHOST_SECONDS = .25;

    /** Flammen je Sekunde der brennenden Figur. */
    private static final int PLAYER_BURN_PER_SECOND = 25;

    /** Flammen je Sekunde eines brennenden Gegners. */
    private static final int ENEMY_BURN_PER_SECOND = 18;

    /** Grundtempo der Brandflammen an Figur und Gegnern in Pixeln je Sekunde. */
    private static final int BURN_FLAME_SPEED = 20;

    /** Streuung der Brandflammen an Figur und Gegnern in Bogenmass. */
    private static final int BURN_FLAME_SPREAD = 1;

    /** Funken je Sekunde im Overdrive. */
    private static final int OVERDRIVE_SPARKS_PER_SECOND = 20;

    /** Grundtempo der Overdrive-Funken in Pixeln je Sekunde. */
    private static final int OVERDRIVE_SPARK_SPEED = 60;

    /**
     * Bereich der zufälligen Funkenrichtung in Bogenmass, knapp ein Vollkreis; aus {@link
     * Effects#FULL_SPREAD_RADIANS}.
     */
    private static final double SPARK_ANGLE_RANGE_RADIANS = Effects.FULL_SPREAD_RADIANS;

    /** Streuung der Overdrive-Funken in Bogenmass. */
    private static final int OVERDRIVE_SPARK_SPREAD = 1;

    /** Glutpartikel je Sekunde eines Elitegegners. */
    private static final int ELITE_EMBER_PER_SECOND = 8;

    /** Grundtempo der Elite-Glut in Pixeln je Sekunde. */
    private static final int ELITE_EMBER_SPEED = 20;

    /** Streuung der Elite-Glut in Bogenmass. */
    private static final int ELITE_EMBER_SPREAD = 2;

    /** Blasen je Sekunde eines versteckten Aals. */
    private static final int EEL_BUBBLE_PER_SECOND = 6;

    /** Grundtempo der Aalblasen in Pixeln je Sekunde. */
    private static final int EEL_BUBBLE_SPEED = 20;

    /** Streuung der Aalblasen in Bogenmass. */
    private static final int EEL_BUBBLE_SPREAD = 1;

    /** Waagrechter Abstand der Schweissdüse zur Gegnermitte in Pixeln, in Blickrichtung. */
    private static final int WELDER_NOZZLE_OFFSET_PX = 13;

    /** Flammenstösse des Schweissers je Bild, ohne Ratenprüfung. */
    private static final int WELDER_FLAME_BURST_COUNT = 3;

    /** Höhe der Schweissdüse über dem Fuss des Gegners in Pixeln. */
    private static final int WELDER_NOZZLE_HEIGHT_PX = 18;

    /** Grundtempo der Schweissflamme in Pixeln je Sekunde. */
    private static final int WELDER_FLAME_SPEED = 220;

    /** Streuung der Schweissflamme in Bogenmass. */
    private static final double WELDER_FLAME_SPREAD = .35;

    /** Lebensanteil, unter dem ein Wächter raucht (0 bis 1). */
    private static final double BOSS_SMOKE_HEALTH_SHARE = .5;

    /** Rauchwolken je Sekunde eines beschädigten Wächters. */
    private static final int BOSS_SMOKE_PER_SECOND = 6;

    /** Breite des Rauchbereichs in Pixeln (Grenze des Zufallszugs). */
    private static final int BOSS_SMOKE_RANGE_PX = 20;

    /** Halbe Breite des Rauchbereichs in Pixeln; zentriert den Zufallszug. */
    private static final int BOSS_SMOKE_HALF_RANGE_PX = 10;

    /** Grundtempo des Rauchs in Pixeln je Sekunde. */
    private static final int BOSS_SMOKE_SPEED = 15;

    /** Streuung des Rauchs in Bogenmass. */
    private static final int BOSS_SMOKE_SPREAD = 1;

    /** Farbe des Rauchs beschädigter Wächter. */
    private static final int BOSS_SMOKE_COLOR = 0xFF2A2828;

    private final Effects fx;
    private final ActorPainter actors;
    private final ScreenFeel feel;

    /**
     * Legt die Quellen der Akteure an.
     *
     * @param fx Effekte, in die Partikel und Nachbilder gehen
     * @param actors Akteurzeichner; liefert das Bild der Figur für die Nachbilder
     * @param feel Bildwirkungen mit dem Takt der Nachbilder ({@code dashGhost}); das Feld bleibt in
     *     {@link ScreenFeel}, weil das Ereignis DASH es zurücksetzt
     */
    ActorEmitters(Effects fx, ActorPainter actors, ScreenFeel feel) {
        this.fx = fx;
        this.actors = actors;
        this.feel = feel;
    }

    /**
     * Legt beim Ausweichen alle {@value #GHOST_INTERVAL_SECONDS} Sekunden ein Nachbild der Figur
     * an. Der Takt zählt nur, solange die Figur ausweicht. Zieht keinen Zufall.
     *
     * @param run laufender Tauchgang
     * @param dt reale Sekunden seit dem letzten Aufruf
     */
    void emitDashGhost(GameRun run, double dt) {
        var p = run.view().player();
        if (p.moves().dashTime() > 0) {
            feel.dashGhost -= dt;
            if (feel.dashGhost <= 0) {
                feel.dashGhost = GHOST_INTERVAL_SECONDS;
                fx.ghost(
                        actors.playerSprite(run),
                        (int) Math.round(p.x() * PIXELS_PER_UNIT),
                        (int) Math.round(p.y() * PIXELS_PER_UNIT),
                        p.facing() < 0,
                        Pal.TEAL_5,
                        GHOST_SECONDS);
            }
        }
    }

    /**
     * Flammen der brennenden Figur und Funken im Overdrive. Zieht je aktiver Quelle zuerst einen
     * Zug für die Ratenprüfung, dann die Züge in den Argumenten (Funkenwinkel) und in {@link
     * Effects#burst}.
     *
     * @param p Spielfigur
     * @param dt reale Sekunden seit dem letzten Aufruf
     * @param r Effektzufall
     */
    void emitFromPlayer(Player p, double dt, Random r) {
        if (p.statuses().active(Status.BURN) && r.nextDouble() < dt * PLAYER_BURN_PER_SECOND)
            fx.burst(
                    Effects.Kind.FLAME,
                    p.x() * PIXELS_PER_UNIT,
                    p.centerY() * PIXELS_PER_UNIT,
                    1,
                    BURN_FLAME_SPEED,
                    -Math.PI / 2,
                    BURN_FLAME_SPREAD,
                    Pal.RUST_6);
        if (p.abilities().overdriveTime() > 0 && r.nextDouble() < dt * OVERDRIVE_SPARKS_PER_SECOND)
            fx.burst(
                    Effects.Kind.SPARK,
                    p.x() * PIXELS_PER_UNIT,
                    p.centerY() * PIXELS_PER_UNIT,
                    1,
                    OVERDRIVE_SPARK_SPEED,
                    r.nextDouble() * SPARK_ANGLE_RANGE_RADIANS,
                    OVERDRIVE_SPARK_SPREAD,
                    Pal.RUST_6);
    }

    /**
     * Flammen eines brennenden Gegners und Glut eines Elite-Gegners. Zieht je aktiver Quelle zuerst
     * einen Zug für die Ratenprüfung, dann die Züge in {@link Effects#burst}.
     *
     * @param e lebender Gegner
     * @param ex waagrechte Weltlage der Gegnermitte in Pixeln, ohne Kamera
     * @param ey senkrechte Weltlage der Gegnermitte in Pixeln, ohne Kamera
     * @param dt reale Sekunden seit dem letzten Aufruf
     * @param r Effektzufall
     */
    void emitFromEnemyStatus(Enemy e, double ex, double ey, double dt, Random r) {
        if (e.statuses().active(Status.BURN) && r.nextDouble() < dt * ENEMY_BURN_PER_SECOND)
            fx.burst(
                    Effects.Kind.FLAME,
                    ex,
                    ey,
                    1,
                    BURN_FLAME_SPEED,
                    -Math.PI / 2,
                    BURN_FLAME_SPREAD,
                    Pal.RUST_6);
        if (e.affix().elite() && r.nextDouble() < dt * ELITE_EMBER_PER_SECOND)
            fx.burst(
                    Effects.Kind.EMBER,
                    ex,
                    ey,
                    1,
                    ELITE_EMBER_SPEED,
                    -Math.PI / 2,
                    ELITE_EMBER_SPREAD,
                    EnemyPainter.affixColor(e));
    }

    /**
     * Partikel je Gegnerart: Blasen des versteckten Aals, Flamme des Schweissers beim Zuschlagen
     * und Rauch beschädigter Wächter. Aal und Wächter ziehen zuerst einen Zug für die Ratenprüfung,
     * dann die Lage in den Argumenten und die Züge in {@link Effects#burst}. Der Schweisser zieht
     * keine Rate, ruft aber je Aufruf {@value #WELDER_FLAME_BURST_COUNT} Mal {@link Effects#burst},
     * das selbst zieht.
     *
     * @param e lebender Gegner
     * @param ex waagrechte Weltlage der Gegnermitte in Pixeln, ohne Kamera
     * @param ey senkrechte Weltlage der Gegnermitte in Pixeln, ohne Kamera; der Aal und der
     *     Schweisser benutzen eigene Höhen
     * @param dt reale Sekunden seit dem letzten Aufruf
     * @param r Effektzufall
     */
    void emitFromEnemyKind(Enemy e, double ex, double ey, double dt, Random r) {
        if (e.kind() == EnemyKind.EEL
                && e.state() == Enemy.State.HIDDEN
                && r.nextDouble() < dt * EEL_BUBBLE_PER_SECOND)
            fx.burst(
                    Effects.Kind.BUBBLE,
                    ex,
                    RoomArt.FLOOR - 1,
                    1,
                    EEL_BUBBLE_SPEED,
                    -Math.PI / 2,
                    EEL_BUBBLE_SPREAD,
                    Pal.TEAL_6);
        if (e.kind() == EnemyKind.WELDER && e.state() == Enemy.State.STRIKE) {
            double nozzle = ex + e.facing() * WELDER_NOZZLE_OFFSET_PX;
            for (int i = 0; i < WELDER_FLAME_BURST_COUNT; i++)
                fx.burst(
                        Effects.Kind.FLAME,
                        nozzle,
                        e.y() * PIXELS_PER_UNIT - WELDER_NOZZLE_HEIGHT_PX,
                        1,
                        WELDER_FLAME_SPEED,
                        e.facing() > 0 ? 0 : Math.PI,
                        WELDER_FLAME_SPREAD,
                        Pal.RUST_6);
        }
        if (e.kind().boss()
                && e.healthRatio() < BOSS_SMOKE_HEALTH_SHARE
                && r.nextDouble() < dt * BOSS_SMOKE_PER_SECOND)
            fx.burst(
                    Effects.Kind.SMOKE,
                    ex + r.nextInt(BOSS_SMOKE_RANGE_PX) - BOSS_SMOKE_HALF_RANGE_PX,
                    e.y() * PIXELS_PER_UNIT - e.height() * PIXELS_PER_UNIT,
                    1,
                    BOSS_SMOKE_SPEED,
                    -Math.PI / 2,
                    BOSS_SMOKE_SPREAD,
                    BOSS_SMOKE_COLOR);
    }
}
