package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.Actor;
import ch.zhaw.abyss.domain.Body;
import ch.zhaw.abyss.domain.Bounds;
import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.MetaBonus;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.domain.RoomLayout;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.RunView;
import ch.zhaw.abyss.domain.StatSheet;
import ch.zhaw.abyss.domain.Status;
import ch.zhaw.abyss.domain.StatusSet;
import ch.zhaw.abyss.domain.Swing;
import ch.zhaw.abyss.domain.Telegraph;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import java.util.function.BiConsumer;

/**
 * Die einzige Klasse des Golden-Master-Harness, die den Zustand der Domäne liest. Sie benutzt
 * ausschliesslich öffentliche Abfragen und bildet daraus Hashes und Klartextzeilen. Wird eine
 * öffentliche Abfrage umbenannt oder verschoben, ändert sich genau diese Klasse (und der
 * Testspieler); die Sollwerte bleiben gleich, solange dieselben Werte in derselben Reihenfolge
 * gelesen werden.
 *
 * <p>Regeln dieser Klasse:
 *
 * <ul>
 *   <li>Nie die Textform eines Records ({@code toString()}): Komponenten werden einzeln in fester
 *       Reihenfolge gelesen.
 *   <li>Aufzählungen gehen mit ihrer Ordnungszahl in Hashes ein. Konstantennamen stehen nur im
 *       lesbaren Teil von Klartextzeilen.
 *   <li>Mengen und Abbildungen werden in der Reihenfolge der Aufzählung gelesen, nie in ihrer
 *       eigenen.
 *   <li>Bezeichnungen in Klartextzeilen sind feste deutsche Wörter dieser Klasse, keine Namen aus
 *       dem Produktionscode.
 * </ul>
 *
 * <p>Erfasst ist jede öffentliche Abfrage der Laufobjekte, die Zustand liefert, auch berechnete
 * Werte wie Reichweite, Trefferzone oder Bereitschaft. Bewusst nicht erfasst sind:
 *
 * <ul>
 *   <li>Abfragen mit freien Argumenten ({@code Bounds.intersects}, {@code Bounds.contains}, {@code
 *       Beam.touches}, {@code RoomLayout.surfaceBelow}, {@code Platform.covers});
 *   <li>die Abbildungen {@code Player.items()} und {@code MetaBonus.mastery()} als Ganzes: Ihr
 *       Inhalt wird je Konstante über {@code stacks} und {@code mastery} gelesen;
 *   <li>die Datentabellen der Aufzählungen (Titel, Beschreibungen, Zahlenwerte je Konstante): Sie
 *       gehören zum Ziel «portable Tabellen».
 * </ul>
 *
 * <p>Die Auswahl der nächsten Räume wird wegen ihrer Kosten nicht in jedem Schritt, sondern am
 * Raumeingang gelesen ({@link #roomEntry(Hash64, GameRun)}).
 */
public final class StateDigest {
    /** Klartext für «trifft zu». */
    private static final String YES = "ja";

    /** Klartext für «trifft nicht zu». */
    private static final String NO = "nein";

    /** Klartext für «nichts vorhanden». */
    private static final String NOTHING = "-";

    /** Ersatzwert im Hash, wenn kein Wächter lebt; als Kennung eines Gegners kommt er nie vor. */
    private static final long NO_BOSS = -1;

    private StateDigest() {}

    // ---------------------------------------------------------------------------------------------
    // Zustand nach einem Schritt
    // ---------------------------------------------------------------------------------------------

