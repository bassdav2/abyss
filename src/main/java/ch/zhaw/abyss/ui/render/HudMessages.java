package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.ArrayList;
import java.util.List;

/**
 * Verwaltet die Meldungen des HUD: Kurzmeldungen, Banner, Raumkarte und Boss-Auftritt samt ihrer
 * Zeitsteuerung.
 *
 * <p>Nicht zuständig für das Zeichnen ({@link MessageOverlay}, {@link BannerOverlay}, {@link
 * BossIntroOverlay}); die Bossleiste ({@link BossBar}) fragt hier ab, ob der Auftritt läuft.
 *
 * <p>Muster: Pure Fabrication (trennt Zustand und Zeitsteuerung der Meldungen von ihrer
 * Darstellung), Mitspieler {@link HudRenderer}, {@link MessageOverlay}, {@link BannerOverlay},
 * {@link BossIntroOverlay}.
 */
final class HudMessages {
    /**
     * Oberkante der ersten Kurzmeldung in Oberflächenpixeln, solange keine Raumkarte steht:
     * {@value}.
     */
    static final int TOAST_TOP_UI_PX = 46;

    /**
     * Oberkante der ersten Kurzmeldung unter einer sichtbaren Raumkarte in Oberflächenpixeln:
     * {@value}.
     */
    private static final int TOAST_TOP_BELOW_CARD_UI_PX = 186;

    /** Anzeigedauer einer Kurzmeldung in Sekunden: {@value}. */
    private static final double TOAST_SECONDS = 2.6;

    /** Höchstzahl gleichzeitig sichtbarer Kurzmeldungen; die älteste weicht: {@value}. */
    private static final int MAX_TOASTS = 3;

    /** Anzeigedauer der Raumkarte in Sekunden: {@value}. */
    private static final double ROOM_CARD_SECONDS = 2.8;

    /** Farbe der Raumkarte; ungenutzt, die Ansicht färbt die Karte selbst: {@value}. */
    private static final int ROOM_CARD_COLOR = 0;

    /** Dauer des Boss-Auftritts in Sekunden: {@value}. */
    static final double BOSS_INTRO_SECONDS = 2.8;

    /**
     * Anteil des Wegs zur Zielhöhe, den die Kurzmeldungen je Sekunde gleiten (höchstens alles):
     * {@value}.
     */
    private static final int TOAST_GLIDE_PER_SECOND = 10;

    /** Sichtbare Kurzmeldungen, älteste zuerst; höchstens {@value #MAX_TOASTS}. */
    private final List<HudMessage> toasts = new ArrayList<>();

    /** Laufendes Banner und laufende Raumkarte, je {@code null} für keine. */
    private HudMessage banner, card;

    /** Gleitende Oberkante der ersten Kurzmeldung in Oberflächenpixeln. */
    private double toastY = TOAST_TOP_UI_PX;

    /**
     * Name und Untertitel des laufenden Boss-Auftritts; der Name ist {@code null} ohne Auftritt.
     */
    private String bossName, bossSubtitle;

    /** Verstrichene Zeit des Boss-Auftritts in Sekunden. */
    private double bossTime;

    /**
     * Fügt eine Kurzmeldung hinzu. Ein schon sichtbarer gleicher Text beginnt nur von vorn und
     * behält seine Farbe; über {@value #MAX_TOASTS} Meldungen weicht die älteste.
     *
     * @param text Meldungstext; leer oder {@code null} wird übergangen
     * @param color Farbe als ARGB
     */
    void toast(String text, int color) {
        if (text == null || text.isBlank()) return;
        for (var t : toasts)
            if (t.text().equals(text)) {
                t.resetAge();
                return;
            }
        toasts.add(new HudMessage(text, "", color, TOAST_SECONDS));
        if (toasts.size() > MAX_TOASTS) toasts.removeFirst();
    }

    /**
     * Ersetzt das Banner. Es altert erst, wenn keine Raumkarte mehr steht.
     *
     * @param text Titel
     * @param sub Untertitel, leer für keinen
     * @param color Farbe als ARGB
     * @param seconds Anzeigedauer in Sekunden
     */
    void banner(String text, String sub, int color, double seconds) {
        banner = new HudMessage(text, sub, color, seconds);
    }

