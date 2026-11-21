package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Treffer: Funken, Schadenszahlen, Trefferpausen und Kamerawackeln bei Treffern,
 * kritischen Treffern, Treffern an der Figur sowie Schild- und Blocktreffern; hält sich an das
 * gemeinsame Effektbudget pro Bild ({@link EffectBudget}). Treffer und kritische Treffer zählen
 * gemeinsam.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class HitFeedback {
    /** Pixel je Welteinheit ({@link WorldUnits#PIXELS_PER_UNIT}). */
    private static final double PX = WorldUnits.PIXELS_PER_UNIT;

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

    /** Trauma (0 bis 1) eines Treffers an der Figur vor dem Wackelfaktor der Einstellungen. */
    private static final double PLAYER_HIT_SHAKE_TRAUMA = .35;

    /** Dauer der Farbverschiebung nach einem Treffer an der Figur in Sekunden. */
    private static final double PLAYER_HIT_ABERRATION_SECONDS = .25;

    /** Stärke des roten Bildblitzes nach einem Treffer an der Figur (0 bis 1). */
    private static final double PLAYER_HIT_FLASH_SHARE = .18;

    /** Trefferpause eines Treffers an der Figur in Sekunden. */
    private static final double PLAYER_HIT_STOP_SECONDS = .06;

    /** Schild- und Blocktreffer pro Bild, bis zu denen Funken und Ring erscheinen. */
    private static final int BLOCK_LIMIT_COUNT = 3;

    /** Zählerstand des ersten Blocks im Bild; nur er darf «GEBLOCKT» zeigen. */
    private static final int FIRST_BLOCK_COUNT = 1;

    /** Mindestabstand zweier Meldungen «GEBLOCKT» in Sekunden der Uhr von {@link ScreenFeel}. */
    private static final double BLOCK_LABEL_GAP_SECONDS = .35;

    /** Betrag, ab dem die Schadenszahl in Millionen erscheint. */
    private static final int MILLION = 1_000_000;

    /** {@link #MILLION} als Gleitkommazahl; Teiler der Millionenanzeige. */
    private static final double MILLION_D = MILLION;

    /** Betrag, ab dem die Schadenszahl in Tausendern erscheint. */
    private static final int THOUSANDS_FROM = 10_000;

    /** Teiler der Tausenderanzeige. */
    private static final int THOUSAND = 1000;

    /** Neigung der Trefferfunken gegen die Waagrechte in Bogenmass, weg von der Figur. */
    private static final double SPARK_TILT_RADIANS = .3;

    private final Effects fx;
    private final Camera camera;
    private final ScreenFeel feel;
    private final EffectBudget budget;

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
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.HIT, this::hit);
        reactions.put(GameEvent.Type.CRIT, this::crit);
        reactions.put(GameEvent.Type.PLAYER_HIT, this::playerHit);
        reactions.put(GameEvent.Type.SHIELD_HIT, this::block);
        reactions.put(GameEvent.Type.BLOCK, this::block);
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
                    budget.hits() <= HIT_DENSE_SPARK_LIMIT_COUNT ? 6 : 2,
                    110,
                    direction(context.run(), x),
                    1.6,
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
                    number(e.amount()),
                    x + r.nextInt(NUMBER_JITTER_RANGE_PX) - NUMBER_JITTER_HALF_RANGE_PX,
                    y - 6,
                    .6,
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
                        ? Pal.prism(feel.time * 2 + x * CRIT_PRISM_PHASE_PER_PX)
                        : tier == VIOLET_CRIT_TIER ? Pal.VIOLET_4 : Pal.RUST_6;
        if (budget.countHit() <= CRIT_SPARK_LIMIT_COUNT) {
            fx.burst(
                    Effects.Kind.SPARK,
                    x,
                    y,
                    12,
                    170,
                    direction(context.run(), x),
                    1.9,
                    Pal.RUST_7);
            fx.burst(Effects.Kind.STAR, x, y, 3 * tier, 40, -Math.PI / 2, 2, color);
            fx.flash(x, y, 40 + 14 * tier, color, .8, .12);
        }
        if (budget.hits() <= CRIT_IMPACT_LIMIT_COUNT) {
            feel.hitStop = Math.max(feel.hitStop, CRIT_HIT_STOP_SECONDS);
            camera.shake(CRIT_SHAKE_TRAUMA * context.shake());
        }
        if (context.settings().damageNumbers() && budget.hits() <= CRIT_NUMBER_LIMIT_COUNT)
            fx.text(
                    number(e.amount())
                            + (tier >= PRISM_CRIT_TIER
                                    ? "!!!"
                                    : tier == VIOLET_CRIT_TIER ? "!!" : "!"),
                    x,
                    y - 8,
                    .8,
                    color,
                    2);
    }

    private void playerHit(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SPARK, x, y, 10, 120, -Math.PI / 2, 3, Pal.RED_4);
        fx.burst(Effects.Kind.DEBRIS, x, y, 4, 90, -Math.PI / 2, 2, Pal.STEEL_4);
        camera.shake(PLAYER_HIT_SHAKE_TRAUMA * context.shake());
        feel.aberration = PLAYER_HIT_ABERRATION_SECONDS;
        feel.flash = PLAYER_HIT_FLASH_SHARE;
        feel.flashColor = Pal.RED_3;
        feel.hitStop = Math.max(feel.hitStop, PLAYER_HIT_STOP_SECONDS);
        if (context.settings().damageNumbers())
            fx.text("-" + Math.round(e.amount()), x, y - 10, .8, Pal.RED_4, 1);
    }

    private void block(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        if (budget.countBlock() > BLOCK_LIMIT_COUNT) return;
        fx.burst(Effects.Kind.SPARK, x, y, 8, 100, -Math.PI / 2, 3, Pal.TEAL_5);
        fx.ring(x, y, 4, 16, .25, Pal.TEAL_5);
        if (e.type() == GameEvent.Type.BLOCK
                && budget.blocks() == FIRST_BLOCK_COUNT
                && feel.time - budget.lastBlockLabelSeconds() > BLOCK_LABEL_GAP_SECONDS) {
            budget.rememberBlockLabel(feel.time);
            fx.text("GEBLOCKT", x, y - 12, .6, Pal.TEAL_5, 1);
        }
    }

    /**
     * Kürzt eine Schadenszahl: ab zehntausend mit K, ab einer Million mit M und einer
     * Nachkommastelle im Format der Standardsprache der JVM.
     *
     * @param amount Schaden, wird gerundet
     * @return Anzeigetext der Zahl
     */
    static String number(double amount) {
        long value = Math.round(amount);
        if (value >= MILLION) return String.format("%.1fM", value / MILLION_D);
        if (value >= THOUSANDS_FROM) return (value / THOUSAND) + "K";
        return Long.toString(value);
    }

    /**
     * Liefert die Richtung der Trefferfunken, schräg von der Figur weg.
     *
     * @param run laufender Tauchgang
     * @param x Lage des Treffers in Pixeln der Pixelwelt
     * @return Winkel in Bogenmass
     */
    private double direction(GameRun run, double x) {
        return x >= run.player().x() * PX ? -SPARK_TILT_RADIANS : Math.PI + SPARK_TILT_RADIANS;
    }
}