    /**
     * Mischt den gesamten Zustand ein, der sich in einem Schritt ändern kann: Figur, Gegner,
     * Geschosse, Gefahren, Fundstücke, Kisten, Lanzen, Strahlen, Anlagen, Lauf-Skalare, Angebote
     * und Phase. Die Teile lassen sich für die Fehlersuche auch einzeln abfragen.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void state(Hash64 hash, GameRun run) {
        player(hash, run);
        enemies(hash, run);
        projectiles(hash, run);
        hazards(hash, run);
        pickups(hash, run);
        crates(hash, run);
        lances(hash, run);
        beams(hash, run);
        fixtures(hash, run);
        scalars(hash, run);
        offers(hash, run);
    }

    /**
     * Mischt die Figur ein: Lage, Leben, Zeitgeber, Ausrüstung, Module und berechnete Werte.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void player(Hash64 hash, GameRun run) {
        Player player = run.view().player();
        actor(hash, player);
        progress(hash, player);
        timers(hash, player);
        swing(hash, player.melee().swing());
        for (Item item : Item.values())
            hash.add(player.build().stacks(item)).add(player.build().maxStacks(item));
        stats(hash, player.build().stats());
    }

    private static void progress(Hash64 hash, Player player) {
        hash.add(player.level()).add(player.xp()).add(player.abilities().frenzy());
        hash.ordinal(player.build().diver())
                .ordinal(player.build().weapon())
                .add(player.build().weaponLevel());
        hash.ordinal(player.build().module()).add(player.build().explorer());
        hash.add(player.supplies().energy())
                .add(player.supplies().maxEnergy())
                .add(player.protection().shield());
        hash.add(player.supplies().salvage())
                .add(player.supplies().repairKits())
                .add(player.supplies().cores());
        hash.add(player.supplies().reviveUsed()).add(player.supplies().rushStacks());
    }

    private static void timers(Hash64 hash, Player player) {
        hash.add(player.melee().swingTime()).add(player.melee().comboStep());
        hash.add(player.moves().dashTime())
                .add(player.moves().dashCooldown())
                .add(player.protection().invulnerableTime());
        hash.add(player.abilities().abilityCooldown()).add(player.build().abilityCooldownTotal());
        hash.add(player.abilities().shieldTime())
                .add(player.abilities().overdriveTime())
                .add(player.abilities().droneTime());
        hash.add(player.moves().slamming()).add(player.melee().attacking());
        hash.add(player.attackDamage()).add(player.build().attackReach());
    }

    private static void swing(Hash64 hash, Swing swing) {
        hash.add(swing != null);
        if (swing == null) return;
        hash.ordinal(swing.style()).add(swing.windup()).add(swing.active()).add(swing.recovery());
        hash.add(swing.reach()).add(swing.height()).add(swing.damage());
        hash.add(swing.knockback()).add(swing.lunge());
        hash.add(swing.duration()).add(swing.cancelTime()).add(swing.ranged());
    }

    /**
     * Mischt alle Gegner in der Reihenfolge des Tauchgangs ein.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void enemies(Hash64 hash, GameRun run) {
        var enemies = run.view().enemies();
        hash.add(enemies.size());
        for (Enemy enemy : enemies) enemy(hash, enemy);
    }

    /**
     * Mischt einen Gegner ein: Lage, Leben, Zustandsmaschine, Ziel, Vorwarnung und Merkmale.
     *
     * @param hash Ziel
     * @param enemy Gegner
     */
    public static void enemy(Hash64 hash, Enemy enemy) {
        actor(hash, enemy);
        hash.ordinal(enemy.kind()).ordinal(enemy.affix());
        hash.ordinal(enemy.state()).add(enemy.stateTime());
        hash.add(enemy.pattern()).add(enemy.phase()).add(enemy.step()).add(enemy.clock());
        hash.add(enemy.targetX()).add(enemy.targetY());
        hash.add(enemy.enraged()).add(enemy.furious()).add(enemy.plated());
        hash.add(enemy.armored()).add(enemy.untargetable()).add(enemy.escaped());
        hash.add(enemy.size()).add(enemy.eliteShield()).add(enemy.healthRatio());
        telegraph(hash, enemy.telegraph());
    }

    private static void telegraph(Hash64 hash, Telegraph telegraph) {
        hash.add(telegraph != null);
        if (telegraph == null) return;
        hash.ordinal(telegraph.shape());
        hash.add(telegraph.x1()).add(telegraph.y1()).add(telegraph.x2()).add(telegraph.y2());
    }

    private static void body(Hash64 hash, Body body) {
        hash.add(body.id()).add(body.x()).add(body.y()).add(body.vx()).add(body.vy());
    }

    private static void actor(Hash64 hash, Actor actor) {
        body(hash, actor);
        hash.add(actor.health()).add(actor.maxHealth()).add(actor.alive());
        hash.add(actor.width()).add(actor.height()).add(actor.centerY());
        hash.add(actor.facing()).add(actor.grounded());
        hash.add(actor.hurtTime()).add(actor.animationTime());
        bounds(hash, actor.bounds());
        statuses(hash, actor.statuses());
    }

    private static void statuses(Hash64 hash, StatusSet statuses) {
        for (Status status : Status.values())
            hash.add(statuses.remaining(status)).add(statuses.active(status));
    }

    private static void bounds(Hash64 hash, Bounds bounds) {
        hash.add(bounds.x()).add(bounds.y()).add(bounds.width()).add(bounds.height());
    }

