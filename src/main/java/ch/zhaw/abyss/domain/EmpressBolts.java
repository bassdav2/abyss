package ch.zhaw.abyss.domain;

/**
 * Prismenbolzen der Prismenkaiserin: drei Fächer aus den Flügeln, die kurz in der Luft hängen und
 * dann auf die Position der Figur zuschnellen. Seitwärts laufen genügt, stehen bleiben nicht.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressBolts implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return .7;
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return 1.3;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        for (int burst = 0; burst < 3; burst++)
            if (clockBefore <= burst * .4 && enemy.clock > burst * .4) bolts(enemy, run, burst);
    }

    /**
     * Prismenbolzen: ein Fächer aus den Flügeln, der kurz in der Luft hängt und dann auf die
     * Position der Figur zuschnellt. Seitwärts laufen genügt, stehen bleiben nicht.
     */
    private static void bolts(Enemy enemy, GameRun run, int burst) {
        int count = 10 + enemy.phase * 2;
        for (int i = 0; i < count; i++) {
            double angle = Math.PI + (i + .5) * Math.PI / count + (burst - 1) * .08;
            var bolt =
                    run.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            enemy.x + Math.cos(angle) * 70,
                            enemy.centerY() + Math.sin(angle) * 50,
                            Math.cos(angle) * 380,
                            Math.sin(angle) * 380,
                            9 * EmpressBrain.power(enemy, run),
                            9,
                            5);
            bolt.accel = .15;
            bolt.surgeAt = .9 + i * .035;
            bolt.surgeSpeed = (enemy.furious ? 950 : 760);
            bolt.hue = (i / (double) count + burst * .2) % 1;
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.centerY()));
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return .9;
    }
}
