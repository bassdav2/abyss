package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

/**
 * Lässt abgeschossene Gegner ausserhalb des Schwarms zerfliessen oder zerbersten.
 *
 * <p>Nicht zuständig für Wackeln, Trefferpause und Meldung; die löst {@link KillFeedback} aus.
 */
final class EnemyRemains {
    /**
     * Farbe des Rauchs zerstörter Maschinen; derselbe Wert wie der Lüftungsrauch in {@link
     * RoomFeedback}.
     */
    private static final int SMOKE_COLOR = 0xFF3A3434;

    /** Explosionsradius beim Abschuss eines Elitegegners in Pixeln. */
    private static final int ELITE_EXPLOSION_RADIUS_PX = 18;

    /** Explosionsradius beim Abschuss eines gewöhnlichen Gegners in Pixeln. */
    private static final int ENEMY_EXPLOSION_RADIUS_PX = 9;

    /** Schleimtropfen eines zerfliessenden organischen Gegners. */
    private static final int ORGANIC_GOO_COUNT = 22;

    /** Grundtempo des Schleims organischer Gegner in Pixeln je Sekunde. */
    private static final int ORGANIC_GOO_SPEED_PX_PER_SECOND = 150;

    /** Streuung des Schleims organischer Gegner in Bogenmass. */
    private static final double ORGANIC_GOO_SPREAD_RADIANS = 2.6;

    /** Blasen eines zerfliessenden organischen Gegners. */
    private static final int ORGANIC_BUBBLE_COUNT = 14;

    /** Grundtempo der Blasen organischer Gegner in Pixeln je Sekunde. */
    private static final int ORGANIC_BUBBLE_SPEED_PX_PER_SECOND = 50;

    /** Streuung der Blasen organischer Gegner in Bogenmass. */
    private static final int ORGANIC_BUBBLE_SPREAD_RADIANS = 2;

    /** Stahltrümmer eines zerberstenden Gegners. */
    private static final int WRECK_STEEL_DEBRIS_COUNT = 16;

    /** Grundtempo der Stahltrümmer in Pixeln je Sekunde. */
    private static final int WRECK_STEEL_DEBRIS_SPEED_PX_PER_SECOND = 170;

    /** Streuung der Stahl- und Rosttrümmer eines zerberstenden Gegners in Bogenmass. */
    private static final double WRECK_DEBRIS_SPREAD_RADIANS = 2.6;

    /** Rosttrümmer eines zerberstenden Gegners. */
    private static final int WRECK_RUST_DEBRIS_COUNT = 8;

    /** Grundtempo der Rosttrümmer in Pixeln je Sekunde. */
    private static final int WRECK_RUST_DEBRIS_SPEED_PX_PER_SECOND = 150;

    /** Rauchwolken eines zerberstenden Gegners. */
    private static final int WRECK_SMOKE_COUNT = 8;

    /** Grundtempo des Rauchs eines zerberstenden Gegners in Pixeln je Sekunde. */
    private static final int WRECK_SMOKE_SPEED_PX_PER_SECOND = 30;

    /** Streuung des Rauchs eines zerberstenden Gegners in Bogenmass. */
    private static final int WRECK_SMOKE_SPREAD_RADIANS = 2;

    private final Effects fx;

    /**
     * Legt die Überreste mit den Effekten an, in die sie streuen.
     *
     * @param fx Effekte der Pixelwelt
     */
    EnemyRemains(Effects fx) {
        this.fx = fx;
    }

    /**
     * Lässt einen Gegner ausserhalb des Schwarms zerfliessen (organische Arten) oder mit Trümmern,
     * Rauch und Explosion zerbersten; ein Elitegegner explodiert grösser.
     *
     * @param context Ereignis mit Lage in Pixeln der Pixelwelt; seine Art unterscheidet Elite und
     *     gewöhnlichen Gegner
     * @param kind Art des abgeschossenen Gegners
     */
    void scatterRemains(EventContext context, EnemyKind kind) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        boolean organic =
                kind == EnemyKind.JELLY
                        || kind == EnemyKind.EEL
                        || kind == EnemyKind.BROOD
                        || kind == EnemyKind.HIVE
                        || kind == EnemyKind.EMPRESS;
        if (organic) dissolve(x, y, kind);
        else shatter(e, x, y);
    }

    /**
     * Lässt einen organischen Gegner in Schleim und Blasen zerfliessen; die Qualle schleimt
     * violett.
     */
    private void dissolve(double x, double y, EnemyKind kind) {
        fx.burst(
                Effects.Kind.GOO,
                x,
                y,
                ORGANIC_GOO_COUNT,
                ORGANIC_GOO_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                ORGANIC_GOO_SPREAD_RADIANS,
                kind == EnemyKind.JELLY ? Pal.VIOLET_4 : Pal.TEAL_4);
        fx.burst(
                Effects.Kind.BUBBLE,
                x,
                y,
                ORGANIC_BUBBLE_COUNT,
                ORGANIC_BUBBLE_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                ORGANIC_BUBBLE_SPREAD_RADIANS,
                Pal.TEAL_6);
    }

    /**
     * Lässt einen Gegner mit Trümmern, Rauch und Explosion zerbersten; ein Elitegegner explodiert
     * grösser.
     */
    private void shatter(GameEvent e, double x, double y) {
        fx.burst(
                Effects.Kind.DEBRIS,
                x,
                y,
                WRECK_STEEL_DEBRIS_COUNT,
                WRECK_STEEL_DEBRIS_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                WRECK_DEBRIS_SPREAD_RADIANS,
                Pal.STEEL_4);
        fx.burst(
                Effects.Kind.DEBRIS,
                x,
                y,
                WRECK_RUST_DEBRIS_COUNT,
                WRECK_RUST_DEBRIS_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                WRECK_DEBRIS_SPREAD_RADIANS,
                Pal.RUST_3);
        fx.burst(
                Effects.Kind.SMOKE,
                x,
                y,
                WRECK_SMOKE_COUNT,
                WRECK_SMOKE_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                WRECK_SMOKE_SPREAD_RADIANS,
                SMOKE_COLOR);
        fx.explosion(
                x,
                y,
                e.type() == GameEvent.Type.ELITE_DOWN
                        ? ELITE_EXPLOSION_RADIUS_PX
                        : ENEMY_EXPLOSION_RADIUS_PX,
                false);
    }
}
