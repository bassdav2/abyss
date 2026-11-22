package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.MetaBonus;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.Rarity;
import ch.zhaw.abyss.domain.StatSheet;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.TablesMeta.Field;
import ch.zhaw.abyss.qa.golden.TablesRuns.Build;
import ch.zhaw.abyss.qa.golden.TablesRuns.Entry;
import ch.zhaw.abyss.qa.golden.TablesRuns.Perks;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.StringJoiner;

/**
 * Sollwerte der abgeleiteten Kampfwerte: was eine Figur aus Klasse, Waffe, Werkstattstufe, Modulen,
 * Resonanzen und dauerhaften Verstärkungen an Leben, Schaden, Tempo und Chancen erhält. Die Formeln
 * stapeln multiplikativ; schon eine andere Reihenfolge zweier Faktoren ändert das letzte Bit.
 * Deshalb gibt es neben den Einzeltabellen (eine Grösse je Zeile verändert) gemischte
 * Ausstattungen, in denen viele Faktoren zugleich wirken.
 *
 * <p>Die Werte hängen an der Potenzfunktion der Mathematikbibliothek und gehören deshalb zur
 * Referenzstufe. Dauerhafte Verstärkungen sind immer fest vorgegeben ({@link TablesMeta}), nie aus
 * einer Laufbahn berechnet.
 */
public final class StatGolden {
    /** Name der Solldatei in der Referenzstufe. */
    public static final String FILE = "stats.txt";

    /** Klasse und Waffe der Einzeltabellen: ohne Eigenheiten, die eine Wirkung verdecken. */
    private static final DiverClass BASE_DIVER = DiverClass.MECHANIC;

    /** Waffe der Einzeltabellen. */
    private static final Weapon BASE_WEAPON = Weapon.WRENCH;

    /** Werkstattstufen der Stufentabelle: je eine unter und über dem gültigen Bereich. */
    private static final int FIRST_LEVEL = -1, LAST_LEVEL = Weapon.MAX_LEVEL + 1;

    /** Höchste Stufe eines Moduls, die fortlaufend in der Modultabelle steht. */
    private static final int LISTED_STACKS = 8;

    /** Zusätzliche Stufen je Grenzbrecher für Standard- und Seltenmodule. */
    private static final int STACKS_PER_BREAK = 2;

    /** Zahl der Grenzbrecher, deren Stufen in der Modultabelle zusätzlich stehen. */
    private static final int LISTED_BREAKS = 2;

    /** Höchste Zahl der Grenzbrecher in der Tabelle der Höchststufen. */
    private static final int MAX_BREAKS = 3;

    /** Werkstattstufe, mit der die Tabelle der Verstärkungen rechnet. */
    private static final int META_WEAPON_LEVEL = 4;

    /** Zahl der gemischten Ausstattungen. */
    private static final int MIXED_BUILDS = 300;

    /** Zahl der gemischten Ausstattungen, deren Werte zusätzlich im Klartext stehen. */
    private static final int MIXED_BUILDS_IN_TEXT = 10;

    /** Startwert des Zufallsgenerators des Harness für die gemischten Ausstattungen. */
    private static final long MIXED_SEED = 20_011;

    /** Wenigste und meiste verschiedene Module einer gemischten Ausstattung. */
    private static final int MIXED_MIN_ITEMS = 3, MIXED_MAX_ITEMS = 26;

    /** Bonusintegrität der gemischten Ausstattungen; negativ nach Opfern in Druckkapellen. */
    private static final double[] MIXED_BONUS_HEALTH = {0, 10, 20, 30, -25.5};

    /** Bonusintegrität der Einzeltabelle. */
    private static final double[] BONUS_HEALTH = {-30, 0, 10, 30};

    /**
     * Kritische Chancen der Krit-Tabelle: unter 0, Bruchteile, ganze Stufen, über dem Höchstwert.
     */
    private static final double[] CRIT_CHANCES = {
        -.2, 0, .05, .3, .99, 1, 1.3, 2, 2.3, 3, 3.5, 4.2
    };

