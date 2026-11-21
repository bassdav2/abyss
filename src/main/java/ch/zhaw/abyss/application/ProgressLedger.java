package ch.zhaw.abyss.application;

import ch.zhaw.abyss.application.GameService.CareerReport;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Merkt, was von einem Tauchgang schon verbucht ist, und rechnet den Zuwachs ins Profil.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameService} gelöst), Mitspieler {@link ProgressRules}.
 */
final class ProgressLedger {
    private int accountedKills, accountedCores;
    private final java.util.EnumMap<Weapon, Integer> accountedWeaponKills =
            new java.util.EnumMap<>(Weapon.class);
    private CareerReport lastCareer = CareerReport.NONE;
    private int lastCoreReward;
    private final List<Achievement> newAchievements = new ArrayList<>();

    void begin() {
        accountedKills = 0;
        accountedCores = 0;
        accountedWeaponKills.clear();
        lastCareer = CareerReport.NONE;
    }

    void resumeFrom(GameRun run) {
        accountedKills = run.kills();
        accountedCores = run.player().cores();
        accountedWeaponKills.clear();
        lastCareer = CareerReport.NONE;
    }

    Profile bank(GameRun run, Profile profile) {
        return book(run, profile, false, false);
    }

    Profile settle(GameRun run, Profile profile, boolean win) {
        return book(run, profile, win, true);
    }

    private Profile book(GameRun run, Profile profile, boolean win, boolean finished) {
        int reached =
                run.phase() == GameRun.Phase.DEFEAT ? run.room().depth() : run.room().depth() + 1;
        var edit = profile.edit();
        int newKills = Math.max(0, run.kills() - accountedKills);
        accountedKills = run.kills();
        int newCores = Math.max(0, run.player().cores() - accountedCores);
        accountedCores = run.player().cores();
        lastCoreReward = 0;
        var career = profile.career();
        if (finished) {
            int bonus = reached / 4 + (win ? 3 + run.pressure() : 0);
            double factor = 1 + career.sum(SkillTree.Perk.CORES, null);
            bonus =
                    (int) Math.round((bonus + run.player().cores()) * factor)
                            - run.player().cores();
            newCores += bonus;
            lastCoreReward = run.player().cores() + bonus;
        }
        // Laufbahn: Abschüsse zählen sofort, Tiefe, Wächter und Sieg beim Abschluss.
        double multiplier = 1 + .5 * run.cycle() + .2 * run.pressure();
        long gained =
                ProgressRules.killCredit(run.kills())
                        - ProgressRules.killCredit(run.kills() - newKills);
        if (finished) gained += 50 + reached * 25L + (reached / 6) * 150L + (win ? 600 : 0);
        gained = Math.round(gained * multiplier);
        var weaponGains = new java.util.EnumMap<Weapon, Integer>(Weapon.class);
        run.weaponKills()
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
        var diver = run.player().diver();
        var updated = career.gain(gained, diver, weaponGains);
        int rankUps = updated.rank() - career.rank();
        var masteryUps = new ArrayList<Weapon>();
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
        edit.career = updated;
        newCores += 3 * Math.max(0, rankUps);
        edit.totalKills += newKills;
        edit.cores += newCores;
        edit.bestRoom = Math.max(edit.bestRoom, reached);
        edit.bestCycle = Math.max(edit.bestCycle, run.cycle());
        edit.discovered.addAll(run.player().items().keySet());
        if (win) {
            edit.wins++;
            if (run.pressure() >= edit.maxPressure) edit.maxPressure = run.pressure() + 1;
        }
        profile = edit.build();
        // Logbuch: erst nach der Verbuchung prüfen, damit Summen wie Abschüsse aktuell sind.
        var earned = EnumSet.noneOf(Achievement.class);
        earned.addAll(profile.achievements());
        edit = profile.edit();
        for (var achievement : Achievement.values())
            if (!earned.contains(achievement) && achievement.met(run, profile, earned)) {
                earned.add(achievement);
                edit.achievements.add(achievement);
                edit.cores += achievement.reward();
                newAchievements.add(achievement);
            }
        return edit.build();
    }

    List<Achievement> drainAchievements() {
        var result = List.copyOf(newAchievements);
        newAchievements.clear();
        return result;
    }

    CareerReport lastCareer() {
        return lastCareer;
    }

    int lastCoreReward() {
        return lastCoreReward;
    }
}
