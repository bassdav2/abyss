package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Interaction;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.ShrineDeal;
import ch.zhaw.abyss.qa.CampaignPilot;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.Supplier;

/**
 * Steuert einen Tauchgang ausschliesslich über den Controller der Anwendungsschicht. Anders als der
 * gemeinsame Treiber {@link Replay} ruft diese Klasse nie eine verändernde Methode des Tauchgangs
 * selbst auf: Simulationsschritt, Levelaufstieg, Notschalter, Reparatur, Handel, Bergung, Kauf und
 * Raumwahl laufen über {@link GameService}. So sichern die Sollwerte die Weiterleitung des
 * Controllers und alles, was er dabei verbucht und speichert.
 *
 * <p>Die Bewegungen der Figur entscheidet weiterhin der Testspieler; er liest dazu nur den Zustand.
 * Seine eigene Wahl der Levelaufstiege ist während eines Laufs abgeschaltet, weil sie am Controller
 * vorbeiginge. Alle Entscheidungen zwischen den Räumen folgen festen, bewusst einfachen Regeln
 * dieser Klasse.
 *
 * <p>Je verlassenem Raum entsteht eine Zeile: lesbarer Kontext, Zahl der Züge, Hash des Zustands
 * nach jedem Zug, Hash der Ereignisse, der Eingaben und der Entscheidungen, die Zahl der
 * angenommenen Levelaufstiege, Notschalter, Handel und Angebote, danach der Stand der Verbuchung im
 * Profil und die Buchführung des Speichers.
 */
public final class ApplicationDriver {
    /** Wer die Figur bewegt. */
    public enum Steering {
        /** Der Testspieler entscheidet jede Eingabe. */
        PILOT,
        /** Keine Eingaben: Die Figur steht still, bis der Raum sie besiegt. */
        IDLE
    }

    /** Höchstzahl der Käufe je Besuch bei Händlerin oder Werkstatt. */
    private static final int MAX_PURCHASES = 6;

    /** Gegner im Raum, ab denen sich der Notschalter lohnt; dieselbe Schwelle wie beim Pilot. */
    private static final int CONSOLE_MIN_ENEMIES = 2;

    /** Obergrenze der Levelaufstiege, die vor einem Schritt gewählt werden. */
    private static final int MAX_LEVEL_UPS_PER_STEP = 50;

    /** Rang eines Angebots, das nie gewählt wird. */
    private static final int RANK_AVOID = 0;

    /** Rang einer fremden Waffe: Die Startwaffe bleibt, solange es anderes gibt. */
    private static final int RANK_WEAPON = 100;

    /** Rang einer Sofortheilung. */
    private static final int RANK_HEAL = 200;

    /** Rang eines Reparatursets. */
    private static final int RANK_REPAIR_KIT = 300;

    /** Grundrang eines Moduls; die Ordnungszahl der Seltenheit kommt dazu. */
    private static final int RANK_ITEM = 400;

    /** Rang von Vorräten. */
    private static final int RANK_SUPPLIES = 500;

    /** Rang einer Waffenverbesserung: immer die erste Wahl. */
    private static final int RANK_WEAPON_UPGRADE = 600;

    /** Kennzahl im Entscheidungs-Hash: Reparatur der Werkstatt. */
    private static final long MARK_REPAIR = 1;

    /** Kennzahl im Entscheidungs-Hash: Handel der Druckkapelle. */
    private static final long MARK_DEAL = 2;

    /** Kennzahl im Entscheidungs-Hash: Bergung oder Kauf. */
    private static final long MARK_TAKE = 3;

    /** Kennzahl im Entscheidungs-Hash: Levelaufstieg. */
    private static final long MARK_LEVEL_UP = 4;

    /** Kennzahl im Entscheidungs-Hash: Notschalter. */
    private static final long MARK_CONSOLE = 5;

    /** Kennzahl im Entscheidungs-Hash: Wahl des nächsten Raums. */
    private static final long MARK_NEXT_ROOM = 6;

