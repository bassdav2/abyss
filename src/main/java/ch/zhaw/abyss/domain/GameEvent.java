package ch.zhaw.abyss.domain;

/**
 * Einmaliges Ereignis eines Simulationsschritts für Klang, Partikel, Kamera und HUD. Die Domäne
 * kennt deren Umsetzung nicht: Sie sammelt die Ereignisse, die Oberfläche holt sie ab ({@link
 * GameRun#drainEvents()}).
 *
 * <p>Was {@code amount} und {@code text} bedeuten, hängt von der Art ab und steht an jeder
 * Konstante von {@link Type}. Nennt eine Art nichts, ist der Betrag 0 und der Text leer. Texte sind
 * entweder Anzeigetexte (Titel, Ansagen) oder Schlüssel, die Klang und Darstellung zeichengenau
 * vergleichen (Gross- und Kleinschreibung zählt). Die Namen der Arten, die Schlüssel und die als
 * Text gesendeten Enum-Namen sind Vertrag und bleiben, wie sie sind.
 *
 * @param type Ereignisart
 * @param x horizontale Weltposition
 * @param y vertikale Weltposition
 * @param amount Zahlwert, Bedeutung je Art (Schaden, Radius, Ordnungszahl einer Art, Stufe)
 * @param text Schlüssel oder Anzeigetext, Bedeutung je Art; leer, wenn die Art keinen trägt
 * @param x2 zweiter Punkt horizontal, etwa der Ursprung eines Kettenblitzes; sonst gleich {@code x}
 * @param y2 zweiter Punkt vertikal; sonst gleich {@code y}
 */
