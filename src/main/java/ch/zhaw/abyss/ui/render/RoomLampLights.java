package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;

/**
 * Trägt die Raumlampen in die Lichtkarte ein: Notlicht bei schwachem Strom, Drehlicht im Alarm,
 * Flackern je Lampe und der Lichtkegel der Deckenlampen. Zieht keinen Zufall; die Stelle in der
 * Lichtfolge bestimmt {@link SceneLighting}.
 *
 * <p>Muster: Pure Fabrication (aus {@link SceneLighting} gelöst).
 */
final class RoomLampLights {
    /** Jede wievielte Lampe bei schwachem Strom ein rotes Notlicht trägt. */
    private static final int EMERGENCY_LAMP_EVERY = 3;

    /** Radius des Notlichts als Anteil des Lampenradius. */
    private static final double EMERGENCY_RADIUS_FACTOR = .6;

    /** Farbe des Notlichts. */
    private static final int EMERGENCY_COLOR = 0xFFFF3A2A;

    /** Grösste Stärke des Notlichts bei Stromausfall. */
    private static final double EMERGENCY_INTENSITY = .45;

    /** Grundanteil des pulsierenden Notlichts. */
    private static final double EMERGENCY_PULSE_BASE = .8;

    /** Ausschlag des pulsierenden Notlichts. */
    private static final double EMERGENCY_PULSE_SWING = .2;

    /** Kreisfrequenz des Notlichtpulses in Bogenmass je Sekunde. */
    private static final int EMERGENCY_PULSE_RADIANS_PER_SECOND = 3;

    /** Obere Bildzeile in Pixeln, unter der eine Lampe als Deckenlampe gilt. */
    private static final int CEILING_LAMP_MAX_Y_PX = 45;

    /** Jede wievielte Deckenlampe im Alarm ein Drehlicht trägt. */
    private static final int ALARM_LAMP_EVERY = 2;

    /** Drehtempo des Alarmlichts in Bogenmass je Sekunde. */
    private static final double ALARM_SWEEP_RADIANS_PER_SECOND = 4.5;

    /** Phasenversatz des Alarmlichts je Lampe in Bogenmass. */
    private static final double ALARM_SWEEP_OFFSET_PER_LAMP = 1.3;

    /** Lage des Drehlichts unter der Lampe in Pixeln. */
    private static final int ALARM_BEACON_DROP_PX = 3;

    /** Halber Öffnungswinkel des Alarmkegels in Bogenmass. */
    private static final double ALARM_CONE_SPREAD_RADIANS = .34;

    /** Reichweite des Alarmkegels in Pixeln. */
    private static final int ALARM_CONE_RANGE = 170;

    /** Rot des Alarmlichts. */
    private static final int ALARM_RED = 0xFFFF3020;

    /** Stärke des Alarmkegels. */
    private static final double ALARM_CONE_INTENSITY = .85;

    /** Radius des Drehlichts selbst in Pixeln. */
    private static final int ALARM_BEACON_RADIUS = 16;

    /** Stärke des Drehlichts selbst. */
    private static final double ALARM_BEACON_INTENSITY = .9;

    /** Radius des Leuchtpunkts des Drehlichts in der Leuchtebene in Pixeln. */
    private static final int ALARM_GLOW_RADIUS = 2;

    /** Flackerart: flackernd. */
    private static final int FLICKER_SHIMMER = 1;

    /** Flackerart: pulsierend. */
    private static final int FLICKER_BREATH = 2;

    /** Flackerart: defekt. */
    private static final int FLICKER_FAULTY = 3;

    /** Grundanteil einer flackernden Lampe. */
    private static final double SHIMMER_BASE = .88;

    /** Ausschlag einer flackernden Lampe. */
    private static final double SHIMMER_SWING = .12;

    /** Kreisfrequenz einer flackernden Lampe in Bogenmass je Sekunde. */
    private static final int SHIMMER_RADIANS_PER_SECOND = 17;

    /** Grundanteil einer pulsierenden Lampe. */
    private static final double BREATH_BASE = .7;

