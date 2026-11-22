package ch.zhaw.abyss.domain;

/**
 * Seltenheit eines Upgrades: bestimmt Ziehgewicht in der Beute, Schwarzmarktpreis,
 * Vorgabe-Höchststufe, Freischaltpreis und ob der Grenzbrecher die Höchststufe anhebt.
 *
 * <p>Muster: Datentabelle (eine Zeile je Seltenheit), Mitspieler {@link Item}.
 *
 * <p>Datentabelle: Spalten Titel, Schwarzmarktpreis in Schrott, Ziehgewicht, Vorgabe-Höchststufe in
 * Stufen, Freischaltpreis in Kernen, vom Grenzbrecher anhebbar. Die Reihenfolge der Konstanten ist
 * ein Rang (Vergleiche über {@code ordinal()} in Beute, Anzeige und Testspieler) und ändert sich
 * nie.
 */
public enum Rarity {
    /** Häufigste Stufe; Grundstock der Beute. */
    COMMON("Standard", 30, 70, 8, 4, true),
    /** Seltene Stufe; Mindestseltenheit gefährlicher Räume. */
    RARE("Selten", 55, 24, 5, 7, true),
    /** Legendäre Stufe; erste Bosskarte. */
    LEGENDARY("Legendär", 90, 6, 2, 12, false),
    /** Verfluchte Upgrades; nur über den Schrein, nie in der Beute. */
    CURSED("Verflucht", 0, 0, 1, 0, false),

    /** Evolution: entsteht aus einem ausgereizten Upgrade und seinem Partner. */
    MYTHIC("Evolution", 0, 0, 1, 0, false);

    private final String title;
    private final int price;
    private final int weight;
    private final int defaultMaxStacks;
    private final int unlockCost;
    private final boolean raisedByLimitBreak;

    /**
     * @param title angezeigter Name
     * @param price Grundpreis beim Schwarzmarkt in Schrott
     * @param weight relatives Ziehgewicht in der Beute
     * @param defaultMaxStacks Höchststufe eines Upgrades ohne eigene Angabe, in Stufen
     * @param unlockCost Preis der dauerhaften Freischaltung in Kernen
     * @param raisedByLimitBreak {@code true}, wenn der Grenzbrecher die Höchststufe anhebt
     */
    Rarity(
            String title,
            int price,
            int weight,
            int defaultMaxStacks,
            int unlockCost,
            boolean raisedByLimitBreak) {
        this.title = title;
        this.price = price;
        this.weight = weight;
        this.defaultMaxStacks = defaultMaxStacks;
        this.unlockCost = unlockCost;
        this.raisedByLimitBreak = raisedByLimitBreak;
    }

    /**
     * @return angezeigter Name
     */
    public String title() {
        return title;
    }

    /**
     * @return Grundpreis beim Schwarzmarkt in Schrott
     */
    public int price() {
        return price;
    }

    /**
     * @return relatives Ziehgewicht in der normalen Beute
     */
    public int weight() {
        return weight;
    }

    /**
     * Höchststufe eines Upgrades dieser Seltenheit, wenn der Katalog keine eigene nennt.
     *
     * @return Höchststufe innerhalb eines Tauchgangs in Stufen
     */
    int defaultMaxStacks() {
        return defaultMaxStacks;
    }

    /**
     * Preis der dauerhaften Freischaltung eines Upgrades dieser Seltenheit.
     *
     * @return Preis in Kernen; 0 bei Seltenheiten, die man nicht freischaltet
     */
    int unlockCost() {
        return unlockCost;
    }

    /**
     * Ob der Grenzbrecher die Höchststufe der Upgrades dieser Seltenheit anhebt (Standard und
     * Selten). Noch ohne Aufrufer; bleibt als Angebot für {@link Player} und {@link
     * OfferGenerator}, die dieselbe Menge heute selbst ausdrücken.
     *
     * @return {@code true} für Standard und Selten
     */
    boolean raisedByLimitBreak() {
        return raisedByLimitBreak;
    }
}
