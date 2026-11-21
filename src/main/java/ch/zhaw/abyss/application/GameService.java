package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.ShrineDeal;
import ch.zhaw.abyss.domain.Weapon;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Einziger Einstieg der Oberfläche in die Anwendungsschicht: Tauchgang beginnen, fortsetzen,
 * sichern, Ergebnis verbuchen, freischalten und Aussehen wählen. Koordiniert Domäne, Hauptbuch und
 * Repository und rechnet selbst nicht.
 *
 * <p>Nicht zuständig für Spielregeln (Domäne, {@link GameRun}), für Belohnungsregeln ({@link
 * ProgressRules}), für das Verbuchen ({@link ProgressLedger}) und für Dateiformate ({@link
 * GameRepository}).
 *
 * <p>Rolle Controller: Alle Systemoperationen eines Tauchgangs ({@link #step}, {@link
 * #chooseNextRoom}, {@link #take} …) laufen über diese Klasse; wann gesichert und wann das Ergebnis
 * verbucht wird, entscheidet allein sie. Abgrenzung zu {@link GameRun}: Der Tauchgang ist die
 * Fassade und Grenze der Domäne; er kennt weder Profil noch Speicher. Der Controller steht darüber,
 * ruft ihn in fester Folge auf und verwahrt seine Spielstände.
 *
 * <p>Muster: Controller (Systemoperationen der Oberfläche), Mitspieler {@link ProgressLedger},
 * {@link GameRepository}.
 *
 * <p>Muster: Memento (Verwahrer), Urheber {@link GameRun}, Memento {@link RunCheckpoint}.
 */
public final class GameService {
    /** Stellenwert des Jahres im Seed JJJJMMTT. */
    private static final long DAILY_SEED_YEAR_PLACE_VALUE = 10_000L;

    /** Stellenwert des Monats im Seed JJJJMMTT. */
    private static final long DAILY_SEED_MONTH_PLACE_VALUE = 100L;

    private final GameRepository repository;
    private Profile profile;

    /** Zuletzt gesicherter Spielstand; nach einem Schreibfehler liegt er nur im Speicher. */
    private Optional<RunCheckpoint> saved = Optional.empty();

    /** Laufender Tauchgang oder {@code null} vor dem ersten Start. */
    private GameRun run;

    private final ProgressLedger ledger = new ProgressLedger();

    /** {@code true}, sobald Sieg oder Niederlage des laufenden Durchlaufs verbucht sind. */
    private boolean outcomeRecorded;

    private String storageMessage = "";

    /**
     * Lädt Profil und Spielstand. Defekte Dateien verhindern den Start nicht; der Spielstand wird
     * probeweise ohne Verstärkungen der Talente hergestellt.
     *
     * @param repository Speicherzugriff
     */
    public GameService(GameRepository repository) {
        this.repository = repository;
        try {
            profile = repository.loadProfile();
        } catch (IOException e) {
            profile = Profile.fresh();
            storageMessage = e.getMessage();
        }
        try {
            saved = repository.loadCheckpoint();
            if (saved.isPresent())
                GameRun.restore(
                        saved.get(), profile.itemPool(), profile.weaponPool(saved.get().diver()));
        } catch (IOException | IllegalArgumentException e) {
            saved = Optional.empty();
            storageMessage = e.getMessage();
        }
    }

    /**
     * Seed des Tagestauchgangs: Alle, die am selben Tag tauchen, erhalten dieselbe Route.
     *
     * @param date Kalendertag
     * @return Seed in der Form JJJJMMTT
     */
    public static long dailySeed(LocalDate date) {
        return date.getYear() * DAILY_SEED_YEAR_PLACE_VALUE
                + date.getMonthValue() * DAILY_SEED_MONTH_PLACE_VALUE
                + date.getDayOfMonth();
    }

    /**
     * Beginnt einen neuen Tauchgang und ersetzt einen bestehenden Spielstand.
     *
     * @param loadout Auswahl der Vorbereitung
     * @param seed Routen-Seed
     * @return neuer Tauchgang
     * @throws IllegalArgumentException wenn Klasse, Waffe, Fähigkeit oder Schwierigkeit gesperrt
     *     sind
     */
    public GameRun start(Loadout loadout, long seed) {
        if (!profile.owns(loadout.diver())
                || !(profile.owns(loadout.module()) || loadout.module() == loadout.diver().module())
                || !(profile.owns(loadout.weapon()) || loadout.weapon() == loadout.diver().weapon())
                || loadout.pressure() > profile.maxPressure())
            throw new IllegalArgumentException("Auswahl ist noch nicht freigeschaltet");
        var setup =
                new RunSetup(
                        seed,
                        loadout.diver(),
                        loadout.weapon(),
                        loadout.module(),
                        loadout.explorer(),
                        loadout.pressure(),
                        profile.itemPool(),
                        profile.weaponPool(loadout.diver()),
                        profile.bonusHealth(),
                        profile.bonusKits(),
                        profile.startSalvage(),
                        profile.meta(loadout.diver()));
        run = new GameRun(setup);
        ledger.begin();
        outcomeRecorded = false;
        var edit = profile.edit();
        edit.runs++;
        edit.loadout = loadout;
        edit.settings = profile.settings().withExplorer(loadout.explorer());
        profile = edit.build();
        persistProfile();
        saveRoom();
        return run;
    }

    /**
     * Setzt den gespeicherten Spielstand fort, diesmal mit den Verstärkungen der Talente.
     *
     * @return fortgesetzter Tauchgang oder leer, wenn kein gültiger Spielstand existiert
     */
    public Optional<GameRun> resume() {
        if (saved.isEmpty()) return Optional.empty();
        try {
            var checkpoint = saved.get();
            run =
                    GameRun.restore(
                            checkpoint,
                            profile.itemPool(),
                            profile.weaponPool(checkpoint.diver()),
                            profile.meta(checkpoint.diver()));
            ledger.resumeFrom(run);
            outcomeRecorded = false;
            return Optional.of(run);
        } catch (IllegalArgumentException e) {
            storageMessage = e.getMessage();
            return Optional.empty();
        }
    }

    /**
     * Verbucht Zwischenstände im Profil und sichert den aktuellen Raumeingang. In jeder Phase und
     * beliebig oft aufrufbar.
     */
    public void saveRoom() {
        if (run == null) return;
        profile = ledger.bank(run, profile);
        persistProfile();
        saved = Optional.of(run.checkpoint());
        try {
            repository.saveCheckpoint(run.checkpoint());
        } catch (IOException e) {
            storageMessage = "Spielstand konnte nicht gespeichert werden: " + e.getMessage();
        }
    }

    /** Verbucht Sieg oder Niederlage genau einmal und entfernt den Spielstand. */
    public void recordOutcome() {
        if (run == null
                || outcomeRecorded
                || run.phase() != GameRun.Phase.DEFEAT && run.phase() != GameRun.Phase.VICTORY)
            return;
        outcomeRecorded = true;
        boolean win = run.phase() == GameRun.Phase.VICTORY;
        profile = ledger.settle(run, profile, win);
        persistProfile();
        saved = Optional.empty();
        try {
            repository.clearCheckpoint();
        } catch (IOException e) {
            storageMessage = "Alter Spielstand konnte nicht entfernt werden.";
        }
    }

    /**
     * Beginnt nach einem Sieg den nächsten Durchlauf mit demselben Build.
     *
     * @return {@code true}, wenn ein neuer Durchlauf begann
     */
    public boolean nextCycle() {
        if (run == null || !run.nextCycle()) return false;
        outcomeRecorded = false;
        saveRoom();
        return true;
    }

    /**
     * Führt einen Simulationsschritt aus und verbucht ein Ende des Tauchgangs genau einmal.
     *
     * @param seconds Dauer des Schritts in Sekunden
     * @param input Eingabe dieses Schritts
     */
    public void step(double seconds, InputFrame input) {
        if (run == null) return;
        run.update(seconds, input);
        recordOutcome();
    }

    /**
     * Betritt den gewählten nächsten Raum und sichert dessen Eingang.
     *
     * @param branch Index der Abzweigung
     * @return {@code true}, wenn der Raum betreten wurde
     */
    public boolean chooseNextRoom(int branch) {
        if (run == null || !run.chooseNextRoom(branch)) return false;
        saveRoom();
        recordOutcome();
        return true;
    }

    /**
     * Übernimmt ein Angebot aus Beute, Schwarzmarkt oder Werkstatt.
     *
     * @param offer Angebot
     * @return {@code true}, wenn das Angebot übernommen wurde
     */
    public boolean take(Offer offer) {
        return run != null && run.take(offer);
    }

    /**
     * Wählt eine Verbesserung beim Level-Up.
     *
     * @param offer gewählte Verbesserung
     * @return {@code true}, wenn sie übernommen wurde
     */
    public boolean chooseLevelUp(Offer offer) {
        return run != null && run.chooseLevelUp(offer);
    }

    /**
     * Nimmt einen Handel am Schrein an.
     *
     * @param deal Handel
     * @return {@code true}, wenn der Handel zustande kam
     */
    public boolean acceptDeal(ShrineDeal deal) {
        return run != null && run.acceptDeal(deal);
    }

    /**
     * Nutzt die einmalige Gratisreparatur der Werkstatt.
     *
     * @return {@code true}, wenn repariert wurde
     */
    public boolean repair() {
        return run != null && run.repair();
    }

    /**
     * Löst den Notschalter des aktuellen Raums aus.
     *
     * @return {@code true}, wenn der Schalter bereit war
     */
    public boolean useConsole() {
        return run != null && run.useConsole();
    }

    /**
     * Leitet weiter an {@link ProgressRules#killCredit}.
     *
     * @param kills Abschüsse im Tauchgang
     * @return Erfahrung der Talente dafür
     */
    static long killCredit(int kills) {
        return ProgressRules.killCredit(kills);
    }

    /**
     * Gibt neu erreichte Erfolge einmalig zur Anzeige heraus; leitet weiter an {@link
     * ProgressLedger#drainAchievements}.
     *
     * @return seit dem letzten Aufruf erreichte Erfolge in Deklarationsfolge
     */
    public List<Achievement> takeAchievements() {
        return ledger.drainAchievements();
    }

    /**
     * Kauft einen Knoten eines Skill-Baums mit Punkten der Talente.
     *
     * @param node Knoten
     * @return {@code true}, wenn gekauft und gespeichert wurde
     */
    public boolean purchase(SkillTree.SkillNode node) {
        if (!profile.career().canBuy(node, profile)) return false;
        var edit = profile.edit();
        edit.career = profile.career().with(node);
        profile = edit.build();
        persistProfile();
        return true;
    }

    /**
     * Liefert das Ergebnis der Talente seit dem letzten Start oder Fortsetzen; leitet weiter an
     * {@link ProgressLedger#lastCareer}.
     *
     * @return Ergebnis der Talente für die Auswertung
     */
    public CareerReport lastCareer() {
        return ledger.lastCareer();
    }

    /**
     * Ergebnis der Talente eines Tauchgangs, summiert über alle Verbuchungen seit dem letzten Start
     * oder Fortsetzen.
     *
     * <p>Muster: Null-Objekt ({@link #NONE}).
     *
     * @param xp gewonnene Erfahrung des Kontos
     * @param rank Rang des Kontos danach
     * @param rankUps gewonnene Ränge des Kontos
     * @param classRank Rang der Klasse danach
     * @param classRankUps gewonnene Klassenränge
     * @param masteryUps Waffen mit neuer Meisterschaftsstufe
     */
    public record CareerReport(
            long xp,
            int rank,
            int rankUps,
            int classRank,
            int classRankUps,
            List<Weapon> masteryUps) {
        /** Noch kein Ergebnis: alle Werte 0, keine Waffe. */
        public static final CareerReport NONE = new CareerReport(0, 0, 0, 0, 0, List.of());

        /** Kopiert die Liste der Waffen. */
        public CareerReport {
            masteryUps = List.copyOf(masteryUps);
        }

        /**
         * Ergänzt das Ergebnis um eine Verbuchung: Zuwächse werden addiert, Ränge ersetzt, neue
         * Waffen hinten angehängt.
         *
         * @param gained verbuchte Erfahrung des Kontos
         * @param rank Rang des Kontos danach
         * @param ups gewonnene Ränge des Kontos
         * @param classRank Rang der Klasse danach
         * @param classUps gewonnene Ränge der Klasse
         * @param mastery Waffen mit neuer Meisterschaftsstufe
         * @return ergänztes Ergebnis
         */
        CareerReport add(
                long gained, int rank, int ups, int classRank, int classUps, List<Weapon> mastery) {
            var weapons = new ArrayList<>(masteryUps);
            for (var weapon : mastery) if (!weapons.contains(weapon)) weapons.add(weapon);
            return new CareerReport(
                    xp + gained, rank, rankUps + ups, classRank, classRankUps + classUps, weapons);
        }
    }

    /**
     * Kauft eine Freischaltung mit Kernen.
     *
     * @param unlock Freischaltung
     * @return {@code true}, wenn gekauft und gespeichert wurde
     */
    public boolean purchase(Unlock unlock) {
        if (!profile.canBuy(unlock)) return false;
        var edit = profile.edit();
        edit.cores -= unlock.cost();
        edit.unlocks.add(unlock.id());
        profile = edit.build();
        persistProfile();
        return true;
    }

    /**
     * Speichert ein neues Aussehen, sofern alle Optionen freigeschaltet sind.
     *
     * @param cosmetics Aussehen
     * @return {@code true}, wenn übernommen
     */
    public boolean cosmetics(Cosmetics cosmetics) {
        if (!profile.owns(Cosmetics.unlockId("suit", cosmetics.suit()))
                || !profile.owns(Cosmetics.unlockId("helmet", cosmetics.helmet()))
                || !profile.owns(Cosmetics.unlockId("visor", cosmetics.visor()))
                || !profile.owns(Cosmetics.unlockId("trim", cosmetics.trim()))) return false;
        var edit = profile.edit();
        edit.cosmetics = cosmetics;
        profile = edit.build();
        persistProfile();
        return true;
    }

    /**
     * Merkt sich die Auswahl der Vorbereitung ohne zu starten.
     *
     * @param loadout Auswahl
     */
    public void rememberLoadout(Loadout loadout) {
        var edit = profile.edit();
        edit.loadout = loadout;
        profile = edit.build();
        persistProfile();
    }

    /**
     * Übernimmt neue Einstellungen.
     *
     * @param settings Einstellungen
     */
    public void settings(Settings settings) {
        profile = profile.withSettings(settings);
        persistProfile();
    }

    /** Speichert das Profil; ein Fehler wird zur Speichermeldung statt zur Ausnahme. */
    private void persistProfile() {
        try {
            repository.saveProfile(profile);
        } catch (IOException e) {
            storageMessage = "Profil konnte nicht gespeichert werden: " + e.getMessage();
        }
    }

    /**
     * Liefert das aktuelle Profil.
     *
     * @return aktuelles Profil
     */
    public Profile profile() {
        return profile;
    }

    /**
     * Liefert den zuletzt gesicherten Spielstand. Nach einem fehlgeschlagenen Schreiben liegt er
     * nur im Speicher, nicht auf der Platte.
     *
     * @return Spielstand oder leer
     */
    public Optional<RunCheckpoint> saved() {
        return saved;
    }

    /**
     * Liefert den laufenden Tauchgang. Ohne Aufrufer in der Oberfläche (sie hält die Referenz aus
     * {@link #start} und {@link #resume} selbst); bleibt, weil öffentlicher Vertrag.
     *
     * @return laufender Tauchgang oder {@code null}
     */
    public GameRun run() {
        return run;
    }

    /**
     * Liefert die Kerne des letzten Abschlusses; leitet weiter an {@link
     * ProgressLedger#lastCoreReward}.
     *
     * @return beim letzten Abschluss insgesamt gutgeschriebene Kerne, 0 nach einer Zwischenbuchung
     */
    public int lastCoreReward() {
        return ledger.lastCoreReward();
    }

    /**
     * Entnimmt die letzte Speichermeldung.
     *
     * @return Meldung oder leerer Text
     */
    public String takeStorageMessage() {
        var message = storageMessage;
        storageMessage = "";
        return message;
    }
}
