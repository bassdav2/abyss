package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Beute und Handel: Sterne, Ringe, Trümmer und Meldungen bei Ausrüstung, Heilung,
 * Kauf, Fluch, Vorräten, Kistenbruch, Beute und Kernen.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class LootFeedback {
    /** Sterne beim Ausrüsten einer Waffe oder eines Upgrades. */
    private static final int EQUIP_STAR_COUNT = 18;

    /** Grundtempo der Sterne beim Ausrüsten in Pixeln je Sekunde. */
    private static final int EQUIP_STAR_SPEED_PX_PER_SECOND = 70;

    /**
     * Streuung in Bogenmass für Partikel in alle Richtungen, knapp ein Vollkreis; aus {@link
     * Effects#FULL_SPREAD_RADIANS}.
     */
    private static final double FULL_SPREAD_RADIANS = Effects.FULL_SPREAD_RADIANS;

    /** Startradius des Rings beim Ausrüsten in Pixeln. */
    private static final int EQUIP_RING_START_PX = 4;

    /** Endradius des Rings beim Ausrüsten in Pixeln. */
    private static final int EQUIP_RING_END_PX = 26;

    /** Dauer des Rings beim Ausrüsten in Sekunden. */
    private static final double EQUIP_RING_SECONDS = .5;

    /** Pluszeichen beim Auffüllen der Reserven. */
    private static final int HEAL_PLUS_COUNT = 12;

    /** Grundtempo der Pluszeichen in Pixeln je Sekunde. */
    private static final int HEAL_PLUS_SPEED_PX_PER_SECOND = 40;

    /** Streuung der Pluszeichen in Bogenmass. */
    private static final int HEAL_PLUS_SPREAD_RADIANS = 2;

    /** Sterne bei einem Kauf. */
    private static final int PURCHASE_STAR_COUNT = 10;

    /** Grundtempo der Sterne bei einem Kauf in Pixeln je Sekunde. */
    private static final int PURCHASE_STAR_SPEED_PX_PER_SECOND = 50;

    /** Streuung der Sterne bei einem Kauf in Bogenmass. */
    private static final int PURCHASE_STAR_SPREAD_RADIANS = 2;

    /** Rauchwolken beim Annehmen eines Fluchs. */
    private static final int CURSE_SMOKE_COUNT = 16;

    /** Grundtempo des Fluchrauchs in Pixeln je Sekunde. */
    private static final int CURSE_SMOKE_SPEED_PX_PER_SECOND = 40;

    /** Streuung des Fluchrauchs in Bogenmass. */
    private static final int CURSE_SMOKE_SPREAD_RADIANS = 3;

    /** Sterne beim Annehmen eines Fluchs. */
    private static final int CURSE_STAR_COUNT = 10;

    /** Grundtempo der Fluchsterne in Pixeln je Sekunde. */
    private static final int CURSE_STAR_SPEED_PX_PER_SECOND = 60;

    /** Trümmer einer zerbrochenen Kiste. */
    private static final int CRATE_DEBRIS_COUNT = 10;

    /** Grundtempo der Kistentrümmer in Pixeln je Sekunde. */
    private static final int CRATE_DEBRIS_SPEED_PX_PER_SECOND = 120;

    /** Streuung der Kistentrümmer in Bogenmass. */
    private static final double CRATE_DEBRIS_SPREAD_RADIANS = 2.4;

    /** Staubwolken einer zerbrochenen Kiste. */
    private static final int CRATE_DUST_COUNT = 6;

    /** Grundtempo des Kistenstaubs in Pixeln je Sekunde. */
    private static final int CRATE_DUST_SPEED_PX_PER_SECOND = 50;

    /** Streuung des Kistenstaubs in Bogenmass. */
    private static final int CRATE_DUST_SPREAD_RADIANS = 2;

    /** Grundtempo der Sterne beim Aufheben in Pixeln je Sekunde. */
    private static final int PICKUP_STAR_SPEED_PX_PER_SECOND = 30;

    /** Streuung der Sterne beim Aufheben in Bogenmass. */
    private static final int PICKUP_STAR_SPREAD_RADIANS = 2;

    /** Sterne beim Einsammeln eines Kerns. */
    private static final int CORE_STAR_COUNT = 10;

    /** Grundtempo der Kernsterne in Pixeln je Sekunde. */
    private static final int CORE_STAR_SPEED_PX_PER_SECOND = 60;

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
        fx.burst(
                Effects.Kind.STAR,
                px,
                py,
                EQUIP_STAR_COUNT,
                EQUIP_STAR_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.RUST_6);
        fx.ring(px, py, EQUIP_RING_START_PX, EQUIP_RING_END_PX, EQUIP_RING_SECONDS, Pal.RUST_6);
        hud.toast(
                e.text() + (e.type() == GameEvent.Type.WEAPON ? " ausgerüstet" : " installiert"),
                Pal.RUST_6);
    }

    private void heal(EventContext context) {
        double px = context.playerX(), py = context.playerY();
        fx.burst(
                Effects.Kind.PLUS,
                px,
                py,
                HEAL_PLUS_COUNT,
                HEAL_PLUS_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                HEAL_PLUS_SPREAD_RADIANS,
                Pal.GREEN_4);
        hud.toast("Reserven aufgefüllt", Pal.GREEN_4);
    }

    private void purchase(EventContext context) {
        fx.burst(
                Effects.Kind.STAR,
                context.playerX(),
                context.playerY(),
                PURCHASE_STAR_COUNT,
                PURCHASE_STAR_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                PURCHASE_STAR_SPREAD_RADIANS,
                Pal.RUST_6);
    }

    private void curse(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        fx.burst(
                Effects.Kind.SMOKE,
                px,
                py,
                CURSE_SMOKE_COUNT,
                CURSE_SMOKE_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                CURSE_SMOKE_SPREAD_RADIANS,
                Pal.VIOLET_2);
        fx.burst(
                Effects.Kind.STAR,
                px,
                py,
                CURSE_STAR_COUNT,
                CURSE_STAR_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.VIOLET_4);
        hud.toast("FLUCH ANGENOMMEN · " + e.text(), Pal.VIOLET_4);
    }

    private void supply(EventContext context) {
        hud.toast(context.event().text(), Pal.GREEN_4);
    }

    private void crateBreak(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.DEBRIS,
                x,
                y,
                CRATE_DEBRIS_COUNT,
                CRATE_DEBRIS_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                CRATE_DEBRIS_SPREAD_RADIANS,
                Pal.RUST_3);
        fx.burst(
                Effects.Kind.DUST,
                x,
                y,
                CRATE_DUST_COUNT,
                CRATE_DUST_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                CRATE_DUST_SPREAD_RADIANS,
                Pal.STEEL_6);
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
        fx.burst(
                Effects.Kind.STAR,
                x,
                y,
                2,
                PICKUP_STAR_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                PICKUP_STAR_SPREAD_RADIANS,
                color);
        hud.pickup(e.text(), e.amount());
    }

    private void coreCollected(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.STAR,
                x,
                y,
                CORE_STAR_COUNT,
                CORE_STAR_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.TEAL_5);
        hud.toast("+" + Math.round(e.amount()) + " KERN", Pal.TEAL_5);
    }
}
