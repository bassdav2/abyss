package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Treffer an der Figur sowie Schild- und Blocktreffer: Funken, Trümmer, Wackeln,
 * Farbverschiebung, Bildblitz, Trefferpause und Meldungen; Blocktreffer halten sich an das
 * Effektbudget pro Bild ({@link EffectBudget}).
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class PlayerHitFeedback {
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

    /** Funken eines Treffers an der Figur. */
    private static final int PLAYER_HIT_SPARK_COUNT = 10;

    /** Grundtempo der Funken eines Treffers an der Figur in Pixeln je Sekunde. */
    private static final int PLAYER_HIT_SPARK_SPEED_PX_PER_SECOND = 120;

    /** Streuung der Funken eines Treffers an der Figur in Bogenmass. */
    private static final int PLAYER_HIT_SPARK_SPREAD_RADIANS = 3;

    /** Trümmer eines Treffers an der Figur. */
    private static final int PLAYER_HIT_DEBRIS_COUNT = 4;

    /** Grundtempo der Trümmer eines Treffers an der Figur in Pixeln je Sekunde. */
    private static final int PLAYER_HIT_DEBRIS_SPEED_PX_PER_SECOND = 90;

    /** Streuung der Trümmer eines Treffers an der Figur in Bogenmass. */
    private static final int PLAYER_HIT_DEBRIS_SPREAD_RADIANS = 2;

    /** Höhe der Schadenszahl an der Figur über dem Treffer in Pixeln. */
    private static final int PLAYER_HIT_NUMBER_HEIGHT_PX = 10;

    /** Anzeigedauer der Schadenszahl an der Figur in Sekunden. */
    private static final double PLAYER_HIT_NUMBER_SECONDS = .8;

    /** Funken eines Schild- oder Blocktreffers. */
    private static final int BLOCK_SPARK_COUNT = 8;

    /** Grundtempo der Blockfunken in Pixeln je Sekunde. */
    private static final int BLOCK_SPARK_SPEED_PX_PER_SECOND = 100;

    /** Streuung der Blockfunken in Bogenmass. */
    private static final int BLOCK_SPARK_SPREAD_RADIANS = 3;

    /** Startradius des Blockrings in Pixeln. */
    private static final int BLOCK_RING_START_PX = 4;

    /** Endradius des Blockrings in Pixeln. */
    private static final int BLOCK_RING_END_PX = 16;

    /** Dauer des Blockrings in Sekunden. */
    private static final double BLOCK_RING_SECONDS = .25;

    /** Höhe der Meldung «GEBLOCKT» über dem Treffer in Pixeln. */
    private static final int BLOCK_LABEL_HEIGHT_PX = 12;

    /** Anzeigedauer der Meldung «GEBLOCKT» in Sekunden. */
    private static final double BLOCK_LABEL_SECONDS = .6;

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
    PlayerHitFeedback(Effects fx, Camera camera, ScreenFeel feel, EffectBudget budget) {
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
        reactions.put(GameEvent.Type.PLAYER_HIT, this::playerHit);
        reactions.put(GameEvent.Type.SHIELD_HIT, this::block);
        reactions.put(GameEvent.Type.BLOCK, this::block);
    }

    private void playerHit(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.SPARK,
                x,
                y,
                PLAYER_HIT_SPARK_COUNT,
                PLAYER_HIT_SPARK_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                PLAYER_HIT_SPARK_SPREAD_RADIANS,
                Pal.RED_4);
        fx.burst(
                Effects.Kind.DEBRIS,
                x,
                y,
                PLAYER_HIT_DEBRIS_COUNT,
                PLAYER_HIT_DEBRIS_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                PLAYER_HIT_DEBRIS_SPREAD_RADIANS,
                Pal.STEEL_4);
        camera.shake(PLAYER_HIT_SHAKE_TRAUMA * context.shake());
        feel.aberration = PLAYER_HIT_ABERRATION_SECONDS;
        feel.flash = PLAYER_HIT_FLASH_SHARE;
        feel.flashColor = Pal.RED_3;
        feel.hitStop = Math.max(feel.hitStop, PLAYER_HIT_STOP_SECONDS);
        if (context.settings().damageNumbers())
            fx.text(
                    "-" + Math.round(e.amount()),
                    x,
                    y - PLAYER_HIT_NUMBER_HEIGHT_PX,
                    PLAYER_HIT_NUMBER_SECONDS,
                    Pal.RED_4,
                    1);
    }

    private void block(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        if (budget.countBlock() > BLOCK_LIMIT_COUNT) return;
        fx.burst(
                Effects.Kind.SPARK,
                x,
                y,
                BLOCK_SPARK_COUNT,
                BLOCK_SPARK_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                BLOCK_SPARK_SPREAD_RADIANS,
                Pal.TEAL_5);
        fx.ring(x, y, BLOCK_RING_START_PX, BLOCK_RING_END_PX, BLOCK_RING_SECONDS, Pal.TEAL_5);
        if (e.type() == GameEvent.Type.BLOCK
                && budget.blocks() == FIRST_BLOCK_COUNT
                && feel.time - budget.lastBlockLabelSeconds() > BLOCK_LABEL_GAP_SECONDS) {
            budget.rememberBlockLabel(feel.time);
            fx.text("GEBLOCKT", x, y - BLOCK_LABEL_HEIGHT_PX, BLOCK_LABEL_SECONDS, Pal.TEAL_5, 1);
        }
    }
}
