package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Verbucht XP, führt die Angebote des nächsten offenen Level-Ups und löst die Auswahl ein.
 *
 * <p>Level, XP und Zahl der offenen Level-Ups stehen weiter in {@link Player}. Nicht zuständig für
 * das Würfeln der Angebote ({@link LevelOfferRoller}).
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link LevelOfferRoller},
 * {@link Rewards}, {@link SynergyAnnouncer}.
 */
final class LevelUps {
    /** XP, die das Level-Up aus Level 0 kostet ({@value}). */
    private static final int XP_BASE = 5;

    /** XP, um die das Level-Up je erreichtem Level linear teurer wird ({@value}). */
    private static final int XP_PER_LEVEL = 3;

    /** Beiwert des überlinearen Anteils der XP-Kosten ({@value}). */
    private static final double XP_CURVE_FACTOR = .9;

    /** Exponent des überlinearen Anteils der XP-Kosten ({@value}). */
    private static final double XP_CURVE_EXPONENT = 1.5;

    /**
     * Höchstes Level ({@value}); darüber werden XP nur noch angesammelt. Auch die Prüfung des
     * Spielstands ({@link CheckpointValidator}) liest es.
     */
    static final int MAX_LEVEL = 999;

    /** Höhe über den Füssen der Figur in Welteinheiten, auf der das Level-Up gemeldet wird. */
    private static final int LEVEL_UP_EVENT_HEIGHT = 80;

    /**
     * Sekunden Unverwundbarkeit, die der Figur nach einer Auswahl mindestens bleiben ({@value}).
     */
    private static final int CHOICE_INVULNERABLE_SECONDS = 1;

    /** Tauchgang, dessen Figur, Belohnungsregeln und Ereignisse die Level-Ups nutzen. */
    private final GameRun run;

    /** Würfelt die Angebote; liest den Zufallsstrom des Raums erst im Moment des Zugs. */
    private final LevelOfferRoller offerRoller;

    /** Angebote des nächsten offenen Level-Ups; leer ohne offenes Level-Up. */
    private List<Offer> offers = List.of();

    /**
     * Legt nur Verweise ab und erzeugt den Würfler.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    LevelUps(GameRun run) {
        this.run = run;
        offerRoller = new LevelOfferRoller(run);
    }

    /**
     * Liefert die Kosten des nächsten Level-Ups.
     *
     * @param level aktuelles Level
     * @return benötigte XP bis zum nächsten Level
     */
    static double xpToNext(int level) {
        return XP_BASE
                + XP_PER_LEVEL * level
                + XP_CURVE_FACTOR * Math.pow(level, XP_CURVE_EXPONENT);
    }

    /**
     * Verbucht XP aus Energiesplittern und löst Level-Ups aus.
     *
     * <p>Je erreichtem Level wächst die Zahl der offenen Level-Ups und {@link
     * GameEvent.Type#LEVEL_UP} meldet das neue Level; über {@value #MAX_LEVEL} wird nur noch
     * angesammelt. Gab es ein Level-Up und liegen keine Angebote vor, werden sie danach einmal
     * gewürfelt (zieht Zufall aus dem Strom des Raums).
     *
     * @param amount Rohwert der Splitter, vor dem Zuschlag der Figur auf XP
     */
    void gainXp(double amount) {
        var player = run.player;
        player.xp += amount * player.build.stats.xpGain();
        boolean leveled = false;
        while (player.xp >= xpToNext(player.level) && player.level < MAX_LEVEL) {
            player.xp -= xpToNext(player.level);
            player.level++;
            player.pendingLevelUps++;
            leveled = true;
            run.emit(
                    new GameEvent(
                            GameEvent.Type.LEVEL_UP,
                            player.x,
                            player.y - LEVEL_UP_EVENT_HEIGHT,
                            player.level,
                            ""));
        }
        if (leveled && offers.isEmpty()) offers = offerRoller.roll();
    }

    /**
     * Würfelt die Angebote neu und ersetzt die bisherigen; für die Start-Level aus den Talenten.
     * Zieht Zufall aus dem Strom des Raums.
     */
    void rollOffers() {
        offers = offerRoller.roll();
    }

    /**
     * Stellt die Angebote nach dem Wiederherstellen eines Raumeingangs her: mit offenen Level-Ups
     * neu gewürfelt (zieht Zufall aus dem Strom des betretenen Raums), sonst leer.
     */
    void restoreOffers() {
        var player = run.player;
        offers = player.pendingLevelUps > 0 ? offerRoller.roll() : List.of();
    }

    /**
     * Liefert die Angebote, aus denen {@link #choose} eines einlöst.
     *
     * @return Auswahl des nächsten offenen Level-Ups, leer ohne offene Level-Ups
     */
    List<Offer> offers() {
        return offers;
    }

    /**
     * Wählt die Belohnung eines Level-Ups. Die Figur ist danach kurz unverwundbar, weil die Auswahl
     * mitten im Kampf erscheinen kann.
     *
     * <p>Folge: Belohnung verbuchen, offenes Level-Up verbrauchen, Unverwundbarkeit auf mindestens
     * {@value #CHOICE_INVULNERABLE_SECONDS} Sekunde verlängern, Angebote des nächsten offenen
     * Level-Ups würfeln (zieht Zufall), neu vervollständigte Synergien melden. Eine Heilung
     * verbraucht das Level-Up auch dann, wenn sie nichts heilt.
     *
     * @param offer eine der {@link #offers()}
     * @return {@code true}, wenn die Belohnung verbucht wurde; {@code false} ohne offenes Level-Up,
     *     bei fremdem Angebot oder wenn die Belohnung abgelehnt wurde
     */
    boolean choose(Offer offer) {
        var player = run.player;
        if (player.pendingLevelUps <= 0 || !offers.contains(offer)) return false;
        if (!run.rewards.grant(offer) && offer.type() != Offer.Type.HEAL) return false;
        player.pendingLevelUps--;
        // Bitgenau (V30): verlängern, nicht setzen.
        player.protection.invulnerableTime =
                Math.max(player.protection.invulnerableTime, CHOICE_INVULNERABLE_SECONDS);
        offers = player.pendingLevelUps > 0 ? offerRoller.roll() : List.of();
        run.synergies.announceNew();
        return true;
    }
}
