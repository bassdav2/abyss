package ch.zhaw.abyss.domain;

/**
 * Sonnentanz der Prismenkaiserin: Strahlen drehen sich um sie. Unter ihr sind die Lücken am
 * langsamsten; wer mit der Drehung läuft, bleibt heil.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressSunDance implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return 1.3;
    }

    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        double center = run.layout().width() / 2;
        Steering.flyTo(enemy, center, GameRun.FLOOR - 380 + enemy.height / 2, 900);
        sunBeams(enemy, run, 0, false);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return enemy.phase >= 2 ? 4 : 3.4;
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        enemy.vx *= .9;
        enemy.vy *= .9;
        sunBeams(enemy, run, enemy.clock, true);
    }

    /**
     * Sonnentanz: Strahlen drehen sich um die Kaiserin. Unter ihr sind die Lücken am langsamsten;
     * wer mit der Drehung läuft, bleibt heil.
     */
    private static void sunBeams(Enemy enemy, GameRun run, double time, boolean live) {
        int count = 6 + enemy.phase;
        double speed = (.55 + .15 * enemy.phase) * (enemy.furious ? 1.3 : 1);
        double start = live ? Math.max(0, time - .3) : 0;
        double base = enemy.aux * (start * speed + start * start * .04) + Math.PI / 2 / count;
        double length = 1250, cx = enemy.x, cy = enemy.centerY();
        var player = run.player;
        for (int k = 0; k < count; k++) {
            double angle = base + k * Math.PI * 2 / count;
            var beam =
                    new Beam(
                            cx,
                            cy,
                            cx + Math.cos(angle) * length,
                            cy + Math.sin(angle) * length,
                            live ? 26 : 6,
                            live && time > .3,
                            (k / (double) count + time * .1) % 1);
            run.beams.add(beam);
            if (beam.live()
                    && (beam.touches(player.x, player.centerY(), 18)
                            || beam.touches(player.x, player.y - 20, 16)
                            || beam.touches(player.x, player.y - player.height + 16, 16)))
                run.combat.hurtPlayer(16 * EmpressBrain.power(enemy, run), cx, enemy, false);
        }
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return 1.5;
    }
}
