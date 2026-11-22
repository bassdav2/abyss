package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Interaction;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.ShrineDeal;
import ch.zhaw.abyss.qa.CampaignPilot;
import ch.zhaw.abyss.qa.golden.CampaignGolden.Extra;
import ch.zhaw.abyss.qa.golden.CampaignGolden.Scenario;

import java.util.List;
import java.util.Set;

/**
 * Treiber für Referenzläufe mit Zusätzen ({@link Extra}). Der Testspieler lässt vier Dinge aus, die
 * im echten Spiel vorkommen; der gemeinsame Treiber {@link Replay} bietet dafür keinen Haken:
 *
 * <ul>
 *   <li>Er wählt den nächsten Raum im selben Zug, in dem der Raum gesichert ist. Die Simulation
 *       eines gesicherten Raums (Beute einsammeln, Wasser abpumpen, Anlagen abschalten, die
 *       Interaktion an Beute und Ausgang) läuft deshalb nie. Mit {@link Extra#ON_FOOT} geht die
 *       Figur vorher zum Ausgang.
 *   <li>Er greift nur an, wenn ein Gegner in Nahkampfreichweite steht. Der Plasmawerfer hat die
 *       Nahkampfreichweite 0 und feuert deshalb nie. Mit {@link Extra#TRIGGER} bleibt der Abzug
 *       gedrückt.
 *   <li>Er nimmt in der Druckkapelle nur zwei der sechs Handel an. Mit {@link Extra#BARGAIN} werden
 *       vorher der Tausch der Vorräte und die verfluchten Module gewählt.
 *   <li>Er ruft jede Aktion nur auf, wenn sie erlaubt ist. Mit {@link Extra#MISUSE} kommen Aufrufe
 *       zur falschen Zeit dazu, die der Tauchgang ablehnen muss.
 * </ul>
 *
 * <p>Ohne wirksamen Zusatz spielt dieser Treiber Zug für Zug gleich wie {@link Replay#play(GameRun,
 * Replay.Options, Replay.Observer)} und meldet dem Beobachter dieselben Züge; ein Test hält das
 * fest. Alle Zusätze benutzen nur öffentliche Eingaben und Anwendungsaktionen.
 */
final class CampaignGoldenScript {
    /** Obergrenze der Schritte, die die Figur in einem gesicherten Raum zu Fuss geht: 30 s. */
    private static final int STROLL_LIMIT_STEPS = 30 * Replay.STEPS_PER_SECOND;

    /** Alle so viele Schritte beginnt unterwegs eine Folge von Angriffen: einmal je Sekunde. */
    private static final int STROLL_ATTACK_PERIOD_STEPS = Replay.STEPS_PER_SECOND;

    /** So viele Schritte bleibt der Angriff unterwegs gedrückt: 0,2 s. */
    private static final int STROLL_ATTACK_HOLD_STEPS = 24;

    /** Alle so viele Schritte springt die Figur unterwegs. */
    private static final int STROLL_JUMP_PERIOD_STEPS = 90;

    /** Alle so viele Schritte weicht die Figur unterwegs aus. */
    private static final int STROLL_DASH_PERIOD_STEPS = 150;

    /** Alle so viele Schritte löst die Figur unterwegs ihr aktives Modul aus. */
    private static final int STROLL_ABILITY_PERIOD_STEPS = 200;

    /** In diesem Schritt des Wegs setzt die Figur ein Reparaturset ein, falls Integrität fehlt. */
    private static final int STROLL_HEAL_STEP = 10;

    /**
     * Versatz in Schritten, damit Sprung, Ausweichen und Modul nicht in denselben Schritt fallen.
     */
    private static final int STROLL_OFFSET_STEPS = 45;

    /** Blickrichtung nach rechts, zum Ausgang. */
    private static final int TOWARDS_EXIT = 1;

    /** Zug im Raum, vor dem im laufenden Kampf die Aufrufe zur falschen Zeit kommen. */
    private static final int MISUSE_ROOM_MOVE = 30;

    /** Schrittweite in Sekunden, die der Tauchgang als zu gross ablehnen muss. */
    private static final double OVERSIZED_STEP_SECONDS = 1.0;

    /**
     * Handel der Druckkapelle, die der Testspieler nie annimmt, in der Reihenfolge, in der sie hier
     * gewählt werden.
     */
    private static final List<ShrineDeal> BARGAINS =
            List.of(ShrineDeal.KITS_FOR_ITEM, ShrineDeal.GLASS, ShrineDeal.GREED, ShrineDeal.FEVER);

    /** Ein Modul, das nie als Bergung oder Levelaufstieg ausliegt. */
    private static final Offer NEVER_OFFERED = Offer.item(Item.GLASS_HULL, 0);

