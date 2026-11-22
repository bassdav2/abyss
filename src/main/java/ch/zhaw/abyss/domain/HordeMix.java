package ch.zhaw.abyss.domain;

/**
 * Schwarmmischung einer Welle: welche Arten nachströmen und mit welchem Anteil an der Gesamtzahl.
 *
 * <p>Datentabelle: eine Zeile je Bedrohung mit eigener Mischung und eine für das Endgame; die
 * Mischung je Sektion entsteht aus {@link SectorProfile}. Gelesen von {@link HordeGenerator}. Arten
 * und Anteile stehen in derselben Reihenfolge; die Arrays werden nie beschrieben und nie
 * herausgereicht.
 *
 * @param kinds Schwarmarten; die letzte bekommt beim Aufteilen den Rest
 * @param shares Anteil je Art (0 bis 1) in derselben Reihenfolge
 */
record HordeMix(EnemyKind[] kinds, double[] shares) {
    /** Mischung der Bedrohung Himmel: Flieger. */
    static final HordeMix SKY =
            new HordeMix(
                    new EnemyKind[] {
                        EnemyKind.GLOWFISH, EnemyKind.NANODRONE, EnemyKind.LANCER, EnemyKind.PRISM
                    },
                    new double[] {.3, .3, .2, .2});

    /** Mischung der Bedrohung Sperrfeuer: Fernkämpfer. */
    static final HordeMix BARRAGE =
            new HordeMix(
                    new EnemyKind[] {
                        EnemyKind.SPITTER, EnemyKind.PRISM, EnemyKind.MITE, EnemyKind.FUSE
                    },
                    new double[] {.35, .3, .2, .15});

    /** Mischung der Bedrohung Panzerung. */
    static final HordeMix ARMORED =
            new HordeMix(
                    new EnemyKind[] {EnemyKind.CRAB, EnemyKind.MITE, EnemyKind.SPITTER},
                    new double[] {.3, .4, .3});

    /** Mischung der Bedrohung Flut. */
    static final HordeMix FLOOD =
            new HordeMix(
                    new EnemyKind[] {EnemyKind.MITE, EnemyKind.FUSE, EnemyKind.GLOWFISH},
                    new double[] {.5, .25, .25});

    /** Mischung des Endgames: acht Arten, acht Angriffe. */
    static final HordeMix ENDGAME =
            new HordeMix(
                    new EnemyKind[] {
                        EnemyKind.MITE,
                        EnemyKind.NANODRONE,
                        EnemyKind.GLOWFISH,
                        EnemyKind.FUSE,
                        EnemyKind.SPITTER,
                        EnemyKind.CRAB,
                        EnemyKind.LANCER,
                        EnemyKind.PRISM
                    },
                    new double[] {.17, .14, .12, .13, .12, .11, .11, .10});

    /**
     * Wählt die Mischung nach Bedrohung, dann nach Endgame, sonst nach Sektion und Raumposition.
     * Zieht nicht.
     *
     * @param context Eckdaten des Raums
     * @param threat Bedrohung des Raums
     * @return Schwarmmischung der Welle
     */
    static HordeMix of(RoomContext context, Threat threat) {
        if (threat == Threat.SKY) return SKY;
        if (threat == Threat.BARRAGE) return BARRAGE;
        if (threat == Threat.ARMORED) return ARMORED;
        if (threat == Threat.FLOOD) return FLOOD;
        // Im Endgame mischt der Abgrund alle Schwärme.
        if (context.escalation() > 0) return ENDGAME;
        var profile = SectorProfile.of(context.sector());
        return new HordeMix(
                profile.swarmKinds(context.depth()), profile.swarmShares(context.depth()));
    }
}
