package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Ein Gegner mit Art, Elite-Eigenschaft und Kampfzustand. Die Klasse hält den gesamten
 * veränderlichen Zustand eines Gegners und legt in überschreibbaren Methoden fest, wie er auf
 * Treffer, Rückstoss, Betäubung und Raumtechnik reagiert. Bosse spezialisieren diese Reaktionen in
 * {@link Boss} (Polymorphismus statt Typabfragen wie {@code kind.boss()}).
 *
 * <p>Nicht zuständig für das Verhalten je Schritt (zustandslose Strategie {@link EnemyBehavior},
 * die auf den Arbeitsfeldern hier rechnet), für die Erzeugung ({@link EnemyFactory}) und für die
 * Schadensrechnung ({@link Combat}).
 *
 * <p>Die Felder sind paketintern, weil die Verhalten, {@link Combat} und {@link GameRun} sie direkt
 * lesen und schreiben. Einige Arbeitsfelder bedeuten je Gehirn etwas anderes:
 *
 * <table>
 *   <caption>Arbeitsfeld und seine Bedeutung je Gehirn</caption>
 *   <tr><th>Arbeitsfeld</th><th>Bedeutung je Gehirn</th></tr>
 *   <tr><td>{@code aux}</td>
 *       <td>{@link HiveBrain}: Eskalation des Tauchgangs beim Erscheinen. {@link WardenBrain}:
 *           über 0, wenn ein Ankertreffer den Stampfer erzwungen hat. {@link ReactorBrain}:
 *           Drehrichtung der Kernspirale, vor jedem Angriff neu gezogen (1 oder -1).
 *           {@link EmpressBrain}: Drehrichtung von Sonnentanz und Regenbogen (1 oder -1).</td></tr>
 *   <tr><td>{@code clock}</td>
 *       <td>{@link WardenBrain}, {@link BroodBrain}, {@link EmpressBrain}: Sekunden seit Beginn
 *           des Angriffs, in jedem Angriffsschritt fortgeschrieben; die Finte des Schottmeisters
 *           setzt sie beim Bremsen zurück. {@link ReactorBrain}: vor jedem Angriff 0, nur die
 *           Kernspirale zählt weiter. {@link CaptainBrain}: ungenutzt.</td></tr>
 *   <tr><td>{@code step}</td>
 *       <td>{@link WardenBrain}: Schrittmarke des laufenden Musters, von {@code UNMARKED} bis
 *           {@code FEINT_RETURNING}; {@code HOOKED} heisst, der Anker hat getroffen.
 *           {@link EmpressBrain}: höchste Phase, für die sie schon entrückt ist.</td></tr>
 *   <tr><td>{@code burst}</td>
 *       <td>{@link TurretBrain}, {@link SeekerBrain}: abgegebene Schüsse der Salve.
 *           {@link ReactorBeam}: Höhe des Strahls (0 tief, 1 hoch), nur beim Ausholen.</td></tr>
 *   <tr><td>{@code homeX}</td>
 *       <td>{@link WardenLeap}: waagrechtes Tempo des Sprungs in Welteinheiten je Sekunde.
 *           {@link EmpressDash}: Lage x des Startplatzes an der Wand. Sonst: Lage x beim
 *           Erscheinen.</td></tr>
 *   <tr><td>{@code targetX}, {@code targetY}</td>
 *       <td>Alle: Lage der Figur beim Ausholen. {@link BroodWhirl}: {@code targetX} folgt der
 *           Figur mit jeder Säuresalve. {@link ReactorBeam}, {@link EmpressDash}: {@code targetY}
 *           ist die Höhe des Strahls oder der Sturzbahn.</td></tr>
 * </table>
 *
 * <p>Muster: Strategie (Kontext), Mitspieler {@link EnemyBehavior}; Information Expert für die
 * Reaktionen eines Gegners.
 */
public class Enemy extends Actor {
    /** Lebensfaktor eines Elitegegners ({@value}; 1 = unverändert). */
    private static final double ELITE_HEALTH_FACTOR = 1.7;

    /** Schild der Elite-Eigenschaft «Schildgenerator» als Anteil des höchsten Lebens ({@value}). */
    private static final double SHIELD_HEALTH_SHARE = .35;

    /** Anteil des Rückstosses, der bei einem Elitegegner ankommt ({@value}; 1 = unverändert). */
    private static final double ELITE_KNOCKBACK_FACTOR = .5;

    /** Anteil eines Sogs, der bei einem Elitegegner ankommt ({@value}; 1 = unverändert). */
    private static final double ELITE_PULL_FACTOR = .6;

    /** Anteil des höchsten Lebens, den ein Torpedotreffer kostet ({@value}). */
    private static final double TORPEDO_HEALTH_SHARE = .5;

