package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Treffer an Gegnern: Funken, Schadenszahlen, Trefferpausen und Kamerawackeln bei
 * Treffern und kritischen Treffern; hält sich an das gemeinsame Effektbudget pro Bild ({@link
 * EffectBudget}). Treffer und kritische Treffer zählen gemeinsam. Treffer an der Figur und
 * Blocktreffer trägt {@link PlayerHitFeedback} mit ein.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class HitFeedback {
    /** Pixel je Welteinheit ({@link WorldUnits#PIXELS_PER_UNIT}). */
    private static final double PIXELS_PER_UNIT = WorldUnits.PIXELS_PER_UNIT;

    /** Treffer pro Bild, bis zu denen ein gewöhnlicher Treffer Funken sprüht. */
    private static final int HIT_SPARK_LIMIT_COUNT = 24;

    /** Treffer pro Bild mit vollem Funkenstoss; danach nur noch wenige Funken. */
    private static final int HIT_DENSE_SPARK_LIMIT_COUNT = 8;

    /** Treffer pro Bild, bis zu denen ein gewöhnlicher Treffer Trefferpause und Wackeln auslöst. */
    private static final int HIT_IMPACT_LIMIT_COUNT = 2;

    /** Trefferpause eines gewöhnlichen Treffers in Sekunden. */
    private static final double HIT_STOP_SECONDS = .035;

    /** Trauma (0 bis 1) eines gewöhnlichen Treffers vor dem Wackelfaktor der Einstellungen. */
    private static final double HIT_SHAKE_TRAUMA = .06;

    /** Kleinster Brandschaden, der als Zahl erscheint; Brand darunter bleibt stumm. */
    private static final int BURN_NUMBER_MIN_AMOUNT = 1;

    /** Treffer pro Bild, bis zu denen gewöhnliche Treffer eine Schadenszahl zeigen. */
    private static final int HIT_NUMBER_LIMIT_COUNT = 14;

    /** Breite der zufälligen Verschiebung einer Schadenszahl in Pixeln (Grenze des Zufallszugs). */
    private static final int NUMBER_JITTER_RANGE_PX = 7;

    /** Halbe Breite der Verschiebung einer Schadenszahl in Pixeln; zentriert den Zufallszug. */
    private static final int NUMBER_JITTER_HALF_RANGE_PX = 3;

    /** Stufe eines kritischen Treffers ohne Stufenangabe im Text. */
    private static final int BASE_CRIT_TIER = 1;

    /** Krit-Stufe mit violetter Farbe und doppeltem Ausrufezeichen. */
    private static final int VIOLET_CRIT_TIER = 2;

    /** Krit-Stufe, ab der die Farbe schillert und drei Ausrufezeichen erscheinen. */
    private static final int PRISM_CRIT_TIER = 3;

    /** Phasenversatz der schillernden Krit-Farbe je Pixel waagrechter Lage. */
    private static final double CRIT_PRISM_PHASE_PER_PX = .01;

    /** Treffer pro Bild, bis zu denen ein kritischer Treffer Funken, Sterne und Blitz zeigt. */
    private static final int CRIT_SPARK_LIMIT_COUNT = 30;

    /** Treffer pro Bild, bis zu denen ein kritischer Treffer Trefferpause und Wackeln auslöst. */
    private static final int CRIT_IMPACT_LIMIT_COUNT = 6;

    /** Trefferpause eines kritischen Treffers in Sekunden. */
    private static final double CRIT_HIT_STOP_SECONDS = .07;

    /** Trauma (0 bis 1) eines kritischen Treffers vor dem Wackelfaktor der Einstellungen. */
    private static final double CRIT_SHAKE_TRAUMA = .14;

    /** Treffer pro Bild, bis zu denen kritische Treffer eine Schadenszahl zeigen. */
    private static final int CRIT_NUMBER_LIMIT_COUNT = 20;

    /** Neigung der Trefferfunken gegen die Waagrechte in Bogenmass, weg von der Figur. */
    private static final double SPARK_TILT_RADIANS = .3;

    /** Funken eines gewöhnlichen Treffers, solange das Bild wenige Treffer zählt. */
    private static final int HIT_DENSE_SPARK_COUNT = 6;

    /** Grundtempo der Funken eines gewöhnlichen Treffers in Pixeln je Sekunde. */
    private static final int HIT_SPARK_SPEED_PX_PER_SECOND = 110;

    /** Streuung der Funken eines gewöhnlichen Treffers in Bogenmass. */
    private static final double HIT_SPARK_SPREAD_RADIANS = 1.6;

    /** Höhe der Schadenszahl eines gewöhnlichen Treffers über dem Treffer in Pixeln. */
    private static final int HIT_NUMBER_HEIGHT_PX = 6;

    /** Anzeigedauer der Schadenszahl eines gewöhnlichen Treffers in Sekunden. */
    private static final double HIT_NUMBER_SECONDS = .6;

    /** Fortschritt der schillernden Krit-Farbe im Spektrum je Sekunde der Bilduhr. */
    private static final int CRIT_PRISM_PHASE_PER_SECOND = 2;

    /** Funken eines kritischen Treffers. */
    private static final int CRIT_SPARK_COUNT = 12;

    /** Grundtempo der Funken eines kritischen Treffers in Pixeln je Sekunde. */
    private static final int CRIT_SPARK_SPEED_PX_PER_SECOND = 170;

    /** Streuung der Funken eines kritischen Treffers in Bogenmass. */
    private static final double CRIT_SPARK_SPREAD_RADIANS = 1.9;

    /** Sterne eines kritischen Treffers je Krit-Stufe. */
    private static final int CRIT_STARS_PER_TIER_COUNT = 3;

    /** Grundtempo der Sterne eines kritischen Treffers in Pixeln je Sekunde. */
    private static final int CRIT_STAR_SPEED_PX_PER_SECOND = 40;

    /** Streuung der Sterne eines kritischen Treffers in Bogenmass. */
    private static final int CRIT_STAR_SPREAD_RADIANS = 2;

    /** Grundradius des Lichts eines kritischen Treffers in Pixeln. */
    private static final int CRIT_FLASH_RADIUS_PX = 40;

    /** Zuschlag zum Radius des Krit-Lichts je Krit-Stufe in Pixeln. */
    private static final int CRIT_FLASH_RADIUS_PER_TIER_PX = 14;

    /** Helligkeit des Lichts eines kritischen Treffers zu Beginn. */
    private static final double CRIT_FLASH_INTENSITY = .8;

    /** Dauer des Lichts eines kritischen Treffers in Sekunden. */
    private static final double CRIT_FLASH_SECONDS = .12;

    /** Höhe der Schadenszahl eines kritischen Treffers über dem Treffer in Pixeln. */
    private static final int CRIT_NUMBER_HEIGHT_PX = 8;

    /** Anzeigedauer der Schadenszahl eines kritischen Treffers in Sekunden. */
    private static final double CRIT_NUMBER_SECONDS = .8;

    /** Vergrösserung der Schrift für die Schadenszahl eines kritischen Treffers. */
    private static final int CRIT_NUMBER_TEXT_SCALE = 2;

    private final Effects fx;
    private final Camera camera;
    private final ScreenFeel feel;
    private final EffectBudget budget;
    private final PlayerHitFeedback playerHits;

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
        this.playerHits = new PlayerHitFeedback(fx, camera, feel, budget);
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.HIT, this::hit);
        reactions.put(GameEvent.Type.CRIT, this::crit);
        playerHits.register(reactions);
    }

    /**
     * Reagiert auf einen gewöhnlichen Treffer; Brandschaden ({@code "BURN"}) zeigt keine Funken.
     * Zieht nach dem Funkenstoss einen Zug aus dem Zufallsstrom für die Lage der Schadenszahl, wenn
     * sie erscheint.
     */
    private void hit(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        var r = context.random();
        boolean burn = "BURN".equals(e.text());
        budget.countHit();
        if (!burn && budget.hits() <= HIT_SPARK_LIMIT_COUNT) {
            fx.burst(
                    Effects.Kind.SPARK,
                    x,
                    y,
                    budget.hits() <= HIT_DENSE_SPARK_LIMIT_COUNT ? HIT_DENSE_SPARK_COUNT : 2,
                    HIT_SPARK_SPEED_PX_PER_SECOND,
                    direction(context.run(), x),
                    HIT_SPARK_SPREAD_RADIANS,
                    Pal.RUST_7);
            if (budget.hits() <= HIT_IMPACT_LIMIT_COUNT) {
                feel.hitStop = Math.max(feel.hitStop, HIT_STOP_SECONDS);
                camera.shake(HIT_SHAKE_TRAUMA * context.shake());
            }
        }
        // In riesigen Schwärmen nur ein Teil der Zahlen, sonst wird das Bild unlesbar.
        if (context.settings().damageNumbers()
                && (e.amount() >= BURN_NUMBER_MIN_AMOUNT || !burn)
                && budget.hits() <= HIT_NUMBER_LIMIT_COUNT)
            fx.text(
                    DamageNumbers.number(e.amount()),
                    x + r.nextInt(NUMBER_JITTER_RANGE_PX) - NUMBER_JITTER_HALF_RANGE_PX,
                    y - HIT_NUMBER_HEIGHT_PX,
                    HIT_NUMBER_SECONDS,
                    burn ? Pal.RUST_5 : Pal.BONE,
                    1);
    }

    /**
     * Reagiert auf einen kritischen Treffer; die Stufe steht als letzte Ziffer nach {@code "#"} im
     * Text und bestimmt Farbe, Sterne, Blitz und Ausrufezeichen.
     */
    private void crit(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        int tier =
                e.text().contains("#")
                        ? e.text().charAt(e.text().length() - 1) - '0'
                        : BASE_CRIT_TIER;
        int color =
                tier >= PRISM_CRIT_TIER
                        ? Pal.prism(
                                feel.time * CRIT_PRISM_PHASE_PER_SECOND
                                        + x * CRIT_PRISM_PHASE_PER_PX)
                        : tier == VIOLET_CRIT_TIER ? Pal.VIOLET_4 : Pal.RUST_6;
        if (budget.countHit() <= CRIT_SPARK_LIMIT_COUNT) critSparks(context, x, y, tier, color);
        if (budget.hits() <= CRIT_IMPACT_LIMIT_COUNT) {
            feel.hitStop = Math.max(feel.hitStop, CRIT_HIT_STOP_SECONDS);
            camera.shake(CRIT_SHAKE_TRAUMA * context.shake());
        }
        if (context.settings().damageNumbers() && budget.hits() <= CRIT_NUMBER_LIMIT_COUNT)
            critNumber(e, x, y, tier, color);
    }

    /** Sprüht Funken, Sterne und Licht eines kritischen Treffers; die Stufe vermehrt beides. */
    private void critSparks(EventContext context, double x, double y, int tier, int color) {
        fx.burst(
                Effects.Kind.SPARK,
                x,
                y,
                CRIT_SPARK_COUNT,
                CRIT_SPARK_SPEED_PX_PER_SECOND,
                direction(context.run(), x),
                CRIT_SPARK_SPREAD_RADIANS,
                Pal.RUST_7);
        fx.burst(
                Effects.Kind.STAR,
                x,
                y,
                CRIT_STARS_PER_TIER_COUNT * tier,
                CRIT_STAR_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                CRIT_STAR_SPREAD_RADIANS,
                color);
        fx.flash(
                x,
                y,
                CRIT_FLASH_RADIUS_PX + CRIT_FLASH_RADIUS_PER_TIER_PX * tier,
                color,
                CRIT_FLASH_INTENSITY,
                CRIT_FLASH_SECONDS);
    }

    /** Zeigt die Schadenszahl eines kritischen Treffers mit Ausrufezeichen je nach Stufe. */
    private void critNumber(GameEvent e, double x, double y, int tier, int color) {
        fx.text(
                DamageNumbers.number(e.amount())
                        + (tier >= PRISM_CRIT_TIER ? "!!!" : tier == VIOLET_CRIT_TIER ? "!!" : "!"),
                x,
                y - CRIT_NUMBER_HEIGHT_PX,
                CRIT_NUMBER_SECONDS,
                color,
                CRIT_NUMBER_TEXT_SCALE);
    }

    /**
     * Liefert die Richtung der Trefferfunken, schräg von der Figur weg.
     *
     * @param run laufender Tauchgang
     * @param x Lage des Treffers in Pixeln der Pixelwelt
     * @return Winkel in Bogenmass
     */
    private double direction(GameRun run, double x) {
        return x >= run.view().player().x() * PIXELS_PER_UNIT
                ? -SPARK_TILT_RADIANS
                : Math.PI + SPARK_TILT_RADIANS;
    }
}
