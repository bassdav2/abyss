package ch.zhaw.abyss.domain;

/**
 * Übergang: leitet die Haken eines Musters der Prismenkaiserin, das noch keine eigene Klasse hat,
 * an die noch nicht aufgeteilten Verzweigungen in {@link EmpressBrain} weiter. Entfällt, sobald das
 * letzte Muster umgezogen ist.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressLegacyAttack implements BossAttack {
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        EmpressBrain.legacyChosen(enemy, run);
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return EmpressBrain.legacyWindupTime(enemy);
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return EmpressBrain.legacyTelegraph(enemy, run);
    }

    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        EmpressBrain.legacyWindup(brain, enemy, run, seconds);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return EmpressBrain.legacyStrikeTime(enemy);
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        EmpressBrain.legacyStrikeStart(enemy, run);
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        EmpressBrain.legacyStrike(brain, enemy, run, seconds, clockBefore);
    }

    @Override
    public void end(Enemy enemy, GameRun run) {
        EmpressBrain.legacyStrikeEnd(enemy, run);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return EmpressBrain.legacyRecoverTime(enemy);
    }
}