    /** Ausgang eines Raums: verlassen und den nächsten betreten. */
    private static final String EXIT_LEFT = "verlassen";

    /** Ausgang eines Raums: gesichert, aber noch nicht verlassen. */
    private static final String EXIT_CLEARED = "gesichert";

    /** Ausgang eines Raums: Tauchgang gewonnen. */
    private static final String EXIT_VICTORY = "sieg";

    /** Ausgang eines Raums: Figur besiegt. */
    private static final String EXIT_DEFEAT = "niederlage";

    /** Ausgang eines Raums: Obergrenze der Züge erreicht, der Lauf hängt. */
    private static final String EXIT_STALLED = "zeitgrenze";

    private final String name;
    private final GameService service;
    private final ApplicationStore store;
    private final Replay.Branching branching;
    private final List<ShrineDeal> wantedDeals;

    /**
     * @param name Name des Laufs, steht vorn in jeder Raumzeile
     * @param service Controller mit laufendem Tauchgang
     * @param store Speicher hinter dem Controller, für die Buchführung in den Zeilen
     * @param branching Wahl des bevorzugten Abzweigs
     * @param wantedDeals Handel der Druckkapelle in der Reihenfolge, in der sie versucht werden
     */
    public ApplicationDriver(
            String name,
            GameService service,
            ApplicationStore store,
            Replay.Branching branching,
            List<ShrineDeal> wantedDeals) {
        this.name = name;
        this.service = service;
        this.store = store;
        this.branching = branching;
        this.wantedDeals = List.copyOf(wantedDeals);
    }

    /**
     * Spielt den laufenden Tauchgang des Controllers weiter, bis er endet, die gewünschte Zahl von
     * Räumen verlassen ist oder die Zeitgrenze erreicht wird.
     *
     * @param steering wer die Figur bewegt
     * @param rooms Zahl der Räume, die höchstens verlassen werden; der Lauf hält dann am Eingang
     *     des nächsten Raums, genau dort, wo der Controller gesichert hat
     * @param maxSeconds Obergrenze der simulierten Zeit in Sekunden
     * @return je verlassenem oder beendetem Raum eine Zeile
     */
    public List<String> play(Steering steering, int rooms, double maxSeconds) {
        long moveLimit = Math.round(maxSeconds * Replay.STEPS_PER_SECOND);
        return withoutPilotLevelUps(() -> playRooms(steering, rooms, moveLimit));
    }

    /**
     * Spielt nur den aktuellen Raum mit dem Testspieler, bis er gesichert ist oder der Tauchgang
     * endet. Der Raum wird nicht verlassen: Bergung und Raumwahl bleiben offen.
     *
     * @param maxSeconds Obergrenze der simulierten Zeit in Sekunden
     * @return Zeile dieses Raums
     */
    public String clearRoom(double maxSeconds) {
        long moveLimit = Math.round(maxSeconds * Replay.STEPS_PER_SECOND);
        return withoutPilotLevelUps(() -> fightRoom(moveLimit));
    }

    /** Schaltet die eigene Wahl des Testspielers ab, solange dieser Treiber spielt. */
    private static <T> T withoutPilotLevelUps(Supplier<T> play) {
        boolean pilotLevelsUp = CampaignPilot.autoLevel;
        CampaignPilot.autoLevel = false;
        try {
            return play.get();
        } finally {
            CampaignPilot.autoLevel = pilotLevelsUp;
        }
    }

    private List<String> playRooms(Steering steering, int rooms, long moveLimit) {
        var lines = new ArrayList<String>();
        var log = new RoomLog(service.run());
        long moves = 0;
        while (lines.size() < rooms && !ended() && moves++ < moveLimit) {
            RoomLog left = null;
            if (service.run().view().phase() == GameRun.Phase.ROOM_CLEARED) {
                if (leave(log)) left = log;
            } else simulate(log, steering);
            var events = service.run().drainEvents();
            if (left != null) {
                lines.add(line(left, EXIT_LEFT));
                log = new RoomLog(service.run());
            }
            log.after(service.run(), events);
        }
        if (lines.size() < rooms) lines.add(line(log, currentExit()));
        return lines;
    }

