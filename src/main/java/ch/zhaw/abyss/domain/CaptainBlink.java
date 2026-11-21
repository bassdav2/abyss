package ch.zhaw.abyss.domain;

/**
 * Enterangriff des Lotsen: Er erscheint schon beim Ansagen hinter der Figur und schlägt nach einer
 * kurzen Warnung im Nahkampf zu.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainBlink implements BossAttack {
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        // Erscheint hinter der Figur, mit Blick auf sie.
        double behind = run.player.x - run.player.facing * 130;
        double width = run.layout().width();
        if (behind < 140 || behind > width - 140) behind = run.player.x + run.player.facing * 130;
        CaptainTeleport.jumpTo(enemy, run, GameRun.clamp(behind, 140, width - 140));
        Steering.face(enemy, run);
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return .6 - .06 * enemy.phase;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.y - enemy.height * .5, 175, 0);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .2;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        Strikes.melee(enemy, run, 190, 170, 22);
        run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, 90, ""));
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.6;
    }
}