    /**
     * Mischt alle Geschosse in der Reihenfolge des Tauchgangs ein.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void projectiles(Hash64 hash, GameRun run) {
        var projectiles = run.view().projectiles();
        hash.add(projectiles.size());
        for (var shot : projectiles) {
            body(hash, shot);
            hash.ordinal(shot.kind()).add(shot.friendly()).add(shot.radius());
            hash.add(shot.age()).add(shot.life()).add(shot.armed());
            hash.add(shot.hue()).ordinal(shot.style());
            bounds(hash, shot.bounds());
        }
    }

    /**
     * Mischt alle Raumgefahren in der Reihenfolge des Tauchgangs ein.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void hazards(Hash64 hash, GameRun run) {
        var hazards = run.view().hazards();
        hash.add(hazards.size());
        for (var hazard : hazards) {
            hash.ordinal(hazard.kind()).add(hazard.x()).add(hazard.width());
            hash.add(hazard.phase()).add(hazard.life());
            hash.add(hazard.active()).add(hazard.warning());
            bounds(hash, hazard.bounds());
        }
    }

    /**
     * Mischt alle liegenden Fundstücke in der Reihenfolge des Tauchgangs ein.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void pickups(Hash64 hash, GameRun run) {
        var pickups = run.view().pickups();
        hash.add(pickups.size());
        for (var pickup : pickups) {
            body(hash, pickup);
            hash.ordinal(pickup.kind()).add(pickup.value()).add(pickup.age());
        }
    }

    /**
     * Mischt alle Vorratskisten in der Reihenfolge des Tauchgangs ein.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void crates(Hash64 hash, GameRun run) {
        var crates = run.view().crates();
        hash.add(crates.size());
        for (var crate : crates) {
            hash.ordinal(crate.kind()).add(crate.x()).add(crate.y());
            hash.add(crate.intact()).add(crate.hitTime());
            bounds(hash, crate.bounds());
        }
    }

    /**
     * Mischt alle wartenden Lichtlanzen in der Reihenfolge des Tauchgangs ein.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void lances(Hash64 hash, GameRun run) {
        var lances = run.view().lances();
        hash.add(lances.size());
        for (var lance : lances) {
            hash.add(lance.x()).add(lance.y()).add(lance.angle());
            hash.ordinal(lance.style()).add(lance.hue());
            hash.add(lance.remaining()).add(lance.progress());
        }
    }

    /**
     * Mischt alle Lichtstrahlen in der Reihenfolge des Tauchgangs ein.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void beams(Hash64 hash, GameRun run) {
        var beams = run.view().beams();
        hash.add(beams.size());
        for (var beam : beams) {
            hash.add(beam.x1()).add(beam.y1()).add(beam.x2()).add(beam.y2());
            hash.add(beam.width()).add(beam.live()).add(beam.hue());
        }
    }

    /**
     * Mischt die eingebaute Raumtechnik in der Reihenfolge des Tauchgangs ein.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void fixtures(Hash64 hash, GameRun run) {
        var fixtures = run.view().fixtures();
        hash.add(fixtures.size());
        for (var fixture : fixtures) {
            hash.ordinal(fixture.kind()).add(fixture.x()).add(fixture.width());
            hash.add(fixture.direction()).add(fixture.sector());
            hash.add(fixture.phase()).add(fixture.charge()).add(fixture.disabled());
            hash.add(fixture.active()).add(fixture.warning()).add(fixture.pressHeight());
            hash.add(fixture.consoleEffect());
        }
    }

    /**
     * Mischt die Skalare des Laufs ein: Phase, Zähler, Zeiten, Raumzustände, Wächter, Kreiselmesser
     * und die Zähler über Aufzählungen.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void scalars(Hash64 hash, GameRun run) {
        hash.ordinal(run.view().phase()).add(run.view().cycle()).add(run.view().pressure());
        hash.add(run.view().globalDepth()).add(run.view().escalation());
        hash.add(run.view().elapsed()).add(run.view().roomTime());
        hash.add(run.view().wave()).add(run.view().waveDelay()).add(run.view().kills());
        hash.add(run.view().hordeRemaining()).add(run.view().hordeCap());
        hash.add(run.view().breachLevel())
                .add(run.view().breachRemaining())
                .add(run.view().listTilt())
                .add(run.view().ink());
        hash.add(run.view().smugglersCaught()).add(run.view().pendingLevelUps());
        hash.add(RunView.xpToNext(run.view().player().level()));
        hash.add(run.view().rewardAvailable())
                .add(run.view().repaired())
                .add(run.view().dealTaken());
        hash.ordinal(run.view().interaction());
        Enemy boss = run.view().boss();
        hash.add(boss == null ? NO_BOSS : boss.id());
        hash.add(run.view().orbitals());
        tallies(hash, run);
    }

    private static void tallies(Hash64 hash, GameRun run) {
        var conditions = run.view().clearedConditions();
        for (RoomCondition condition : RoomCondition.values())
            hash.add(conditions.contains(condition));
        var threats = run.view().clearedThreats();
        for (Threat threat : Threat.values()) hash.add(threats.contains(threat));
        var weaponKills = run.view().weaponKills();
        for (Weapon weapon : Weapon.values()) hash.add(weaponKills.getOrDefault(weapon, 0));
    }

    /**
     * Mischt die offenen Angebote ein: Bergung oder Handel des Raums, Auswahl des Levelaufstiegs
     * und Handel der Druckkapelle.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void offers(Hash64 hash, GameRun run) {
        offerList(hash, run.view().offers());
        offerList(hash, run.view().levelOffers());
        var deals = run.view().deals();
        hash.add(deals.size());
        for (var deal : deals) hash.ordinal(deal);
    }

    private static void offerList(Hash64 hash, List<Offer> offers) {
        hash.add(offers.size());
        for (Offer offer : offers)
            hash.ordinal(offer.type())
                    .ordinal(offer.item())
                    .ordinal(offer.weapon())
                    .add(offer.price())
                    .add(offer.title())
                    .add(offer.effect());
    }

    // ---------------------------------------------------------------------------------------------
    // Zustand am Raumeingang
    // ---------------------------------------------------------------------------------------------

    /**
     * Mischt ein, was beim Betreten eines Raums feststeht: Startbedingungen, Raumplan, die Auswahl
     * der nächsten Räume, den bisherigen Weg und die Raum-Sicherung.
     *
     * @param hash Ziel
     * @param run Tauchgang
     */
    public static void roomEntry(Hash64 hash, GameRun run) {
        setup(hash, run.view().setup());
        hash.add(run.view().seed()).add(run.view().cycle());
        var pool = run.view().itemPool();
        for (Item item : Item.values()) hash.add(pool.contains(item));
        plan(hash, run.view().room());
        layout(hash, run.view().layout());
        var next = run.view().nextRooms();
        hash.add(next.size());
        for (RoomPlan plan : next) plan(hash, plan);
        var route = run.view().route();
        hash.add(route.size());
        for (int branch : route) hash.add(branch);
        checkpoint(hash, run.view().checkpoint());
    }