    /** Würfe der Krit-Tabelle: knapp unter und auf den Bruchteilen der Chancen. */
    private static final double[] CRIT_ROLLS = {0, .04, .05, .29, .3, .5, .98, .99};

    private StatGolden() {}

    /**
     * @return alle Zeilen der Solldatei
     */
    public static List<String> lines() {
        var lines = new ArrayList<String>();
        classesAndWeapons(lines);
        weaponLevels(lines);
        itemLevels(lines);
        itemsByClass(lines);
        synergies(lines);
        caps(lines);
        metaFields(lines);
        mixedBuilds(lines);
        critTiers(lines);
        startValues(lines);
        stackLimits(lines);
        prepared(lines);
        return lines;
    }

    private static String stats(
            DiverClass diver, Weapon weapon, int level, Map<Item, Integer> items) {
        return StateDigest.statsText(StatSheet.compute(diver, weapon, level, items, 0));
    }

    private static void classesAndWeapons(List<String> lines) {
        lines.add(TablesText.section("werte je klasse und waffe (stufe 0, ohne module)"));
        for (DiverClass diver : DiverClass.values())
            for (Weapon weapon : Weapon.values())
                lines.add(
                        "klasse="
                                + diver.name()
                                + " waffe="
                                + weapon.name()
                                + " | "
                                + stats(diver, weapon, 0, Map.of()));
    }

    private static void weaponLevels(List<String> lines) {
        lines.add(TablesText.section("werte je werkstattstufe"));
        for (int level = FIRST_LEVEL; level <= LAST_LEVEL; level++)
            lines.add("stufe=" + level + " | " + stats(BASE_DIVER, BASE_WEAPON, level, Map.of()));
        for (DiverClass diver : DiverClass.values())
            lines.add(
                    "klasse="
                            + diver.name()
                            + " hoechststufe | "
                            + stats(diver, diver.weapon(), Weapon.MAX_LEVEL, Map.of()));
    }

    /** Stufen, mit denen ein Modul in den Tabellen steht: fortlaufend, dann je Grenzbrecher. */
    private static List<Integer> stackSteps(Item item) {
        var steps = new ArrayList<Integer>();
        int listed = Math.min(item.maxStacks(), LISTED_STACKS);
        for (int stacks = 1; stacks <= listed; stacks++) steps.add(stacks);
        if (item.rarity() == Rarity.COMMON || item.rarity() == Rarity.RARE)
            for (int breaks = 1; breaks <= LISTED_BREAKS; breaks++)
                steps.add(item.maxStacks() + STACKS_PER_BREAK * breaks);
        return steps;
    }

    private static void itemLevels(List<String> lines) {
        lines.add(TablesText.section("werte je modul und stufe (Mechanikerin, Rohrzange)"));
        for (Item item : Item.values())
            for (int stacks : stackSteps(item))
                lines.add(
                        "modul="
                                + item.name()
                                + ":"
                                + stacks
                                + " | "
                                + stats(BASE_DIVER, BASE_WEAPON, 0, Map.of(item, stacks)));
    }

    /** Je Klasse und Modul ein Hash über die Werte aller Stufen: Eigenheiten mal Modulwirkung. */
    private static void itemsByClass(List<String> lines) {
        lines.add(TablesText.section("werte je klasse und modul (hash über alle stufen)"));
        for (DiverClass diver : DiverClass.values())
            for (Item item : Item.values()) {
                var hash = new Hash64();
                for (int stacks : stackSteps(item))
                    StateDigest.stats(
                            hash,
                            StatSheet.compute(diver, diver.weapon(), 1, Map.of(item, stacks), 0));
                lines.add(
                        "klasse="
                                + diver.name()
                                + " modul="
                                + item.name()
                                + " werte="
                                + hash.hex());
            }
    }

    private static void synergies(List<String> lines) {
        lines.add(TablesText.section("resonanzen"));
        Build all = TablesRuns.build();
        for (Synergy synergy : Synergy.values()) {
            Build pair = TablesRuns.build().with(synergy.first(), 1).with(synergy.second(), 1);
            all.putAll(pair);
            lines.add(
                    "resonanz=" + synergy.name() + " | " + stats(BASE_DIVER, BASE_WEAPON, 0, pair));
        }
        lines.add("resonanz=alle | " + stats(BASE_DIVER, BASE_WEAPON, 0, all));
        lines.add("resonanz=alle klasse=SPARK | " + stats(DiverClass.SPARK, Weapon.TESLA, 0, all));
    }

