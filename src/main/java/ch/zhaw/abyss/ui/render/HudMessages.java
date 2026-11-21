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
 * <p>Muster: Pure Fabrication (aus {@link HudRenderer} gelöst), Modell zu {@link HudRenderer}.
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

    private final List<HudMessage> toasts = new ArrayList<>();
    private HudMessage banner, card;
    private double toastY = TOAST_TOP_UI_PX;
    private String bossName, bossSubtitle;
    private double bossTime;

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

    void banner(String text, String sub, int color, double seconds) {
        banner = new HudMessage(text, sub, color, seconds);
    }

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

    void bossIntro(String name, String subtitle) {
        bossName = name;
        bossSubtitle = subtitle;
        bossTime = 0;
        card = null;
        banner = null;
        toasts.clear();
    }

    void clear() {
        toasts.clear();
        banner = null;
        card = null;
        bossName = null;
    }

    void clearToasts() {
        toasts.clear();
    }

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

    List<HudMessage> toasts() {
        return toasts;
    }

    HudMessage banner() {
        return banner;
    }

    HudMessage card() {
        return card;
    }

    double toastY() {
        return toastY;
    }

    String bossName() {
        return bossName;
    }

    String bossSubtitle() {
        return bossSubtitle;
    }

    double bossTime() {
        return bossTime;
    }
}
