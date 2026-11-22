package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/** Rückmeldung auf Beute und Handel: Ausrüstung, Heilung, Kauf, Fluch, Vorräte, Kisten, Kerne. */
final class LootFeedback {
    private final Effects fx;
    private final HudRenderer hud;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param hud Anzeige für Meldungen und Banner
     */
    LootFeedback(Effects fx, HudRenderer hud) {
        this.fx = fx;
        this.hud = hud;
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.UPGRADE, this::equip);
        reactions.put(GameEvent.Type.WEAPON, this::equip);
        reactions.put(GameEvent.Type.HEAL, this::heal);
        reactions.put(GameEvent.Type.PURCHASE, this::purchase);
        reactions.put(GameEvent.Type.CURSE, this::curse);
        reactions.put(GameEvent.Type.SUPPLY, this::supply);
        reactions.put(GameEvent.Type.CRATE_BREAK, this::crateBreak);
        reactions.put(GameEvent.Type.PICKUP, this::pickup);
        reactions.put(GameEvent.Type.CORE, this::coreCollected);
    }

    private void equip(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        fx.burst(Effects.Kind.STAR, px, py, 18, 70, 0, 6.3, Pal.RUST_6);
        fx.ring(px, py, 4, 26, .5, Pal.RUST_6);
        hud.toast(
                e.text() + (e.type() == GameEvent.Type.WEAPON ? " ausgerüstet" : " installiert"),
                Pal.RUST_6);
    }

    private void heal(EventContext context) {
        double px = context.playerX(), py = context.playerY();
        fx.burst(Effects.Kind.PLUS, px, py, 12, 40, -Math.PI / 2, 2, Pal.GREEN_4);
        hud.toast("Reserven aufgefüllt", Pal.GREEN_4);
    }

    private void purchase(EventContext context) {
        fx.burst(
                Effects.Kind.STAR,
                context.playerX(),
                context.playerY(),
                10,
                50,
                -Math.PI / 2,
                2,
                Pal.RUST_6);
    }

    private void curse(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        fx.burst(Effects.Kind.SMOKE, px, py, 16, 40, -Math.PI / 2, 3, Pal.VIOLET_2);
        fx.burst(Effects.Kind.STAR, px, py, 10, 60, 0, 6.3, Pal.VIOLET_4);
        hud.toast("FLUCH ANGENOMMEN · " + e.text(), Pal.VIOLET_4);
    }

    private void supply(EventContext context) {
        hud.toast(context.event().text(), Pal.GREEN_4);
    }

    private void crateBreak(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.DEBRIS, x, y, 10, 120, -Math.PI / 2, 2.4, Pal.RUST_3);
        fx.burst(Effects.Kind.DUST, x, y, 6, 50, -Math.PI / 2, 2, Pal.STEEL_6);
    }

    private void pickup(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        int color =
                switch (e.text()) {
                    case "HEALTH" -> Pal.GREEN_4;
                    case "ENERGY" -> Pal.TEAL_5;
                    default -> Pal.RUST_6;
                };
        fx.burst(Effects.Kind.STAR, x, y, 2, 30, -Math.PI / 2, 2, color);
        hud.pickup(e.text(), e.amount());
    }

    private void coreCollected(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.STAR, x, y, 10, 60, 0, 6.3, Pal.TEAL_5);
        hud.toast("+" + Math.round(e.amount()) + " KERN", Pal.TEAL_5);
    }
}
