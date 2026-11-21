package ch.zhaw.abyss.domain;

/**
 * Erzeugt die Gegner eines Tauchgangs und entscheidet dabei, ob eine Art als Boss entsteht.
 *
 * <p>Muster: Simple Factory (Fabrik), Mitspieler {@link Enemy} und {@link Boss} (Produkte).
 */
final class EnemyFactory {
    private EnemyFactory() {}

    /**
     * Simple Factory: Wächterarten werden als {@link Boss} erzeugt, alle anderen als {@code Enemy}.
     *
     * @param id eindeutige Nummer
     * @param kind Gegnerart
     * @param affix Elite-Eigenschaft
     * @param x Position
     * @param y Position
     * @param strength Lebensfaktor
     * @param delay Verzögerung bis zum ersten Angriff
     * @return neuer Gegner
     */
    static Enemy create(
            long id,
            EnemyKind kind,
            Affix affix,
            double x,
            double y,
            double strength,
            double delay) {
        return kind.boss()
                ? new Boss(id, kind, affix, x, y, strength, delay)
                : new Enemy(id, kind, affix, x, y, strength, delay);
    }
}
