package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Anlagenereignisse, die von der Schmugglerdrohne und den Wächtern ausgehen: Flucht
 * und Fang der Drohne, freigelegter und gekühlter Kern, Leck, Kernschmelze, Tinte, Entern, Raserei
 * der Kaiserin und Notschalter.
 *
 * <p>Muster: Strategie (konkrete Strategien je Anlagentext als Methodenverweise), Kontext {@link
 * MachineFeedback}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class EnemyMachineFeedback {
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

    /** Sektion eines Notschalters, der Dampf ablässt (auch am Reaktor); ohne Meldung. */
    private static final int STEAM_SECTOR = 1;

    /** Sektion im Betrag eines Notschalters, der die Kältekammer flutet. */
    private static final int CRYO_SECTOR = 2;

    /** Sektion im Betrag eines Notschalters, der das Sicherheitsnetz überlastet. */
    private static final int OVERLOAD_SECTOR = 3;

    /** Mindeststärke des Bildblitzes beim Notschalter (0 bis 1). */
    private static final double CONSOLE_FLASH_SHARE = .15;

    /** Rauchwolken beim Verschwinden der Schmugglerdrohne. */
    private static final int SMUGGLER_SMOKE_COUNT = 8;

    /** Grundtempo des Drohnenrauchs in Pixeln je Sekunde. */
    private static final int SMUGGLER_SMOKE_SPEED_PX_PER_SECOND = 40;

    /** Streuung des Drohnenrauchs in Bogenmass. */
    private static final int SMUGGLER_SMOKE_SPREAD_RADIANS = 2;

    /** Sterne beim Abfangen der Schmugglerdrohne. */
    private static final int CAUGHT_STAR_COUNT = 24;

    /** Grundtempo der Sterne beim Abfangen in Pixeln je Sekunde. */
    private static final int CAUGHT_STAR_SPEED_PX_PER_SECOND = 110;

    /** Streuung in Bogenmass für Partikel in alle Richtungen, knapp ein Vollkreis. */
    private static final double FULL_SPREAD_RADIANS = 6.3;

    /** Startradius des Rings beim Abfangen in Pixeln. */
    private static final int CAUGHT_RING_START_PX = 4;

    /** Endradius des Rings beim Abfangen in Pixeln. */
    private static final int CAUGHT_RING_END_PX = 34;

    /** Dauer des Rings beim Abfangen in Sekunden. */
    private static final double CAUGHT_RING_SECONDS = .5;

    /** Startradius des Rings um den freigelegten Kern in Pixeln. */
    private static final int EXPOSED_RING_START_PX = 4;

    /** Endradius des Rings um den freigelegten Kern in Pixeln. */
    private static final int EXPOSED_RING_END_PX = 40;

    /** Dauer des Rings um den freigelegten Kern in Sekunden. */
    private static final double EXPOSED_RING_SECONDS = .45;

    /** Funken am freigelegten Kern. */
    private static final int EXPOSED_SPARK_COUNT = 16;

    /** Grundtempo der Funken am freigelegten Kern in Pixeln je Sekunde. */
    private static final int EXPOSED_SPARK_SPEED_PX_PER_SECOND = 140;

    /** Dampfwolken beim Kühlen des Kerns. */
    private static final int VENTED_STEAM_COUNT = 30;

    /** Grundtempo des Kühldampfs in Pixeln je Sekunde. */
    private static final int VENTED_STEAM_SPEED_PX_PER_SECOND = 140;

    /** Streuung des Kühldampfs in Bogenmass. */
    private static final int VENTED_STEAM_SPREAD_RADIANS = 3;

    /** Höhe des Rings über dem Notschalter in Pixeln. */
    private static final int CONSOLE_RING_HEIGHT_PX = 12;

    /** Startradius des Rings am Notschalter in Pixeln. */
    private static final int CONSOLE_RING_START_PX = 4;

    /** Endradius des Rings am Notschalter in Pixeln. */
    private static final int CONSOLE_RING_END_PX = 40;

    /** Dauer des Rings am Notschalter in Sekunden. */
    private static final double CONSOLE_RING_SECONDS = .5;

    private final Effects fx;
    private final HudRenderer hud;
    private final ScreenFeel feel;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param hud Anzeige für Meldungen und Banner
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     */
    EnemyMachineFeedback(Effects fx, HudRenderer hud, ScreenFeel feel) {
        this.fx = fx;
        this.hud = hud;
        this.feel = feel;
    }

    /**
     * Trägt für jeden Anlagentext dieser Gruppe seine Reaktion in die Tabelle ein.
     *
     * @param machines Tabelle Anlagentext zu Reaktion; nur Nachschlagen, nie durchlaufen
     */
    void register(Map<String, EventReaction> machines) {
        machines.put("ESCAPE", this::smugglerGone);
        machines.put("FLEE", this::smugglerGone);
        machines.put("CAUGHT", this::smugglerCaught);
        machines.put("EXPOSED", this::coreExposed);
        machines.put("SEALED", this::leakSealed);
        machines.put("MELTDOWN", this::meltdown);
        machines.put("VENTED", this::coreVented);
        machines.put("INK", this::ink);
        machines.put("BOARDING", this::boarding);
        machines.put("FURY", this::fury);
        machines.put("CONSOLE", this::console);
    }

    /** Rauch beim Verschwinden der Schmugglerdrohne; nur {@code "ESCAPE"} meldet die Flucht. */
    private void smugglerGone(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.SMOKE,
                x,
                y,
                SMUGGLER_SMOKE_COUNT,
                SMUGGLER_SMOKE_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                SMUGGLER_SMOKE_SPREAD_RADIANS,
                Pal.STEEL_5);
        if (e.text().equals("ESCAPE")) hud.toast("SCHMUGGLERDROHNE ENTKOMMEN", Pal.STEEL_6);
    }

    private void smugglerCaught(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(
                Effects.Kind.STAR,
                x,
                y,
                CAUGHT_STAR_COUNT,
                CAUGHT_STAR_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.RUST_6);
        fx.ring(x, y, CAUGHT_RING_START_PX, CAUGHT_RING_END_PX, CAUGHT_RING_SECONDS, Pal.RUST_6);
        hud.toast("BEUTE GESICHERT · +1 KERN", Pal.RUST_6);
    }

    private void coreExposed(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, EXPOSED_RING_START_PX, EXPOSED_RING_END_PX, EXPOSED_RING_SECONDS, Pal.RUST_6);
        fx.burst(
                Effects.Kind.SPARK,
                x,
                y,
                EXPOSED_SPARK_COUNT,
                EXPOSED_SPARK_SPEED_PX_PER_SECOND,
                0,
                FULL_SPREAD_RADIANS,
                Pal.RUST_6);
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
        fx.burst(
                Effects.Kind.STEAM,
                x,
                y,
                VENTED_STEAM_COUNT,
                VENTED_STEAM_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                VENTED_STEAM_SPREAD_RADIANS,
                MachineFeedback.STEAM_WHITE);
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

    /** Notschalter: der Betrag ist die Sektion; sie bestimmt Farbe und Meldung. */
    private void console(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        int color =
                switch ((int) e.amount()) {
                    case TORPEDO_SECTOR -> Pal.RUST_6;
                    case STEAM_SECTOR -> MachineFeedback.STEAM_WHITE;
                    case CRYO_SECTOR -> Pal.TEAL_5;
                    default -> Pal.RED_4;
                };
        fx.ring(
                x,
                y - CONSOLE_RING_HEIGHT_PX,
                CONSOLE_RING_START_PX,
                CONSOLE_RING_END_PX,
                CONSOLE_RING_SECONDS,
                color);
        feel.flash = Math.max(feel.flash, CONSOLE_FLASH_SHARE);
        feel.flashColor = color;
        switch ((int) e.amount()) {
            case TORPEDO_SECTOR -> hud.toast("TORPEDO ABGEFEUERT", color);
            case CRYO_SECTOR -> hud.toast("KÄLTEKAMMER GEFLUTET", color);
            case OVERLOAD_SECTOR -> hud.toast("SICHERHEITSNETZ ÜBERLASTET", color);
            default -> {}
        }
    }
}