    /**
     * Mischt einen Raumplan mit allen Wellen, Schwärmen, Stegen, Gefahren, Kisten und Anlagen ein.
     *
     * @param hash Ziel
     * @param plan Raumplan
     */
    public static void plan(Hash64 hash, RoomPlan plan) {
        hash.add(plan.depth()).add(plan.branch()).add(plan.sector()).add(plan.variant());
        hash.ordinal(plan.kind()).ordinal(plan.theme()).add(plan.description());
        hash.ordinal(plan.condition()).ordinal(plan.threat()).add(plan.salvageReward());
        hash.add(plan.waveCount()).add(plan.hordeTotal()).add(plan.enemyTotal());
        hash.add(plan.hostile());
        hash.add(plan.title()).add(plan.sectorName()).add(plan.typeName());
        layout(hash, plan.layout());
        waves(hash, plan);
        slots(hash, plan);
    }

    private static void layout(Hash64 hash, RoomLayout layout) {
        hash.add(layout.width()).add(layout.rewardX()).add(layout.exitX());
        hash.add(layout.platforms().size());
        for (var platform : layout.platforms()) {
            hash.add(platform.x()).add(platform.y()).add(platform.width());
            hash.add(platform.right()).add(platform.centerX());
        }
    }

    private static void waves(Hash64 hash, RoomPlan plan) {
        hash.add(plan.waves().size());
        for (var wave : plan.waves()) {
            hash.add(wave.size());
            for (var spawn : wave)
                hash.ordinal(spawn.kind()).ordinal(spawn.affix()).add(spawn.x()).add(spawn.y());
        }
        hash.add(plan.hordes().size());
        for (var hordes : plan.hordes()) {
            hash.add(hordes.size());
            for (var horde : hordes) hash.ordinal(horde.kind()).add(horde.count());
        }
        hash.add(plan.enemies().size());
        for (var kind : plan.enemies()) hash.ordinal(kind);
    }

    private static void slots(Hash64 hash, RoomPlan plan) {
        hash.add(plan.hazards().size());
        for (var hazard : plan.hazards()) hash.add(hazard.x()).ordinal(hazard.kind());
        hash.add(plan.crates().size());
        for (var crate : plan.crates()) hash.add(crate.x()).add(crate.y()).ordinal(crate.kind());
        hash.add(plan.fixtures().size());
        for (var fixture : plan.fixtures()) {
            hash.ordinal(fixture.kind()).add(fixture.x());
            hash.add(fixture.direction()).add(fixture.start());
        }
    }

