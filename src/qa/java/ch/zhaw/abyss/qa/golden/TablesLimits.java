package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.Bounds;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.MetaBonus;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.Platform;
import ch.zhaw.abyss.domain.RoomLayout;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.Swing;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.TablesMeta.Field;
import ch.zhaw.abyss.qa.golden.TablesRuns.Perks;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Wertegrenzen der öffentlichen Datensätze für die Solldatei der Datentabellen: welche Werte ein
 * Datensatz annimmt und welche er zurückweist, je knapp vor und auf der Grenze. Dazu die wenigen
 * Abfragen mit freien Argumenten an der Raumgeometrie (Treffer einer Zone, Fläche unter einer
 * Position). Eine um eins verschobene Grenze oder ein vertauschtes Vergleichszeichen ändert hier
 * eine Zeile; die Läufe selbst erreichen diese Grenzen nie.
 */
final class TablesLimits {
    /** Kleinster Abstand, mit dem eine Grenze knapp unter- oder überschritten wird. */
    private static final double EDGE = .01;

    /** Kleinster gültiger Faktor einer Verstärkung in der Tabelle. */
    private static final double SMALL_FACTOR = .001;

    /** Ungültiger Zuschlag einer Verstärkung. */
    private static final double NEGATIVE = -1;

    /** Meisterschaftsstufen, die auf den gültigen Bereich begrenzt werden. */
    private static final int[] MASTERY_LEVELS = {-3, 0, MetaBonus.MAX_MASTERY, 15};

    /** Seite der Vergleichszone und Lage ihrer Ecke. */
    private static final double ZONE = 10;

    /** Höhe und Lage der Stege der Geometrie-Tabelle. */
    private static final double LOW_DECK = 470, HIGH_DECK = 335, DECK_LEFT = 100, DECK_WIDTH = 200;

    /** Kalendertage des Tagestauchgangs: Schalttag, Jahresende und das erste Jahr. */
    private static final List<LocalDate> DAILY_DATES =
            List.of(LocalDate.of(2024, 2, 29), LocalDate.of(1999, 12, 31), LocalDate.of(1, 1, 1));

    private final List<String> lines = new ArrayList<>();

    private TablesLimits() {}

    /**
     * @return Zeilen der Wertegrenzen
     */
    static List<String> lines() {
        var limits = new TablesLimits();
        limits.lines.add(TablesText.section("wertegrenzen der datensaetze"));
        limits.metaBonus();
        limits.runSetup();
        limits.offers();
        limits.loadoutAndLook();
        limits.settings();
        limits.swings();
        limits.lines.add(TablesText.section("raumgeometrie"));
        limits.platforms();
        limits.layouts();
        limits.zones();
        limits.inputs();
        return limits.lines;
    }

    /** Schreibt, ob die Produktion einen Wert annimmt; die Meldung einer Ablehnung steht dabei. */
    private void check(String label, Supplier<Object> construction) {
        lines.add(
                label
                        + ": "
                        + TablesText.guarded(
                                () -> {
                                    construction.get();
                                    return "angenommen";
                                }));
    }

    private void metaBonus() {
        for (Field field : Field.values()) {
            String head = "Verstaerkung " + field.label() + "=";
            if (field.factor()) {
                check(head + 0.0, () -> new TablesMeta().with(field, 0).build());
                check(
                        head + SMALL_FACTOR,
                        () -> new TablesMeta().with(field, SMALL_FACTOR).build());
            } else {
                check(head + NEGATIVE, () -> new TablesMeta().with(field, NEGATIVE).build());
                check(head + 0.0, () -> new TablesMeta().with(field, 0).build());
            }
        }
        for (int level : MASTERY_LEVELS) {
            MetaBonus meta = new TablesMeta().mastery(Weapon.WRENCH, level).build();
            lines.add(
                    "Verstaerkung meisterschaft="
                            + level
                            + ": stufe="
                            + meta.mastery(Weapon.WRENCH)
                            + " schaden="
                            + meta.masteryDamage(Weapon.WRENCH)
                            + " krit="
                            + meta.masteryCrit(Weapon.WRENCH));
        }
    }

