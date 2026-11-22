package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Viewport;

import java.util.HashMap;
import java.util.Map;

/**
 * Rückmeldung auf Anlagenereignisse ({@code MACHINE}): schlägt den Anlagentext in einer Tabelle
 * nach und reagiert selbst auf Lüftung, Laser, Dampfventil und Schlagseite; unbekannte Texte
 * bleiben still, bestandene Prüfungen erkennt sie am Präfix «TRIAL:». Die Schlagseite zieht direkt
 * aus dem Zufallsstrom der Effekte. Die Anlagentexte von Schmugglerdrohne und Wächtern trägt {@link
 * EnemyMachineFeedback} in dieselbe Tabelle ein.
 *
 * <p>Muster: Strategie (konkrete Strategie für {@code MACHINE} als Methodenverweis, Kontext {@link
 * EventEffects}; zugleich Kontext der Tabelle Anlagentext zu Reaktion, in die auch {@link
 * EnemyMachineFeedback} einträgt), Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class MachineFeedback {
    /** Pixel je Welteinheit ({@link WorldUnits#PIXELS_PER_UNIT}). */
    private static final double PIXELS_PER_UNIT = WorldUnits.PIXELS_PER_UNIT;

    /** Farbe des Dampfstosses einer Lüftung. */
    private static final int VENT_STEAM_COLOR = 0xFFE0F0F8;

    /** Trauma (0 bis 1) eines starken Lüftungsstosses vor dem Wackelfaktor der Einstellungen. */
    private static final double VENT_SHAKE_TRAUMA = .25;

    /** Farbe der Laserfunken. */
    private static final int LASER_SPARK_COLOR = 0xFFFF6080;

    /** Farbe des Laserblitzes. */
    private static final int LASER_FLASH_COLOR = 0xFFFF4070;

    /** Weiss des Dampfs aus Ventil, gekühltem Kern und Dampfschalter; auch Farbe der Meldung. */
    static final int STEAM_WHITE = 0xFFE8F4F8;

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

    /** Länge des Präfixes «TRIAL:» vor dem Namen der bestandenen Prüfung. */
    private static final int TRIAL_PREFIX_LENGTH = 6;

    /** Höhe der Lüftungsöffnung über dem Ereignisort in Pixeln; Ursprung von Dampf und Ring. */
    private static final int VENT_MOUTH_HEIGHT_PX = 2;

    /** Dampfwolken eines Lüftungsstosses. */
    private static final int VENT_STEAM_COUNT = 14;

    /** Grundtempo des Lüftungsdampfs in Pixeln je Sekunde. */
    private static final int VENT_STEAM_SPEED_PX_PER_SECOND = 90;

    /** Streuung des Lüftungsdampfs in Bogenmass. */
    private static final double VENT_STEAM_SPREAD_RADIANS = .8;

    /** Startradius des Lüftungsrings in Pixeln. */
    private static final int VENT_RING_START_PX = 3;

    /** Endradius des Lüftungsrings in Pixeln. */
    private static final int VENT_RING_END_PX = 22;

    /** Dauer des Lüftungsrings in Sekunden. */
    private static final double VENT_RING_SECONDS = .35;

    /** Funken eines Lasertreffers. */
    private static final int LASER_SPARK_COUNT = 10;

    /** Grundtempo der Laserfunken in Pixeln je Sekunde. */
    private static final int LASER_SPARK_SPEED_PX_PER_SECOND = 120;

    /**
     * Streuung in Bogenmass für Partikel in alle Richtungen, knapp ein Vollkreis; aus {@link
     * Effects#FULL_SPREAD_RADIANS}.
     */
    private static final double FULL_SPREAD_RADIANS = Effects.FULL_SPREAD_RADIANS;

    /** Radius des Laserlichts in Pixeln. */
    private static final int LASER_FLASH_RADIUS_PX = 18;

    /** Helligkeit des Laserlichts zu Beginn. */
    private static final double LASER_FLASH_INTENSITY = .8;

    /** Dauer des Laserlichts in Sekunden. */
    private static final double LASER_FLASH_SECONDS = .12;

    /** Höhe der Dampfwolken des Ventils über dem Ereignisort in Pixeln. */
    private static final int STEAM_VALVE_HEIGHT_PX = 2;

    /** Dampfteilchen je Dampfwolke des Ventils. */
    private static final int STEAM_VALVE_CLOUD_COUNT = 3;

    /** Grundtempo des Ventildampfs in Pixeln je Sekunde. */
    private static final int STEAM_VALVE_SPEED_PX_PER_SECOND = 120;

    /** Streuung des Ventildampfs in Bogenmass. */
    private static final double STEAM_VALVE_SPREAD_RADIANS = .6;

    /** Grundtempo des rieselnden Staubs bei Schlagseite in Pixeln je Sekunde. */
    private static final int LIST_DUST_SPEED_PX_PER_SECOND = 40;

    /** Streuung des rieselnden Staubs bei Schlagseite in Bogenmass. */
    private static final double LIST_DUST_SPREAD_RADIANS = .6;

    private final Effects fx;
    private final Camera camera;
    private final HudRenderer hud;
    private final EnemyMachineFeedback encounters;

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
        this.encounters = new EnemyMachineFeedback(fx, hud, feel);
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

    /** Schlägt den Anlagentext nach; unbekannte Texte gehen an {@code trialPassed}. */
    private void machine(EventContext context) {
        GameEvent e = context.event();
        machines.getOrDefault(e.text(), this::trialPassed).react(context);
    }

    /** Trägt für jeden bekannten Anlagentext seine Reaktion ein. */
    private void registerMachines() {
        machines.put("VENT", this::vent);
        machines.put("LASER", this::laser);
        machines.put("STEAM", this::steamValve);
        machines.put("LIST_WARN", this::listWarning);
        machines.put("LIST", this::listing);
        encounters.register(machines);
    }

    private void vent(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.STEAM,
                x,
                y - VENT_MOUTH_HEIGHT_PX,
                VENT_STEAM_COUNT,
                VENT_STEAM_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                VENT_STEAM_SPREAD_RADIANS,
                VENT_STEAM_COLOR);
        fx.ring(
                x,
                y - VENT_MOUTH_HEIGHT_PX,
                VENT_RING_START_PX,
                VENT_RING_END_PX,
                VENT_RING_SECONDS,
                Pal.TEAL_6);
        if (e.amount() > 0) camera.shake(VENT_SHAKE_TRAUMA * context.shake());
    }

    private void laser(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.SPARK,
                x,
                y,
                LASER_SPARK_COUNT,
                LASER_SPARK_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                LASER_SPARK_COLOR);
        fx.flash(
                x,
                y,
                LASER_FLASH_RADIUS_PX,
                LASER_FLASH_COLOR,
                LASER_FLASH_INTENSITY,
                LASER_FLASH_SECONDS);
    }

    /** Dampf über die ganze Raumbreite; der Betrag ist die Breite in Welteinheiten. */
    private void steamValve(EventContext context) {
        GameEvent e = context.event();
        double y = context.y();
        for (double sx = STEAM_VALVE_FIRST_X_PX;
                sx < e.amount() * PIXELS_PER_UNIT;
                sx += STEAM_VALVE_SPACING_PX)
            fx.burst(
                    Effects.Kind.STEAM,
                    sx,
                    y - STEAM_VALVE_HEIGHT_PX,
                    STEAM_VALVE_CLOUD_COUNT,
                    STEAM_VALVE_SPEED_PX_PER_SECOND,
                    -Math.PI / 2,
                    STEAM_VALVE_SPREAD_RADIANS,
                    STEAM_WHITE);
        camera.shake(STEAM_VALVE_SHAKE_TRAUMA * context.shake());
        hud.toast("DAMPFVENTIL GEÖFFNET", STEAM_WHITE);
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
                    camera.left() + r.nextInt(Viewport.WIDTH_PX),
                    LIST_DUST_Y_PX,
                    1,
                    LIST_DUST_SPEED_PX_PER_SECOND,
                    Math.PI / 2,
                    LIST_DUST_SPREAD_RADIANS,
                    Pal.STEEL_6);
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