    /**
     * Mischt eine Raum-Sicherung ein; Module in der Reihenfolge der Aufzählung.
     *
     * @param hash Ziel
     * @param checkpoint Raum-Sicherung
     */
    public static void checkpoint(Hash64 hash, RunCheckpoint checkpoint) {
        hash.add(checkpoint.seed()).add(checkpoint.cycle()).add(checkpoint.pressure());
        hash.add(checkpoint.depth()).add(checkpoint.branch());
        hash.ordinal(checkpoint.diver()).ordinal(checkpoint.weapon()).add(checkpoint.weaponLevel());
        hash.ordinal(checkpoint.module()).add(checkpoint.explorer());
        hash.add(checkpoint.health()).add(checkpoint.energy());
        hash.add(checkpoint.salvage()).add(checkpoint.repairKits());
        for (Item item : Item.values()) hash.add(checkpoint.items().getOrDefault(item, 0));
        hash.add(checkpoint.kills()).add(checkpoint.elapsed());
        hash.add(checkpoint.route().size());
        for (int branch : checkpoint.route()) hash.add(branch);
        hash.add(checkpoint.cores()).add(checkpoint.reviveUsed()).add(checkpoint.rushStacks());
        hash.add(checkpoint.healthPenalty()).add(checkpoint.bonusHealth());
        hash.add(checkpoint.level()).add(checkpoint.xp()).add(checkpoint.pendingLevelUps());
    }

    /**
     * Mischt Startbedingungen ein; die Vorräte an Modulen und Waffen in der Reihenfolge der
     * Aufzählungen.
     *
     * @param hash Ziel
     * @param setup Startbedingungen
     */
    public static void setup(Hash64 hash, RunSetup setup) {
        hash.add(setup.seed()).ordinal(setup.diver()).ordinal(setup.weapon());
        hash.ordinal(setup.module()).add(setup.explorer()).add(setup.pressure());
        for (Item item : Item.values()) hash.add(setup.itemPool().contains(item));
        for (Weapon weapon : Weapon.values()) hash.add(setup.weaponPool().contains(weapon));
        hash.add(setup.bonusHealth()).add(setup.bonusKits()).add(setup.startSalvage());
        meta(hash, setup.meta());
    }

    /**
     * Mischt die dauerhaften Verstärkungen der Laufbahn ein; Meisterschaften in der Reihenfolge der
     * Waffen.
     *
     * @param hash Ziel
     * @param meta Verstärkungen
     */
    public static void meta(Hash64 hash, MetaBonus meta) {
        hash.add(meta.damage()).add(meta.attackSpeed()).add(meta.area()).add(meta.xpGain());
        hash.add(meta.pickup()).add(meta.crit()).add(meta.choices()).add(meta.health());
        hash.add(meta.armor()).add(meta.move()).add(meta.energy()).add(meta.cooldown());
        hash.add(meta.abilityDamage()).add(meta.critDamage()).add(meta.burn());
        hash.add(meta.projectiles()).add(meta.orbitals()).add(meta.kits());
        hash.add(meta.startLevel()).add(meta.startWeaponLevel()).add(meta.startRare());
        hash.add(meta.hordes());
        for (Weapon weapon : Weapon.values()) {
            hash.add(meta.mastery(weapon));
            hash.add(meta.masteryDamage(weapon)).add(meta.masteryCrit(weapon));
        }
    }

    /**
     * Mischt die berechneten Werte einer Figur ein.
     *
     * @param hash Ziel
     * @param stats Werte
     */
    public static void stats(Hash64 hash, StatSheet stats) {
        hash.add(stats.maxHealth()).add(stats.maxEnergy()).add(stats.damage());
        hash.add(stats.abilityDamage()).add(stats.attackSpeed()).add(stats.reach());
        hash.add(stats.moveSpeed()).add(stats.cooldown()).add(stats.moduleCooldown());
        hash.add(stats.damageTaken()).add(stats.critChance()).add(stats.critDamage());
        hash.add(stats.knockback()).add(stats.lifesteal()).add(stats.extraJumps());
        hash.add(stats.energyRegen()).add(stats.scrapGain()).add(stats.burnChance());
        hash.add(stats.chillChance()).add(stats.burnPower()).add(stats.maxShield());
        hash.add(stats.maxRepairKits()).add(stats.magnetRadius()).add(stats.area());
        hash.add(stats.xpGain()).add(stats.extraProjectiles());
    }

    // ---------------------------------------------------------------------------------------------
    // Ereignisse, Eingaben und Entscheidungen
    // ---------------------------------------------------------------------------------------------