    /** Splitterwert eines Schwarmgegners und jedes herbeigerufenen Gegners ({@value}). */
    private static final int SWARM_SHARD_REWARD = 1;

    /** Zuschlag auf den Splitterwert eines Elitegegners ({@value}). */
    private static final int ELITE_SHARD_BONUS = 8;

    /** Kampfzustände eines Gegners; welcher Haken des Verhaltens läuft, hängt am Kampfzustand. */
    public enum State {
        /** Auftritt: Der Gegner erscheint und handelt noch nicht. */
        SPAWNING,
        /** Annähern: Der Gegner bewegt sich und prüft, ob er angreifen kann. */
        APPROACH,
        /** Ausholen: Die Vorwarnung ist sichtbar, der Angriff folgt nach Ablauf. */
        WINDUP,
        /** Angriff: Der Angriff läuft. */
        STRIKE,
        /** Erholung nach einem Angriff oder mit freigelegtem Kern. */
        RECOVER,
        /** Betäubt: Der Gegner handelt nicht. */
        STUNNED,
        /** Versteckt: nicht angreifbar und weder durch Rückstoss noch durch Schieben bewegt. */
        HIDDEN
    }

    /** Gegnerart mit den Grundwerten. */
    final EnemyKind kind;

    /** Elite-Eigenschaft, {@link Affix#NONE} für gewöhnliche Gegner. */
    final Affix affix;

    /** Verhalten der Art: ein zustandsloses Exemplar, das alle Gegner der Art teilen. */
    final EnemyBehavior behavior;

    /** Kampfzustand; ihn setzen das Verhalten, das Kampfsystem und die Raumtechnik. */
    State state = State.SPAWNING;

    /**
     * Restdauer des Kampfzustands in Sekunden. Kampfzustände ohne Dauer lassen den letzten Wert
     * stehen; versteckt zählt der Tiefseeaal damit unter null weiter.
     */
    double stateTime;

    /** Abklingzeit in Sekunden bis zum nächsten Angriff; ab 0 darf der Gegner wieder ausholen. */
    double actionCooldown;

    /**
     * Zielpunkt des laufenden Angriffs in Welteinheiten, beim Ausholen gemerkt; einzelne Muster
     * überschreiben ihn (Tabelle im Klassenkommentar).
     */
    double targetX, targetY;

    /** Code des gewählten Angriffsmusters; die Codes legt das jeweilige Verhalten fest. */
    int pattern;

    /** Zahl der abgeschlossenen Angriffe; Bosse wählen damit den Platz in ihrer Musterfolge. */
    int attacks;

    /** Bossphase 0 bis 2; steigt, wenn das Leben unter zwei Drittel und ein Drittel fällt. */
    int phase;

    /**
     * Zähler innerhalb eines Angriffs, vor jedem Angriff auf 0 gesetzt; Bedeutung je Gehirn in der
     * Tabelle im Klassenkommentar.
     */
    int burst;

    /** Der laufende Angriff hat die Figur schon erreicht; vor jedem Angriff zurückgesetzt. */
    boolean strikeHit;

    /** Boss hat den ersten Phasenwechsel hinter sich: schneller und mit kürzerer Erholung. */
    boolean enraged;

    /**
     * Der Gegner ist aus dem Raum verschwunden, ohne besiegt zu sein: entkommene Schmugglerdrohne,
     * geschlüpftes Brutei, Gegner, die fliehen, sobald ein Hüllenbruch abgedichtet ist.
     */
    boolean escaped;

    /** Tempo aus Rückstoss oder Sog in Welteinheiten je Sekunde; klingt in jedem Schritt ab. */
    double knockVx;

    /** Verbleibender Schild der Elite-Eigenschaft «Schildgenerator» in Lebenspunkten. */
    double eliteShield;

    /**
     * Sperre in Sekunden nach einem Treffer: Jeder Treffer setzt sie, jeder Schritt senkt sie, auch
     * unter null. Erst ab 0 heilt «Selbstreparatur» und lädt der Schild nach; die Bedrohung
     * Regeneration heilt schon bei einem höheren Reststand.
     */
    double regenDelay;

    /**
     * Lage x beim Erscheinen in Welteinheiten; zwei Muster der Bosse überschreiben den Wert
     * (Tabelle im Klassenkommentar).
     */
    double homeX;

    /** Freier Merker der Gehirne; Bedeutung je Gehirn in der Tabelle im Klassenkommentar. */
    double aux;

    /** Zeitgeber der Bosse in Sekunden; je Gehirn anders gezählt (Tabelle im Klassenkommentar). */
    double clock;

    /** Schrittmarke der Bosse; Bedeutung je Gehirn in der Tabelle im Klassenkommentar. */
    int step;

    /** Panzerschwarm: normale Treffer wirken nur gedämpft. */
    boolean plated;

