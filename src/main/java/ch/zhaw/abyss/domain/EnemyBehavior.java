package ch.zhaw.abyss.domain;

/**
 * Verhalten einer Gegnerart: entscheidet je Simulationsschritt über Bewegung, Kampfzustand und
 * Angriffe eines Gegners.
 *
 * <p>Zustandslos: Ein Exemplar wird von allen Gegnern derselben Art geteilt, alles Veränderliche
 * liegt am {@link Enemy}.
 *
 * <p>Muster: Strategie (Schnittstelle), Mitspieler {@link Enemy} (Kontext), {@link Brain}.
 */
interface EnemyBehavior {
    /**
     * Entscheidet Bewegung, Zustandswechsel und Angriffe für einen Simulationsschritt. Darf den
     * Zufallsstrom des Tauchgangs ziehen, Kennungen verbrauchen und Ereignisse melden.
     *
     * @param enemy gesteuerter Gegner
     * @param run laufender Tauchgang, über den das Verhalten Figur, Raum und Kampf erreicht
     * @param seconds bereits um Kälte verlangsamte Schrittweite in Sekunden
     */
    void update(Enemy enemy, GameRun run, double seconds);
}
