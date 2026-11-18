package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.MetaBonus;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.CampaignGolden.Extra;
import ch.zhaw.abyss.qa.golden.CampaignGolden.Scenario;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Katalog der Referenzläufe des Golden-Master-Ziels «Domänen-Replay». Reihenfolge und Inhalt sind
 * Teil der Sollwerte: Wer hier etwas ändert, muss neu aufzeichnen.
 *
 * <ul>
 *   <li><b>Kampagne:</b> die 40 Läufe des Kampagnentests (jede Klasse mit acht Startwerten) und
 *       seine fünf Läufe auf der höchsten Druckstufe.
 *   <li><b>Ausrüstungsmatrix:</b> jede Waffe und jedes aktive Modul einmal bei einer fremden
 *       Klasse, mit allen Modulen und Waffen im Vorrat, dazu ein Lauf im Entdeckermodus und zwei
 *       mit dauerhaften Verstärkungen der Laufbahn.
 *   <li><b>Feste Raumeingänge:</b> die Szenen aus {@link CampaignGoldenEntrances} für Verhalten,
 *       das der Testspieler aus eigener Kraft selten oder nie erreicht.
 *   <li><b>Drehbuch:</b> je Klasse ein Lauf mit den Zusätzen aus {@link CampaignGoldenScript}.
 *   <li><b>Mehrzyklenlauf:</b> ein Lauf über drei Zyklen bis tief ins Endgame.
 * </ul>
 *
 * <p>Die Verstärkungen der Laufbahn sind hier fest ausgeschrieben und werden nie aus gekauften
 * Knoten berechnet: Jene Summe hängt von der Reihenfolge einer Menge ab und kann zwischen zwei
 * Programmstarts im letzten Bit kippen.
 */
final class CampaignGoldenRuns {
    /** Startwerte je Klasse im Kampagnentest: 1 bis 8, jeweils mal {@link #SEED_STEP}. */
    private static final int CAMPAIGN_SEEDS = 8;

    /** Faktor der Startwerte im Kampagnentest. */
    private static final long SEED_STEP = 7_919;

    /** Startwert der Läufe auf der höchsten Druckstufe im Kampagnentest. */
    private static final long PRESSURE_SEED = 31_337;

    /** Erster Startwert der Waffenläufe; jede Waffe zählt ihre Ordnungszahl dazu. */
    private static final long WEAPON_SEED = 40_009;

    /** Erster Startwert der Modulläufe; jedes Modul zählt seine Ordnungszahl dazu. */
    private static final long MODULE_SEED = 50_021;

    /** Startwert des Laufs im Entdeckermodus. */
    private static final long EXPLORER_SEED = 60_013;

    /** Startwert des Laufs mit ausgeschriebenen Verstärkungen der Laufbahn. */
    private static final long CAREER_SEED = 70_001;

    /** Startwert des Laufs mit Verstärkungen in der Kurzform. */
    private static final long SHORT_FORM_SEED = 70_002;

    /** Erster Startwert der Drehbuchläufe; jede Klasse zählt ihre Ordnungszahl dazu. */
    private static final long SCRIPT_SEED = 90_001;

    /** Startwert des Mehrzyklenlaufs. */
    private static final long CYCLE_SEED = 777;

    /** Zahl der Zyklen des Mehrzyklenlaufs. */
    private static final int CYCLES = 3;

    /** Fester Abzweig des Mehrzyklenlaufs: immer der zweite, wo es eine Wahl gibt. */
    private static final int CYCLE_BRANCH = 1;

    /** Bonusintegrität eines Profils mit allen Anzugverstärkungen. */
    private static final double FULL_BONUS_HEALTH = 30;

    /** Zusätzliche Reparatursets eines Profils mit dem passenden Vorteil. */
    private static final int FULL_BONUS_KITS = 1;

    /** Startschrott eines Profils mit dem passenden Vorteil. */
    private static final int FULL_START_SALVAGE = 25;

    private CampaignGoldenRuns() {}