    /** Ausschlag einer pulsierenden Lampe. */
    private static final double BREATH_SWING = .3;

    /** Kreisfrequenz einer pulsierenden Lampe in Bogenmass je Sekunde. */
    private static final double BREATH_RADIANS_PER_SECOND = 2.2;

    /** Schnelle Kreisfrequenz einer defekten Lampe in Bogenmass je Sekunde. */
    private static final int FAULTY_FAST_RADIANS_PER_SECOND = 23;

    /** Sinuswert der schnellen Schwingung, über dem die defekte Lampe brennt. */
    private static final double FAULTY_FAST_THRESHOLD = .2;

    /** Langsame Kreisfrequenz einer defekten Lampe in Bogenmass je Sekunde. */
    private static final double FAULTY_SLOW_RADIANS_PER_SECOND = 3.1;

    /** Sinuswert der langsamen Schwingung, über dem die defekte Lampe brennt. */
    private static final double FAULTY_SLOW_THRESHOLD = .6;

    /** Restanteil einer defekten Lampe, wenn sie aussetzt. */
    private static final double FAULTY_DIM_FACTOR = .15;

    /** Halber Öffnungswinkel des Deckenkegels in Bogenmass. */
    private static final double CEILING_CONE_SPREAD_RADIANS = .6;

    /** Reichweite des Deckenkegels als Vielfaches des Lampenradius. */
    private static final double CEILING_CONE_RANGE_FACTOR = 1.6;

    /** Stärke des Deckenkegels als Anteil der Lampenstärke. */
    private static final double CEILING_CONE_INTENSITY_FACTOR = .45;

    /** Lichtkarte, mit dem Renderer und der Bootsszene geteilt. */
    private final LightMap lights;

    /** Leuchtebene der Pixelwelt für den Leuchtpunkt des Drehlichts. */
    private final Frame emissive;

    /**
     * Legt die Raumlampen an.
     *
     * @param lights Lichtkarte, mit dem Renderer geteilt
     * @param emissive Leuchtebene der Pixelwelt
     */
    RoomLampLights(LightMap lights, Frame emissive) {
        this.lights = lights;
        this.emissive = emissive;
    }

    /**
     * Trägt je Lampe im Bild in dieser Folge ein: Notlicht, Drehlicht im Alarm, Lampenlicht mit
     * Flackern und bei Deckenlampen den Lichtkegel. Die Lichtkarte summiert in {@code float}; die
     * Folge ist deshalb Verhalten. Zieht keinen Zufall.
     *
     * @param room Raumbild mit den Lampen
     * @param camX linke Bildkante in Pixeln
     * @param t Uhr des Lichts in Sekunden; bei ruhiger Darstellung 0
     * @param alarm Alarm im laufenden Kampf; schaltet das Drehlicht der Deckenlampen ein
     * @param lit Stromstand nach der Tintendämpfung, 0 bis 1; unter 1 brennt das Notlicht
     */
    void light(RoomArt room, int camX, double t, boolean alarm, double lit) {
        var roomLights = room.lights();
        // Bitgenau (V4): Indexschleife; der Index zählt auch Lampen ausserhalb des Bildes und
        // bestimmt, welche Lampe Not- und Drehlicht trägt und mit welcher Phase.
        for (int i = 0; i < roomLights.size(); i++) {
            var l = roomLights.get(i);
            int x = l.x() - camX;
            if (x < -l.radius() || x > WIDTH_PX + l.radius()) continue;
            lightEmergency(x, l, i, t, lit);
            lightAlarmBeacon(x, l, i, t, alarm);
            double intensity = l.intensity() * lit;
            switch (l.flicker()) {
                case FLICKER_SHIMMER ->
                        intensity *=
                                SHIMMER_BASE
                                        + SHIMMER_SWING
                                                * Math.sin(t * SHIMMER_RADIANS_PER_SECOND + l.x());
                case FLICKER_BREATH ->
                        intensity *=
                                BREATH_BASE
                                        + BREATH_SWING
                                                * Math.sin(t * BREATH_RADIANS_PER_SECOND + l.x());
                case FLICKER_FAULTY ->
                        intensity *=
                                (Math.sin(t * FAULTY_FAST_RADIANS_PER_SECOND + l.x())
                                                        > FAULTY_FAST_THRESHOLD
                                                || Math.sin(
                                                                t * FAULTY_SLOW_RADIANS_PER_SECOND
                                                                        + l.x())
                                                        > FAULTY_SLOW_THRESHOLD)
                                        ? 1
                                        : FAULTY_DIM_FACTOR;
                default -> {}
            }
            lights.point(x, l.y(), l.radius(), l.color(), intensity);
            lightCeilingCone(x, l, intensity);
        }
    }

