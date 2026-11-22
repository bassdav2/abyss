package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.ui.art.Pal;

/**
 * Führt die Stromversorgung eines Raums im Stromausfall: dunkel beim Betreten, langsame Rückkehr
 * mit Meldung nach dem Sichern und Flackern des Lichts während der Rückkehr.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class PowerSupply {
    /** Volle Stromversorgung. */
    private static final int FULL_POWER = 1;

    /** Anstieg der Stromversorgung nach dem Sichern je Sekunde (Anteil von 1). */
    private static final double RESTORE_PER_SECOND = .7;

    /** Kreisfrequenz des Flackerns während der Rückkehr in Bogenmass je Sekunde. */
    private static final int FLICKER_RADIANS_PER_SECOND = 31;

    /** Sinuswert, unter dem das Licht beim Flackern einbricht. */
    private static final double FLICKER_DARK_THRESHOLD = -.3;

    /** Faktor auf die Stromversorgung, solange das Licht beim Flackern einbricht. */
    private static final double FLICKER_DIM_FACTOR = .3;

    /** Anzeige, auf der die Rückkehr des Stroms gemeldet wird. */
    private final HudRenderer hud;

    /** Stromversorgung im Raum: 0 bei Stromausfall, steigt nach dem Sichern wieder auf 1. */
    private double power = FULL_POWER;

    /**
     * Legt die Versorgung mit vollem Strom an.
     *
     * @param hud Anzeige für die Meldung, wenn der Strom zurückkehrt
     */
    PowerSupply(HudRenderer hud) {
        this.hud = hud;
    }

    /**
     * Prüft, ob im laufenden Raum Stromausfall herrscht: Raumzustand BLACKOUT, solange der Kampf
     * läuft. Nach dem Sichern gilt der Raum nicht mehr als dunkel.
     *
     * @param run laufender Tauchgang
     * @return {@code true}, solange der Raum dunkel bleibt
     */
    static boolean blackout(GameRun run) {
        return run.view().room().condition() == RoomCondition.BLACKOUT
                && run.view().phase() == GameRun.Phase.RUNNING;
    }

    /**
     * Setzt die Versorgung beim Betreten eines Raums: dunkel auf 0, sonst voll.
     *
     * @param dark Stromausfall im neuen Raum
     */
    void reset(boolean dark) {
        power = dark ? 0 : FULL_POWER;
    }

    /**
     * Lässt den Strom nach dem Sichern wieder ansteigen, höchstens auf 1. Meldet die Rückkehr
     * einmal, im ersten Schritt, in dem der Stromstand noch genau 0 ist, vor dem Anstieg.
     *
     * @param dark Stromausfall im Raum; solange er gilt, bleibt der Stromstand stehen
     * @param dt reale Sekunden seit dem letzten Aufruf
     */
    void update(boolean dark, double dt) {
        if (!dark && power < FULL_POWER) {
            if (power == 0) hud.toast("Strom wiederhergestellt", Pal.RUST_6);
            power = Math.min(FULL_POWER, power + dt * RESTORE_PER_SECOND);
        }
    }

    /**
     * Liefert den Stromstand für das Licht dieses Bildes. Während der Rückkehr (Stromstand zwischen
     * 0 und 1) bricht das Licht im Takt des Flackerns auf {@value #FLICKER_DIM_FACTOR} des
     * Stromstands ein, ausser bei ruhiger Darstellung. Zieht keinen Zufall.
     *
     * @param t Uhr des Lichts in Sekunden; bei ruhiger Darstellung 0
     * @param calm ruhige Darstellung; schaltet das Flackern ab
     * @return Stromstand 0 bis 1
     */
    double level(double t, boolean calm) {
        // Beim Wiederherstellen flackert das Licht, bevor es ruhig brennt.
        return power < FULL_POWER
                        && power > 0
                        && !calm
                        && Math.sin(t * FLICKER_RADIANS_PER_SECOND) < FLICKER_DARK_THRESHOLD
                ? power * FLICKER_DIM_FACTOR
                : power;
    }
}
