package ch.zhaw.abyss.domain;

/**
 * Übergang: leitet die Haken eines Musters des Schottmeisters, das noch keine eigene Klasse hat, an
 * die noch nicht aufgeteilten Verzweigungen in {@link WardenBrain} weiter. Entfällt, sobald das
 * letzte Muster umgezogen ist.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link WardenBrain}.
 */
final class WardenLegacyAttack implements BossAttack {
    @Override
    public void chosen(Enemy enemy, GameRun run) {
        WardenBrain.legacyChosen(enemy, run);
    }

    @Override
    public double windupSeconds(Enemy enemy) {
        return WardenBrain.legacyWindupTime(enemy);
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return WardenBrain.legacyTelegraph(enemy, run);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return WardenBrain.legacyStrikeTime(enemy);
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        WardenBrain.legacyStrikeStart(enemy, run);
    }

    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        WardenBrain.legacyStrike(enemy, run);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return WardenBrain.legacyRecoverTime(enemy);
    }
}