    /**
     * Mischt ein Ereignis ein: Art, Ort, Betrag, Text und zweiter Ort.
     *
     * @param hash Ziel
     * @param event Ereignis
     */
    public static void event(Hash64 hash, GameEvent event) {
        hash.ordinal(event.type()).add(event.x()).add(event.y()).add(event.amount());
        hash.add(event.text()).add(event.x2()).add(event.y2());
    }

    /**
     * Mischt Ereignisse in Entstehungsreihenfolge ein. Die Anzahl geht nicht ein, damit der Hash
     * eines Ereignisstroms nicht davon abhängt, in welchen Portionen er entnommen wurde.
     *
     * @param hash Ziel
     * @param events Ereignisse
     */
    public static void events(Hash64 hash, List<GameEvent> events) {
        for (GameEvent event : events) event(hash, event);
    }

    /**
     * Mischt die Eingabe eines Schritts ein.
     *
     * @param hash Ziel
     * @param input Eingabe oder {@code null}, wenn der Zug kein Simulationsschritt war
     */
    public static void input(Hash64 hash, InputFrame input) {
        hash.add(input != null);
        if (input == null) return;
        hash.add(input.left()).add(input.right()).add(input.down());
        hash.add(input.jump()).add(input.jumpHeld()).add(input.dash());
        hash.add(input.attack()).add(input.ability()).add(input.aimDirection()).add(input.heal());
    }

    /**
     * Mischt ein, was nach einer Entscheidung des Testspielers zwischen zwei Räumen feststeht:
     * gewählter Raum und Abzweig, Ausrüstung, Module und Vorräte. Zusammen mit {@link
     * #input(Hash64, InputFrame)} ergibt das den Hash «Eingaben und Entscheidungen».
     *
     * @param hash Ziel
     * @param run Tauchgang nach der Entscheidung
     */
    public static void decision(Hash64 hash, GameRun run) {
        Player player = run.view().player();
        hash.add(run.view().cycle()).add(run.view().room().depth()).add(run.view().room().branch());
        hash.ordinal(player.build().weapon()).add(player.build().weaponLevel());
        for (Item item : Item.values()) hash.add(player.build().stacks(item));
        hash.add(player.supplies().salvage())
                .add(player.supplies().repairKits())
                .add(player.supplies().cores());
        hash.add(player.health()).add(player.maxHealth());
        hash.add(run.view().rewardAvailable())
                .add(run.view().repaired())
                .add(run.view().dealTaken());
    }

    // ---------------------------------------------------------------------------------------------
    // Klartext
    // ---------------------------------------------------------------------------------------------

    /**
     * Kanonische Klartextform einer Raum-Sicherung in einer Zeile: feste Reihenfolge, Module in der
     * Reihenfolge der Aufzählung, Gleitkommazahlen in der kürzesten eindeutigen Dezimalform.
     *
     * @param checkpoint Raum-Sicherung
     * @return eine Zeile ohne Zeilenumbruch
     */
    public static String checkpointText(RunCheckpoint checkpoint) {
        var text = new StringJoiner(" ");
        text.add("startwert=" + checkpoint.seed()).add("zyklus=" + checkpoint.cycle());
        text.add("druckstufe=" + checkpoint.pressure()).add("raum=" + checkpoint.depth());
        text.add("abzweig=" + checkpoint.branch()).add("weg=" + joined(checkpoint.route()));
        text.add("klasse=" + name(checkpoint.diver())).add("waffe=" + name(checkpoint.weapon()));
        text.add("waffenstufe=" + checkpoint.weaponLevel());
        text.add("modul=" + name(checkpoint.module()));
        text.add("entdecker=" + yesNo(checkpoint.explorer()));
        text.add("leben=" + checkpoint.health()).add("energie=" + checkpoint.energy());
        text.add("schrott=" + checkpoint.salvage()).add("sets=" + checkpoint.repairKits());
        text.add("kerne=" + checkpoint.cores()).add("abschuesse=" + checkpoint.kills());
        text.add("tauchzeit=" + checkpoint.elapsed()).add("stufe=" + checkpoint.level());
        text.add("erfahrung=" + checkpoint.xp()).add("aufstiege=" + checkpoint.pendingLevelUps());
        text.add("notkapsel=" + yesNo(checkpoint.reviveUsed()));
        text.add("rausch=" + checkpoint.rushStacks()).add("opfer=" + checkpoint.healthPenalty());
        text.add("zusatzleben=" + checkpoint.bonusHealth());
        var items = new StringJoiner(",");
        for (Item item : Item.values()) {
            int count = checkpoint.items().getOrDefault(item, 0);
            if (count > 0) items.add(item.name() + ":" + count);
        }
        return text.add("module=" + orNothing(items.toString())).toString();
    }

