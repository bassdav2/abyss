package ch.zhaw.abyss.domain;

/**
 * Bedrohung eines Raums mit ihren Anzeigetexten: eine Prüfung, die einen bestimmten Build verlangt.
 * Wer sich auf keine Stärke festlegt, gerät in solchen Räumen in Bedrängnis. Die Routenwahl zeigt
 * die Bedrohung und ob der aktuelle Build darauf vorbereitet ist. Bestandene Prüfungen bringen
 * seltenere Beute und einen Kern.
 *
 * <p>Nicht zuständig für die Regeln der Vorbereitung ({@link BuildReadiness}), für die Wirkung der
 * Bedrohung im laufenden Raum ({@link ThreatRules}) und für ihre Wirkung auf die Raumerzeugung
 * ({@link WaveGenerator}, {@link EnemyPicker}, {@link HordeGenerator}, {@link HordeMix}, {@link
 * ConditionRules}).
 *
 * <p>Datentabelle: je Bedrohung Anzeigename, Wirkung und Gegenmittel als Spieltext. Namen,
 * Reihenfolge und Anzahl der Konstanten sind Spielregel: Die Raumerzeugung wählt über die Position,
 * und der Name reist als Text in Ereignissen.
 */
public enum Threat {
    /** Keine besondere Bedrohung. */
    NONE("", "", ""),
    /** Panzerschwarm: normale Treffer wirken nur zu 35 Prozent. */
    ARMORED(
            "Panzerschwarm",
            "Alle Gegner tragen Panzer. Normale Treffer wirken nur zu 35 %.",
            "Krits, Brand, Explosionen, Blitze"),
    /** Flutwelle: dreimal so viele, halb so zähe Schwarmgegner. */
    FLOOD(
            "Flutwelle",
            "Dreimal so viele Schwarmgegner mit halbem Leben.",
            "Flächenschaden, Kreiselmesser, Teslafeld, Kettenreaktion"),
    /** Kolosse: wenige Elitegegner mit vierfachem Leben. */
    COLOSSUS(
            "Kolosse",
            "Wenige Elitegegner, riesig und vierfach so zäh.",
            "Einzelschaden, Krit, Waffenstufe"),
    /** Luftschlag: ausschliesslich fliegende Gegner. */
    SKY(
            "Luftschlag",
            "Nur fliegende Gegner, hoch über dem Boden.",
            "Geschosse, Zielsucher, Teslafeld, Sprünge"),
    /** Brutnester: Nester speien Milben, bis sie zerstört sind. */
    NESTS(
            "Brutnester",
            "Nester speien Milben. Fällt ein Nest, stirbt seine Brut.",
            "Hoher Einzelschaden, schnelles Vorrücken"),
    /** Sperrfeuer: Schützen und Prismaquallen überziehen den Raum mit Geschossen. */
    BARRAGE(
            "Sperrfeuer",
            "Spucker und Prismaquallen füllen den Raum mit Geschossen, dazu Einschläge.",
            "Ausweichen, Schild, Barriere, Tempo"),
    /** Regeneration: Gegner heilen schnell, solange sie nicht brennen oder frieren. */
    REGEN(
            "Regeneration",
            "Gegner heilen sich rasch, solange sie weder brennen noch frieren.",
            "Brand, Kälte, Schadensspitzen");
    private final String title, description, counter;

    /**
     * @param title Anzeigename, leer für {@link #NONE}
     * @param description Wirkung in einem Satz als Spieltext
     * @param counter Spieltext dazu, was gegen die Bedrohung hilft
     */
    Threat(String title, String description, String counter) {
        this.title = title;
        this.description = description;
        this.counter = counter;
    }

    /** Anzeigename, leer für {@link #NONE}. */
    public String title() {
        return title;
    }

    /** Wirkung in einem Satz als Spieltext. */
    public String description() {
        return description;
    }

    /** Spieltext dazu, was gegen diese Bedrohung hilft. */
    public String counter() {
        return counter;
    }

    /**
     * Prüft, ob ein Build auf die Bedrohung vorbereitet ist. Die Regel je Bedrohung steht in {@link
     * BuildReadiness#prepared}.
     *
     * @param player Figur mit aktuellem Build
     * @return {@code true}, wenn der Build die passende Stärke mitbringt
     */
    public boolean prepared(Player player) {
        return BuildReadiness.prepared(this, player);
    }
}
