package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Füllt die Deckung des Lotsen auf, also das Kontingent an Schaden, das noch durchdringt: setzt es
 * beim Auftritt, füllt es jeden Schritt bis zur Obergrenze nach und gibt einen Stoss dazu, sobald
 * der Lotse sich öffnet. Offen ist er in Erholung und Betäubung; dann liegt die Obergrenze höher
 * und das Kontingent füllt sich schneller.
 *
 * <p>Nicht zuständig für den Verbrauch der Deckung bei einem Treffer; der bleibt in {@link Combat}.
 *
 * <p>Zustandslos: nur statische Bausteine, das Kontingent liegt am {@link Enemy}.
 *
 * <p>Muster: Pure Fabrication (aus {@link CaptainBrain} gelöst).
 */
final class CaptainGuard {
    /** Faktor auf das Nachfüllen der Deckung im Entdecker-Modus ({@value}; 1 = unverändert). */
    private static final double EXPLORER_REFILL_FACTOR = 1.6;

    private CaptainGuard() {}

    /**
     * Füllt die Deckung für einen Schritt nach, in dieser Folge: Öffnet sich der Lotse in diesem
     * Schritt, steigt sie mindestens auf den Stoss (in der Betäubung den grösseren); schliesst er
     * sich, wird sie auf die geschlossene Obergrenze gekappt. Danach wächst sie mit der Füllrate
     * bis zur Obergrenze, die gerade gilt.
     *
     * @param enemy Lotse, dessen Deckung gefüllt wird
     * @param run laufender Tauchgang; im Entdecker-Modus füllt sich die Deckung schneller
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     */
    static void refill(Enemy enemy, GameRun run, double seconds) {
        boolean open = enemy.state == State.RECOVER || enemy.state == State.STUNNED;
        double easy = run.player.build.explorer ? EXPLORER_REFILL_FACTOR : 1;
        if (open && !enemy.exposedLast)
            enemy.guard =
                    Math.max(
                            enemy.guard,
                            enemy.maxHealth
                                    * (enemy.state == State.STUNNED
                                            ? CaptainBrain.STUN_BURST
                                            : CaptainBrain.OPEN_BURST));
        if (!open && enemy.exposedLast)
            enemy.guard = Math.min(enemy.guard, enemy.maxHealth * CaptainBrain.CLOSED_CAP);
        enemy.exposedLast = open;
        double cap = (open ? CaptainBrain.OPEN_CAP : CaptainBrain.CLOSED_CAP) * enemy.maxHealth;
        double rate =
                (open ? CaptainBrain.OPEN_RATE : CaptainBrain.CLOSED_RATE) * easy * enemy.maxHealth;
        if (enemy.guard < cap) enemy.guard = Math.min(cap, enemy.guard + rate * seconds);
    }

    /**
     * Setzt die Deckung auf die geschlossene Obergrenze, mit der der Lotse den Kampf beginnt.
     *
     * @param enemy Lotse am Ende seines Auftritts
     */
    static void fillToClosedCap(Enemy enemy) {
        enemy.guard = enemy.maxHealth * CaptainBrain.CLOSED_CAP;
    }
}
