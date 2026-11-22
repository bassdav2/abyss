package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

/** Lässt abgeschossene Gegner ausserhalb des Schwarms zerfliessen oder zerbersten. */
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
                22,
                150,
                -Math.PI / 2,
                2.6,
                kind == EnemyKind.JELLY ? Pal.VIOLET_4 : Pal.TEAL_4);
        fx.burst(Effects.Kind.BUBBLE, x, y, 14, 50, -Math.PI / 2, 2, Pal.TEAL_6);
    }

    /**
     * Lässt einen Gegner mit Trümmern, Rauch und Explosion zerbersten; ein Elitegegner explodiert
     * grösser.
     */
    private void shatter(GameEvent e, double x, double y) {
        fx.burst(Effects.Kind.DEBRIS, x, y, 16, 170, -Math.PI / 2, 2.6, Pal.STEEL_4);
        fx.burst(Effects.Kind.DEBRIS, x, y, 8, 150, -Math.PI / 2, 2.6, Pal.RUST_3);
        fx.burst(Effects.Kind.SMOKE, x, y, 8, 30, -Math.PI / 2, 2, SMOKE_COLOR);
        fx.explosion(
                x,
                y,
                e.type() == GameEvent.Type.ELITE_DOWN
                        ? ELITE_EXPLOSION_RADIUS_PX
                        : ENEMY_EXPLOSION_RADIUS_PX,
                false);
    }
}