    /**
     * @return alle Referenzläufe in der Reihenfolge der Solldatei
     */
    static List<Scenario> all() {
        var runs = new ArrayList<Scenario>();
        campaign(runs);
        pressure(runs);
        weapons(runs);
        modules(runs);
        runs.add(explorer());
        runs.add(career());
        runs.add(careerShortForm());
        runs.addAll(CampaignGoldenEntrances.all());
        scripts(runs);
        runs.add(cycles());
        return List.copyOf(runs);
    }

    private static void campaign(List<Scenario> runs) {
        for (DiverClass diver : DiverClass.values())
            for (int index = 1; index <= CAMPAIGN_SEEDS; index++)
                runs.add(
                        new Scenario(
                                "kampagne-" + diver.name() + "-" + index,
                                "Kampagnentest, Standardstart",
                                RunSetup.standard(index * SEED_STEP, diver),
                                Replay.Options.standard()));
    }

    private static void pressure(List<Scenario> runs) {
        for (DiverClass diver : DiverClass.values()) {
            var standard = RunSetup.standard(PRESSURE_SEED, diver);
            var setup =
                    new RunSetup(
                            PRESSURE_SEED,
                            diver,
                            diver.weapon(),
                            diver.module(),
                            false,
                            RunSetup.MAX_PRESSURE,
                            standard.itemPool(),
                            standard.weaponPool(),
                            0,
                            0,
                            0);
            runs.add(
                    new Scenario(
                            "druck-" + diver.name(),
                            "Kampagnentest, höchste Druckstufe",
                            setup,
                            Replay.Options.standard()));
        }
    }

    /**
     * Jede Waffe einmal. Den Plasmawerfer feuert der Testspieler nie ab, weil er dessen
     * Nahkampfreichweite 0 für die Angriffsweite hält; in diesem Lauf bleibt der Abzug gedrückt.
     */
    private static void weapons(List<Scenario> runs) {
        for (Weapon weapon : Weapon.values()) {
            var diver = foreignDiver(weapon.ordinal());
            var setup = unlocked(WEAPON_SEED + weapon.ordinal(), diver, weapon, diver.module());
            Set<Extra> extras = weapon == Weapon.PLASMA ? EnumSet.of(Extra.TRIGGER) : Set.of();
            runs.add(
                    new Scenario(
                            "waffe-" + weapon.name(),
                            "Ausrüstungsmatrix, Waffe bei fremder Klasse, alles freigeschaltet",
                            () -> new GameRun(setup),
                            Replay.Options.standard(),
                            extras));
        }
    }

    private static void modules(List<Scenario> runs) {
        for (ActiveModule module : ActiveModule.values()) {
            var diver = foreignDiver(module.ordinal());
            runs.add(
                    new Scenario(
                            "modul-" + module.name(),
                            "Ausrüstungsmatrix, Modul bei fremder Klasse, alles freigeschaltet",
                            unlocked(MODULE_SEED + module.ordinal(), diver, diver.weapon(), module),
                            Replay.Options.standard()));
        }
    }

    /**
     * Die Klasse nach der, zu der eine Waffe oder ein Modul mit dieser Ordnungszahl von Haus aus
     * gehören könnte: So trägt keine Klasse in der Matrix ihre eigene Ausrüstung.
     */
    private static DiverClass foreignDiver(int ordinal) {
        var divers = DiverClass.values();
        return divers[(ordinal + 1) % divers.length];
    }

    /** Startbedingungen eines Profils, das alles freigeschaltet und alle Vorteile gekauft hat. */
    private static RunSetup unlocked(
            long seed, DiverClass diver, Weapon weapon, ActiveModule module) {
        return new RunSetup(
                seed,
                diver,
                weapon,
                module,
                false,
                0,
                EnumSet.allOf(Item.class),
                EnumSet.allOf(Weapon.class),
                FULL_BONUS_HEALTH,
                FULL_BONUS_KITS,
                FULL_START_SALVAGE);
    }

    private static Scenario explorer() {
        var diver = DiverClass.TITAN;
        var setup =
                new RunSetup(
                        EXPLORER_SEED,
                        diver,
                        diver.weapon(),
                        diver.module(),
                        true,
                        0,
                        EnumSet.allOf(Item.class),
                        EnumSet.allOf(Weapon.class),
                        0,
                        0,
                        0);
        return new Scenario(
                "entdecker", "Ausrüstungsmatrix, Entdeckermodus", setup, Replay.Options.standard());
    }