    private final GameRun run;
    private final Replay.Options options;
    private final Set<Extra> extras;
    private final Replay.Observer observer;
    private final long moveLimit;
    private RoomPlan room;
    private int cycle;
    private int roomMoves;
    private int strolled;
    private long moves;
    private long events;

    private CampaignGoldenScript(GameRun run, Scenario scenario, Replay.Observer observer) {
        this.run = run;
        this.options = scenario.options();
        this.extras = scenario.extras();
        this.observer = observer;
        this.moveLimit = (int) (options.maxSeconds() * Replay.STEPS_PER_SECOND);
        this.room = run.view().room();
        this.cycle = run.view().cycle();
    }

    /**
     * Spielt einen Referenzlauf mit seinen Zusätzen Zug für Zug und meldet dem Beobachter dasselbe
     * wie der gemeinsame Treiber im Schrittbetrieb.
     *
     * @param scenario Referenzlauf
     * @param observer Beobachter
     * @return beendeter oder abgebrochener Tauchgang
     */
    static GameRun play(Scenario scenario, Replay.Observer observer) {
        GameRun run = scenario.start().begin();
        var session = new CampaignGoldenScript(run, scenario, observer);
        observer.roomEntered(run);
        while (session.open()) session.turn();
        session.finish();
        return run;
    }

    private boolean open() {
        return !ended() && moves < moveLimit;
    }

    private boolean ended() {
        if (run.view().phase() == GameRun.Phase.DEFEAT) return true;
        return run.view().phase() == GameRun.Phase.VICTORY
                && run.view().cycle() + 1 >= options.cycles();
    }

    /** Ein Zug: ausführen, Ereignisse genau einmal entnehmen, Raumwechsel melden, Zug melden. */
    private void turn() {
        if (extras.contains(Extra.MISUSE)) misuse();
        InputFrame input = null;
        var move = Replay.Move.SIMULATE;
        if (run.view().phase() == GameRun.Phase.VICTORY) {
            run.nextCycle();
            move = Replay.Move.NEXT_CYCLE;
        } else if (run.view().phase() == GameRun.Phase.ROOM_CLEARED && !strolling()) {
            leave();
            move = Replay.Move.ADVANCE;
        } else {
            input = run.view().phase() == GameRun.Phase.ROOM_CLEARED ? stroll() : fight();
            run.update(Replay.STEP_SECONDS, input);
        }
        List<GameEvent> drained = run.drainEvents();
        int roomIndex = trackRoom();
        observer.step(run, new Replay.Step(moves++, roomIndex, move, input, drained));
        events += drained.size();
    }

    /** Eingabe im laufenden Raum: die des Testspielers, mit {@link Extra#TRIGGER} samt Angriff. */
    private InputFrame fight() {
        InputFrame input = CampaignPilot.input(run);
        return extras.contains(Extra.TRIGGER) ? withAttack(input) : input;
    }

    private static InputFrame withAttack(InputFrame input) {
        var copy = InputFrame.builder().attack().aim(input.aimDirection());
        if (input.left()) copy.left();
        if (input.right()) copy.right();
        if (input.down()) copy.down();
        if (input.jumpHeld()) copy.holdJump();
        if (input.jump()) copy.jump();
        if (input.dash()) copy.dash();
        if (input.ability()) copy.ability();
        if (input.heal()) copy.heal();
        return copy.build();
    }

    /**
     * @return {@code true}, solange die Figur im gesicherten Raum noch zu Fuss unterwegs ist
     */
    private boolean strolling() {
        return extras.contains(Extra.ON_FOOT)
                && strolled < STROLL_LIMIT_STEPS
                && run.view().interaction() != Interaction.EXIT;
    }

    /**
     * Eingabe für den nächsten Schritt im gesicherten Raum nach festem Takt: immer nach rechts,
     * dazu in festen Abständen Angriff, Sprung, Ausweichen, Modul und einmal ein Reparaturset.
     */
    private InputFrame stroll() {
        int step = strolled++;
        var input = InputFrame.builder().right();
        if (step % STROLL_ATTACK_PERIOD_STEPS < STROLL_ATTACK_HOLD_STEPS)
            input.attack().aim(TOWARDS_EXIT);
        if (step % STROLL_JUMP_PERIOD_STEPS == STROLL_OFFSET_STEPS) input.jump();
        if (step % STROLL_DASH_PERIOD_STEPS == STROLL_OFFSET_STEPS + 1) input.dash();
        if (step % STROLL_ABILITY_PERIOD_STEPS == STROLL_OFFSET_STEPS + 2) input.ability();
        if (step == STROLL_HEAL_STEP) input.heal();
        return input.build();
    }