    /**
     * Lesbarer Kontext eines Raums für Sollzeilen.
     *
     * @param plan Raumplan
     * @param cycle Zyklus, in dem der Raum gespielt wird
     * @return Zyklus, Raumnummer, Abzweig und Raumart, etwa {@code zyklus=0 raum=05 abzweig=0
     *     art=BOSS}
     */
    public static String roomText(RoomPlan plan, int cycle) {
        return String.format(
                Locale.ROOT,
                "zyklus=%d raum=%02d abzweig=%d art=%s",
                cycle,
                plan.depth(),
                plan.branch(),
                name(plan.kind()));
    }

    /**
     * Kanonische Klartextform eines Raumplans über mehrere Zeilen: Kopfzeile, Beschreibung, dann je
     * Steg, Welle, Schwarm, Gefahr, Kiste und Anlage eine eingerückte Zeile.
     *
     * @param plan Raumplan
     * @return Zeilen ohne Zeilenumbrüche
     */
    public static List<String> planText(RoomPlan plan) {
        var lines = new ArrayList<String>();
        lines.add(planHead(plan));
        lines.add("  text: " + orNothing(plan.description()));
        for (var platform : plan.layout().platforms())
            lines.add(
                    "  steg x="
                            + platform.x()
                            + " y="
                            + platform.y()
                            + " breite="
                            + platform.width());
        for (int wave = 0; wave < plan.waves().size(); wave++) {
            lines.add("  welle " + (wave + 1) + ": " + spawnText(plan, wave));
            lines.add("  schwarm " + (wave + 1) + ": " + hordeText(plan, wave));
        }
        for (var hazard : plan.hazards())
            lines.add("  gefahr " + name(hazard.kind()) + " x=" + hazard.x());
        for (var crate : plan.crates())
            lines.add("  kiste " + name(crate.kind()) + " x=" + crate.x() + " y=" + crate.y());
        for (var fixture : plan.fixtures()) lines.add(fixtureText(fixture));
        return lines;
    }

    private static String planHead(RoomPlan plan) {
        var text = new StringJoiner(" ");
        text.add(String.format(Locale.ROOT, "raum=%02d", plan.depth()));
        text.add("abzweig=" + plan.branch()).add("sektion=" + plan.sector());
        text.add("variante=" + plan.variant()).add("art=" + name(plan.kind()));
        text.add("thema=" + name(plan.theme())).add("zustand=" + name(plan.condition()));
        text.add("bedrohung=" + name(plan.threat())).add("bergung=" + plan.salvageReward());
        text.add("breite=" + plan.layout().width()).add("beute=" + plan.layout().rewardX());
        text.add("wellen=" + plan.waveCount()).add("schwarmgegner=" + plan.hordeTotal());
        return text.toString();
    }

    private static String spawnText(RoomPlan plan, int wave) {
        var text = new StringJoiner(" ");
        for (var spawn : plan.waves().get(wave))
            text.add(
                    name(spawn.kind())
                            + "/"
                            + name(spawn.affix())
                            + "@"
                            + spawn.x()
                            + ";"
                            + spawn.y());
        return orNothing(text.toString());
    }

    private static String hordeText(RoomPlan plan, int wave) {
        var text = new StringJoiner(" ");
        for (var horde : plan.hordes().get(wave))
            text.add(name(horde.kind()) + "*" + horde.count());
        return orNothing(text.toString());
    }

    private static String fixtureText(RoomPlan.FixtureSlot fixture) {
        return "  anlage "
                + name(fixture.kind())
                + " x="
                + fixture.x()
                + " richtung="
                + fixture.direction()
                + " start="
                + fixture.start();
    }

    /**
     * Klartextform berechneter Werte in einer Zeile, etwa für die Tabelle der Werte je Klasse,
     * Waffe und Modul.
     *
     * @param stats Werte
     * @return eine Zeile ohne Zeilenumbruch
     */
    public static String statsText(StatSheet stats) {
        var text = new StringJoiner(" ");
        text.add("leben=" + stats.maxHealth()).add("energie=" + stats.maxEnergy());
        text.add("schaden=" + stats.damage()).add("modulschaden=" + stats.abilityDamage());
        text.add("tempo=" + stats.attackSpeed()).add("reichweite=" + stats.reach());
        text.add("lauf=" + stats.moveSpeed()).add("abkling=" + stats.cooldown());
        text.add("modulabkling=" + stats.moduleCooldown()).add("erlitten=" + stats.damageTaken());
        text.add("kritchance=" + stats.critChance()).add("kritschaden=" + stats.critDamage());
        text.add("rueckstoss=" + stats.knockback()).add("entzug=" + stats.lifesteal());
        text.add("spruenge=" + stats.extraJumps()).add("aufladung=" + stats.energyRegen());
        text.add("schrottfaktor=" + stats.scrapGain()).add("brandchance=" + stats.burnChance());
        text.add("kaeltechance=" + stats.chillChance()).add("brandkraft=" + stats.burnPower());
        text.add("schild=" + stats.maxShield()).add("sets=" + stats.maxRepairKits());
        text.add("magnet=" + stats.magnetRadius()).add("flaeche=" + stats.area());
        text.add("erfahrung=" + stats.xpGain()).add("geschosse=" + stats.extraProjectiles());
        return text.toString();
    }

