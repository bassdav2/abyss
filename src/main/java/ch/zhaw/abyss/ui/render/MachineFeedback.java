package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.HashMap;
import java.util.Map;

/**
 * Rückmeldung auf Anlagenereignisse ({@code MACHINE}): je Anlagentext Dampf, Funken, Ringe,
 * Wackeln, Meldungen und Banner; unbekannte Texte bleiben still, bestandene Prüfungen erkennt sie
 * am Präfix «TRIAL:».
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class MachineFeedback {
    private static final double PX = WorldUnits.PIXELS_PER_UNIT;
    private final Effects fx;
    private final Camera camera;
    private final HudRenderer hud;
    private final ScreenFeel feel;

    /** Tabelle Anlagentext zu Reaktion; nur Nachschlagen, nie durchlaufen. */
    private final Map<String, EventReaction> machines = new HashMap<>();

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param camera Kamera für das Wackeln
     * @param hud Anzeige für Meldungen und Banner
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     */
    MachineFeedback(Effects fx, Camera camera, HudRenderer hud, ScreenFeel feel) {
        this.fx = fx;
        this.camera = camera;
        this.hud = hud;
        this.feel = feel;
        registerMachines();
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.MACHINE, this::machine);
    }

    /**
     * Schlägt die Reaktion zum Anlagentext nach; unbekannte Texte gehen an die Prüfung auf
     * «TRIAL:», die alle übrigen still übergeht.
     */
    private void machine(EventContext context) {
        GameEvent e = context.event();
        machines.getOrDefault(e.text(), this::trialPassed).react(context);
    }

    /** Trägt für jeden bekannten Anlagentext seine Reaktion ein. */
    private void registerMachines() {
        machines.put("VENT", this::vent);
        machines.put("LASER", this::laser);
        machines.put("STEAM", this::steamValve);
        machines.put("ESCAPE", this::smugglerGone);
        machines.put("FLEE", this::smugglerGone);
        machines.put("CAUGHT", this::smugglerCaught);
        machines.put("LIST_WARN", this::listWarning);
        machines.put("LIST", this::listing);
        machines.put("EXPOSED", this::coreExposed);
        machines.put("SEALED", this::leakSealed);
        machines.put("MELTDOWN", this::meltdown);
        machines.put("VENTED", this::coreVented);
        machines.put("INK", this::ink);
        machines.put("BOARDING", this::boarding);
        machines.put("FURY", this::fury);
        machines.put("CONSOLE", this::console);
    }

    private void vent(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.STEAM, x, y - 2, 14, 90, -Math.PI / 2, .8, 0xFFE0F0F8);
        fx.ring(x, y - 2, 3, 22, .35, Pal.TEAL_6);
        if (e.amount() > 0) camera.shake(.25 * context.shake());
    }

    private void laser(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SPARK, x, y, 10, 120, 0, 6.3, 0xFFFF6080);
        fx.flash(x, y, 18, 0xFFFF4070, .8, .12);
    }

    private void steamValve(EventContext context) {
        GameEvent e = context.event();
        double y = context.y();
        for (double sx = 20; sx < e.amount() * PX; sx += 22)
            fx.burst(Effects.Kind.STEAM, sx, y - 2, 3, 120, -Math.PI / 2, .6, 0xFFE8F4F8);
        camera.shake(.4 * context.shake());
        hud.toast("DAMPFVENTIL GEÖFFNET", 0xFFE8F4F8);
    }

    private void smugglerGone(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SMOKE, x, y, 8, 40, -Math.PI / 2, 2, Pal.STEEL_5);
        if (e.text().equals("ESCAPE")) hud.toast("SCHMUGGLERDROHNE ENTKOMMEN", Pal.STEEL_6);
    }

    private void smugglerCaught(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.STAR, x, y, 24, 110, 0, 6.3, Pal.RUST_6);
        fx.ring(x, y, 4, 34, .5, Pal.RUST_6);
        hud.toast("BEUTE GESICHERT · +1 KERN", Pal.RUST_6);
    }

    private void listWarning(EventContext context) {
        hud.toast("SCHLAGSEITE · FESTHALTEN!", Pal.RUST_6);
        camera.shake(.15 * context.shake());
    }

    private void listing(EventContext context) {
        var r = context.random();
        camera.shake(.7 * context.shake());
        for (int k = 0; k < 14; k++)
            fx.burst(
                    Effects.Kind.DUST,
                    camera.left() + r.nextInt(WorldRenderer.W),
                    24,
                    1,
                    40,
                    Math.PI / 2,
                    .6,
                    Pal.STEEL_6);
    }

    private void coreExposed(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, 4, 40, .45, Pal.RUST_6);
        fx.burst(Effects.Kind.SPARK, x, y, 16, 140, 0, 6.3, Pal.RUST_6);
        hud.toast("KERN FREIGELEGT · JETZT ANGREIFEN", Pal.RUST_6);
    }

    private void leakSealed(EventContext context) {
        hud.banner("LECK ABGEDICHTET", "Die Pumpen laufen", Pal.TEAL_5, 2.2);
    }

    private void meltdown(EventContext context) {
        hud.banner(
                "KERNSCHMELZE",
                "Notschalter kühlt den Kern · sonst im letzten Moment ausweichen",
                Pal.RED_4,
                3.4);
        feel.flash = Math.max(feel.flash, .3);
        feel.flashColor = Pal.RED_3;
    }

    private void coreVented(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.STEAM, x, y, 30, 140, -Math.PI / 2, 3, 0xFFE8F4F8);
        hud.banner("KERN GEKÜHLT", "Der Kern liegt frei · jetzt angreifen", Pal.TEAL_5, 2.4);
    }

    private void ink(EventContext context) {
        hud.toast("TINTENWOLKE · ACHTE AUF DEN KÖDER", Pal.TEAL_5);
    }

    private void boarding(EventContext context) {
        hud.toast("ENTERKOMMANDO", Pal.RED_4);
    }

    private void fury(EventContext context) {
        hud.banner("DAS LICHT RAST", "Die Kaiserin verliert die Geduld", Pal.MYTHIC, 3);
        feel.flash = .6;
        feel.flashColor = Pal.WHITE;
    }

    private void console(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        int color =
                switch ((int) e.amount()) {
                    case 0 -> Pal.RUST_6;
                    case 1 -> 0xFFE8F4F8;
                    case 2 -> Pal.TEAL_5;
                    default -> Pal.RED_4;
                };
        fx.ring(x, y - 12, 4, 40, .5, color);
        feel.flash = Math.max(feel.flash, .15);
        feel.flashColor = color;
        switch ((int) e.amount()) {
            case 0 -> hud.toast("TORPEDO ABGEFEUERT", color);
            case 2 -> hud.toast("KÄLTEKAMMER GEFLUTET", color);
            case 3 -> hud.toast("SICHERHEITSNETZ ÜBERLASTET", color);
            default -> {}
        }
    }

    private void trialPassed(EventContext context) {
        GameEvent e = context.event();
        if (e.text().startsWith("TRIAL:"))
            hud.toast(
                    "PRÜFUNG BESTANDEN · " + e.text().substring(6).toUpperCase() + " · +1 KERN",
                    Pal.TEAL_5);
    }
}
