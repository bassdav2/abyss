package ch.zhaw.abyss.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

/** Regeln des Tauchgang-Aggregats: Phasen, Räume, Wellen, Sicherung und Wiederherstellung. */
class GameRunTest {

    @Test
    void newRunStartsInTheSternWithTwoScuttlersAndACheckpoint() {
        var run = TestRuns.standard();
        assertEquals(0, run.view().room().depth());
        assertEquals(GameRun.Phase.RUNNING, run.view().phase());
        assertEquals(2, run.view().enemies().size());
        assertTrue(run.view().enemies().stream().allMatch(e -> e.kind() == EnemyKind.SCUTTLER));
        assertEquals(List.of(0), run.view().checkpoint().route());
        assertEquals(DiverClass.MECHANIC, run.view().checkpoint().diver());
    }

    @Test
    void unclearedRoomCannotBeLeftAndExitIsLocked() {
        var run = TestRuns.standard();
        assertFalse(run.chooseNextRoom(0));
        run.player.x = run.view().layout().exitX();
        assertEquals(Interaction.LOCKED, run.view().interaction());
        assertEquals(0, run.view().room().depth());
    }

    @Test
    void clearingTheLastWaveOpensRewardAndExit() {
        var run = TestRuns.standard();
        TestRuns.clear(run);
        assertEquals(GameRun.Phase.ROOM_CLEARED, run.view().phase());
        assertTrue(run.view().rewardAvailable());
        assertFalse(run.view().offers().isEmpty());
        run.player.x = run.view().layout().rewardX();
        assertEquals(Interaction.REWARD, run.view().interaction());
        run.player.x = run.view().layout().exitX();
        assertEquals(Interaction.EXIT, run.view().interaction());
        assertTrue(run.chooseNextRoom(0));
        assertEquals(1, run.view().room().depth());
    }

    @Test
    void multiWaveRoomsAnnounceReinforcementsBeforeSpawning() {
        var run = TestRuns.standard();
        for (int depth = 0; depth < 7; depth++) {
            TestRuns.clear(run);
            run.chooseNextRoom(0);
        }
        assertTrue(run.view().room().waveCount() >= 2, "Sektor 2 hat mehrere Wellen");
        run.drainEvents();
        assertTrue(run.view().hordeRemaining() > 0, "Schwärme strömen nach");
        for (var enemy : run.enemies) enemy.health = 0;
        run.update(TestRuns.STEP, InputFrame.NONE);
        assertTrue(
                run.drainEvents().stream()
                        .noneMatch(e -> e.type() == GameEvent.Type.REINFORCEMENTS),
                "solange der Schwarm nachströmt, bleibt die Welle offen");
        run.hordes.clear();
        for (var enemy : run.enemies) enemy.health = 0;
        run.update(TestRuns.STEP, InputFrame.NONE);
        assertTrue(
                run.drainEvents().stream()
                        .anyMatch(e -> e.type() == GameEvent.Type.REINFORCEMENTS));
        assertEquals(0, run.view().wave());
        TestRuns.seconds(run, InputFrame.NONE, 2);
        assertEquals(1, run.view().wave());
        assertFalse(run.view().enemies().isEmpty());
    }

    @Test
    void checkpointRestoresTheRoomEntranceIncludingBuild() {
        var run = TestRuns.standard();
        TestRuns.clear(run);
        run.take(run.view().offers().getFirst());
        run.chooseNextRoom(0);
        var saved = run.view().checkpoint();
        var restored = GameRun.restore(saved, run.view().itemPool(), RunSetup.defaultWeapons());
        assertEquals(saved, restored.view().checkpoint());
        assertEquals(run.view().player().build.items(), restored.view().player().build.items());
        assertEquals(run.view().room().depth(), restored.view().room().depth());
        assertEquals(run.view().room().title(), restored.view().room().title());
    }