    /**
     * Klartext der Zustandsmaschine des lebenden Wächters. Ändert sich dieser Text von einem
     * Schritt zum nächsten, hat der Wächter Muster, Zustand, Phase oder Wut gewechselt; das
     * Übergangsprotokoll schreibt dann eine Zeile.
     *
     * @param run Tauchgang
     * @return Art, Phase, Muster, Zustand und Wut des Wächters oder {@code -}, wenn keiner lebt
     */
    public static String bossText(GameRun run) {
        Enemy boss = run.view().boss();
        if (boss == null) return NOTHING;
        return String.format(
                Locale.ROOT,
                "art=%s phase=%d muster=%d zustand=%s gereizt=%s rasend=%s",
                name(boss.kind()),
                boss.phase(),
                boss.pattern(),
                name(boss.state()),
                yesNo(boss.enraged()),
                yesNo(boss.furious()));
    }

    /**
     * Lesbarer Abschluss eines Laufs für Sollzeilen.
     *
     * @param run Tauchgang im Endzustand
     * @return Phase, Zyklus, Raum, Abschüsse, Tauchzeit, Stufe und Leben
     */
    public static String endText(GameRun run) {
        return String.format(
                Locale.ROOT,
                "ende=%s zyklus=%d raum=%02d abschuesse=%d tauchzeit=%s stufe=%d leben=%s",
                name(run.view().phase()),
                run.view().cycle(),
                run.view().room().depth(),
                run.view().kills(),
                run.view().elapsed(),
                run.view().player().level(),
                run.view().player().health());
    }

    /**
     * Klartextzeile für die schrittweise Fehlersuche: Lage und Leben der Figur, Zahl der Gegner und
     * Geschosse, danach je Teil des Zustands ein eigener Hash. Zwei Stände lassen sich damit
     * Schritt für Schritt vergleichen; der erste abweichende Teil-Hash nennt den Bereich.
     *
     * @param run Tauchgang
     * @return eine Zeile ohne Zeilenumbruch
     */
    public static String traceText(GameRun run) {
        Player player = run.view().player();
        var text = new StringJoiner(" ");
        text.add("x=" + player.x()).add("y=" + player.y()).add("leben=" + player.health());
        text.add("gegnerzahl=" + run.view().enemies().size());
        text.add("geschosszahl=" + run.view().projectiles().size());
        text.add("|").add("figur=" + part(StateDigest::player, run));
        text.add("gegner=" + part(StateDigest::enemies, run));
        text.add("geschosse=" + part(StateDigest::projectiles, run));
        text.add("gefahren=" + part(StateDigest::hazards, run));
        text.add("beute=" + part(StateDigest::pickups, run));
        text.add("kisten=" + part(StateDigest::crates, run));
        text.add("lanzen=" + part(StateDigest::lances, run));
        text.add("strahlen=" + part(StateDigest::beams, run));
        text.add("anlagen=" + part(StateDigest::fixtures, run));
        text.add("lauf=" + part(StateDigest::scalars, run));
        text.add("angebote=" + part(StateDigest::offers, run));
        return text.toString();
    }

    private static String part(BiConsumer<Hash64, GameRun> reader, GameRun run) {
        var hash = new Hash64();
        reader.accept(hash, run);
        return hash.hex();
    }

    private static String joined(List<Integer> values) {
        var text = new StringJoiner(",");
        for (int value : values) text.add(Integer.toString(value));
        return orNothing(text.toString());
    }

    /** Name einer Aufzählungskonstante für den lesbaren Teil einer Zeile. */
    private static String name(Enum<?> constant) {
        return constant == null ? NOTHING : constant.name();
    }

    private static String yesNo(boolean value) {
        return value ? YES : NO;
    }

    private static String orNothing(String text) {
        return text == null || text.isEmpty() ? NOTHING : text;
    }
}