    /**
     * Zeigt die Raumkarte eines betretenen Raums, beendet Banner und Boss-Auftritt und meldet eine
     * besondere Raumbedingung als Kurzmeldung.
     *
     * @param room betretener Raum
     */
    void roomCard(RoomPlan room) {
        banner = null;
        bossName = null;
        card =
                new HudMessage(
                        room.title(),
                        room.sectorName()
                                + " · "
                                + room.typeName().toUpperCase()
                                + " · "
                                + String.format(
                                        "%02d/%d", room.depth() + 1, RoomGenerator.ROOM_COUNT),
                        ROOM_CARD_COLOR,
                        ROOM_CARD_SECONDS);
        var condition = room.condition();
        if (condition != RoomCondition.NONE)
            toast(
                    condition.title().toUpperCase() + " · " + condition.description(),
                    switch (condition) {
                        case ALARM -> Pal.RED_4;
                        case LEAK -> Pal.TEAL_5;
                        default -> Pal.RUST_6;
                    });
    }

    /**
     * Startet den Boss-Auftritt für {@value #BOSS_INTRO_SECONDS} Sekunden und entfernt Raumkarte,
     * Banner und Kurzmeldungen.
     *
     * @param name Name des Wächters
     * @param subtitle Untertitel
     */
    void bossIntro(String name, String subtitle) {
        bossName = name;
        bossSubtitle = subtitle;
        bossTime = 0;
        card = null;
        banner = null;
        toasts.clear();
    }

    /**
     * Entfernt Kurzmeldungen, Banner, Raumkarte und Boss-Auftritt; die Lage der Meldungen bleibt.
     */
    void clear() {
        toasts.clear();
        banner = null;
        card = null;
        bossName = null;
    }

    /** Entfernt nur die Kurzmeldungen. */
    void clearToasts() {
        toasts.clear();
    }

    /**
     * Lässt Kurzmeldungen, Banner, Raumkarte und Boss-Auftritt in dieser Reihenfolge altern und
     * entfernt abgelaufene; danach gleitet die Lage der Kurzmeldungen zu ihrem Ziel.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        for (var t : toasts) t.addAge(dt);
        toasts.removeIf(t -> t.age() > t.max());
        // Ein Banner wartet, bis die Raumkarte verschwunden ist, damit sich nichts überlagert.
        boolean cardShown = card != null && bossName == null;
        if (banner != null && !cardShown && banner.addAge(dt) > banner.max()) banner = null;
        if (card != null && card.addAge(dt) > card.max()) card = null;
        if (bossName != null && (bossTime += dt) > BOSS_INTRO_SECONDS) bossName = null;
        double target =
                card != null && bossName == null ? TOAST_TOP_BELOW_CARD_UI_PX : TOAST_TOP_UI_PX;
        toastY += (target - toastY) * Math.min(1, dt * TOAST_GLIDE_PER_SECOND);
    }

    /**
     * Liefert die sichtbaren Kurzmeldungen.
     *
     * @return veränderliche Liste des Modells, älteste zuerst; nur lesen
     */
    List<HudMessage> toasts() {
        return toasts;
    }

    /**
     * Liefert das laufende Banner.
     *
     * @return Banner oder {@code null}
     */
    HudMessage banner() {
        return banner;
    }

    /**
     * Liefert die laufende Raumkarte.
     *
     * @return Raumkarte oder {@code null}
     */
    HudMessage card() {
        return card;
    }

    /**
     * Liefert die gleitende Lage der Kurzmeldungen.
     *
     * @return Oberkante der ersten Kurzmeldung in Oberflächenpixeln, ungerundet
     */
    double toastY() {
        return toastY;
    }

    /**
     * Liefert den Namen des laufenden Boss-Auftritts.
     *
     * @return Name oder {@code null}, wenn kein Auftritt läuft
     */
    String bossName() {
        return bossName;
    }

    /**
     * Liefert den Untertitel des Boss-Auftritts.
     *
     * @return Untertitel des letzten Auftritts
     */
    String bossSubtitle() {
        return bossSubtitle;
    }

    /**
     * Liefert die verstrichene Zeit des Boss-Auftritts.
     *
     * @return Zeit seit Beginn des Auftritts in Sekunden
     */
    double bossTime() {
        return bossTime;
    }
}