    @Test
    void manipulatedCheckpointsAreRejected() {
        var saved = TestRuns.standard().view().checkpoint();
        var badHealth = copy(saved, 99999, saved.items(), saved.route());
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        GameRun.restore(
                                badHealth, RunSetup.defaultItems(), RunSetup.defaultWeapons()));
        var badStacks = copy(saved, saved.health(), Map.of(Item.SERVO, 9), saved.route());
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        GameRun.restore(
                                badStacks, RunSetup.defaultItems(), RunSetup.defaultWeapons()));
        var badRoute = copy(saved, saved.health(), saved.items(), List.of(1));
        assertThrows(
                IllegalArgumentException.class,
                () ->
                        GameRun.restore(
                                badRoute, RunSetup.defaultItems(), RunSetup.defaultWeapons()));
        assertThrows(
                IllegalArgumentException.class,
                () -> GameRun.restore(null, RunSetup.defaultItems(), RunSetup.defaultWeapons()));
    }

    private static RunCheckpoint copy(
            RunCheckpoint c, double health, Map<Item, Integer> items, List<Integer> route) {
        return new RunCheckpoint(
                c.seed(),
                c.cycle(),
                c.pressure(),
                c.depth(),
                c.branch(),
                c.diver(),
                c.weapon(),
                c.weaponLevel(),
                c.module(),
                c.explorer(),
                health,
                c.energy(),
                c.salvage(),
                c.repairKits(),
                items,
                c.kills(),
                c.elapsed(),
                route,
                c.cores(),
                c.reviveUsed(),
                c.rushStacks(),
                c.healthPenalty(),
                c.bonusHealth(),
                c.level(),
                c.xp(),
                c.pendingLevelUps());
    }

    @Test
    void defeatEndsTheRunAndFurtherUpdatesChangeNothing() {
        var run = TestRuns.standard();
        run.player.health = 0;
        run.update(TestRuns.STEP, InputFrame.NONE);
        assertEquals(GameRun.Phase.DEFEAT, run.view().phase());
        double elapsed = run.view().elapsed();
        run.update(TestRuns.STEP, InputFrame.builder().attack().build());
        assertEquals(elapsed, run.view().elapsed());
        assertFalse(run.chooseNextRoom(0));
    }

    @Test
    void simulationStepIsBounded() {
        var run = TestRuns.standard();
        assertThrows(IllegalArgumentException.class, () -> run.update(.1, InputFrame.NONE));
        run.update(-1, InputFrame.NONE);
        run.update(Double.NaN, InputFrame.NONE);
        assertEquals(0, run.view().elapsed());
    }

    @Test
    void bridgeVictoryAllowsAHarderCycleWithTheSameBuild() {
        var run = TestRuns.standard();
        while (run.view().room().kind() != RoomPlan.Kind.BRIDGE) {
            TestRuns.clear(run);
            run.chooseNextRoom(0);
        }
        run.player.install(Item.SERVO);
        TestRuns.clear(run);
        assertEquals(GameRun.Phase.VICTORY, run.view().phase());
        var build = run.view().player().build.items();
        double firstStrength = run.scaling.enemyHealth();
        assertTrue(run.nextCycle());
        assertEquals(1, run.view().cycle());
        assertEquals(0, run.view().room().depth());
        assertEquals(build, run.view().player().build.items());
        assertTrue(run.scaling.enemyHealth() > firstStrength * .6);
        assertFalse(run.nextCycle());
    }

    @Test
    void eventsAreDrainedExactlyOnce() {
        var run = TestRuns.standard();
        TestRuns.clear(run);
        var events = run.drainEvents();
        assertTrue(events.stream().anyMatch(e -> e.type() == GameEvent.Type.ROOM_CLEAR));
        assertTrue(run.drainEvents().isEmpty());
    }

    @Test
    void killingEnemiesCountsKillsAndDropsCollectableScrap() {
        var run = TestRuns.standard();
        var enemy = run.enemies.getFirst();
        run.combat.hitEnemy(enemy, 10_000, Combat.Source.ABILITY, 0, run.player.x);
        assertEquals(1, run.view().kills());
        assertFalse(run.view().pickups().isEmpty());
        int before = run.player.supplies.salvage;
        run.player.x = run.view().pickups().getFirst().x();
        TestRuns.seconds(run, InputFrame.NONE, 1.5);
        assertTrue(run.player.supplies.salvage > before);
    }
}
