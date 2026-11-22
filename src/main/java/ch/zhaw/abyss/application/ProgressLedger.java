package ch.zhaw.abyss.application;

import ch.zhaw.abyss.application.GameService.CareerReport;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

/**
 * Verbucht den Zuwachs eines Tauchgangs im Profil: Kerne, Erfahrung der Talente,
 * Waffenmeisterschaft, Statistik und neue Erfolge. Dafür merkt es sich, was vom Tauchgang schon
 * verbucht ist.
 *
 * <p>Nicht zuständig für die Höhe der Belohnungen ({@link ProgressRules}) und fürs Speichern
 * ({@link SaveKeeper}). Setzt keine Folge der Systemoperationen voraus: {@link #bank} und {@link
 * #settle} sind in jeder Phase und beliebig oft aufrufbar.
 *
 * <p>Muster: Pure Fabrication (trennt das Verbuchen im Profil vom Ablauf der Anwendungsfälle),
 * Mitspieler {@link ProgressRules}, {@link Achievement}.
 */
final class ProgressLedger {
    /** Schon verbuchte Abschüsse des Tauchgangs. */
    private int accountedKills;

    /** Schon verbuchte getragene Kerne des Tauchgangs. */
    private int accountedCores;

    /** Schon verbuchte Abschüsse je Waffe. */
    private final java.util.EnumMap<Weapon, Integer> accountedWeaponKills =
            new java.util.EnumMap<>(Weapon.class);

    /** Ergebnis der Talente seit dem letzten {@link #begin} oder {@link #resumeFrom}. */
    private CareerReport lastCareer = CareerReport.NONE;

    /**
     * Getragene Kerne plus Abschlussprämie des letzten Abschlusses; jede Verbuchung setzt den Wert
     * zuerst auf 0.
     */
    private int lastCoreReward;

    /** Neue Erfolge, die die Anzeige noch nicht entnommen hat. */
    private final List<Achievement> newAchievements = new ArrayList<>();

    /**
     * Beginnt einen neuen Tauchgang: nichts ist verbucht, das Ergebnis ist leer. Die Kerne des
     * letzten Abschlusses und offene Erfolge bleiben.
     */
    void begin() {
        accountedKills = 0;
        accountedCores = 0;
        accountedWeaponKills.clear();
        lastCareer = CareerReport.NONE;
    }

    /**
     * Setzt einen Tauchgang fort: Abschüsse und Kerne bis zum Spielstand gelten als verbucht, die
     * Waffen nicht. Die Kerne des letzten Abschlusses und offene Erfolge bleiben.
     *
     * @param run hergestellter Tauchgang
     */
    void resumeFrom(GameRun run) {
        accountedKills = run.view().kills();
        accountedCores = run.view().player().supplies().cores();
        accountedWeaponKills.clear();
        lastCareer = CareerReport.NONE;
    }

    /**
     * Verbucht Zwischenstände am Raumeingang.
     *
     * @param run laufender Tauchgang
     * @param profile aktuelles Profil
     * @return Profil mit Zuwachs und neuen Erfolgen
     */
    Profile bank(GameRun run, Profile profile) {
        return book(run, profile, false, false);
    }

    /**
     * Verbucht das Ende eines Durchlaufs samt Abschlussprämie und Abschlusserfahrung.
     *
     * @param run beendeter Tauchgang
     * @param profile aktuelles Profil
     * @param win {@code true} bei einem Sieg
     * @return Profil mit Zuwachs und neuen Erfolgen
     */
    Profile settle(GameRun run, Profile profile, boolean win) {
        return book(run, profile, win, true);
    }

