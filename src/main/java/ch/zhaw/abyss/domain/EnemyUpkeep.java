package ch.zhaw.abyss.domain;

/**
 * Pflegt alle Gegner je Schritt: Zeitgeber, Brand, Regeneration, Eliteschild, Verhalten und
 * Bewegung samt Rückstoss.
 *
 * <p>Nicht zuständig für die Entscheidungen der Gegner ({@link EnemyBehavior}) und für das
 * Entfernen besiegter Gegner ({@link GameRun#update}).
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link Enemy}, {@link
 * EnemyBehavior}, {@link ThreatRules}.
 */
final class EnemyUpkeep {
    /** Rückstoss eines Brandschadens: keiner. */
    private static final int NO_KNOCKBACK = 0;

    /** Anteil des Höchstlebens, den ein Elitegegner mit Selbstreparatur je Sekunde heilt. */
    private static final double REGENERATION_SHARE_PER_SECOND = .05;

    /** Obergrenze des Eliteschilds als Anteil des Höchstlebens. */
    private static final double ELITE_SHIELD_MAX_SHARE = .35;

    /** Anteil des Höchstlebens, um den sich der Eliteschild je Sekunde auflädt. */
    private static final double ELITE_SHIELD_REFILL_SHARE_PER_SECOND = .1;

    /**
     * Abklingrate des Rückstosses je Sekunde: Nach einer Sekunde bleibt der Anteil e hoch minus
     * {@value}.
     */
    private static final int KNOCKBACK_DECAY_PER_SECOND = 9;

    /** Tauchgang, dessen Gegner, Kampfregeln, Bedrohung, Raumtechnik und Raum die Pflege nutzt. */
    private final GameRun run;

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    EnemyUpkeep(GameRun run) {
        this.run = run;
    }

    /**
     * Pflegt jeden lebenden Gegner einmal, in der Reihenfolge der Gegnerliste.
     *
     * <p>Je Gegner: Zeitgeber und Brand, dann (nur wenn er den Brand überlebt) Regeneration,
     * Handeln und Bewegung. Gegner, die ein Verhalten in diesem Schritt herbeiruft, hängen am Ende
     * der Liste und werden im selben Schritt noch gepflegt. Das Verhalten kann Zufall ziehen und
     * Kennungen verbrauchen.
     *
     * @param seconds Schrittweite in Sekunden
     */
    void update(double seconds) {
        // Bitgenau (V4): Indexschleife, weil die Liste während des Durchlaufs wachsen kann.
        for (int i = 0; i < run.enemies.size(); i++) {
            var enemy = run.enemies.get(i);
            if (!enemy.alive()) continue;
            tickAndBurn(enemy, seconds);
            if (!enemy.alive()) continue;
            regenerate(enemy, seconds);
            act(enemy, seconds);
            moveWithKnockback(enemy, seconds);
        }
    }

    /**
     * Zählt Trefferblitz und Animationszeit weiter und verbucht den Brandschaden des Schritts. Der
     * Brand kann den Gegner besiegen; der Aufrufer prüft das danach.
     *
     * @param enemy lebender Gegner
     * @param seconds Schrittweite in Sekunden
     */
    private void tickAndBurn(Enemy enemy, double seconds) {
        enemy.hurtTime = Math.max(0, enemy.hurtTime - seconds);
        enemy.animationTime += seconds;
        double burn = enemy.statuses.update(seconds);
        if (burn > 0) run.combat.hitEnemy(enemy, burn, Combat.Source.BURN, NO_KNOCKBACK, enemy.x);
    }

    /**
     * Zählt die Treffersperre der Heilung herunter und heilt in fester Folge: Selbstreparatur des
     * Elitegegners, Regeneration der Bedrohung ({@link ThreatRules#regenerate}), Aufladen des
     * Eliteschilds. Selbstreparatur und Schild wirken erst, wenn die Sperre abgelaufen ist.
     *
     * @param enemy lebender Gegner
     * @param seconds Schrittweite in Sekunden
     */
    private void regenerate(Enemy enemy, double seconds) {
        enemy.regenDelay -= seconds;
        if (enemy.affix == Affix.REGENERATING && enemy.regenDelay <= 0)
            enemy.health =
                    Math.min(
                            enemy.maxHealth,
                            enemy.health
                                    + enemy.maxHealth * REGENERATION_SHARE_PER_SECOND * seconds);
        run.threats.regenerate(enemy, seconds);
        if (enemy.affix == Affix.SHIELDED && enemy.regenDelay <= 0)
            enemy.eliteShield =
                    Math.min(
                            enemy.maxHealth * ELITE_SHIELD_MAX_SHARE,
                            enemy.eliteShield
                                    + enemy.maxHealth
                                            * ELITE_SHIELD_REFILL_SHARE_PER_SECOND
                                            * seconds);
    }

    /**
     * Lässt den Gegner handeln: Eingefroren steht er still (Flieger auch in der Höhe), unter Schock
     * steht ein betäubbarer Gegner still, sonst entscheidet sein Verhalten mit der durch Kälte
     * verkürzten Schrittweite.
     *
     * @param enemy lebender Gegner
     * @param seconds Schrittweite in Sekunden
     */
    private void act(Enemy enemy, double seconds) {
        if (enemy.statuses.active(Status.FREEZE)) {
            enemy.vx = 0;
            if (enemy.flying()) enemy.vy = 0;
        } else if (enemy.statuses.active(Status.SHOCK) && enemy.staggerable()) enemy.vx = 0;
        else enemy.behavior.update(enemy, run, seconds * enemy.statuses.slowFactor());
    }

    /**
     * Bewegt den Gegner mit eigener Geschwindigkeit, Rückstoss und Schub der Raumtechnik und lässt
     * den Rückstoss abklingen. Die eigene Geschwindigkeit gilt nach der Bewegung unverändert
     * weiter; ein verborgener Gegner bewegt sich nicht.
     *
     * @param enemy lebender Gegner
     * @param seconds Schrittweite in Sekunden
     */
    private void moveWithKnockback(Enemy enemy, double seconds) {
        double own = enemy.vx;
        if (enemy.state != Enemy.State.HIDDEN) {
            enemy.vx = own + enemy.knockVx + run.machinery.push(enemy);
            enemy.move(run.view().layout(), seconds);
            enemy.vx = own;
        }
        enemy.knockVx *= Math.exp(-KNOCKBACK_DECAY_PER_SECOND * seconds);
    }
}
