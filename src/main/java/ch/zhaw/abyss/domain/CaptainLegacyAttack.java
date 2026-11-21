package ch.zhaw.abyss.domain;

/**
 * Übergang: leitet die Haken eines Musters des Lotsen, das noch keine eigene Klasse hat, an die
 * noch nicht aufgeteilten Verzweigungen in {@link CaptainBrain} weiter. Entfällt, sobald das letzte
 * Muster umgezogen ist.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainLegacyAttack implements BossAttack {
    @Override
    public double windupSeconds(Enemy enemy) {
        return CaptainBrain.legacyWindupTime(enemy);
    }

    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return CaptainBrain.legacyTelegraph(enemy, run);
    }

    @Override
    public double strikeSeconds(Enemy enemy) {
        return CaptainBrain.legacyStrikeTime(enemy);
    }

    @Override
    public void begin(Enemy enemy, GameRun run) {
        CaptainBrain.legacyStrikeStart(enemy, run);
    }

    @Override
    public double recoverSeconds(Enemy enemy) {
        return CaptainBrain.legacyRecoverTime(enemy);
    }
}
