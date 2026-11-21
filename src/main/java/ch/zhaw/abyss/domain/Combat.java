package ch.zhaw.abyss.domain;

/**
 * Schadensregeln des Tauchgangs: Treffer auf Gegner mit Kritik, Panzerung, Zuständen und
 * Modul-Auslösern; Treffer auf die Figur mit Schild, Barriere und Wiederbelebung; Explosionen und
 * Kettenblitze. Wird ausschliesslich von {@link GameRun} und den Gegnerstrategien benutzt.
 */
final class Combat {
    /** Sprünge eines Kettenblitzes ohne Angabe ({@value}). */
    private static final int DEFAULT_CHAIN_JUMP_COUNT = 1;

    /** Herkunft eines Treffers. Bestimmt, welche Faktoren und Auslöser gelten. */
    enum Source {
        MELEE,
        PROJECTILE,
        ABILITY,
        CHAIN,
        EXPLOSION,
        BURN,
        DASH,
        DRONE,
        /** Raumtechnik: ohne Werte der Figur, durchschlägt Panzerung. */
        MACHINE,
        /** Kreiselmesser: Werkzeugschaden, aber ohne Kritik und Lebensraub. */
        ORBIT
    }

    private final GameRun run;
    private final ChainLightning chainLightning;
    private final BlastQueue blastQueue;
    private final EnemyDefeat enemyDefeat;
    private final PlayerHurt playerHurt;
    private final HitReactions hitReactions;
    private final EnemyHit enemyHit;

    Combat(GameRun run) {
        this.run = run;
        this.chainLightning = new ChainLightning(run, this);
        this.blastQueue = new BlastQueue(run, this);
        this.enemyDefeat = new EnemyDefeat(run, this);
        this.playerHurt = new PlayerHurt(run, this);
        this.hitReactions = new HitReactions(run);
        this.enemyHit = new EnemyHit(run, this, hitReactions, enemyDefeat);
    }

    /**
     * Leitet weiter an {@link EnemyHit#apply(Enemy, double, Source, double, double)}.
     *
     * @param e Ziel
     * @param base Grundschaden vor Faktoren
     * @param source Herkunft
     * @param knockback Rückstoss in Einheiten pro Sekunde
     * @param sourceX Herkunft des Treffers für Richtung und Frontalblock
     * @return tatsächlich zugefügter Schaden
     */
    double hitEnemy(Enemy e, double base, Source source, double knockback, double sourceX) {
        return enemyHit.apply(e, base, source, knockback, sourceX);
    }

    /**
     * Wendet einen Zustand an; wie der Gegner reagiert, entscheidet er selbst (Wächter frieren
     * nicht ein, siehe {@link Boss}).
     *
     * @param e Ziel
     * @param status Zustand
     * @param seconds Dauer
     */
    void applyStatus(Enemy e, Status status, double seconds) {
        e.applyStatus(status, seconds);
    }

    /**
     * Leitet weiter an {@link PlayerHurt#apply(double, double, Enemy, boolean)}.
     *
     * @param amount bereits skalierter Schaden
     * @param sourceX Herkunft für den Rückstoss
     * @param source angreifender Gegner oder {@code null}
     * @param melee {@code true} für Nahkampf, relevant für Dornenpanzer und Druckschild
     * @return {@code true}, wenn der Treffer angenommen wurde
     */
    boolean hurtPlayer(double amount, double sourceX, Enemy source, boolean melee) {
        return playerHurt.apply(amount, sourceX, source, melee);
    }

    /**
     * Löst eine Explosion aus.
     *
     * @param x Mittelpunkt
     * @param y Mittelpunkt
     * @param radius Radius
     * @param damage Schaden
     * @param hurtsPlayer trifft die spielende Figur
     * @param hurtsEnemies trifft Gegner und Kisten
     * @param status optionaler Zustand für getroffene Gegner
     */
    void explode(
            double x,
            double y,
            double radius,
            double damage,
            boolean hurtsPlayer,
            boolean hurtsEnemies,
            Status status) {
        explode(x, y, radius, damage, hurtsPlayer, hurtsEnemies, status, Source.EXPLOSION);
    }

    /**
     * Leitet weiter an {@link BlastQueue#explode(double, double, double, double, boolean, boolean,
     * Status, Source)}.
     *
     * @param x Mittelpunkt
     * @param y Mittelpunkt
     * @param radius Radius
     * @param damage Grundschaden
     * @param hurtsPlayer trifft die Figur
     * @param hurtsEnemies trifft Gegner
     * @param status Zustand für getroffene Gegner oder {@code null}
     * @param source Herkunft der Treffer auf Gegner
     */
    void explode(
            double x,
            double y,
            double radius,
            double damage,
            boolean hurtsPlayer,
            boolean hurtsEnemies,
            Status status,
            Source source) {
        blastQueue.explode(x, y, radius, damage, hurtsPlayer, hurtsEnemies, status, source);
    }

    /** Leitet weiter an {@link BlastQueue#flush()}. */
    void flush() {
        blastQueue.flush();
    }

    /**
     * Springt vom Ursprung auf den nächsten weiteren Gegner über.
     *
     * @param origin Ausgangsgegner
     * @param damage Grundschaden
     * @param range maximale Reichweite
     */
    void chain(Enemy origin, double damage, double range) {
        chain(origin, damage, range, DEFAULT_CHAIN_JUMP_COUNT);
    }

    /**
     * Leitet weiter an {@link ChainLightning#chain(Enemy, double, double, int)}.
     *
     * @param origin Ausgangsgegner
     * @param damage Schaden je Sprung
     * @param range Sprungweite
     * @param jumps Anzahl Sprünge
     */
    void chain(Enemy origin, double damage, double range, int jumps) {
        chainLightning.chain(origin, damage, range, jumps);
    }
}