public record GameEvent(
        Type type, double x, double y, double amount, String text, double x2, double y2) {
    /** Betrag eines Ereignisses, dessen Art keinen Zahlwert trägt. */
    static final int NO_AMOUNT = 0;

    /**
     * Ereignisarten. Reihenfolge und Namen sind Vertrag; je Konstante steht, was Betrag und Text
     * tragen.
     */
    public enum Type {
        /**
         * Die Figur schlägt zu. Betrag: Index des Schlags in der Kombination; Text: Name des
         * Schlagstils.
         */
        SWING,
        /**
         * Ein Gegner nimmt Schaden. Betrag: Schaden; Text: Name der Schadensquelle ({@code MELEE},
         * {@code BURN} …), ab der zweiten Stufe eines kritischen Treffers gefolgt von «#» und der
         * Stufe.
         */
        HIT,
        /** Kritischer Treffer auf einen Gegner; Nutzlast wie {@link #HIT}. */
        CRIT,
        /** Die Figur nimmt Schaden. Betrag: Schaden. */
        PLAYER_HIT,
        /** Der Schild der Figur fängt Schaden ab. Betrag: abgefangener Schaden. */
        SHIELD_HIT,
        /**
         * Ein Treffer wird abgewehrt: Deckung oder Schale eines Gegners oder die Barriere der
         * Figur.
         */
        BLOCK,
        /**
         * Ein gewöhnlicher Gegner ist besiegt. Betrag: Ordnungszahl der {@link EnemyKind}; Text:
         * ihr Titel, leer für mitgerissene Begleiter und abgebrochene Schwärme.
         */
        ENEMY_DOWN,
        /** Ein Elitegegner ist besiegt; Nutzlast wie {@link #ENEMY_DOWN}. */
        ELITE_DOWN,
        /** Ein Boss ist besiegt; Nutzlast wie {@link #ENEMY_DOWN}. */
        BOSS_DOWN,
        /** Die Figur weicht aus. */
        DASH,
        /** Die Figur springt vom Boden ab. */
        JUMP,
        /** Die Figur springt in der Luft. */
        AIR_JUMP,
        /** Die Figur landet nach schnellem Fall. Betrag: Fallgeschwindigkeit. */
        LAND,
        /** Druckimpuls. Betrag: Radius der Welle; negativ, wenn ein Boss ihn auslöst. */
        PULSE,
        /**
         * Die Fähigkeit Lichtbogen feuert; mit dem Text «beam» und dem Betrag -1 der Strahl des
         * Reaktorkerns.
         */
        ARC,
        /** Kettenblitz zwischen zwei Punkten, erzeugt mit {@link #link}. */
        CHAIN,
        /** Die Fähigkeit Druckschild beginnt. */
        SHIELD,
        /** Ein Schuss fällt, von der Figur, einem Gegner oder einer Lichtlanze. */
        SHOT,
        /** Eine Harpune wird abgefeuert. */
        HARPOON,
        /** Ein Torpedo wird abgefeuert. */
        TORPEDO,
        /**
         * Explosion. Betrag: Radius; Text: «hostile» (trifft die Figur), «friendly» (trifft Gegner)
         * oder «acid» (Säure schlägt auf).
         */
        EXPLOSION,
        /**
         * Kälte: ein Treffer kühlt einen Gegner oder die Kältekammer friert ihn ein (ohne
         * Nutzlast), oder eine Kälteexplosion mit Radius und Text wie {@link #EXPLOSION}.
         */
        FREEZE,
        /** Die Fähigkeit Sonarpuls markiert alle Gegner. Betrag: Radius der Welle. */
        SONAR,
        /** Die Fähigkeit Überlastung beginnt. */
        OVERDRIVE,
        /** Die Fähigkeit Wartungsdrohne startet die Begleitdrohne. */
        DRONE,
        /** Flammen greifen über oder ein Gegner speit Feuer. */
        FLAME,
        /** Elektrische Entladung. Betrag: Radius. */
        SHOCK,
        /**
         * Aufschlag am Boden. Betrag: Radius; Text: «player» (Figur), «press» (Hydraulikpresse),
         * sonst leer (Gegner).
         */
        SLAM,
        /** Ein Gegner kündigt einen Angriff an. */
        TELEGRAPH,
        /**
         * Ein Gegner erscheint. Betrag: Ordnungszahl der {@link EnemyKind}; Text: leer, «vent»
         * (Schwarm aus einem Schacht), «hatch» (ein Ei schlüpft) oder «blink» (der Lotse versetzt
         * sich).
         */
        SPAWN,
        /** Ein Kampfraum ist gesichert. Text: Raumtitel. */
        ROOM_CLEAR,
        /**
         * Ein Upgrade, eine Waffenstufe oder ein Handel des Schreins ohne Fluch ist verbucht. Text:
         * Titel, bei der Waffenstufe Titel der Waffe und Stufe.
         */
        UPGRADE,
        /** XP-Leiste voll: Level-Up. Betrag: neues Level. */
        LEVEL_UP,
        /**
         * Druckwellenkern entlädt sich. Betrag: Radius; Text: «bastion», wenn der brechende Schild
         * auslöst.
         */
        NOVA,
        /** Eine Synergie ist vollständig. Text: Titel der Synergie. */
        SYNERGY,
        /** Raumzustand beim Raumeintritt. Text: Name der {@link RoomCondition}. */
        CONDITION,
        /**
         * Raumtechnik und Sondermeldungen des Raums; der Text ist ein Schlüssel. Raumtechnik:
         * «VENT» (Betrag 1 für die Figur, 0 für einen Gegner), «LASER», «STEAM» (Betrag:
         * Raumbreite), «CONSOLE» (Betrag: Sektion des Notschalters), «EXPOSED». Raumzustände:
         * «FLEE», «SEALED», «LIST_WARN» und «LIST» (Betrag: Seite -1 oder 1). Schmugglerdrohne:
         * «CAUGHT», «ESCAPE». Bosse: «INK», «FURY», «MELTDOWN», «VENTED», «ORDER», «BOARDING».
         * Bestandene Bedrohung: «TRIAL:» und ihr Titel.
         */
        MACHINE,
        /** Eine neue Waffe ist ausgerüstet. Text: Titel der Waffe. */
        WEAPON,
        /** Eine Belohnung oder die Werkstatt heilt die Figur. */
        HEAL,
        /** Ein Kauf ist bezahlt. Betrag: Preis in Schrott; Text: Titel des Angebots. */
        PURCHASE,
        /** Ein Handel des Schreins mit Fluch ist verbucht. Text: Titel des Handels. */
        CURSE,
        /** Die Figur ist gefallen; der Tauchgang endet. */
        DEFEAT,
        /** Die Brücke ist gesichert; der Durchlauf ist gewonnen. */
        VICTORY,
        /** Die Notfallkapsel belebt die Figur wieder. */
        REVIVE,
        /**
         * Ein Boss erscheint. Betrag: Ordnungszahl der {@link EnemyKind}; Text: Titel des Bosses.
         */
        BOSS_INTRO,
        /** Ein Boss wechselt die Phase. Betrag: neue Phase 1 oder 2; Text: Titel des Bosses. */
        BOSS_PHASE,
        /**
         * Ein Medkit wird eingesetzt (Betrag: sein Heilwert) oder eingesteckt (Betrag 0). Text:
         * Anzeigetext.
         */
        SUPPLY,
        /** Eine Vorratskiste zerbricht. Betrag: Ordnungszahl der {@link SupplyCrate.Kind}. */
        CRATE_BREAK,
        /** Ein Fundstück ist gutgeschrieben. Betrag: Wert; Text: Name der {@link Pickup.Kind}. */
        PICKUP,
        /** Ein Kern ist gutgeschrieben; Nutzlast wie {@link #PICKUP}. */
        CORE,
        /** Eine weitere Welle ist angesagt. Betrag: Nummer der Welle ab 1; Text: Ansage. */
        REINFORCEMENTS,
        /** Ein Raum ist betreten. Betrag: Raumposition ab 0; Text: Raumtitel. */
        DOOR,
        /**
         * Bedrohung des Raums. Text: Name der {@link Threat}; Betrag 0 beim Raumeintritt, 1 für das
         * Banner kurz danach.
         */
        THREAT,
        /** Die Eskalation beginnt. Betrag: Stufe, beim Raumeintritt immer 1; Text: Ansage. */
        ESCALATION,
        /** Evolution eines Upgrades. Text: Titel. */
        EVOLUTION
    }

    /**
     * Ereignis an einem Punkt; der zweite Punkt ist derselbe.
     *
     * @param type Ereignisart
     * @param x horizontale Position
     * @param y vertikale Position
     * @param amount Zahlwert, Bedeutung je Art
     * @param text Schlüssel oder Anzeigetext, Bedeutung je Art
     */
    public GameEvent(Type type, double x, double y, double amount, String text) {
        this(type, x, y, amount, text, x, y);
    }

    /**
     * Ereignis an einem Punkt ohne Zahlwert und Text.
     *
     * @param type Ereignisart
     * @param x horizontale Position
     * @param y vertikale Position
     * @return Ereignis mit dem Betrag 0 und leerem Text
     */
    public static GameEvent at(Type type, double x, double y) {
        return new GameEvent(type, x, y, NO_AMOUNT, "");
    }

    /**
     * Verbindung zweier Punkte, etwa ein Kettenblitz.
     *
     * @param type Ereignisart
     * @param fromX Ursprung, horizontal
     * @param fromY Ursprung, vertikal
     * @param toX Ziel, horizontal
     * @param toY Ziel, vertikal
     * @return Ereignis ohne Zahlwert und Text; {@code x/y} ist das Ziel, {@code x2/y2} der Ursprung
     */
    public static GameEvent link(Type type, double fromX, double fromY, double toX, double toY) {
        return new GameEvent(type, toX, toY, NO_AMOUNT, "", fromX, fromY);
    }
}
