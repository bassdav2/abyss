package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Fortschritt, Beute und Ausgang des Tauchgangs: Level-Up, Ausrüstung, Synergie,
 * Heilung, Kauf, Fluch, Vorräte, Kistenbruch, Beute, Kerne, Evolution, Niederlage, Sieg und
 * Notfallkapsel.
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

    /** Dauer der Zeitlupe nach der Niederlage in Sekunden. */
    private static final double DEFEAT_SLOW_MOTION_SECONDS = 1.2;

    /** Stärke des roten Bildblitzes nach der Niederlage (0 bis 1). */
    private static final double DEFEAT_FLASH_SHARE = .5;

    /** Trauma (0 bis 1) der Niederlage vor dem Wackelfaktor der Einstellungen. */
    private static final double DEFEAT_SHAKE_TRAUMA = .6;

    /** Stärke des weissen Bildblitzes beim Sieg (0 bis 1). */
    private static final double VICTORY_FLASH_SHARE = .9;

    /** Stärke des Bildblitzes beim Auslösen der Notfallkapsel (0 bis 1). */
    private static final double REVIVE_FLASH_SHARE = .6;

    /** Anzeigedauer des Banners der Notfallkapsel in Sekunden. */
    private static final int REVIVE_BANNER_SECONDS = 2;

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

    private final Effects fx;
    private final Camera camera;
    private final HudRenderer hud;
    private final ScreenFeel feel;
    private final LootFeedback loot;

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
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.LEVEL_UP, this::levelUp);
        reactions.put(GameEvent.Type.SYNERGY, this::synergy);
        reactions.put(GameEvent.Type.DEFEAT, this::defeat);
        reactions.put(GameEvent.Type.VICTORY, this::victory);
        reactions.put(GameEvent.Type.REVIVE, this::revive);
        reactions.put(GameEvent.Type.EVOLUTION, this::evolution);
        loot.register(reactions);
    }

    private void levelUp(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        fx.ring(px, py, 6, 70, .6, Pal.VIOLET_4);
        fx.ring(px, py, 4, 40, .45, Pal.VIOLET_5);
        fx.burst(Effects.Kind.STAR, px, py, 24, 110, 0, 6.3, Pal.VIOLET_5);
        fx.flash(px, py, 60, Pal.VIOLET_4, 1, .25);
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
        fx.burst(Effects.Kind.STAR, px, py, 30, 110, 0, 6.3, Pal.VIOLET_4);
        fx.ring(px, py, 6, 46, .7, Pal.VIOLET_4);
        fx.ring(px, py, 2, 30, .5, Pal.WHITE);
        feel.flash = Math.max(feel.flash, SYNERGY_FLASH_SHARE);
        feel.flashColor = Pal.VIOLET_4;
        String effect = "";
        for (var synergy : Synergy.values())
            if (synergy.title().equals(e.text())) effect = synergy.effect();
        hud.toast("SYNERGIE: " + e.text() + " · " + effect, Pal.VIOLET_4);
    }

    private void defeat(EventContext context) {
        feel.slowMotion = DEFEAT_SLOW_MOTION_SECONDS;
        feel.flash = DEFEAT_FLASH_SHARE;
        feel.flashColor = Pal.RED_2;
        camera.shake(DEFEAT_SHAKE_TRAUMA * context.shake());
    }

    private void victory(EventContext context) {
        feel.flash = VICTORY_FLASH_SHARE;
        feel.flashColor = Pal.WHITE;
    }

    private void revive(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, 4, 80, .8, Pal.RUST_6);
        fx.burst(Effects.Kind.STAR, x, y, 30, 120, 0, 6.3, Pal.RUST_6);
        feel.flash = REVIVE_FLASH_SHARE;
        feel.flashColor = Pal.RUST_7;
        hud.banner("NOTFALLKAPSEL", "Zweiter Atemzug", Pal.RUST_6, REVIVE_BANNER_SECONDS);
    }

    private void evolution(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        for (int i = 0; i < EVOLUTION_RING_COUNT; i++)
            fx.ring(px, py, 3, 20 + i * 16, .5 + i * .1, Pal.prism(i / EVOLUTION_RING_COUNT_D));
        fx.burst(Effects.Kind.STAR, px, py, 40, 140, 0, 6.3, Pal.MYTHIC);
        feel.flash = Math.max(feel.flash, EVOLUTION_FLASH_SHARE);
        feel.flashColor = Pal.MYTHIC;
        camera.shake(EVOLUTION_SHAKE_TRAUMA * context.shake());
        hud.banner("EVOLUTION", e.text().toUpperCase(), Pal.MYTHIC, EVOLUTION_BANNER_SECONDS);
    }
}
