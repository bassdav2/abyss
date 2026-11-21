package ch.zhaw.abyss.domain;

/**
 * Übergang: leitet die Haken eines Musters der Brutmutter, das noch keine eigene Klasse hat, an die
 * noch nicht aufgeteilten Verzweigungen in {@link BroodBrain} weiter. Entfällt, sobald das letzte
 * Muster umgezogen ist.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodLegacyAttack implements BossAttack {
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        BroodBrain.legacyChosen(enemy, run);
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return BroodBrain.legacyWindupTime(enemy);
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return BroodBrain.legacyTelegraph(enemy, run);
    }

    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        BroodBrain.legacyWindup(brain, enemy, run, seconds);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return BroodBrain.legacyStrikeTime(enemy);
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        BroodBrain.legacyStrikeStart(enemy, run);
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        BroodBrain.legacyStrike(enemy, run, seconds, clockBefore);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return BroodBrain.legacyRecoverTime(enemy);
    }

    @Override
    public void recover(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        BroodBrain.legacyRecover(brain, enemy, run, seconds);
    }
}