    private void runSetup() {
        DiverClass diver = DiverClass.MECHANIC;
        Weapon weapon = Weapon.WRENCH;
        ActiveModule module = ActiveModule.PULSE;
        for (int pressure = -1; pressure <= RunSetup.MAX_PRESSURE + 1; pressure++) {
            int level = pressure;
            check(
                    "Startbedingungen druckstufe=" + pressure,
                    () -> TablesRuns.setup(1, diver, weapon, module, false, level, Perks.NONE));
        }
        check("Startbedingungen ohne klasse", () -> setup(null, weapon, module, Perks.NONE));
        check("Startbedingungen ohne waffe", () -> setup(diver, null, module, Perks.NONE));
        check("Startbedingungen ohne modul", () -> setup(diver, weapon, null, Perks.NONE));
        check(
                "Startbedingungen zusatzleben=-0.01",
                () -> setup(diver, weapon, module, new Perks(-EDGE, 0, 0)));
        check(
                "Startbedingungen zusatzsets=-1",
                () -> setup(diver, weapon, module, new Perks(0, -1, 0)));
        check(
                "Startbedingungen startschrott=-1",
                () -> setup(diver, weapon, module, new Perks(0, 0, -1)));
        RunSetup standard = RunSetup.standard(1, diver);
        lines.add(
                "Startbedingungen ohne verstaerkungen: "
                        + TablesMeta.text(standard.withMeta(null).meta())
                        + ", neuer startwert="
                        + standard.withSeed(-1).seed());
    }

    private static RunSetup setup(
            DiverClass diver, Weapon weapon, ActiveModule module, Perks perks) {
        return TablesRuns.setup(1, diver, weapon, module, false, 0, perks);
    }

    private void offers() {
        check("Angebot modul preis=-1", () -> Offer.item(Item.SERVO, -1));
        check("Angebot modul preis=0", () -> Offer.item(Item.SERVO, 0));
        check("Angebot modul ohne modul", () -> Offer.item(null, 0));
        check("Angebot waffe ohne waffe", () -> Offer.weapon(null, 0));
        check("Angebot waffe preis=0", () -> Offer.weapon(Weapon.KNIVES, 0));
        check("Angebot heilung preis=-1", () -> Offer.service(Offer.Type.HEAL, -1));
        check("Angebot heilung mit modul", () -> new Offer(Offer.Type.HEAL, Item.SERVO, null, 0));
        check("Angebot dienst ohne nutzlast als modul", () -> Offer.service(Offer.Type.ITEM, 0));
        check("Angebot dienst ohne nutzlast als waffe", () -> Offer.service(Offer.Type.WEAPON, 0));
        check("Schwarm anzahl=-1", () -> new RoomPlan.Horde(EnemyKind.MITE, -1));
        check("Schwarm anzahl=0", () -> new RoomPlan.Horde(EnemyKind.MITE, 0));
        check("Schwarm ohne art", () -> new RoomPlan.Horde(null, 1));
    }

    private void loadoutAndLook() {
        Loadout standard = Loadout.DEFAULT;
        check("Vorbereitung druckstufe=-1", () -> standard.withPressure(-1));
        check(
                "Vorbereitung druckstufe=" + RunSetup.MAX_PRESSURE,
                () -> standard.withPressure(RunSetup.MAX_PRESSURE));
        check(
                "Vorbereitung druckstufe=" + (RunSetup.MAX_PRESSURE + 1),
                () -> standard.withPressure(RunSetup.MAX_PRESSURE + 1));
        check(
                "Vorbereitung ohne klasse",
                () -> new Loadout(null, Weapon.WRENCH, ActiveModule.PULSE, 0, false));
        check("Vorbereitung ohne waffe", () -> standard.withWeapon(null));
        check("Vorbereitung ohne modul", () -> standard.withModule(null));
        Loadout spark = standard.withDiver(DiverClass.SPARK).withExplorer(true);
        lines.add(
                "Vorbereitung klassenwechsel: waffe="
                        + spark.weapon().name()
                        + " modul="
                        + spark.module().name()
                        + " entdecker="
                        + TablesText.yesNo(spark.explorer()));
        looks();
    }