    /**
     * Rotes, pulsierendes Notlicht an jeder {@value #EMERGENCY_LAMP_EVERY}. Lampe, solange der
     * Strom nicht voll ist; je schwächer der Strom, desto stärker.
     *
     * @param x waagrechte Bildlage der Lampe in Pixeln
     * @param l Lampe
     * @param i Index der Lampe im Raumbild
     * @param t Uhr des Lichts in Sekunden
     * @param lit Stromstand 0 bis 1
     */
    private void lightEmergency(int x, RoomArt.Light l, int i, double t, double lit) {
        if (lit < 1 && i % EMERGENCY_LAMP_EVERY == 0)
            lights.point(
                    x,
                    l.y(),
                    l.radius() * EMERGENCY_RADIUS_FACTOR,
                    EMERGENCY_COLOR,
                    EMERGENCY_INTENSITY
                            * (1 - lit)
                            * (EMERGENCY_PULSE_BASE
                                    + EMERGENCY_PULSE_SWING
                                            * Math.sin(
                                                    t * EMERGENCY_PULSE_RADIANS_PER_SECOND + i)));
    }

    /**
     * Drehlicht im Alarm an jeder {@value #ALARM_LAMP_EVERY}. Deckenlampe: Kegel, Rundlicht und
     * Leuchtpunkt in dieser Folge.
     *
     * @param x waagrechte Bildlage der Lampe in Pixeln
     * @param l Lampe
     * @param i Index der Lampe im Raumbild; versetzt die Phase der Drehung
     * @param t Uhr des Lichts in Sekunden
     * @param alarm Alarm im laufenden Kampf
     */
    private void lightAlarmBeacon(int x, RoomArt.Light l, int i, double t, boolean alarm) {
        if (alarm && l.y() < CEILING_LAMP_MAX_Y_PX && i % ALARM_LAMP_EVERY == 0) {
            double angle = t * ALARM_SWEEP_RADIANS_PER_SECOND + i * ALARM_SWEEP_OFFSET_PER_LAMP;
            lights.cone(
                    x,
                    l.y() + ALARM_BEACON_DROP_PX,
                    angle,
                    ALARM_CONE_SPREAD_RADIANS,
                    ALARM_CONE_RANGE,
                    ALARM_RED,
                    ALARM_CONE_INTENSITY);
            lights.point(
                    x,
                    l.y() + ALARM_BEACON_DROP_PX,
                    ALARM_BEACON_RADIUS,
                    ALARM_RED,
                    ALARM_BEACON_INTENSITY);
            emissive.glow(x, l.y() + ALARM_BEACON_DROP_PX, ALARM_GLOW_RADIUS, Pal.RED_4, 1);
        }
    }

    /**
     * Lichtkegel einer Deckenlampe senkrecht nach unten.
     *
     * @param x waagrechte Bildlage der Lampe in Pixeln
     * @param l Lampe
     * @param intensity Stärke der Lampe nach Strom und Flackern
     */
    private void lightCeilingCone(int x, RoomArt.Light l, double intensity) {
        if (l.y() < CEILING_LAMP_MAX_Y_PX)
            lights.cone(
                    x,
                    l.y(),
                    Math.PI / 2,
                    CEILING_CONE_SPREAD_RADIANS,
                    l.radius() * CEILING_CONE_RANGE_FACTOR,
                    l.color(),
                    intensity * CEILING_CONE_INTENSITY_FACTOR);
    }
}
