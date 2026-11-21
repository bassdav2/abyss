package ch.zhaw.abyss.domain;

/**
 * Übergang: leitet die Haken eines Reaktormusters, das noch keine eigene Klasse hat, an die noch
 * nicht aufgeteilten Verzweigungen in {@link ReactorBrain} weiter. Entfällt, sobald das letzte
 * Muster umgezogen ist.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link ReactorBrain}.
 */
final class ReactorLegacyAttack implements BossAttack {
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        ReactorBrain.legacyChosen(enemy, run);
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return ReactorBrain.legacyWindupTime(enemy);
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return ReactorBrain.legacyTelegraph(enemy, run);
    }

    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        ReactorBrain.legacyWindup(brain, enemy, run, seconds);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return ReactorBrain.legacyStrikeTime(enemy);
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        ReactorBrain.legacyStrikeStart(enemy, run);
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        ReactorBrain.legacyStrike(enemy, run, seconds);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return ReactorBrain.legacyRecoverTime(enemy);
    }
}