    /** Jede Wahl des Aussehens: je eine vor der ersten und nach der letzten Option. */
    private void looks() {
        int[] counts = {Cosmetics.SUITS, Cosmetics.HELMETS, Cosmetics.VISORS, Cosmetics.TRIMS};
        String[] parts = {"anzug", "helm", "visier", "metall"};
        for (int part = 0; part < parts.length; part++)
            for (int index : new int[] {-1, 0, counts[part] - 1, counts[part]}) {
                int[] look = new int[parts.length];
                look[part] = index;
                check(
                        "Aussehen " + parts[part] + "=" + index,
                        () -> new Cosmetics(look[0], look[1], look[2], look[3]));
            }
    }

    private void settings() {
        for (double value : new double[] {-EDGE, 0, 1, 1 + EDGE, Double.NaN}) {
            check("Einstellung lautstaerke=" + value, () -> settings(value, 0, 0));
            check("Einstellung musik=" + value, () -> settings(0, value, 0));
            check("Einstellung wackeln=" + value, () -> settings(0, 0, value));
        }
        lines.add(
                "Einstellung entdecker umgestellt: "
                        + TablesText.yesNo(Settings.DEFAULT.withExplorer(true).explorer()));
    }

    private static Settings settings(double master, double music, double shake) {
        return new Settings(master, music, false, false, false, shake, true, true);
    }

    /**
     * Zeitfenster eines Angriffs: Ausholen und Nachlauf dürfen 0 sein, das Trefferfenster nicht.
     */
    private void swings() {
        check("Angriff ausholen knapp unter 0", () -> swing(-EDGE, EDGE, 0, 0));
        check("Angriff trefferfenster=0", () -> swing(0, 0, 0, 0));
        check("Angriff nachlauf knapp unter 0", () -> swing(0, EDGE, -EDGE, 0));
        check("Angriff schaden knapp unter 0", () -> swing(0, EDGE, 0, -EDGE));
        check("Angriff kuerzester", () -> swing(0, EDGE, 0, 0));
        lines.add(
                "Verstaerkung kurzform: "
                        + TablesMeta.text(new MetaBonus(1.1, 1.2, 1.3, 1.4, 1.5, .1, 1)));
        for (LocalDate date : DAILY_DATES)
            lines.add("Tagestauchgang " + date + ": startwert=" + GameService.dailySeed(date));
    }

    private static Swing swing(double windup, double active, double recovery, double damage) {
        return new Swing(Swing.Style.SLASH, windup, active, recovery, ZONE, ZONE, damage, 0, 0);
    }

    private void platforms() {
        check("Steg breite=0", () -> new Platform(0, LOW_DECK, 0));
        check("Steg hoehe=0", () -> new Platform(0, 0, DECK_WIDTH));
        check("Steg ohne zahl", () -> new Platform(Double.NaN, LOW_DECK, DECK_WIDTH));
        var deck = new Platform(DECK_LEFT, LOW_DECK, DECK_WIDTH);
        lines.add(
                "Steg rechts="
                        + deck.right()
                        + " mitte="
                        + deck.centerX()
                        + " deckt_linke_kante="
                        + TablesText.yesNo(deck.covers(DECK_LEFT))
                        + " deckt_davor="
                        + TablesText.yesNo(deck.covers(DECK_LEFT - EDGE))
                        + " deckt_rechte_kante="
                        + TablesText.yesNo(deck.covers(deck.right()))
                        + " deckt_dahinter="
                        + TablesText.yesNo(deck.covers(deck.right() + EDGE)));
    }

