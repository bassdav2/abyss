package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Treffer: Funken, Schadenszahlen, Trefferpausen und Kamerawackeln bei Treffern,
 * kritischen Treffern, Treffern an der Figur sowie Schild- und Blocktreffern; hält sich an das
 * gemeinsame Effektbudget pro Bild ({@link EffectBudget}).
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class HitFeedback {
    private static final double PX = WorldUnits.PIXELS_PER_UNIT;
    private final Effects fx;
    private final Camera camera;
    private final ScreenFeel feel;
    private final EffectBudget budget;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param camera Kamera für das Wackeln
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     * @param budget gemeinsames Effektbudget pro Bild
     */
    HitFeedback(Effects fx, Camera camera, ScreenFeel feel, EffectBudget budget) {
        this.fx = fx;
        this.camera = camera;
        this.feel = feel;
        this.budget = budget;
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.HIT, this::hit);
        reactions.put(GameEvent.Type.CRIT, this::crit);
        reactions.put(GameEvent.Type.PLAYER_HIT, this::playerHit);
        reactions.put(GameEvent.Type.SHIELD_HIT, this::block);
        reactions.put(GameEvent.Type.BLOCK, this::block);
    }

    private void hit(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        var r = context.random();
        boolean burn = "BURN".equals(e.text());
        budget.countHit();
        if (!burn && budget.hits() <= 24) {
            fx.burst(
                    Effects.Kind.SPARK,
                    x,
                    y,
                    budget.hits() <= 8 ? 6 : 2,
                    110,
                    direction(context.run(), x),
                    1.6,
                    Pal.RUST_7);
            if (budget.hits() <= 2) {
                feel.hitStop = Math.max(feel.hitStop, .035);
                camera.shake(.06 * context.shake());
            }
        }
        // In riesigen Schwärmen nur ein Teil der Zahlen, sonst wird das Bild unlesbar.
        if (context.settings().damageNumbers() && (e.amount() >= 1 || !burn) && budget.hits() <= 14)
            fx.text(
                    number(e.amount()),
                    x + r.nextInt(7) - 3,
                    y - 6,
                    .6,
                    burn ? Pal.RUST_5 : Pal.BONE,
                    1);
    }

    private void crit(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        int tier = e.text().contains("#") ? e.text().charAt(e.text().length() - 1) - '0' : 1;
        int color =
                tier >= 3
                        ? Pal.prism(feel.time * 2 + x * .01)
                        : tier == 2 ? Pal.VIOLET_4 : Pal.RUST_6;
        if (budget.countHit() <= 30) {
            fx.burst(
                    Effects.Kind.SPARK,
                    x,
                    y,
                    12,
                    170,
                    direction(context.run(), x),
                    1.9,
                    Pal.RUST_7);
            fx.burst(Effects.Kind.STAR, x, y, 3 * tier, 40, -Math.PI / 2, 2, color);
            fx.flash(x, y, 40 + 14 * tier, color, .8, .12);
        }
        if (budget.hits() <= 6) {
            feel.hitStop = Math.max(feel.hitStop, .07);
            camera.shake(.14 * context.shake());
        }
        if (context.settings().damageNumbers() && budget.hits() <= 20)
            fx.text(
                    number(e.amount()) + (tier >= 3 ? "!!!" : tier == 2 ? "!!" : "!"),
                    x,
                    y - 8,
                    .8,
                    color,
                    2);
    }

    private void playerHit(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SPARK, x, y, 10, 120, -Math.PI / 2, 3, Pal.RED_4);
        fx.burst(Effects.Kind.DEBRIS, x, y, 4, 90, -Math.PI / 2, 2, Pal.STEEL_4);
        camera.shake(.35 * context.shake());
        feel.aberration = .25;
        feel.flash = .18;
        feel.flashColor = Pal.RED_3;
        feel.hitStop = Math.max(feel.hitStop, .06);
        if (context.settings().damageNumbers())
            fx.text("-" + Math.round(e.amount()), x, y - 10, .8, Pal.RED_4, 1);
    }

    private void block(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        if (budget.countBlock() > 3) return;
        fx.burst(Effects.Kind.SPARK, x, y, 8, 100, -Math.PI / 2, 3, Pal.TEAL_5);
        fx.ring(x, y, 4, 16, .25, Pal.TEAL_5);
        if (e.type() == GameEvent.Type.BLOCK
                && budget.blocks() == 1
                && feel.time - budget.lastBlockLabelSeconds() > .35) {
            budget.rememberBlockLabel(feel.time);
            fx.text("GEBLOCKT", x, y - 12, .6, Pal.TEAL_5, 1);
        }
    }

    /** Kurze Schadenszahl: ab zehntausend mit K, ab einer Million mit M. */
    static String number(double amount) {
        long value = Math.round(amount);
        if (value >= 1_000_000) return String.format("%.1fM", value / 1e6);
        if (value >= 10_000) return (value / 1000) + "K";
        return Long.toString(value);
    }

    private double direction(GameRun run, double x) {
        return x >= run.player().x() * PX ? -.3 : Math.PI + .3;
    }
}