    /** Ausstattungen, die eine Ober- oder Untergrenze der Werte erreichen. */
    private static void caps(List<String> lines) {
        lines.add(TablesText.section("grenzen der werte"));
        cap(lines, "tempo", BASE_DIVER, TablesRuns.build().with(Item.OVERCLOCK, 14));
        cap(lines, "tempo", BASE_DIVER, TablesRuns.build().with(Item.OVERCLOCK, 15));
        cap(
                lines,
                "tempo",
                BASE_DIVER,
                TablesRuns.build().with(Item.OVERCHARGE, 30).with(Item.FEVER, 1));
        cap(lines, "flaeche", BASE_DIVER, TablesRuns.build().with(Item.AREA, 15));
        cap(lines, "flaeche", BASE_DIVER, TablesRuns.build().with(Item.AREA, 16));
        cap(lines, "krit", DiverClass.HARPOONER, TablesRuns.build().with(Item.LENS, 46));
        cap(
                lines,
                "krit",
                DiverClass.HARPOONER,
                TablesRuns.build().with(Item.LENS, 60).with(Item.DEATH_EYE, 1));
        sustainCaps(lines);
    }

    /** Grenzen von Lebensraub, Brand, Kälte, Aufladung und Leben. */
    private static void sustainCaps(List<String> lines) {
        cap(lines, "entzug", BASE_DIVER, TablesRuns.build().with(Item.NANITES, 6));
        cap(lines, "entzug", BASE_DIVER, TablesRuns.build().with(Item.NANITES, 7));
        cap(
                lines,
                "entzug",
                BASE_DIVER,
                TablesRuns.build().with(Item.NANITES, 9).with(Item.BLOOD_PACT, 1));
        cap(
                lines,
                "brand",
                DiverClass.WELDER,
                TablesRuns.build().with(Item.IGNITER, 3).with(Item.INFERNO, 1));
        cap(lines, "kaelte", BASE_DIVER, TablesRuns.build().with(Item.CRYO_COIL, 6));
        cap(
                lines,
                "kaelte",
                BASE_DIVER,
                TablesRuns.build().with(Item.CRYO_COIL, 5).with(Item.ARC_COIL, 1));
        cap(lines, "aufladung", DiverClass.HARPOONER, TablesRuns.build().with(Item.FEVER, 1));
        cap(
                lines,
                "leben",
                DiverClass.TITAN,
                TablesRuns.build()
                        .with(Item.GLASS_HULL, 1)
                        .with(Item.MEDICAL, 8)
                        .with(Item.OVERCHARGE, 5));
    }

    private static void cap(List<String> lines, String label, DiverClass diver, Build build) {
        lines.add(
                "grenze="
                        + label
                        + " klasse="
                        + diver.name()
                        + " module="
                        + TablesText.items(build)
                        + " | "
                        + stats(diver, diver.weapon(), 0, build));
    }

    /** Module der Verstärkungstabelle: je Wert, auf den eine Verstärkung wirkt, eines. */
    private static Build metaBuild() {
        return TablesRuns.build()
                .with(Item.SERVO, 2)
                .with(Item.CAPACITOR, 1)
                .with(Item.OVERCLOCK, 1)
                .with(Item.LENS, 1)
                .with(Item.MAGNET, 1)
                .with(Item.AREA, 1)
                .with(Item.CHARGER, 1)
                .with(Item.MULTISHOT, 1)
                .with(Item.COOLANT, 1)
                .with(Item.PLATING, 1)
                .with(Item.THRUSTER, 1)
                .with(Item.IGNITER, 1)
                .with(Item.CRIT_DAMAGE, 1)
                .with(Item.TOOLBELT, 1)
                .with(Item.MEDICAL, 1);
    }