    private void layouts() {
        double narrow = GameRun.VIEW_WIDTH, wide = 4 * GameRun.VIEW_WIDTH;
        double middle = narrow / 2;
        for (double width : new double[] {narrow - EDGE, narrow, wide, wide + EDGE})
            check("Raum breite=" + width, () -> new RoomLayout(width, List.of(), middle));
        double wall = RoomLayout.WALL;
        for (double reward : new double[] {wall - EDGE, wall, narrow - wall, narrow - wall + EDGE})
            check("Raum beute=" + reward, () -> new RoomLayout(narrow, List.of(), reward));
        check("Raum steg links draussen", () -> layout(narrow, new Platform(-EDGE, LOW_DECK, 1)));
        check(
                "Raum steg rechts draussen",
                () -> layout(narrow, new Platform(narrow - 1, LOW_DECK, 1 + EDGE)));
        check(
                "Raum steg auf bodenhoehe",
                () -> layout(narrow, new Platform(DECK_LEFT, GameRun.FLOOR, DECK_WIDTH)));
        check(
                "Raum steg knapp ueber dem boden",
                () -> layout(narrow, new Platform(DECK_LEFT, GameRun.FLOOR - EDGE, DECK_WIDTH)));
        surfaces();
    }

    private static RoomLayout layout(double width, Platform... platforms) {
        return new RoomLayout(width, List.of(platforms), width / 2);
    }

    /** Fläche unter einer Position: zwei überlappende Stege, der höhere weiter rechts. */
    private void surfaces() {
        double overlap = DECK_LEFT + DECK_WIDTH / 2 + DECK_WIDTH / 4;
        RoomLayout room =
                layout(
                        GameRun.VIEW_WIDTH,
                        new Platform(DECK_LEFT, LOW_DECK, DECK_WIDTH),
                        new Platform(DECK_LEFT + DECK_WIDTH / 2, HIGH_DECK, DECK_WIDTH));
        lines.add("Raum ausgang=" + room.exitX());
        double[] heights = {0, HIGH_DECK + .4, HIGH_DECK + .6, LOW_DECK + .4, LOW_DECK + .6};
        for (double from : heights)
            lines.add(
                    "Raum flaeche unter beiden stegen ab hoehe="
                            + from
                            + ": "
                            + room.surfaceBelow(overlap, from));
        lines.add("Raum flaeche neben den stegen: " + room.surfaceBelow(DECK_LEFT - EDGE, 0));
    }

    private void zones() {
        var zone = new Bounds(0, 0, ZONE, ZONE);
        lines.add(
                "Zone beruehrt_nur_die_kante="
                        + TablesText.yesNo(zone.intersects(new Bounds(ZONE, 0, ZONE, ZONE)))
                        + " ueberlappt_knapp="
                        + TablesText.yesNo(zone.intersects(new Bounds(ZONE - EDGE, 0, ZONE, ZONE)))
                        + " darueber="
                        + TablesText.yesNo(zone.intersects(new Bounds(0, -ZONE, ZONE, ZONE)))
                        + " ecke_innen="
                        + TablesText.yesNo(zone.contains(ZONE, ZONE))
                        + " knapp_ausserhalb="
                        + TablesText.yesNo(zone.contains(ZONE + EDGE, ZONE))
                        + " ursprung_innen="
                        + TablesText.yesNo(zone.contains(0, 0))
                        + " knapp_davor="
                        + TablesText.yesNo(zone.contains(-EDGE, 0)));
    }

    private void inputs() {
        for (int direction = -2; direction <= 2; direction++) {
            int aim = direction;
            check("Eingabe blick=" + direction, () -> InputFrame.builder().aim(aim).build());
            InputFrame move = InputFrame.builder().move(direction).build();
            lines.add(
                    "Eingabe bewegung="
                            + direction
                            + ": links="
                            + TablesText.yesNo(move.left())
                            + " rechts="
                            + TablesText.yesNo(move.right()));
        }
        InputFrame jump = InputFrame.builder().jump().build();
        InputFrame held = InputFrame.builder().holdJump().build();
        lines.add(
                "Eingabe sprung: gedrueckt="
                        + TablesText.yesNo(jump.jump())
                        + "/"
                        + TablesText.yesNo(jump.jumpHeld())
                        + " nur_gehalten="
                        + TablesText.yesNo(held.jump())
                        + "/"
                        + TablesText.yesNo(held.jumpHeld()));
    }
}