    private static Scenario career() {
        var diver = DiverClass.MECHANIC;
        var setup =
                unlocked(CAREER_SEED, diver, diver.weapon(), diver.module())
                        .withMeta(careerBonus());
        return new Scenario(
                "laufbahn",
                "Ausrüstungsmatrix, fest vorgegebene Verstärkungen der Laufbahn",
                setup,
                Replay.Options.standard());
    }

    /**
     * Verstärkungen einer weit fortgeschrittenen Laufbahn: jede Wirkung mit einem Wert ungleich dem
     * neutralen, jede Waffe mit einer anderen Meisterschaftsstufe.
     */
    private static MetaBonus careerBonus() {
        var mastery = new EnumMap<Weapon, Integer>(Weapon.class);
        for (Weapon weapon : Weapon.values()) mastery.put(weapon, weapon.ordinal() + 1);
        return new MetaBonus(
                1.12, // Faktor auf Werkzeugschaden
                1.08, // Faktor auf das Angriffstempo
                1.1, // Faktor auf den Wirkungsbereich
                1.15, // Faktor auf gesammelte Überladung
                1.2, // Faktor auf den Sammelradius
                .04, // zusätzliche kritische Trefferchance
                1, // zusätzliche Karten je Levelaufstieg
                20, // zusätzliche Integrität
                .92, // Faktor auf erlittenen Schaden
                1.05, // Faktor auf das Lauftempo
                15, // zusätzliche Energie
                .9, // Faktor auf Abklingzeiten
                1.1, // Faktor auf Modulschaden
                .2, // zusätzlicher kritischer Schaden
                .05, // zusätzliche Brandchance
                1, // zusätzliche Geschosse
                1, // zusätzliche Kreiselmesser
                1, // zusätzliche Reparatursets
                2, // Levelaufstiege zu Beginn
                1, // Werkstattstufe der Waffe zu Beginn
                1, // seltene Module zu Beginn
                1.25, // Faktor auf die Grösse der Schwärme
                mastery);
    }

    /**
     * Derselbe Weg wie in den Tests des Bestands: Verstärkungen in der Kurzform des Konstruktors
     * (Schaden, Angriffstempo, Wirkungsbereich, Überladung, Sammelradius, kritische Trefferchance,
     * Karten) und ein Startwert, der erst nachträglich gesetzt wird.
     */
    private static Scenario careerShortForm() {
        var diver = DiverClass.SPARK;
        var bonus = new MetaBonus(1.4, 1.2, 1.16, 1.36, 1.5, .08, 1);
        var setup =
                unlocked(0, diver, diver.weapon(), diver.module())
                        .withSeed(SHORT_FORM_SEED)
                        .withMeta(bonus);
        return new Scenario(
                "laufbahn-kurzform",
                "Ausrüstungsmatrix, Verstärkungen in der Kurzform, Startwert nachträglich gesetzt",
                setup,
                Replay.Options.standard());
    }

    private static void scripts(List<Scenario> runs) {
        for (DiverClass diver : DiverClass.values()) {
            var setup =
                    unlocked(SCRIPT_SEED + diver.ordinal(), diver, diver.weapon(), diver.module());
            runs.add(
                    new Scenario(
                            "drehbuch-" + diver.name(),
                            "Drehbuch, zu Fuss zum Ausgang, Handel der Druckkapelle, Fehlgriffe",
                            () -> new GameRun(setup),
                            Replay.Options.standard(),
                            EnumSet.of(Extra.ON_FOOT, Extra.BARGAIN, Extra.MISUSE)));
        }
    }

    private static Scenario cycles() {
        var options =
                Replay.Options.standard()
                        .withCycles(CYCLES)
                        .withBranching(Replay.always(CYCLE_BRANCH));
        return new Scenario(
                "zyklen",
                "Mehrzyklenlauf, drei Zyklen, immer der zweite Abzweig",
                RunSetup.standard(CYCLE_SEED, DiverClass.MECHANIC),
                options);
    }
}
