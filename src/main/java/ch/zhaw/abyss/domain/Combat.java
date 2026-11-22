package ch.zhaw.abyss.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Einziger Einstieg für Schaden im Tauchgang: Treffer auf Gegner und auf die Figur, Zustände,
 * Explosionen und Kettenblitze. Benutzt von {@link GameRun}, {@link Arsenal}, {@link Ballistics},
 * {@link PlayerMotor}, {@link Machinery}, {@link Loot}, den Gegnerstrategien und den
 * Wächtergehirnen.
 *
 * <p>Nicht zuständig für die Rechnung selbst; sie liegt bei den Mitarbeitern. Die Mitarbeiter rufen
 * einander über diese Fassade auf, weil Treffer, Abschuss und Explosion sich gegenseitig auslösen.
 *
 * <p>Muster: Fassade, Mitspieler {@link EnemyHit}, {@link PlayerHurt}, {@link EnemyDefeat}, {@link
 * HitReactions}, {@link ChainLightning}, {@link BlastQueue}.
 */
final class Combat {
    /** Sprünge eines Kettenblitzes ohne Angabe ({@value}). */
    private static final int DEFAULT_CHAIN_JUMP_COUNT = 1;

    /**
     * Herkunft eines Treffers. Bestimmt, welche Faktoren und Auslöser gelten; der Name erscheint
     * als Text im Trefferereignis und steuert dort Klang und Effekt. Reihenfolge nie ändern.
     */
    enum Source {
        /** Nahkampfschlag: direkter Treffer mit Waffenschaden, Kritik, Lebensraub und Zuständen. */
        MELEE,
        /** Geschoss der Figur: direkter Treffer wie der Nahkampf. */
        PROJECTILE,
        /** Fähigkeit: Fähigkeitsschaden ohne Kritik. */
        ABILITY,
        /** Kettenblitz: Waffenschaden ohne Kritik. */
        CHAIN,
        /** Explosion: Fähigkeitsschaden ohne Kritik. */
        EXPLOSION,
        /**
         * Brand und Rohschaden ohne Faktoren der Figur (auch Dornenpanzer und Todesblick): ohne
         * Lagezuschlag, Frontalblock und Trefferblinken.
         */
        BURN,
        /** Klingenrumpf beim Ausweichen: Waffenschaden ohne Kritik. */
        DASH,
        /** Drohne: Fähigkeitsschaden mit Kritik, aber kein direkter Treffer. */
        DRONE,
        /** Raumtechnik: ohne Werte der Figur, durchschlägt Panzerung. */
        MACHINE,
        /** Kreiselmesser: Werkzeugschaden, aber ohne Kritik und Lebensraub. */
        ORBIT;

        /** Direkte Treffer: Nahkampf und Geschoss der Figur. */
        private static final Set<Source> DIRECT = EnumSet.of(MELEE, PROJECTILE);

        /** Gewöhnliche Treffer, die Panzerschwarm und Krabbenschale ohne Kritik dämpfen. */
        private static final Set<Source> PLAIN = EnumSet.of(MELEE, PROJECTILE, ORBIT, DASH, DRONE);

        /** Ob der Treffer direkt ist: Nahkampf oder Geschoss der Figur. */
        boolean direct() {
            return DIRECT.contains(this);
        }

        /** Ob der Treffer einen Kritikwurf zieht: direkte Treffer und die Drohne. */
        boolean rollsCrit() {
            return direct() || this == DRONE;
        }

        /**
         * Ob der Treffer ohne Kritik als gewöhnlich gilt und an Panzerschwarm und Krabbenschale
         * gedämpft wird.
         */
        boolean plain() {
            return PLAIN.contains(this);
        }

        /** Ob ein Frontalblock den Treffer dämpft: alle ausser Brand und Raumtechnik. */
        boolean blockable() {
            return this != BURN && this != MACHINE;
        }

        /** Ob der Treffer Bosspanzer und Deckung durchschlägt: nur Raumtechnik. */
        boolean piercesArmor() {
            return this == MACHINE;
        }
    }

