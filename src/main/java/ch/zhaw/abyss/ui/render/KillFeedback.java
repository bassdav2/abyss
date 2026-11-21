package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Abschüsse: Trümmer, Schleim, Explosionen, Wackeln und Meldungen für Gegner, Elite
 * und Wächter; Schwarmabschüsse bleiben im Effektbudget pro Bild ({@link EffectBudget}).
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class KillFeedback {
    private final Effects fx;
    private final Camera camera;
    private final HudRenderer hud;
    private final ScreenFeel feel;
    private final EffectBudget budget;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param camera Kamera für das Wackeln
     * @param hud Anzeige für Meldungen und Banner
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     * @param budget gemeinsames Effektbudget pro Bild
     */
    KillFeedback(Effects fx, Camera camera, HudRenderer hud, ScreenFeel feel, EffectBudget budget) {
        this.fx = fx;
        this.camera = camera;
        this.hud = hud;
        this.feel = feel;
        this.budget = budget;
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.ENEMY_DOWN, this::enemyDown);
        reactions.put(GameEvent.Type.ELITE_DOWN, this::enemyDown);
        reactions.put(GameEvent.Type.BOSS_DOWN, this::bossDown);
    }

    private void enemyDown(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double shake = context.shake();
        var down = kind(e.amount());
        if (down.swarm() || down == EnemyKind.EGG) {
            swarmDown(context, down);
            return;
        }
        var kind = down;
        boolean organic =
                kind == EnemyKind.JELLY
                        || kind == EnemyKind.EEL
                        || kind == EnemyKind.BROOD
                        || kind == EnemyKind.HIVE
                        || kind == EnemyKind.EMPRESS;
        if (organic) {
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
        } else {
            fx.burst(Effects.Kind.DEBRIS, x, y, 16, 170, -Math.PI / 2, 2.6, Pal.STEEL_4);
            fx.burst(Effects.Kind.DEBRIS, x, y, 8, 150, -Math.PI / 2, 2.6, Pal.RUST_3);
            fx.burst(Effects.Kind.SMOKE, x, y, 8, 30, -Math.PI / 2, 2, 0xFF3A3434);
            fx.explosion(x, y, e.type() == GameEvent.Type.ELITE_DOWN ? 18 : 9, false);
        }
        camera.shake((e.type() == GameEvent.Type.ELITE_DOWN ? .3 : .12) * shake);
        feel.hitStop = Math.max(feel.hitStop, .05);
        if (e.type() == GameEvent.Type.ELITE_DOWN)
            hud.toast("ELITE ZERSTÖRT · +1 KERN", Pal.TEAL_5);
    }

    /** Schwarmgegner und Eier zerplatzen klein; ab dem Budget je Bild gar nicht mehr. */
    private void swarmDown(EventContext context, EnemyKind down) {
        double x = context.x(), y = context.y();
        double shake = context.shake();
        // Schwarmgegner zerplatzen klein, damit hundert Abschüsse lesbar bleiben
        if (budget.countSwarmDown() > 40) return;
        int color =
                switch (down) {
                    case GLOWFISH -> Pal.VIOLET_4;
                    case PRISM -> Pal.prism(feel.time + x * .02);
                    case SPITTER -> Pal.GREEN_4;
                    case LANCER -> Pal.TEAL_5;
                    case CRAB -> Pal.STEEL_5;
                    case FUSE -> Pal.RUST_6;
                    default -> Pal.RUST_4;
                };
        fx.burst(
                Effects.Kind.DEBRIS,
                x,
                y,
                budget.swarmDowns() <= 12 ? 6 : 3,
                120,
                -Math.PI / 2,
                2.6,
                color);
        if (budget.swarmDowns() <= 6) fx.explosion(x, y, 5, false);
        if (budget.swarmDowns() <= 3) camera.shake(.04 * shake);
    }

    private void bossDown(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        var r = context.random();
        for (int i = 0; i < 6; i++)
            fx.explosion(x + r.nextInt(50) - 25, y + r.nextInt(40) - 20, 14 + r.nextInt(16), false);
        if ((int) e.amount() == EnemyKind.EMPRESS.ordinal())
            for (int i = 0; i < 12; i++)
                fx.ring(x, y, 3, 40 + i * 18, .6 + i * .08, Pal.prism(i / 12.0));
        fx.burst(Effects.Kind.DEBRIS, x, y, 40, 220, -Math.PI / 2, 3, Pal.STEEL_4);
        camera.shake(1.0 * context.shake());
        feel.slowMotion = 1.4;
        feel.flash = .8;
        feel.flashColor = Pal.WHITE;
        hud.banner(e.text().toUpperCase(), "BEZWUNGEN", Pal.RUST_6, 3);
    }

    private static EnemyKind kind(double ordinal) {
        var kinds = EnemyKind.values();
        return kinds[(int) Math.max(0, Math.min(kinds.length - 1, ordinal))];
    }
}
