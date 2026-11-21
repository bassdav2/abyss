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
    private CaptainTeleport() {}

    static void coolDown(Enemy enemy, double seconds) {
        enemy.blinkCooldown = Math.max(0, enemy.blinkCooldown - seconds);
    }

    static void blinkAway(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        double side = run.player.x < width / 2 ? 1 : -1;
        double x = GameRun.clamp(run.player.x + side * 480, 160, width - 160);
        if (Math.abs(x - run.player.x) < 300)
            x = GameRun.clamp(run.player.x - side * 480, 160, width - 160);
        jumpTo(enemy, run, x);
        enemy.blinkCooldown = 2.4 - .5 * enemy.phase;
        Steering.face(enemy, run);
    }

    static void reappear(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        jumpTo(enemy, run, run.player.x < width / 2 ? width - 260 : 260);
        Steering.face(enemy, run);
    }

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