    /** Laufender Tauchgang. Ohne Leser (totes Feld). */
    private final GameRun run;

    private final ChainLightning chainLightning;
    private final BlastQueue blastQueue;
    private final EnemyDefeat enemyDefeat;
    private final PlayerHurt playerHurt;
    private final HitReactions hitReactions;
    private final EnemyHit enemyHit;

    /**
     * Baut die Mitarbeiter. Liest nichts aus dem Tauchgang, weil er beim Aufruf noch im Aufbau ist.
     *
     * @param run laufender Tauchgang
     */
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
     * Fügt einem Gegner Schaden der spielenden Figur zu: Schaden rechnen, buchen, Folgen auslösen
     * und den Abschuss prüfen. Siehe {@link EnemyHit#apply(Enemy, double, Source, double, double)}.
     *
     * @param e Ziel
     * @param base Grundschaden vor Faktoren
     * @param source Herkunft
     * @param knockback Rückstoss in Welteinheiten je Sekunde
     * @param sourceX x-Lage der Trefferquelle in Welteinheiten, für Richtung und Frontalblock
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
     * @param seconds Dauer in Sekunden
     */
    void applyStatus(Enemy e, Status status, double seconds) {
        e.applyStatus(status, seconds);
    }

    /**
     * Fügt der spielenden Figur Schaden zu; Barriere, Schild und Bollwerk können den Treffer
     * abfangen. Siehe {@link PlayerHurt#apply(double, double, Enemy, boolean)}.
     *
     * @param amount bereits skalierter Schaden
     * @param sourceX x-Lage der Trefferquelle in Welteinheiten, für den Rückstoss
     * @param source angreifender Gegner oder {@code null}
     * @param melee {@code true} für Nahkampf, relevant für Dornenpanzer und Druckschild
     * @return {@code true}, wenn der Treffer angenommen wurde
     */
    boolean hurtPlayer(double amount, double sourceX, Enemy source, boolean melee) {
        return playerHurt.apply(amount, sourceX, source, melee);
    }

    /**
     * Löst eine Explosion mit der Herkunft {@link Source#EXPLOSION} aus.
     *
     * @param x Mittelpunkt in Welteinheiten
     * @param y Mittelpunkt in Welteinheiten
     * @param radius Radius in Welteinheiten
     * @param damage Grundschaden
     * @param hurtsPlayer trifft die Figur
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
     * Löst eine Explosion mit der angegebenen Herkunft aus; während einer laufenden Auswertung
     * reiht sie sich hinter die wartenden ein. Siehe {@link BlastQueue#explode(double, double,
     * double, double, boolean, boolean, Status, Source)}.
     *
     * @param x Mittelpunkt in Welteinheiten
     * @param y Mittelpunkt in Welteinheiten
     * @param radius Radius in Welteinheiten
     * @param damage Grundschaden
     * @param hurtsPlayer trifft die Figur
     * @param hurtsEnemies trifft Gegner und Kisten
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

    /** Wertet wartende Explosionen aus. Siehe {@link BlastQueue#flush()}. */
    void flush() {
        blastQueue.flush();
    }

    /**
     * Kettenblitz mit {@value #DEFAULT_CHAIN_JUMP_COUNT} Sprung vom Ursprung auf den nächsten
     * weiteren Gegner.
     *
     * @param origin Ausgangsgegner
     * @param damage Grundschaden
     * @param range maximale Reichweite in Welteinheiten
     */
    void chain(Enemy origin, double damage, double range) {
        chain(origin, damage, range, DEFAULT_CHAIN_JUMP_COUNT);
    }

    /**
     * Lässt einen Kettenblitz über mehrere Sprünge laufen; jeder Gegner wird höchstens einmal
     * getroffen. Siehe {@link ChainLightning#chain(Enemy, double, double, int)}.
     *
     * @param origin Ausgangsgegner
     * @param damage Schaden je Sprung
     * @param range Sprungweite in Welteinheiten
     * @param jumps Anzahl Sprünge
     */
    void chain(Enemy origin, double damage, double range, int jumps) {
        chainLightning.chain(origin, damage, range, jumps);
    }
}