    /**
     * Gemeinsamer Ablauf von {@link #bank} und {@link #settle}: Die Abschlusserfahrung kommt vor
     * der einen Multiplikation und der einen Rundung dazu, danach folgt genau ein Aufruf von {@link
     * Career#gain}. Das Profil wird zweimal gebaut, die Erfolge prüfen gegen den ersten Bau.
     *
     * @param run laufender oder beendeter Tauchgang
     * @param profile aktuelles Profil
     * @param win {@code true} bei einem Sieg
     * @param finished {@code true} beim Abschluss eines Durchlaufs
     * @return Profil mit Zuwachs und neuen Erfolgen
     */
    private Profile book(GameRun run, Profile profile, boolean win, boolean finished) {
        int reached = roomsReached(run);
        var edit = profile.edit();
        int newKills = Math.max(0, run.view().kills() - accountedKills);
        accountedKills = run.view().kills();
        int newCores = Math.max(0, run.view().player().supplies().cores() - accountedCores);
        accountedCores = run.view().player().supplies().cores();
        lastCoreReward = 0;
        var career = profile.career();
        if (finished) {
            int bonus = ProgressRules.completionCores(run, career, reached, win);
            newCores += bonus;
            lastCoreReward = run.view().player().supplies().cores() + bonus;
        }
        long gained = gainedXp(run, newKills, reached, win, finished);
        var weaponGains = takeWeaponGains(run);
        var diver = run.view().player().build().diver();
        var updated = career.gain(gained, diver, weaponGains);
        int rankUps = reportCareer(diver, career, updated, gained, weaponGains);
        edit.career = updated;
        newCores += ProgressRules.RANK_UP_CORES * Math.max(0, rankUps);
        edit.totalKills += newKills;
        edit.cores += newCores;
        bookRecords(edit, run, reached, win);
        // Erfolge erst nach der Verbuchung prüfen, damit Summen wie Abschüsse aktuell sind.
        return awardAchievements(run, edit.build());
    }

    /**
     * Erfahrung dieser Verbuchung: Abschüsse sofort, Tiefe, Bosse und Sieg beim Abschluss; eine
     * Multiplikation, eine Rundung.
     *
     * @param run laufender oder beendeter Tauchgang
     * @param newKills seit der letzten Verbuchung neu gezählte Abschüsse
     * @param reached erreichte Räume ab 0
     * @param win {@code true} bei einem Sieg
     * @param finished {@code true} beim Abschluss eines Durchlaufs
     * @return gerundete Erfahrung nach dem Faktor aus {@link ProgressRules#xpMultiplier}
     */
    private static long gainedXp(
            GameRun run, int newKills, int reached, boolean win, boolean finished) {
        double multiplier = ProgressRules.xpMultiplier(run);
        long gained =
                ProgressRules.killCredit(run.view().kills())
                        - ProgressRules.killCredit(run.view().kills() - newKills);
        if (finished) gained += ProgressRules.completionXp(reached, win);
        return Math.round(gained * multiplier);
    }

    /**
     * Schreibt Bestwerte, Entdeckungen und Siege ins Profil.
     *
     * @param edit Bau des neuen Profils
     * @param run verbuchter Tauchgang
     * @param reached erreichte Räume ab 0
     * @param win {@code true} bei einem Sieg
     */
    private static void bookRecords(ProfileBuilder edit, GameRun run, int reached, boolean win) {
        edit.bestRoom = Math.max(edit.bestRoom, reached);
        edit.bestCycle = Math.max(edit.bestCycle, run.view().cycle());
        edit.discovered.addAll(run.view().player().build().items().keySet());
        if (win) {
            edit.wins++;
            if (run.view().pressure() >= edit.maxPressure)
                edit.maxPressure = run.view().pressure() + 1;
        }
    }

    /**
     * Zählt die erreichten Räume für die Verbuchung: nach einer Niederlage die Position des
     * aktuellen Raums, sonst eine mehr.
     *
     * @param run verbuchter Tauchgang
     * @return erreichte Räume ab 0
     */
    private static int roomsReached(GameRun run) {
        return run.view().phase() == GameRun.Phase.DEFEAT
                ? run.view().room().depth()
                : run.view().room().depth() + 1;
    }

