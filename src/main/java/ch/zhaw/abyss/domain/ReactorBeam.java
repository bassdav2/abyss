package ch.zhaw.abyss.domain;

/**
 * Strahl des Reaktorkerns: ein waagrechtes Strahlband über die ganze Raumbreite, abwechselnd tief
 * (springen) und hoch (unten bleiben). Das Band trifft die Figur je Angriff höchstens einmal.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link ReactorBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorBeam implements BossAttack {
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        enemy.burst = (enemy.attacks / 2) % 2;
        enemy.targetY = enemy.burst == 0 ? GameRun.FLOOR - 32 : GameRun.FLOOR - 205;
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return 1.1;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(Telegraph.Shape.BEAM, 0, enemy.targetY, run.layout().width(), 36);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .45;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        run.emit(new GameEvent(GameEvent.Type.ARC, enemy.x, enemy.targetY, -1, "beam"));
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        if (!enemy.strikeHit) {
            var beam = new Bounds(0, enemy.targetY - 18, run.layout().width(), 36);
            if (beam.intersects(run.player.bounds())
                    && run.combat.hurtPlayer(18 * run.enemyDamage(), enemy.x, enemy, false))
                enemy.strikeHit = true;
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.1;
    }
}