    private static String metaStats(MetaBonus meta, double bonusHealth) {
        return StateDigest.statsText(
                StatSheet.compute(
                        BASE_DIVER,
                        BASE_WEAPON,
                        META_WEAPON_LEVEL,
                        metaBuild(),
                        bonusHealth,
                        meta));
    }

    private static void metaFields(List<String> lines) {
        lines.add(TablesText.section("dauerhafte verstaerkungen (je ein wert verändert)"));
        lines.add("ohne | " + metaStats(MetaBonus.NONE, 0));
        for (Field field : Field.values()) {
            MetaBonus meta = new TablesMeta().with(field, field.sample()).build();
            lines.add("verstaerkung " + TablesMeta.text(meta) + " | " + metaStats(meta, 0));
        }
        for (int level = 0; level <= MetaBonus.MAX_MASTERY + 1; level++) {
            MetaBonus meta = new TablesMeta().mastery(BASE_WEAPON, level).build();
            lines.add("meisterschaft=" + level + " | " + metaStats(meta, 0));
        }
        MetaBonus other = new TablesMeta().mastery(Weapon.KNIVES, MetaBonus.MAX_MASTERY).build();
        lines.add("meisterschaft einer anderen waffe | " + metaStats(other, 0));
        for (double bonus : BONUS_HEALTH)
            lines.add("zusatzleben=" + bonus + " | " + metaStats(MetaBonus.NONE, bonus));
    }

    private static void mixedBuilds(List<String> lines) {
        lines.add(TablesText.section("gemischte ausstattungen"));
        var random = new Random(MIXED_SEED);
        for (int number = 0; number < MIXED_BUILDS; number++) {
            DiverClass diver = pick(random, DiverClass.values());
            Weapon weapon = pick(random, Weapon.values());
            int level = random.nextInt(Weapon.MAX_LEVEL + 1);
            Build build = mixedItems(random);
            MetaBonus meta = mixedMeta(random, weapon);
            double bonus = MIXED_BONUS_HEALTH[random.nextInt(MIXED_BONUS_HEALTH.length)];
            StatSheet sheet = StatSheet.compute(diver, weapon, level, build, bonus, meta);
            var hash = new Hash64();
            StateDigest.stats(hash, sheet);
            String head = String.format(Locale.ROOT, "nr=%03d", number);
            lines.add(
                    head
                            + (" klasse=" + diver.name())
                            + (" waffe=" + weapon.name() + ":" + level)
                            + (" zusatzleben=" + bonus)
                            + (" module=" + TablesText.items(build))
                            + (" verstaerkung: " + TablesMeta.text(meta))
                            + (" | werte=" + hash.hex()));
            if (number < MIXED_BUILDS_IN_TEXT)
                lines.add(head + " klartext | " + StateDigest.statsText(sheet));
        }
    }

    private static <T> T pick(Random random, T[] values) {
        return values[random.nextInt(values.length)];
    }

    private static Build mixedItems(Random random) {
        Build build = TablesRuns.build();
        int count = MIXED_MIN_ITEMS + random.nextInt(MIXED_MAX_ITEMS - MIXED_MIN_ITEMS + 1);
        for (int index = 0; index < count; index++) {
            Item item = pick(random, Item.values());
            int most = Math.min(item.maxStacks(), LISTED_STACKS) + STACKS_PER_BREAK;
            build.with(item, 1 + random.nextInt(most));
        }
        return build;
    }

    /** Verstärkungen, in denen etwa die Hälfte der Werte wirkt, dazu eine Meisterschaft. */
    private static MetaBonus mixedMeta(Random random, Weapon weapon) {
        var meta = new TablesMeta();
        for (Field field : Field.values())
            if (random.nextBoolean()) meta.with(field, field.sample());
        meta.mastery(weapon, random.nextInt(MetaBonus.MAX_MASTERY + 1));
        return meta.build();
    }

    private static void critTiers(List<String> lines) {
        lines.add(TablesText.section("stufe eines kritischen treffers"));
        for (double chance : CRIT_CHANCES) {
            var text = new StringJoiner(" ");
            text.add("chance=" + chance);
            for (double roll : CRIT_ROLLS)
                text.add("wurf" + roll + "=" + StatSheet.critTier(chance, roll));
            lines.add(text.toString());
        }
    }