    /** Entrückt: vorübergehend nicht angreifbar, etwa beim Phasenwechsel der Prismenkaiserin. */
    boolean veiled;

    /** Rasend nach zu langem Kampf mit der Prismenkaiserin: mehr Schaden und schnellere Muster. */
    boolean furious;

    /**
     * Deckung gedeckter Bosse: so viel Schaden darf gerade noch durch. Sie füllt sich langsam und
     * in den Erholungsfenstern schnell; alles darüber prallt ab.
     */
    double guard;

    /** War im letzten Schritt ein Erholungsfenster offen (für den Deckungsstoss beim Öffnen)? */
    boolean exposedLast;

    /** Abklingzeit des Blinzelns, mit dem der Lotse Nahkämpfern ausweicht. */
    double blinkCooldown;

    /** Darstellungsgrösse als Faktor, etwa für Kolosse (1 = unverändert). */
    double size = 1;

    /** Vorwarnung des gewählten Angriffs oder {@code null}; sichtbar nur beim Ausholen. */
    Telegraph telegraph;

    /** Kennungen der Gegner, die dieser herbeigerufen hat, in der Reihenfolge ihres Erscheinens. */
    final List<Long> children = new ArrayList<>();

    /** Kennung des Gegners, der diesen herbeigerufen hat, sonst 0. */
    long parentId;

    /**
     * Legt einen Gegner im Kampfzustand Auftritt an, mit Blick nach links. Elitegegner bekommen
     * mehr Leben, die Elite-Eigenschaft «Schildgenerator» zusätzlich einen vollen Schild.
     *
     * @param id eindeutige Kennung im Raum
     * @param kind Gegnerart
     * @param affix Elite-Eigenschaft, {@link Affix#NONE} für gewöhnliche Gegner
     * @param x Lage der Mitte in Welteinheiten
     * @param y Fusshöhe in Welteinheiten
     * @param strength Faktor auf das Grundleben der Art (1 = unverändert)
     * @param delay Verzögerung in Sekunden bis zum ersten Angriff
     * @param behavior Verhalten der Art; ein zustandsloses Exemplar, das alle Gegner der Art teilen
     */
    Enemy(
            long id,
            EnemyKind kind,
            Affix affix,
            double x,
            double y,
            double strength,
            double delay,
            EnemyBehavior behavior) {
        super(
                id,
                x,
                y,
                kind.width,
                kind.height,
                kind.health * strength * (affix.elite() ? ELITE_HEALTH_FACTOR : 1));
        this.kind = kind;
        this.affix = affix;
        this.behavior = behavior;
        this.actionCooldown = delay;
        this.facing = -1;
        this.stateTime = kind.spawnSeconds();
        this.homeX = x;
        if (affix == Affix.SHIELDED) eliteShield = maxHealth * SHIELD_HEALTH_SHARE;
    }

    /** Ob die Art des Gegners keine Schwerkraft hat. */
    @Override
    boolean flying() {
        return kind.flying();
    }

    // --- Reaktionen, die Boss überschreibt -----------------------------------------------------

    /** Ob sich der Gegner betäuben, hochschleudern oder verschieben lässt. */
    boolean staggerable() {
        return true;
    }

    /**
     * @return {@code true}, wenn das Auseinanderschieben eng stehender Gegner ({@link
     *     SwarmSeparation}) diesen Gegner bewegt: nicht bei standfesten Gegnern, fest montierten
     *     Arten ({@link EnemyBehavior#immovable}), lauernden Arten ({@link EnemyKind#lurking}) und
     *     versteckten Gegnern. Rückstoss folgt einer eigenen Regel in {@link Combat}
     */
    boolean separable() {
        return staggerable() && !behavior.immovable() && !kind.lurking() && state != State.HIDDEN;
    }

    /**
     * Betäubt den Gegner. Die Vorwarnung eines unterbrochenen Angriffs bleibt gesetzt.
     *
     * @param seconds Dauer in Sekunden
     * @return {@code true}, wenn die Betäubung wirkt
     */
    boolean stun(double seconds) {
        state = State.STUNNED;
        stateTime = seconds;
        return true;
    }

    /** Anteil des Rückstosses, der beim Gegner ankommt (1 = unverändert). */
    double knockbackFactor() {
        return affix.elite() ? ELITE_KNOCKBACK_FACTOR : 1;
    }

    /** Anteil eines Sogs, der beim Gegner ankommt (1 = unverändert). */
    double pullFactor() {
        return affix.elite() ? ELITE_PULL_FACTOR : 1;
    }

    /**
     * Begrenzt einen Treffer, etwa auf die Grenze der aktuellen Bossphase.
     *
     * @param damage berechneter Schaden
     * @return tatsächlich wirksamer Schaden
     */
    double limitDamage(double damage) {
        return damage;
    }