    /**
     * Schreibt die Meisterschafts-Gutschrift je Waffe seit der letzten Verbuchung fort.
     *
     * @param run laufender oder beendeter Tauchgang
     * @return neue Meisterschaftserfahrung je Waffe vor Boni, nur Waffen mit Zuwachs
     */
    private EnumMap<Weapon, Integer> takeWeaponGains(GameRun run) {
        var weaponGains = new java.util.EnumMap<Weapon, Integer>(Weapon.class);
        // Bitgenau: läuft über Map.copyOf in zufälliger Folge; schreibt je Waffe unabhängig.
        run.view()
                .weaponKills()
                .forEach(
                        (weapon, kills) -> {
                            int fresh =
                                    (int)
                                            (ProgressRules.killCredit(kills)
                                                    - ProgressRules.killCredit(
                                                            accountedWeaponKills.getOrDefault(
                                                                    weapon, 0)));
                            if (fresh > 0) weaponGains.put(weapon, fresh);
                            accountedWeaponKills.put(weapon, kills);
                        });
        return weaponGains;
    }

    /**
     * Ergänzt den Bericht für die Auswertung um eine Verbuchung.
     *
     * @param diver gespielte Klasse
     * @param career Talente vor der Verbuchung
     * @param updated Talente nach der Verbuchung
     * @param gained verbuchte Erfahrung des Kontos
     * @param weaponGains neue Meisterschaftserfahrung je Waffe
     * @return gewonnene Ränge des Kontos
     */
    private int reportCareer(
            DiverClass diver,
            Career career,
            Career updated,
            long gained,
            Map<Weapon, Integer> weaponGains) {
        int rankUps = updated.rank() - career.rank();
        var masteryUps = new ArrayList<Weapon>();
        // Bitgenau: Folge der EnumMap bestimmt die Anzeigefolge der Meisterschaften.
        for (var weapon : weaponGains.keySet())
            if (updated.mastery(weapon) > career.mastery(weapon)) masteryUps.add(weapon);
        lastCareer =
                lastCareer.add(
                        gained,
                        updated.rank(),
                        rankUps,
                        updated.rank(diver),
                        updated.rank(diver) - career.rank(diver),
                        masteryUps);
        return rankUps;
    }

    /**
     * Prüft die Erfolge in Deklarationsfolge gegen das schon verbuchte Profil und schreibt neue
     * Erfolge samt Kernen ein.
     *
     * @param run laufender oder beendeter Tauchgang
     * @param profile Profil nach der Verbuchung des Fortschritts
     * @return Profil mit den neuen Erfolgen
     */
    private Profile awardAchievements(GameRun run, Profile profile) {
        var earned = EnumSet.noneOf(Achievement.class);
        earned.addAll(profile.achievements());
        var edit = profile.edit();
        // Bitgenau: eine Schleife; earned wächst darin, ALL_CLASSES liest es.
        for (var achievement : Achievement.values())
            if (!earned.contains(achievement) && achievement.met(run, profile, earned)) {
                earned.add(achievement);
                edit.achievements.add(achievement);
                edit.cores += achievement.reward();
                newAchievements.add(achievement);
            }
        return edit.build();
    }

    /**
     * Entnimmt die neuen Erfolge für die Anzeige.
     *
     * @return seit dem letzten Aufruf erreichte Erfolge in Deklarationsfolge
     */
    List<Achievement> drainAchievements() {
        var result = List.copyOf(newAchievements);
        newAchievements.clear();
        return result;
    }

    /** Ergebnis der Talente seit dem letzten Beginn oder Fortsetzen, für die Auswertung. */
    CareerReport lastCareer() {
        return lastCareer;
    }

    /**
     * Kerne, die der beendete Tauchgang trägt (auch schon bei Zwischenbuchungen gutgeschriebene),
     * plus Abschlussprämie; ohne die Kerne für Ranggewinne und Erfolge. 0 nach einer
     * Zwischenbuchung.
     */
    int lastCoreReward() {
        return lastCoreReward;
    }
}