    /** Entscheide im gesicherten Raum: erst ein Handel der Zusätze, dann der Testspieler. */
    private void leave() {
        if (extras.contains(Extra.BARGAIN)) bargain();
        CampaignPilot.advance(run, options.branching().preferred(run));
    }

    private void bargain() {
        for (ShrineDeal deal : BARGAINS)
            if (run.view().deals().contains(deal) && run.acceptDeal(deal)) return;
    }

    /** Aufrufe zur falschen Zeit: einmal je Raum mitten im Kampf und einmal vor der Raumwahl. */
    private void misuse() {
        if (run.view().phase() == GameRun.Phase.RUNNING && roomMoves == MISUSE_ROOM_MOVE)
            misuseWhileFighting();
        else if (run.view().phase() == GameRun.Phase.ROOM_CLEARED && !strolling())
            misuseBeforeLeaving();
    }

    private void misuseWhileFighting() {
        refused(run.chooseNextRoom(0), "Raumwahl im laufenden Raum");
        refused(run.nextCycle(), "Zykluswechsel ohne Sieg");
        refused(run.repair(), "Werkstattreparatur im laufenden Raum");
        refused(run.take(Offer.service(Offer.Type.SUPPLIES, 0)), "Bergung im laufenden Raum");
        refused(run.acceptDeal(ShrineDeal.SCRAP_FOR_HEALTH), "Kapellenhandel im laufenden Raum");
        refused(run.chooseLevelUp(NEVER_OFFERED), "Levelaufstieg mit fremdem Angebot");
        run.update(0, InputFrame.NONE);
        run.update(Double.NaN, InputFrame.NONE);
        refused(!rejectsOversizedStep(), "Simulationsschritt über der erlaubten Schrittweite");
    }

    private boolean rejectsOversizedStep() {
        try {
            run.update(OVERSIZED_STEP_SECONDS, InputFrame.NONE);
            return false;
        } catch (IllegalArgumentException expected) {
            return true;
        }
    }

    private void misuseBeforeLeaving() {
        refused(run.chooseNextRoom(-1), "Raumwahl mit negativem Abzweig");
        refused(
                run.chooseNextRoom(run.view().nextRooms().size()),
                "Raumwahl mit fehlendem Abzweig");
        refused(run.take(NEVER_OFFERED), "Bergung eines Angebots, das nicht ausliegt");
        refused(run.chooseLevelUp(NEVER_OFFERED), "Levelaufstieg mit fremdem Angebot");
        refused(run.nextCycle(), "Zykluswechsel ohne Sieg");
        refused(run.useConsole(), "Notschalter im gesicherten Raum");
        for (ShrineDeal deal : ShrineDeal.values())
            if (!run.view().deals().contains(deal))
                refused(run.acceptDeal(deal), "Kapellenhandel, der nicht ausliegt");
    }

    /** Nach dem Ende des Tauchgangs darf sich nichts mehr bewegen. */
    private void misuseAfterEnd() {
        run.update(Replay.STEP_SECONDS, InputFrame.NONE);
        refused(run.useRepairKit(), "Reparaturset nach dem Ende");
        refused(run.chooseNextRoom(0), "Raumwahl nach dem Ende");
        refused(run.take(NEVER_OFFERED), "Bergung nach dem Ende");
        refused(run.useConsole(), "Notschalter nach dem Ende");
    }

    /** Bricht den Lauf ab, wenn der Tauchgang einen Aufruf zur falschen Zeit angenommen hat. */
    private void refused(boolean accepted, String action) {
        if (accepted)
            throw new IllegalStateException(
                    "Fehlgriff wurde angenommen: "
                            + action
                            + " ("
                            + StateDigest.roomText(run.view().room(), run.view().cycle())
                            + ")");
    }

    /**
     * Meldet einen Raumwechsel und zählt den letzten Zug zum aktuellen Raum.
     *
     * @return laufende Nummer des letzten Zugs im aktuellen Raum ab 0
     */
    private int trackRoom() {
        if (run.view().room() != room) {
            observer.roomLeft(run, new Replay.Visit(room, cycle, roomMoves));
            room = run.view().room();
            cycle = run.view().cycle();
            roomMoves = 0;
            strolled = 0;
            observer.roomEntered(run);
        }
        return roomMoves++;
    }

    private void finish() {
        if (extras.contains(Extra.MISUSE) && ended()) misuseAfterEnd();
        var summary = new Replay.Summary(moves, 0, events, !ended());
        observer.roomLeft(run, new Replay.Visit(room, cycle, roomMoves));
        observer.finished(run, summary);
    }
}