    private String fightRoom(long moveLimit) {
        var log = new RoomLog(service.run());
        long moves = 0;
        while (service.run().view().phase() == GameRun.Phase.RUNNING && moves++ < moveLimit) {
            simulate(log, Steering.PILOT);
            log.after(service.run(), service.run().drainEvents());
        }
        return line(log, currentExit());
    }

    private boolean ended() {
        var phase = service.run().view().phase();
        return phase == GameRun.Phase.VICTORY || phase == GameRun.Phase.DEFEAT;
    }

    private String currentExit() {
        return switch (service.run().view().phase()) {
            case VICTORY -> EXIT_VICTORY;
            case DEFEAT -> EXIT_DEFEAT;
            case ROOM_CLEARED -> EXIT_CLEARED;
            case RUNNING -> EXIT_STALLED;
        };
    }

    // ---------------------------------------------------------------------------------------------
    // Ein Simulationsschritt
    // ---------------------------------------------------------------------------------------------

    private void simulate(RoomLog log, Steering steering) {
        InputFrame input = InputFrame.NONE;
        if (steering == Steering.PILOT) {
            chooseLevelUps(log);
            useConsole(log);
            input = CampaignPilot.input(service.run());
        }
        StateDigest.input(log.inputs, input);
        service.step(Replay.STEP_SECONDS, input);
    }

    private void chooseLevelUps(RoomLog log) {
        GameRun run = service.run();
        for (int guard = 0;
                guard < MAX_LEVEL_UPS_PER_STEP && run.view().pendingLevelUps() > 0;
                guard++) {
            Offer best = best(run.view().levelOffers(), Integer.MAX_VALUE);
            if (best == null) return;
            boolean chosen = service.chooseLevelUp(best);
            decided(log, MARK_LEVEL_UP, best, chosen);
            if (!chosen) return;
            log.levelUps++;
        }
    }

    private void useConsole(RoomLog log) {
        GameRun run = service.run();
        if (run.view().interaction() != Interaction.CONSOLE
                || run.view().enemies().size() < CONSOLE_MIN_ENEMIES) return;
        boolean used = service.useConsole();
        log.decisions.add(MARK_CONSOLE).add(used);
        if (used) log.consoles++;
    }

    // ---------------------------------------------------------------------------------------------
    // Entscheidungen zwischen zwei Räumen
    // ---------------------------------------------------------------------------------------------

    /**
     * Nimmt, was der gesicherte Raum bietet, und betritt den nächsten Raum.
     *
     * @return {@code true}, wenn der Raum gewechselt wurde
     */
    private boolean leave(RoomLog log) {
        GameRun run = service.run();
        log.repaired = service.repair();
        log.decisions.add(MARK_REPAIR).add(log.repaired);
        switch (run.view().room().kind()) {
            case SHRINE -> trade(log);
            case MERCHANT, WORKSHOP -> shop(log);
            default -> salvage(log);
        }
        int branch = Math.min(branching.preferred(run), run.view().nextRooms().size() - 1);
        boolean entered = service.chooseNextRoom(branch);
        log.decisions.add(MARK_NEXT_ROOM).add(branch).add(entered);
        StateDigest.decision(log.decisions, service.run());
        return entered;
    }

    private void trade(RoomLog log) {
        for (ShrineDeal deal : wantedDeals) {
            if (!service.run().view().deals().contains(deal)) continue;
            boolean accepted = service.acceptDeal(deal);
            log.decisions.add(MARK_DEAL).ordinal(deal).add(accepted);
            if (!accepted) continue;
            log.deals++;
            return;
        }
    }

    private void shop(RoomLog log) {
        GameRun run = service.run();
        for (int round = 0; round < MAX_PURCHASES; round++) {
            Offer best = best(run.view().offers(), run.view().player().supplies().salvage());
            if (best == null) return;
            boolean taken = service.take(best);
            decided(log, MARK_TAKE, best, taken);
            if (!taken) return;
            log.taken++;
        }
    }

