package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.pixel.Viewport.HEIGHT_PX;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_PX;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PostProcess;

/**
 * Bearbeitet die beleuchtete Pixelwelt nach: Bloom, Farbstimmung der Sektion mit Abgrund-Tönung,
 * Vignetten für Tinte und niedrige Gesundheit, Aberration, Bildblitz und Schlagseite.
 *
 * <p>Nicht zuständig für die Schottblende ({@link RoomTransition}).
 */
final class ScreenFinish {
    /**
     * Anteil der Höchstgesundheit, unter dem die Warnung bei niedriger Gesundheit gilt; aus {@link
     * HudStyle#LOW_HEALTH_SHARE}.
     */
    private static final double LOW_HEALTH_SHARE = HudStyle.LOW_HEALTH_SHARE;

    /** Kreisfrequenz des Pulsierens bei niedriger Gesundheit in Bogenmass je Sekunde. */
    private static final int LOW_HEALTH_PULSE_RADIANS_PER_SECOND = 5;

    /** Grundstärke der roten Vignette bei niedriger Gesundheit (0 bis 1). */
    private static final double LOW_HEALTH_VIGNETTE_BASE = .35;

    /** Ausschlag der roten Vignette mit dem Puls (0 bis 1). */
    private static final double LOW_HEALTH_VIGNETTE_SWING = .2;

    /** Stärke des Bloom aus der Leuchtebene. */
    private static final double BLOOM_STRENGTH = .85;

    /** Grösste Abgrund-Tönung der Farbstimmung (0 bis 1). */
    private static final double ABYSS_TINT_MAX_SHARE = .55;

    /** Abgrund-Tönung je Eskalationsstufe (0 bis 1). */
    private static final double ABYSS_TINT_PER_ESCALATION = .02;

    /** Schattenfarbe, zu der die Abgrund-Tönung mischt. */
    private static final int ABYSS_SHADOW = 0xFF2A0A30;

    /** Lichtfarbe, zu der die Abgrund-Tönung mischt. */
    private static final int ABYSS_HIGHLIGHT = 0xFFFFB8F0;

    /** Faktor der Abgrund-Tönung für die Lichtfarbe. */
    private static final double ABYSS_HIGHLIGHT_FACTOR = .6;

    /** Stärke der Farbstimmung (0 bis 1). */
    private static final double GRADE_STRENGTH = .8;

    /** Grundstärke der dunklen Vignette ohne Tinte (0 bis 1). */
    private static final double INK_VIGNETTE_BASE = .55;

    /** Zusätzliche Stärke der dunklen Vignette bei voller Tintenwolke (0 bis 1). */
    private static final double INK_VIGNETTE_PER_INK = .35;

    /** Aberrationsstärke, ab der die Farbkanäle zwei statt einen Pixel auseinanderliegen. */
    private static final double STRONG_ABERRATION_THRESHOLD = .12;

    /** Kanalversatz bei starker Aberration in Pixeln. */
    private static final int STRONG_ABERRATION_PX = 2;

    /** Kanalversatz bei schwacher Aberration in Pixeln. */
    private static final int WEAK_ABERRATION_PX = 1;

    /** Grösste Stärke des Bildblitzes (0 bis 1). */
    private static final double FLASH_MAX_SHARE = .6;

    /** Neigung, unter der die Schlagseite nicht gezeichnet wird. */
    private static final double TILT_DEAD_ZONE = .02;

    /** Spaltenversatz der Schlagseite am Bildrand bei voller Neigung in Pixeln. */
    private static final int TILT_MAX_SHIFT_PX = 6;

    private final Frame frame;
    private final Frame emissive;
    private final PostProcess post;
    private final ScreenFeel feel;

    /** Phase des Pulsierens bei niedriger Gesundheit in Bogenmass; steht bei voller Gesundheit. */
    private double lowHealthPulse;

    /** Zwischenspeicher der Schlagseite; wächst einmal auf die Grösse der Pixelwelt. */
    private int[] tiltBuffer = new int[0];

