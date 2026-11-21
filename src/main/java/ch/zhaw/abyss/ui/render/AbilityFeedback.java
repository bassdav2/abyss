package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Waffen und Fähigkeiten: Ringe, Blitze, Funken, Explosionen und Wackeln für Puls,
 * Lichtbogen, Kette, Schild, Schüsse, Explosion, Frost, Sonar, Überlastung, Drohne, Flamme, Schock,
 * Stampfer und Druckwelle.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class AbilityFeedback {
    private static final double PX = WorldUnits.PIXELS_PER_UNIT;
    private final Effects fx;
    private final Camera camera;
    private final HudRenderer hud;
    private final ScreenFeel feel;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param camera Kamera für das Wackeln
     * @param hud Anzeige für Meldungen und Banner
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     */
    AbilityFeedback(Effects fx, Camera camera, HudRenderer hud, ScreenFeel feel) {
        this.fx = fx;
        this.camera = camera;
        this.hud = hud;
        this.feel = feel;
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.PULSE, this::pulse);
        reactions.put(GameEvent.Type.ARC, this::arc);
        reactions.put(GameEvent.Type.CHAIN, this::chain);
        reactions.put(GameEvent.Type.SHIELD, this::shield);
        reactions.put(GameEvent.Type.SHOT, this::shot);
        reactions.put(GameEvent.Type.HARPOON, this::shot);
        reactions.put(GameEvent.Type.TORPEDO, this::shot);
        reactions.put(GameEvent.Type.EXPLOSION, this::explosion);
        reactions.put(GameEvent.Type.FREEZE, this::freeze);
        reactions.put(GameEvent.Type.SONAR, this::sonar);
        reactions.put(GameEvent.Type.OVERDRIVE, this::overdrive);
        reactions.put(GameEvent.Type.DRONE, this::drone);
        reactions.put(GameEvent.Type.FLAME, this::flame);
        reactions.put(GameEvent.Type.SHOCK, this::shock);
        reactions.put(GameEvent.Type.SLAM, this::slam);
        reactions.put(GameEvent.Type.NOVA, this::nova);
    }

    private void pulse(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = Math.abs(e.amount()) * PX;
        boolean hostile = e.amount() < 0;
        int color = hostile ? Pal.GREEN_4 : Pal.TEAL_5;
        fx.ring(x, y, 4, radius, .45, color);
        fx.ring(x, y, 2, radius * .7, .35, Pal.WHITE);
        fx.flash(x, y, radius * 1.4, color, 1, .3);
        camera.shake(.2 * context.shake());
    }

    private void arc(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        if ("beam".equals(e.text())) {
            fx.flash(x, y, 200, Pal.GREEN_4, 1.2, .45);
            camera.shake(.25 * context.shake());
        } else {
            fx.burst(Effects.Kind.SPARK, x, y, 10, 120, 0, 6.3, Pal.TEAL_6);
            fx.flash(x, y, 50, Pal.TEAL_5, .9, .2);
        }
    }

    private void chain(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.bolt(e.x2() * PX, e.y2() * PX, x, y, .18, Pal.TEAL_5);
        fx.flash(x, y, 36, Pal.TEAL_5, .8, .15);
    }

    private void shield(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, 6, 22, .4, Pal.TEAL_5);
    }

    private void shot(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SPARK, x, y, 4, 80, 0, 6.3, Pal.RUST_6);
        fx.flash(x, y, 30, Pal.RUST_6, .7, .08);
    }

    private void explosion(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = e.amount() * PX;
        boolean acid = "acid".equals(e.text());
        if (acid) {
            fx.burst(Effects.Kind.GOO, x, y, 10, 80, -Math.PI / 2, 2, Pal.GREEN_4);
            fx.burst(Effects.Kind.SMOKE, x, y, 5, 20, -Math.PI / 2, 1, Pal.GREEN_2);
        } else {
            fx.explosion(x, y, radius, false);
            camera.shake(Math.min(.8, radius / 60) * context.shake());
            feel.hitStop = Math.max(feel.hitStop, .04);
        }
    }

    private void freeze(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = Math.max(10, e.amount() * PX);
        if (e.amount() > 0) fx.explosion(x, y, radius, true);
        else fx.burst(Effects.Kind.ICE, x, y, 6, 60, -Math.PI / 2, 3, Pal.TEAL_6);
    }

    private void sonar(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, 4, 320, 1.2, Pal.TEAL_5);
        fx.ring(x, y, 2, 220, .9, Pal.TEAL_6);
        hud.toast("SONAR · ALLE ZIELE MARKIERT", Pal.TEAL_5);
    }

    private void overdrive(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SPARK, x, y, 20, 150, 0, 6.3, Pal.RUST_6);
        fx.flash(x, y, 60, Pal.RUST_6, 1, .3);
        hud.toast("ÜBERLASTUNG", Pal.RUST_6);
    }

    private void drone(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.STAR, x, y, 8, 40, 0, 6.3, Pal.TEAL_5);
    }

    private void flame(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.FLAME, x, y, 6, 60, 0, 6.3, Pal.RUST_6);
    }

    private void shock(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        var r = context.random();
        double radius = e.amount() * PX;
        fx.ring(x, y, 4, radius, .3, Pal.TEAL_6);
        for (int i = 0; i < 5; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            fx.bolt(x, y, x + Math.cos(a) * radius, y + Math.sin(a) * radius, .2, Pal.TEAL_5);
        }
        fx.flash(x, y, radius * 2, Pal.TEAL_5, 1, .25);
    }

    private void slam(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = e.amount() * PX;
        fx.burst(Effects.Kind.DUST, x, y, 16, 140, Math.PI, .5, Pal.STEEL_6);
        fx.burst(Effects.Kind.DUST, x, y, 16, 140, 0, .5, Pal.STEEL_6);
        fx.burst(Effects.Kind.DEBRIS, x, y, 6, 120, -Math.PI / 2, 1.5, Pal.STEEL_3);
        fx.ring(x, y - 2, 4, radius, .3, "player".equals(e.text()) ? Pal.TEAL_5 : Pal.RUST_5);
        camera.shake(.35 * context.shake());
    }

    private void nova(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = e.amount() * PX;
        fx.ring(x, y, 8, radius, .5, Pal.RUST_6);
        fx.ring(x, y, 4, radius * .7, .4, Pal.WHITE);
        fx.flash(x, y, radius, Pal.RUST_6, .9, .2);
        camera.shake(.3 * context.shake());
        feel.flash = Math.max(feel.flash, .12);
        feel.flashColor = Pal.RUST_6;
    }
}
