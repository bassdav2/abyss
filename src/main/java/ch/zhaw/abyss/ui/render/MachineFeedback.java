package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.HashMap;
import java.util.Map;

/**
 * Rückmeldung auf Anlagenereignisse ({@code MACHINE}): je Anlagentext Dampf, Funken, Ringe,
 * Wackeln, Meldungen und Banner; unbekannte Texte bleiben still, bestandene Prüfungen erkennt sie
 * am Präfix «TRIAL:». Die Schlagseite zieht direkt aus dem Zufallsstrom der Effekte.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class MachineFeedback {
    /** Pixel je Welteinheit ({@link WorldUnits#PIXELS_PER_UNIT}). */
    private static final double PX = WorldUnits.PIXELS_PER_UNIT;

    /** Farbe des Dampfstosses einer Lüftung. */
    private static final int VENT_STEAM_COLOR = 0xFFE0F0F8;

    /** Trauma (0 bis 1) eines starken Lüftungsstosses vor dem Wackelfaktor der Einstellungen. */
    private static final double VENT_SHAKE_TRAUMA = .25;

    /** Farbe der Laserfunken. */
    private static final int LASER_SPARK_COLOR = 0xFFFF6080;

    /** Farbe des Laserblitzes. */
    private static final int LASER_FLASH_COLOR = 0xFFFF4070;

    /** Weiss des Dampfs aus Ventil, gekühltem Kern und Dampfschalter; auch Farbe der Meldung. */
    private static final int STEAM_WHITE = 0xFFE8F4F8;

    /** Waagrechte Lage der ersten Dampfwolke des Ventils in Pixeln. */
    private static final int STEAM_VALVE_FIRST_X_PX = 20;

    /** Abstand der Dampfwolken des Ventils in Pixeln. */
    private static final int STEAM_VALVE_SPACING_PX = 22;

    /** Trauma (0 bis 1) des Dampfventils vor dem Wackelfaktor der Einstellungen. */
    private static final double STEAM_VALVE_SHAKE_TRAUMA = .4;

    /** Trauma (0 bis 1) der Warnung vor Schlagseite vor dem Wackelfaktor der Einstellungen. */
    private static final double LIST_WARNING_SHAKE_TRAUMA = .15;

    /** Trauma (0 bis 1) der Schlagseite vor dem Wackelfaktor der Einstellungen. */
    private static final double LIST_SHAKE_TRAUMA = .7;

    /** Staubstösse bei Schlagseite; je Stoss ein Zufallszug für die Lage. */
    private static final int LIST_DUST_COUNT = 14;

    /** Höhe in Pixeln unter der Bildoberkante, aus der bei Schlagseite der Staub rieselt. */
    private static final int LIST_DUST_Y_PX = 24;

    /** Anzeigedauer des Banners «LECK ABGEDICHTET» in Sekunden. */
    private static final double SEALED_BANNER_SECONDS = 2.2;

    /** Anzeigedauer des Banners «KERNSCHMELZE» in Sekunden. */
    private static final double MELTDOWN_BANNER_SECONDS = 3.4;

    /** Mindeststärke des roten Bildblitzes bei der Kernschmelze (0 bis 1). */
    private static final double MELTDOWN_FLASH_SHARE = .3;

    /** Anzeigedauer des Banners «KERN GEKÜHLT» in Sekunden. */
    private static final double VENTED_BANNER_SECONDS = 2.4;

    /** Anzeigedauer des Banners «DAS LICHT RAST» in Sekunden. */
    private static final int FURY_BANNER_SECONDS = 3;

    /** Stärke des weissen Bildblitzes, wenn die Kaiserin rast (0 bis 1). */
    private static final double FURY_FLASH_SHARE = .6;

    /** Sektion im Betrag eines Notschalters, der einen Torpedo abfeuert. */
    private static final int TORPEDO_SECTOR = 0;

    /** Sektion im Betrag eines Notschalters, der Dampf ablässt; auch der Notschalter am Reaktor. */
    private static final int STEAM_SECTOR = 1;

    /** Sektion im Betrag eines Notschalters, der die Kältekammer flutet. */
    private static final int CRYO_SECTOR = 2;

    /** Sektion im Betrag eines Notschalters, der das Sicherheitsnetz überlastet. */
    private static final int OVERLOAD_SECTOR = 3;

    /** Mindeststärke des Bildblitzes beim Notschalter (0 bis 1). */
    private static final double CONSOLE_FLASH_SHARE = .15;

    /** Länge des Präfixes «TRIAL:» vor dem Namen der bestandenen Prüfung. */
    private static final int TRIAL_PREFIX_LENGTH = 6;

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
        fx.burst(Effects.Kind.STEAM, x, y - 2, 14, 90, -Math.PI / 2, .8, VENT_STEAM_COLOR);
        fx.ring(x, y - 2, 3, 22, .35, Pal.TEAL_6);
        if (e.amount() > 0) camera.shake(VENT_SHAKE_TRAUMA * context.shake());
    }

    private void laser(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SPARK, x, y, 10, 120, 0, 6.3, LASER_SPARK_COLOR);
        fx.flash(x, y, 18, LASER_FLASH_COLOR, .8, .12);
    }

    /**
     * Lässt Dampf über die ganze Raumbreite steigen; der Betrag ist die Breite in Welteinheiten.
     */
    private void steamValve(EventContext context) {
        GameEvent e = context.event();
        double y = context.y();
        for (double sx = STEAM_VALVE_FIRST_X_PX; sx < e.amount() * PX; sx += STEAM_VALVE_SPACING_PX)
            fx.burst(Effects.Kind.STEAM, sx, y - 2, 3, 120, -Math.PI / 2, .6, STEAM_WHITE);
        camera.shake(STEAM_VALVE_SHAKE_TRAUMA * context.shake());
        hud.toast("DAMPFVENTIL GEÖFFNET", STEAM_WHITE);
    }

    /** Rauch beim Verschwinden der Schmugglerdrohne; nur {@code "ESCAPE"} meldet die Flucht. */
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
        camera.shake(LIST_WARNING_SHAKE_TRAUMA * context.shake());
    }

    /**
     * Lässt bei Schlagseite Staub über die Bildbreite von der Decke rieseln. Zieht je Staubstoss
     * einen Zug aus dem Zufallsstrom für die waagrechte Lage.
     */
    private void listing(EventContext context) {
        var r = context.random();
        camera.shake(LIST_SHAKE_TRAUMA * context.shake());
        for (int k = 0; k < LIST_DUST_COUNT; k++)
            fx.burst(
                    Effects.Kind.DUST,
                    camera.left() + r.nextInt(WorldRenderer.W),
                    LIST_DUST_Y_PX,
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
        hud.banner("LECK ABGEDICHTET", "Die Pumpen laufen", Pal.TEAL_5, SEALED_BANNER_SECONDS);
    }

    private void meltdown(EventContext context) {
        hud.banner(
                "KERNSCHMELZE",
                "Notschalter kühlt den Kern · sonst im letzten Moment ausweichen",
                Pal.RED_4,
                MELTDOWN_BANNER_SECONDS);
        feel.flash = Math.max(feel.flash, MELTDOWN_FLASH_SHARE);
        feel.flashColor = Pal.RED_3;
    }

    private void coreVented(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.STEAM, x, y, 30, 140, -Math.PI / 2, 3, STEAM_WHITE);
        hud.banner(
                "KERN GEKÜHLT",
                "Der Kern liegt frei · jetzt angreifen",
                Pal.TEAL_5,
                VENTED_BANNER_SECONDS);
    }

    private void ink(EventContext context) {
        hud.toast("TINTENWOLKE · ACHTE AUF DEN KÖDER", Pal.TEAL_5);
    }

    private void boarding(EventContext context) {
        hud.toast("ENTERKOMMANDO", Pal.RED_4);
    }

    private void fury(EventContext context) {
        hud.banner(
                "DAS LICHT RAST",
                "Die Kaiserin verliert die Geduld",
                Pal.MYTHIC,
                FURY_BANNER_SECONDS);
        feel.flash = FURY_FLASH_SHARE;
        feel.flashColor = Pal.WHITE;
    }

    /**
     * Reagiert auf einen Notschalter; der Betrag ist die Sektion, deren Wirkung die Farbe und die
     * Meldung bestimmt. Der Dampfschalter der Sektion 1 meldet nichts.
     */
    private void console(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        int color =
                switch ((int) e.amount()) {
                    case TORPEDO_SECTOR -> Pal.RUST_6;
                    case STEAM_SECTOR -> STEAM_WHITE;
                    case CRYO_SECTOR -> Pal.TEAL_5;
                    default -> Pal.RED_4;
                };
        fx.ring(x, y - 12, 4, 40, .5, color);
        feel.flash = Math.max(feel.flash, CONSOLE_FLASH_SHARE);
        feel.flashColor = color;
        switch ((int) e.amount()) {
            case TORPEDO_SECTOR -> hud.toast("TORPEDO ABGEFEUERT", color);
            case CRYO_SECTOR -> hud.toast("KÄLTEKAMMER GEFLUTET", color);
            case OVERLOAD_SECTOR -> hud.toast("SICHERHEITSNETZ ÜBERLASTET", color);
            default -> {}
        }
    }

    /** Meldet eine bestandene Prüfung, wenn der Text mit «TRIAL:» beginnt; sonst nichts. */
    private void trialPassed(EventContext context) {
        GameEvent e = context.event();
        if (e.text().startsWith("TRIAL:"))
            hud.toast(
                    "PRÜFUNG BESTANDEN · "
                            + e.text().substring(TRIAL_PREFIX_LENGTH).toUpperCase()
                            + " · +1 KERN",
                    Pal.TEAL_5);
    }
}
