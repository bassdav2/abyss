package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf den Aufstieg der Figur: Ringe, Sterne, Licht, Bildblitz und Banner bei Level-Up,
 * Synergie und Evolution. Die Gruppen {@link LootFeedback} und {@link OutcomeFeedback} trägt sie
 * mit ein.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class ProgressFeedback {
    /** Mindeststärke des violetten Bildblitzes beim Level-Up (0 bis 1). */
    private static final double LEVEL_UP_FLASH_SHARE = .2;

    /** Anzeigedauer des Levelbanners in Sekunden. */
    private static final double LEVEL_UP_BANNER_SECONDS = 1.6;

    /** Mindeststärke des violetten Bildblitzes bei einer Synergie (0 bis 1). */
    private static final double SYNERGY_FLASH_SHARE = .12;

    /** Schillernde Ringe bei einer Evolution. */
    private static final int EVOLUTION_RING_COUNT = 6;

    /**
     * {@link #EVOLUTION_RING_COUNT} als Gleitkommazahl; verteilt die Farben der Ringe über das
     * Spektrum.
     */
    private static final double EVOLUTION_RING_COUNT_D = EVOLUTION_RING_COUNT;

    /** Mindeststärke des Bildblitzes bei einer Evolution (0 bis 1). */
    private static final double EVOLUTION_FLASH_SHARE = .5;

    /** Trauma (0 bis 1) einer Evolution vor dem Wackelfaktor der Einstellungen. */
    private static final double EVOLUTION_SHAKE_TRAUMA = .4;

    /** Anzeigedauer des Evolutionsbanners in Sekunden. */
    private static final double EVOLUTION_BANNER_SECONDS = 2.8;

    /** Startradius des äusseren Rings beim Level-Up in Pixeln. */
    private static final int LEVEL_UP_OUTER_RING_START_PX = 6;

    /** Endradius des äusseren Rings beim Level-Up in Pixeln. */
    private static final int LEVEL_UP_OUTER_RING_END_PX = 70;

    /** Dauer des äusseren Rings beim Level-Up in Sekunden. */
    private static final double LEVEL_UP_OUTER_RING_SECONDS = .6;

    /** Startradius des inneren Rings beim Level-Up in Pixeln. */
    private static final int LEVEL_UP_INNER_RING_START_PX = 4;

    /** Endradius des inneren Rings beim Level-Up in Pixeln. */
    private static final int LEVEL_UP_INNER_RING_END_PX = 40;

    /** Dauer des inneren Rings beim Level-Up in Sekunden. */
    private static final double LEVEL_UP_INNER_RING_SECONDS = .45;

    /** Sterne beim Level-Up. */
    private static final int LEVEL_UP_STAR_COUNT = 24;

    /** Grundtempo der Sterne beim Level-Up in Pixeln je Sekunde. */
    private static final int LEVEL_UP_STAR_SPEED_PX_PER_SECOND = 110;

    /**
     * Streuung in Bogenmass für Partikel in alle Richtungen, knapp ein Vollkreis; aus {@link
     * Effects#FULL_SPREAD_RADIANS}.
     */
    private static final double FULL_SPREAD_RADIANS = Effects.FULL_SPREAD_RADIANS;

    /** Radius des Lichts beim Level-Up in Pixeln. */
    private static final int LEVEL_UP_LIGHT_RADIUS_PX = 60;

    /** Dauer des Lichts beim Level-Up in Sekunden. */
    private static final double LEVEL_UP_LIGHT_SECONDS = .25;

    /** Sterne bei einer Synergie. */
    private static final int SYNERGY_STAR_COUNT = 30;

    /** Grundtempo der Sterne bei einer Synergie in Pixeln je Sekunde. */
    private static final int SYNERGY_STAR_SPEED_PX_PER_SECOND = 110;

    /** Startradius des äusseren Rings bei einer Synergie in Pixeln. */
    private static final int SYNERGY_OUTER_RING_START_PX = 6;

    /** Endradius des äusseren Rings bei einer Synergie in Pixeln. */
    private static final int SYNERGY_OUTER_RING_END_PX = 46;

    /** Dauer des äusseren Rings bei einer Synergie in Sekunden. */
    private static final double SYNERGY_OUTER_RING_SECONDS = .7;

    /** Startradius des inneren, weissen Rings bei einer Synergie in Pixeln. */
    private static final int SYNERGY_INNER_RING_START_PX = 2;

    /** Endradius des inneren Rings bei einer Synergie in Pixeln. */
    private static final int SYNERGY_INNER_RING_END_PX = 30;

    /** Dauer des inneren Rings bei einer Synergie in Sekunden. */
    private static final double SYNERGY_INNER_RING_SECONDS = .5;

    /** Startradius der schillernden Ringe einer Evolution in Pixeln. */
    private static final int EVOLUTION_RING_START_PX = 3;

    /** Endradius des ersten schillernden Rings einer Evolution in Pixeln. */
    private static final int EVOLUTION_RING_END_PX = 20;

    /** Zuwachs des Endradius von Ring zu Ring einer Evolution in Pixeln. */
    private static final int EVOLUTION_RING_END_STEP_PX = 16;

    /** Dauer des ersten schillernden Rings einer Evolution in Sekunden. */
    private static final double EVOLUTION_RING_SECONDS = .5;

    /** Zuwachs der Dauer von Ring zu Ring einer Evolution in Sekunden. */
    private static final double EVOLUTION_RING_STEP_SECONDS = .1;

    /** Sterne einer Evolution. */
    private static final int EVOLUTION_STAR_COUNT = 40;

    /** Grundtempo der Sterne einer Evolution in Pixeln je Sekunde. */
    private static final int EVOLUTION_STAR_SPEED_PX_PER_SECOND = 140;

    private final Effects fx;
    private final Camera camera;
    private final HudRenderer hud;
    private final ScreenFeel feel;
    private final LootFeedback loot;
    private final OutcomeFeedback outcome;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param camera Kamera für das Wackeln
     * @param hud Anzeige für Meldungen und Banner
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     */
    ProgressFeedback(Effects fx, Camera camera, HudRenderer hud, ScreenFeel feel) {
        this.fx = fx;
        this.camera = camera;
        this.hud = hud;
        this.feel = feel;
        this.loot = new LootFeedback(fx, hud);
        this.outcome = new OutcomeFeedback(fx, camera, hud, feel);
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.LEVEL_UP, this::levelUp);
        reactions.put(GameEvent.Type.SYNERGY, this::synergy);
        reactions.put(GameEvent.Type.EVOLUTION, this::evolution);
        loot.register(reactions);
        outcome.register(reactions);
    }

    private void levelUp(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        fx.ring(
                px,
                py,
                LEVEL_UP_OUTER_RING_START_PX,
                LEVEL_UP_OUTER_RING_END_PX,
                LEVEL_UP_OUTER_RING_SECONDS,
                Pal.VIOLET_4);
        fx.ring(
                px,
                py,
                LEVEL_UP_INNER_RING_START_PX,
                LEVEL_UP_INNER_RING_END_PX,
                LEVEL_UP_INNER_RING_SECONDS,
                Pal.VIOLET_5);
        fx.burst(
                Effects.Kind.STAR,
                px,
                py,
                LEVEL_UP_STAR_COUNT,
                LEVEL_UP_STAR_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.VIOLET_5);
        fx.flash(px, py, LEVEL_UP_LIGHT_RADIUS_PX, Pal.VIOLET_4, 1, LEVEL_UP_LIGHT_SECONDS);
        feel.flash = Math.max(feel.flash, LEVEL_UP_FLASH_SHARE);
        feel.flashColor = Pal.VIOLET_4;
        hud.banner(
                "LEVEL " + (int) e.amount(),
                "Wähle ein Upgrade",
                Pal.VIOLET_4,
                LEVEL_UP_BANNER_SECONDS);
    }

    private void synergy(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        fx.burst(
                Effects.Kind.STAR,
                px,
                py,
                SYNERGY_STAR_COUNT,
                SYNERGY_STAR_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.VIOLET_4);
        fx.ring(
                px,
                py,
                SYNERGY_OUTER_RING_START_PX,
                SYNERGY_OUTER_RING_END_PX,
                SYNERGY_OUTER_RING_SECONDS,
                Pal.VIOLET_4);
        fx.ring(
                px,
                py,
                SYNERGY_INNER_RING_START_PX,
                SYNERGY_INNER_RING_END_PX,
                SYNERGY_INNER_RING_SECONDS,
                Pal.WHITE);
        feel.flash = Math.max(feel.flash, SYNERGY_FLASH_SHARE);
        feel.flashColor = Pal.VIOLET_4;
        String effect = "";
        for (var synergy : Synergy.values())
            if (synergy.title().equals(e.text())) effect = synergy.effect();
        hud.toast("SYNERGIE: " + e.text() + " · " + effect, Pal.VIOLET_4);
    }

    private void evolution(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        for (int i = 0; i < EVOLUTION_RING_COUNT; i++)
            fx.ring(
                    px,
                    py,
                    EVOLUTION_RING_START_PX,
                    EVOLUTION_RING_END_PX + i * EVOLUTION_RING_END_STEP_PX,
                    EVOLUTION_RING_SECONDS + i * EVOLUTION_RING_STEP_SECONDS,
                    Pal.prism(i / EVOLUTION_RING_COUNT_D));
        fx.burst(
                Effects.Kind.STAR,
                px,
                py,
                EVOLUTION_STAR_COUNT,
                EVOLUTION_STAR_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.MYTHIC);
        feel.flash = Math.max(feel.flash, EVOLUTION_FLASH_SHARE);
        feel.flashColor = Pal.MYTHIC;
        camera.shake(EVOLUTION_SHAKE_TRAUMA * context.shake());
        hud.banner("EVOLUTION", e.text().toUpperCase(), Pal.MYTHIC, EVOLUTION_BANNER_SECONDS);
    }
}