    /**
     * Wendet einen Zustand wie Brand oder Frost an.
     *
     * @param status Zustand
     * @param seconds Dauer in Sekunden
     */
    void applyStatus(Status status, double seconds) {
        statuses.apply(status, seconds);
    }

    /** Anteil des höchsten Lebens, den ein Torpedotreffer kostet. */
    double torpedoShare() {
        return TORPEDO_HEALTH_SHARE;
    }

    /**
     * Legt den Kern frei, wenn der Gegner einen hat. Gewöhnliche Gegner haben keinen.
     *
     * @param into Kampfzustand während des Freiliegens
     * @param seconds Dauer in Sekunden
     * @return {@code true}, wenn ein Kern freigelegt wurde
     */
    boolean expose(State into, double seconds) {
        return false;
    }

    /** Ob der Gegner Kampfphasen hat. */
    boolean hasPhases() {
        return false;
    }

    /**
     * @return Wert der Splitter, die der Gegner beim Ende fallen lässt: für Schwarmgegner und
     *     Herbeigerufene der kleinste Wert, sonst 1 plus die Bedrohungspunkte der Art plus der
     *     Zuschlag für Elitegegner
     */
    double shardReward() {
        if (kind.swarm() || parentId != 0) return SWARM_SHARD_REWARD;
        return 1 + kind.threat() + (affix.elite() ? ELITE_SHARD_BONUS : 0);
    }

    /** Ereignis, das beim Ende des Gegners gemeldet wird. */
    GameEvent.Type downEvent() {
        return affix.elite() ? GameEvent.Type.ELITE_DOWN : GameEvent.Type.ENEMY_DOWN;
    }

    /**
     * Zusätzliche Folgen, wenn der Gegner besiegt wird. Gewöhnliche Gegner haben keine.
     *
     * @param run laufender Tauchgang
     */
    void onDefeated(GameRun run) {}

    /** Gegnerart. */
    public EnemyKind kind() {
        return kind;
    }

    /** Elite-Eigenschaft oder {@link Affix#NONE}. */
    public Affix affix() {
        return affix;
    }

    /** Aktueller Kampfzustand. */
    public State state() {
        return state;
    }

    /** Restdauer des Kampfzustands in Sekunden; kann unter null liegen. */
    public double stateTime() {
        return stateTime;
    }

    /** Code des gewählten Angriffsmusters. */
    public int pattern() {
        return pattern;
    }

    /** Bossphase 0 bis 2. */
    public int phase() {
        return phase;
    }

    /** Zielpunkt x des laufenden Angriffs in Welteinheiten. */
    public double targetX() {
        return targetX;
    }

    /** Zielpunkt y des laufenden Angriffs in Welteinheiten. */
    public double targetY() {
        return targetY;
    }

    /** Ob ein Boss den ersten Phasenwechsel hinter sich hat (Leben unter zwei Dritteln). */
    public boolean enraged() {
        return enraged;
    }

    /** Vorwarnung, solange der Gegner ausholt, sonst {@code null}. */
    public Telegraph telegraph() {
        return state == State.WINDUP ? telegraph : null;
    }

    /** Ob im Panzerschwarm: Nur kritische Treffer, Brand und Explosionen wirken voll. */
    public boolean plated() {
        return plated;
    }

    /** Darstellungsgrösse als Faktor, 1 für normale Gegner. */
    public double size() {
        return size;
    }

    /** Schrittmarke der Bosse; die Bedeutung je Boss steht im Klassenkommentar. */
    public int step() {
        return step;
    }

    /** Zeitgeber der Bosse in Sekunden, meist seit Beginn des laufenden Angriffs. */
    public double clock() {
        return clock;
    }

    /** Verbleibender Schild der Elite-Eigenschaft «Schildgenerator» in Lebenspunkten. */
    public double eliteShield() {
        return eliteShield;
    }

    /** Ob der Gegner gerade Panzerung trägt; gewöhnliche Gegner nie. */
    public boolean armored() {
        return false;
    }

    /** Ob der Gegner gerade nicht getroffen werden kann. */
    public boolean untargetable() {
        return veiled || state == State.HIDDEN;
    }

    /** Ob der Gegner nach zu langem Kampf rast. */
    public boolean furious() {
        return furious;
    }

    /** Anteil des verbleibenden Lebens von 0 bis 1. */
    public double healthRatio() {
        return maxHealth <= 0 ? 0 : health / maxHealth;
    }

    /** Ob der Gegner lebt und nicht entkommen ist. */
    @Override
    public boolean alive() {
        return super.alive() && !escaped;
    }

    /** Ob der Gegner den Raum verlassen hat, etwa eine Schmugglerdrohne. */
    public boolean escaped() {
        return escaped;
    }
}