    /**
     * Legt die Nachbearbeitung auf den Ebenen der Zeichenfläche an.
     *
     * @param canvas Zeichenfläche mit Farbebene und Leuchtebene der Pixelwelt
     * @param post Nachbearbeitung, mit dem Renderer und der Bootsszene geteilt (Farbstimmung mit
     *     Zwischenspeicher)
     * @param feel Bildwirkungen mit Aberration und Bildblitz; nur gelesen
     */
    ScreenFinish(WorldCanvas canvas, PostProcess post, ScreenFeel feel) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
        this.post = post;
        this.feel = feel;
    }

    /**
     * Lässt den Puls der Warnung bei niedriger Gesundheit weiterlaufen; bei mehr als {@value
     * #LOW_HEALTH_SHARE} der Höchstgesundheit steht er.
     *
     * @param p Spielfigur
     * @param dt reale Sekunden seit dem letzten Aufruf
     */
    void update(Player p, double dt) {
        lowHealthPulse +=
                dt
                        * (p.health() < p.maxHealth() * LOW_HEALTH_SHARE
                                ? LOW_HEALTH_PULSE_RADIANS_PER_SECOND
                                : 0);
    }

    /**
     * Bearbeitet die beleuchtete Pixelwelt in dieser Folge nach: Bloom, Farbstimmung der Sektion
     * ({@link SectorGrade}, je Bild neu gelesen und mit der Abgrund-Tönung in lokalen Variablen
     * gemischt), dunkle Vignette mit Tinte, rote Vignette bei niedriger Gesundheit, Aberration,
     * Bildblitz und Schlagseite. Die Folge ist Verhalten; zieht keinen Zufall.
     *
     * @param run laufender Tauchgang
     * @param calm ruhige Darstellung; lässt Aberration und Schlagseite weg
     */
    void apply(GameRun run, boolean calm) {
        post.bloom(frame, emissive, BLOOM_STRENGTH);
        int sector = run.view().room().sector();
        var grade = SectorGrade.of(sector);
        int shadow = grade.shadow();
        int highlight = grade.highlight();
        // Eskalation: das Licht kippt mit jedem Raum weiter ins Violette des Abgrunds.
        double abyss =
                Math.min(ABYSS_TINT_MAX_SHARE, run.view().escalation() * ABYSS_TINT_PER_ESCALATION);
        if (abyss > 0) {
            shadow = Pal.mix(shadow, ABYSS_SHADOW, abyss);
            highlight = Pal.mix(highlight, ABYSS_HIGHLIGHT, abyss * ABYSS_HIGHLIGHT_FACTOR);
        }
        post.grade(frame, shadow, highlight, GRADE_STRENGTH, 0);
        double lowHealth =
                run.view().player().health() < run.view().player().maxHealth() * LOW_HEALTH_SHARE
                        ? LOW_HEALTH_VIGNETTE_BASE
                                + LOW_HEALTH_VIGNETTE_SWING * Math.sin(lowHealthPulse)
                        : 0;
        post.vignette(frame, INK_VIGNETTE_BASE + INK_VIGNETTE_PER_INK * run.view().ink(), Pal.INK);
        if (lowHealth > 0) post.vignette(frame, lowHealth, Pal.RED_1);
        if (feel.aberration > 0 && !calm)
            post.aberration(
                    frame,
                    feel.aberration > STRONG_ABERRATION_THRESHOLD
                            ? STRONG_ABERRATION_PX
                            : WEAK_ABERRATION_PX);
        if (feel.flash > 0)
            post.flash(frame, feel.flashColor, Math.min(FLASH_MAX_SHARE, feel.flash));
        if (!calm) tilt(run.view().listTilt());
    }

    /**
     * Schlagseite: verschiebt die Spalten gegeneinander, das Bild wirkt gekippt.
     *
     * @param amount Neigung -1 bis 1; am Bildrand verschiebt sie um bis zu sechs Pixel
     */
    private void tilt(double amount) {
        if (Math.abs(amount) < TILT_DEAD_ZONE) return;
        int[] px = frame.pixels();
        if (tiltBuffer.length != px.length) tiltBuffer = new int[px.length];
        System.arraycopy(px, 0, tiltBuffer, 0, px.length);
        for (int x = 0; x < WIDTH_PX; x++) {
            int offset =
                    (int)
                            Math.round(
                                    amount
                                            * TILT_MAX_SHIFT_PX
                                            * (x - WIDTH_PX / 2.0)
                                            / (WIDTH_PX / 2.0));
            for (int y = 0; y < HEIGHT_PX; y++) {
                int sy = Math.max(0, Math.min(HEIGHT_PX - 1, y - offset));
                px[y * WIDTH_PX + x] = tiltBuffer[sy * WIDTH_PX + x];
            }
        }
    }
}
