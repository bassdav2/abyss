package ch.zhaw.abyss.domain;

/**
 * Erzeugt die Gegner eines Tauchgangs und entscheidet dabei, ob eine Art als Boss entsteht.
 *
 * <p>Nicht zuständig für die Kennung (sie kommt vom Aufrufer), für das Einreihen in den Raum und
 * für Verstärkungen nach der Erzeugung ({@link EnemySpawner}, {@link ThreatRules}). Das Verhalten
 * der Art holt die Fabrik aus {@link EnemyBehaviors} und gibt es dem Gegner mit.
 *
 * <p>Muster: Simple Factory (wählt zwischen den Produkten {@link Enemy} und {@link Boss}), Kunde
 * {@link EnemySpawner}.
 */
final class EnemyFactory {
    private EnemyFactory() {}

    /**
     * Erzeugt einen Gegner: Arten, die {@link EnemyKind#boss()} als Boss ausweist, als {@link
     * Boss}, alle anderen als {@code Enemy}. Zieht keinen Zufall und verbraucht keine Kennung.
     *
     * @param id eindeutige Kennung im Raum
     * @param kind Gegnerart
     * @param affix Elite-Eigenschaft, {@link Affix#NONE} für gewöhnliche Gegner
     * @param x Lage der Mitte in Welteinheiten
     * @param y Fusshöhe in Welteinheiten
     * @param strength Faktor auf das Grundleben der Art (1 = unverändert)
     * @param delay Verzögerung in Sekunden bis zum ersten Angriff
     * @return neuer Gegner im Kampfzustand Auftritt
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
                ? new Boss(id, kind, affix, x, y, strength, delay, EnemyBehaviors.of(kind))
                : new Enemy(id, kind, affix, x, y, strength, delay, EnemyBehaviors.of(kind));
    }
}
