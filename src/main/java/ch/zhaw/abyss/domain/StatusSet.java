package ch.zhaw.abyss.domain;

import java.util.EnumMap;

/**
 * Verwaltet Restdauern und Brandstärke der Zustände einer einzelnen Figur.
 *
 * <p>Nicht zuständig für die Wirkung von Schock und Markierung; die werten Bewegung und Kampf aus.
 */
public final class StatusSet {
    /** Faktor der Kälte auf Bewegung und Zeitabläufe ({@value}). */
    private static final double CHILL_SLOW_FACTOR = .6;

    /** Restdauer je wirkendem Zustand in Sekunden. */
    private final EnumMap<Status, Double> remaining = new EnumMap<>(Status.class);

    /** Brandschaden je Sekunde; 0, sobald kein Brand wirkt. */
    private double burnPerSecond;

    /**
     * Setzt oder verlängert einen Zustand; kürzere neue Dauern verkürzen nichts.
     *
     * @param status Zustand
     * @param seconds Dauer in Sekunden
     */
    void apply(Status status, double seconds) {
        remaining.merge(status, seconds, Math::max);
    }

    /**
     * Entzündet die Figur. Stärkerer Brand ersetzt schwächeren.
     *
     * @param seconds Dauer in Sekunden
     * @param damagePerSecond Schaden je Sekunde
     */
    void ignite(double seconds, double damagePerSecond) {
        apply(Status.BURN, seconds);
        burnPerSecond = Math.max(burnPerSecond, damagePerSecond);
    }

    /**
     * Lässt Zeit vergehen: rechnet den Brandschaden mit der Stärke vor dem Schritt, zählt alle
     * Restdauern herunter und entfernt abgelaufene Zustände.
     *
     * @param dt Schrittweite in Sekunden
     * @return in diesem Schritt entstandener Brandschaden
     */
    double update(double dt) {
        double burn = active(Status.BURN) ? burnPerSecond * dt : 0;
        remaining.replaceAll((status, time) -> time - dt);
        remaining.values().removeIf(time -> time <= 0);
        if (!active(Status.BURN)) burnPerSecond = 0;
        return burn;
    }

    /**
     * Fragt, ob ein Zustand wirkt.
     *
     * @param status Zustand
     * @return {@code true}, solange der Zustand wirkt
     */
    public boolean active(Status status) {
        return remaining.getOrDefault(status, 0.0) > 0;
    }

    /**
     * Liefert die Restdauer eines Zustands. Einstieg für die Tests ({@code StateDigest}).
     *
     * @param status Zustand
     * @return Restdauer in Sekunden, 0 ohne Zustand
     */
    public double remaining(Status status) {
        return remaining.getOrDefault(status, 0.0);
    }

    /** Entfernt alle Zustände, zum Beispiel beim Raumwechsel. */
    void clear() {
        remaining.clear();
        burnPerSecond = 0;
    }

    /**
     * Liefert den Bremsfaktor der Kälte.
     *
     * @return Faktor für Bewegung und Zeitabläufe; 1 ohne Kälte
     */
    double slowFactor() {
        return active(Status.CHILL) ? CHILL_SLOW_FACTOR : 1;
    }
}