    private void salvage(RoomLog log) {
        GameRun run = service.run();
        if (!run.view().rewardAvailable() || run.view().offers().isEmpty()) return;
        Offer best = best(run.view().offers(), Integer.MAX_VALUE);
        if (best == null) return;
        boolean taken = service.take(best);
        decided(log, MARK_TAKE, best, taken);
        if (taken) log.taken++;
    }

    /** Bestes bezahlbares Angebot; bei gleichem Rang gewinnt das erste der Liste. */
    private static Offer best(List<Offer> offers, int budget) {
        Offer best = null;
        for (Offer offer : offers) {
            if (offer.price() > budget || rank(offer) == RANK_AVOID) continue;
            if (best == null || rank(offer) > rank(best)) best = offer;
        }
        return best;
    }

    private static int rank(Offer offer) {
        return switch (offer.type()) {
            case WEAPON_UPGRADE -> RANK_WEAPON_UPGRADE;
            case SUPPLIES -> RANK_SUPPLIES;
            case ITEM ->
                    offer.item().cursed()
                            ? RANK_AVOID
                            : RANK_ITEM + offer.item().rarity().ordinal();
            case REPAIR_KIT -> RANK_REPAIR_KIT;
            case HEAL -> RANK_HEAL;
            case WEAPON -> RANK_WEAPON;
        };
    }

    private static void decided(RoomLog log, long mark, Offer offer, boolean result) {
        log.decisions.add(mark).ordinal(offer.type()).ordinal(offer.item());
        log.decisions.ordinal(offer.weapon()).add(offer.price()).add(result);
    }

    // ---------------------------------------------------------------------------------------------
    // Raumzeile
    // ---------------------------------------------------------------------------------------------

    private String line(RoomLog log, String exit) {
        var text = new StringJoiner(" ");
        text.add(name).add(StateDigest.roomText(log.room, log.cycle));
        text.add("zuege=" + log.moves).add("eingang=" + log.entry.hex());
        text.add("zustand=" + log.state.hex()).add("ereignisse=" + log.events.hex());
        text.add("eingaben=" + log.inputs.hex()).add("entscheidungen=" + log.decisions.hex());
        text.add("aufstiege=" + log.levelUps).add("notschalter=" + log.consoles);
        text.add("reparatur=" + ApplicationDigest.yesNo(log.repaired));
        text.add("handel=" + log.deals).add("genommen=" + log.taken);
        text.add("ausgang=" + exit);
        text.add("|").add(ApplicationDigest.progressText(service.profile()));
        text.add("laufbahn=" + service.profile().career().xp());
        text.add("kernbelohnung=" + service.lastCoreReward());
        text.add("bericht " + ApplicationDigest.reportText(service.lastCareer()));
        text.add("neu_im_logbuch=" + achieved(service.takeAchievements()));
        text.add("gesichert=" + ApplicationDigest.yesNo(service.saved().isPresent()));
        return text.add(store.journalText()).toString();
    }

    /** Neue Logbuch-Einträge in der Reihenfolge, in der der Controller sie meldet. */
    private static String achieved(List<Achievement> entries) {
        var names = new ArrayList<String>();
        for (Achievement entry : entries) names.add(entry.name());
        return ApplicationDigest.joined(names);
    }

    /** Sammelt, was in einem Raum geschieht. */
    private static final class RoomLog {
        private final RoomPlan room;
        private final int cycle;
        private final Hash64 entry = new Hash64();
        private final Hash64 state = new Hash64();
        private final Hash64 events = new Hash64();
        private final Hash64 inputs = new Hash64();
        private final Hash64 decisions = new Hash64();
        private int moves;
        private int levelUps;
        private int consoles;
        private boolean repaired;
        private int deals;
        private int taken;

        private RoomLog(GameRun run) {
            room = run.view().room();
            cycle = run.view().cycle();
            StateDigest.roomEntry(entry, run);
        }

        private void after(GameRun run, List<GameEvent> drained) {
            moves++;
            StateDigest.state(state, run);
            StateDigest.events(events, drained);
        }
    }
}
