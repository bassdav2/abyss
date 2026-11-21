package ch.zhaw.abyss.domain;

/**
 * Säurefontäne der Brutmutter: Säureklumpen im Bogen auf den Punkt, an dem die Figur beim Ausholen
 * stand; ab der mittleren Phase folgt eine zweite, weitere Salve.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodSpit implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .7;
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return BroodBrain.aimTelegraph(enemy);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return .25;
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        BroodBrain.spit(enemy, run, enemy.phase >= 1 ? 2 : 1);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return .8;
    }
}