    /** Was eine Figur zu Beginn eines Tauchgangs mitbringt, gelesen an einem neuen Tauchgang. */
    private static void startValues(List<String> lines) {
        lines.add(TablesText.section("startwerte der figur"));
        for (DiverClass diver : DiverClass.values())
            for (boolean explorer : new boolean[] {false, true})
                lines.add(
                        "klasse="
                                + diver.name()
                                + " entdecker="
                                + TablesText.yesNo(explorer)
                                + " | "
                                + start(
                                        diver,
                                        diver.weapon(),
                                        diver.module(),
                                        explorer,
                                        Perks.NONE));
        lines.add(
                "klasse=TITAN mit zugaben des archivs | "
                        + start(
                                DiverClass.TITAN,
                                Weapon.ANCHOR,
                                ActiveModule.TORPEDO,
                                false,
                                new Perks(30, 2, 25)));
        startEquipment(lines);
    }

    /** Angriffswerte je Waffe und Abklingzeit je aktivem Modul. */
    private static void startEquipment(List<String> lines) {
        for (Weapon weapon : Weapon.values())
            lines.add(
                    "waffe="
                            + weapon.name()
                            + " | "
                            + start(BASE_DIVER, weapon, ActiveModule.PULSE, false, Perks.NONE));
        for (ActiveModule module : ActiveModule.values())
            lines.add(
                    "modul="
                            + module.name()
                            + " | "
                            + start(BASE_DIVER, BASE_WEAPON, module, false, Perks.NONE));
    }

    private static String start(
            DiverClass diver, Weapon weapon, ActiveModule module, boolean explorer, Perks perks) {
        var run = new GameRun(TablesRuns.setup(1, diver, weapon, module, explorer, 0, perks));
        Player player = run.view().player();
        var text = new StringJoiner(" ");
        text.add("leben=" + player.health() + "/" + player.maxHealth());
        text.add("energie=" + player.supplies().energy() + "/" + player.supplies().maxEnergy());
        text.add("schild=" + player.protection().shield())
                .add("schrott=" + player.supplies().salvage());
        text.add(
                "sets="
                        + player.supplies().repairKits()
                        + "/"
                        + player.build().stats().maxRepairKits());
        text.add("angriff=" + player.attackDamage())
                .add("reichweite=" + player.build().attackReach());
        text.add("modulabkling=" + player.build().abilityCooldownTotal());
        text.add("breite=" + player.width()).add("hoehe=" + player.height());
        return text.toString();
    }

    /** Erlaubte Höchststufe jedes Moduls mit 0 bis 3 installierten Grenzbrechern. */
    private static void stackLimits(List<String> lines) {
        lines.add(TablesText.section("hoechststufen mit grenzbrechern"));
        var players = new ArrayList<Player>();
        for (int breaks = 0; breaks <= MAX_BREAKS; breaks++) {
            Entry entry = TablesRuns.entry();
            if (breaks > 0) entry.item(Item.LIMIT_BREAK, breaks);
            players.add(entry.restore().view().player());
        }
        for (Item item : Item.values()) {
            var text = new StringJoiner(" ");
            text.add("modul=" + item.name());
            for (int breaks = 0; breaks <= MAX_BREAKS; breaks++)
                text.add("mit" + breaks + "=" + players.get(breaks).build().maxStacks(item));
            lines.add(text.toString());
        }
    }

    /** Ob eine Ausstattung als vorbereitet gilt, je knapp unter und auf der Schwelle. */
    private static void prepared(List<String> lines) {
        lines.add(TablesText.section("vorbereitet auf bedrohungen"));
        for (var probe : TablesPrepared.probes()) {
            Player player = probe.entry().restore().view().player();
            var text = new StringJoiner(" ");
            text.add(probe.label()).add("|");
            for (Threat threat : Threat.values())
                text.add(threat.name() + "=" + TablesText.yesNo(threat.prepared(player)));
            lines.add(text.toString());
        }
    }
}
