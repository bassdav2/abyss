package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.LightMap;
import ch.zhaw.abyss.ui.render.Effects.Kind;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Partikel der Effekte: erzeugen mit Budget und Höchstzahl, Physik je Art, Zeichnen und Leuchten.
 * Zieht aus dem gemeinsamen Zufallsstrom der Darstellung, den {@link Effects} hält.
 *
 * <p>Muster: Pure Fabrication (aus {@link Effects} gelöst), Mitspieler {@link Particle}.
 */
final class ParticleSystem {
    /** Höchstzahl gleichzeitig lebender Partikel; darüber erzeugt burst nichts und zieht nicht. */
    private static final int MAX_PARTICLE_COUNT = 900;

    /** Kleinster Anteil des Grundtempos, mit dem ein Partikel startet. */
    private static final double MIN_SPEED_FACTOR = .35;

    /** Gewürfelter Zuschlag zum Grundtempo, als Anteil davon. */
    private static final double SPEED_SPREAD_FACTOR = .9;

    /** Kleinste Grösse von Rauch und Dampf in Pixeln. */
    private static final int PUFF_MIN_SIZE_PX = 2;

    /** Anzahl der möglichen Grössen von Rauch und Dampf (Grenze des Zugs). */
    private static final int PUFF_SIZE_COUNT = 3;

    /** Anzahl der möglichen Grössen von Staub, Trümmern, Schleim und Flammen (Grenze des Zugs). */
    private static final int GRAIN_SIZE_COUNT = 2;

    /** Eine von so vielen Blasen ist gross (Grenze des Zugs). */
    private static final int BIG_BUBBLE_ODDS = 3;

    /** Grösse einer grossen Blase in Pixeln. */
    private static final int BIG_BUBBLE_SIZE_PX = 2;

    /** Exponent der Dämpfung des seitlichen Tempos von Rauch, Dampf und Blasen je Sekunde. */
    private static final int DRIFT_DAMPING_PER_SECOND = -2;

    /** Kreisfrequenz des Taumelns einer Blase über ihre Restlebenszeit, in Radiant pro Sekunde. */
    private static final int WOBBLE_RADIANS_PER_SECOND = 9;

    /** Stärke des Taumelns einer Blase in Pixeln pro Sekunde im Quadrat. */
    private static final int WOBBLE_PX_PER_SECOND_SQUARED = 6;

    /** Grundbreite eines Schleimflecks in Pixeln; dazu kommt die Partikelgrösse. */
    private static final int GOO_SPLAT_WIDTH_PX = 3;

    /** Anteil des Tempos, mit dem Trümmer und Funken vom Boden zurückprallen. */
    private static final double BOUNCE_FACTOR = .35;

    /** Anteil des seitlichen Tempos, der beim Aufprall bleibt. */
    private static final double BOUNCE_FRICTION_FACTOR = .6;

    /** Höhe in Pixeln der Pixelwelt, über der Blasen zerplatzen. */
    private static final int BUBBLE_CEILING_Y_PX = 30;

    /** Höchstzahl leuchtender Partikel, die Licht in die Lichtkarte geben. */
    private static final int MAX_LIT_PARTICLE_COUNT = 30;

    /** Lichtradius eines glühenden Partikels in Pixeln. */
    private static final int LIGHT_RADIUS_PX = 14;

    /** Lichtstärke eines frischen glühenden Partikels; nimmt mit der Restlebenszeit ab. */
    private static final double LIGHT_INTENSITY = .25;

    /** Lebende Partikel in Erzeugungsreihenfolge; die Reihenfolge bestimmt Zeichnen und Licht. */
    private final List<Particle> particles = new ArrayList<>();

    /** Gemeinsamer Zufallsstrom der Darstellung, dieselbe Instanz wie {@link Effects#random()}. */
    private final Random random;

    /** Fassade, über die aufprallender Schleim seine Flecken anlegt. */
    private final Effects fx;

    /** Partikelbudget 0 bis 1; Faktor auf die gewünschte Anzahl je Stoss. */
    private double budget = 1;

    /**
     * @param random gemeinsamer Zufallsstrom der Darstellung; wird nie ersetzt
     * @param fx Fassade der Effekte, für die Flecken aufprallender Schleimtropfen
     */
    ParticleSystem(Random random, Effects fx) {
        this.random = random;
        this.fx = fx;
    }

    /**
     * Setzt das Partikelbudget für alle folgenden Stösse.
     *
     * @param factor Partikelbudget 0 bis 1, reduziert bei ruhiger Darstellung
     */
    void budget(double factor) {
        budget = factor;
    }

    /** Entfernt alle Partikel; Budget und Zufallsstrom bleiben. */
    void clear() {
        particles.clear();
    }

