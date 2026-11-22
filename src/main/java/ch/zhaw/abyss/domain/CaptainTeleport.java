package ch.zhaw.abyss.domain;

/**
 * Teleport des Lotsen: versetzt ihn ohne Weg an eine andere Stelle des Raums und meldet den
 * Ortswechsel an beiden Enden. Dazu die zwei Anlässe ohne Bezug zu einem Angriffsmuster: das
 * Wegblinzeln vor einer zu nahen Figur samt seiner Abklingzeit und die Rückkehr nach dem
 * Verschwinden beim Phasenwechsel.
 *
 * <p>Nicht zuständig für den Enterangriff ({@link CaptainBlink}); der nutzt nur den Ortswechsel.
 *
 * <p>Zustandslos: nur statische Bausteine, die Abklingzeit liegt am {@link Enemy}.
 *
 * <p>Muster: Pure Fabrication (aus {@link CaptainBrain} gelöst).
 */
final class CaptainTeleport {
    /** Abstand zur Figur in Welteinheiten, auf den der Lotse wegblinzelt ({@value}). */
    private static final int BLINK_DISTANCE = 480;

    /** Mindestabstand des Blinzelziels zu den Wänden in Welteinheiten ({@value}). */
    private static final int BLINK_WALL_MARGIN = 160;

    /**
     * Abstand zur Figur in Welteinheiten, unter dem das Ziel auf die Gegenseite wechselt
     * ({@value}).
     */
    private static final int MIN_BLINK_DISTANCE = 300;

    /** Abklingzeit des Wegblinzelns in der ersten Phase in Sekunden ({@value}). */
    private static final double BLINK_COOLDOWN_SECONDS = 2.4;

    /** Sekunden, um die die Abklingzeit des Wegblinzelns mit jeder Phase schrumpft ({@value}). */
    private static final double BLINK_COOLDOWN_CUT_SECONDS_PER_PHASE = .5;

    /**
     * Abstand zur Wand in Welteinheiten, in dem der Lotse nach dem Verschwinden zurückkehrt
     * ({@value}).
     */
    private static final int RETURN_WALL_DISTANCE = 260;

    private CaptainTeleport() {}

    /**
     * Zählt die Abklingzeit des Wegblinzelns für einen Schritt herunter, nie unter null.
     *
     * @param enemy Lotse
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     */
    static void coolDown(Enemy enemy, double seconds) {
        enemy.blinkCooldown = Math.max(0, enemy.blinkCooldown - seconds);
    }

    /**
     * Blinzelt von der Figur weg: auf festen Abstand in Richtung der Wand, die von der Figur weiter
     * entfernt ist; lässt die Wand dort zu wenig Abstand zu, auf die Gegenseite. Setzt danach die
     * Abklingzeit, die mit jeder Phase schrumpft, und dreht den Lotsen zur Figur.
     *
     * @param enemy Lotse
     * @param run laufender Tauchgang
     */
    static void blinkAway(Enemy enemy, GameRun run) {
        double width = run.view().layout().width();
        double side = run.player.x < width / 2 ? 1 : -1;
        double x =
                WorldGeometry.clamp(
                        run.player.x + side * BLINK_DISTANCE,
                        BLINK_WALL_MARGIN,
                        width - BLINK_WALL_MARGIN);
        if (Math.abs(x - run.player.x) < MIN_BLINK_DISTANCE)
            x =
                    WorldGeometry.clamp(
                            run.player.x - side * BLINK_DISTANCE,
                            BLINK_WALL_MARGIN,
                            width - BLINK_WALL_MARGIN);
        jumpTo(enemy, run, x);
        enemy.blinkCooldown =
                BLINK_COOLDOWN_SECONDS - BLINK_COOLDOWN_CUT_SECONDS_PER_PHASE * enemy.phase;
        Steering.face(enemy, run);
    }

    /**
     * Kehrt nach dem Verschwinden zurück: nahe der Wand der Raumhälfte, in der die Figur nicht
     * steht, mit Blick zur Figur.
     *
     * @param enemy Lotse
     * @param run laufender Tauchgang
     */
    static void reappear(Enemy enemy, GameRun run) {
        double width = run.view().layout().width();
        jumpTo(
                enemy,
                run,
                run.player.x < width / 2 ? width - RETURN_WALL_DISTANCE : RETURN_WALL_DISTANCE);
        Steering.face(enemy, run);
    }

    /**
     * Versetzt den Lotsen waagrecht an eine neue Stelle und hält ihn dort an. Meldet {@code SPAWN}
     * mit dem Text «blink» am alten und danach am neuen Ort.
     *
     * @param enemy Lotse
     * @param run laufender Tauchgang
     * @param x neue waagrechte Lage in Welteinheiten
     */
    static void jumpTo(Enemy enemy, GameRun run, double x) {
        run.emit(
                new GameEvent(
                        GameEvent.Type.SPAWN, enemy.x, enemy.y, enemy.kind.ordinal(), "blink"));
        enemy.x = x;
        enemy.vx = 0;
        run.emit(
                new GameEvent(
                        GameEvent.Type.SPAWN, enemy.x, enemy.y, enemy.kind.ordinal(), "blink"));
    }
}