    /**
     * Erzeugt einen Partikelstoss: die gewünschte Anzahl mal Budget, aufgerundet, solange die
     * Höchstzahl nicht erreicht ist. Zieht je Partikel in dieser Folge: Versatz x, Versatz y,
     * Richtung, Tempo, Lebensdauer und bei Rauch, Dampf, Staub, Trümmern, Schleim, Flammen und
     * Blasen die Grösse.
     *
     * @param spec Art, Anzahl, Tempo, Richtung, Streuung und Farbe des Stosses
     * @param x Ursprung in Pixeln der Pixelwelt
     * @param y Ursprung in Pixeln der Pixelwelt
     */
    void burst(ParticleSpec spec, double x, double y) {
        int n = (int) Math.ceil(spec.count() * budget);
        for (int i = 0; i < n && particles.size() < MAX_PARTICLE_COUNT; i++) {
            var p = new Particle();
            p.kind = spec.kind();
            p.x = x + (random.nextDouble() - .5) * 2;
            p.y = y + (random.nextDouble() - .5) * 2;
            double a = spec.angle() + (random.nextDouble() - .5) * spec.spread();
            double s =
                    spec.speed() * (MIN_SPEED_FACTOR + random.nextDouble() * SPEED_SPREAD_FACTOR);
            p.vx = Math.cos(a) * s;
            p.vy = Math.sin(a) * s;
            p.color = spec.color();
            p.size = 1;
            Kind kind = spec.kind();
            p.life = kind.minLife + random.nextDouble() * kind.lifeSpread;
            p.gravity = kind.gravity;
            p.glow = kind.glow;
            switch (kind) {
                case SMOKE, STEAM -> p.size = PUFF_MIN_SIZE_PX + random.nextInt(PUFF_SIZE_COUNT);
                case DUST, DEBRIS, GOO, FLAME -> p.size = 1 + random.nextInt(GRAIN_SIZE_COUNT);
                case BUBBLE ->
                        p.size = random.nextInt(BIG_BUBBLE_ODDS) == 0 ? BIG_BUBBLE_SIZE_PX : 1;
                default -> {}
            }
            p.max = p.life;
            particles.add(p);
        }
    }

    /**
     * Bewegt alle Partikel um einen Schritt: Lebenszeit, Schwerkraft, seitliche Dämpfung und
     * Taumeln, Aufprall am Boden (Schleim legt dabei über die Fassade einen Fleck an und endet),
     * Platzen der Blasen an der Decke; danach fallen abgelaufene Partikel weg. Zieht nicht.
     *
     * @param dt Sekunden
     */
    void update(double dt) {
        for (var p : particles) {
            p.life -= dt;
            p.vy += p.gravity * dt;
            if (p.kind == Kind.SMOKE || p.kind == Kind.STEAM || p.kind == Kind.BUBBLE) {
                p.vx *= Math.exp(DRIFT_DAMPING_PER_SECOND * dt);
                if (p.kind == Kind.BUBBLE)
                    p.vx +=
                            Math.sin(p.life * WOBBLE_RADIANS_PER_SECOND)
                                    * WOBBLE_PX_PER_SECOND_SQUARED
                                    * dt;
            }
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            if ((p.kind == Kind.DEBRIS || p.kind == Kind.GOO || p.kind == Kind.SPARK)
                    && p.y > RoomArt.FLOOR) {
                p.y = RoomArt.FLOOR;
                if (p.kind == Kind.GOO) {
                    fx.decal(p.x, RoomArt.FLOOR, GOO_SPLAT_WIDTH_PX + p.size, p.color);
                    p.life = 0;
                } else {
                    p.vy = -Math.abs(p.vy) * BOUNCE_FACTOR;
                    p.vx *= BOUNCE_FRICTION_FACTOR;
                }
            }
            if (p.kind == Kind.BUBBLE && p.y < BUBBLE_CEILING_Y_PX) p.life = 0;
        }
        particles.removeIf(p -> p.life <= 0);
    }

    /**
     * Zeichnet alle Partikel in Erzeugungsreihenfolge; zieht nicht.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param camX Kameraversatz in Pixeln
     * @param camY senkrechter Versatz in Pixeln
     */
    void draw(Frame frame, Frame emissive, int camX, int camY) {
        var painters = new ParticlePainters(frame, emissive, camX, camY);
        for (var p : particles) painters.draw(p);
    }

    /**
     * Gibt den ersten glühenden Glut- und Flammenpartikeln Licht, höchstens {@link
     * #MAX_LIT_PARTICLE_COUNT}; die übrigen bleiben dunkel.
     *
     * @param lights Lichtkarte
     * @param camX Kameraversatz in Pixeln
     */
    void light(LightMap lights, int camX) {
        // Zähler der beleuchteten Partikel; verdeckt das Feld budget (Partikelbudget).
        int budget = 0;
        for (var p : particles)
            if (p.glow
                    && (p.kind == Kind.EMBER || p.kind == Kind.FLAME)
                    && budget++ < MAX_LIT_PARTICLE_COUNT)
                lights.point(
                        p.x - camX,
                        p.y,
                        LIGHT_RADIUS_PX,
                        p.color,
                        LIGHT_INTENSITY * p.life / p.max);
    }
}
