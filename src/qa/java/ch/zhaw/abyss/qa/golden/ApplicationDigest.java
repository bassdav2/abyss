package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.MetaBonus;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.TreeSet;

/**
 * Die Leseklasse des Golden-Master-Harness für die Anwendungsschicht: Profil, Laufbahn,
 * Vorbereitung, Aussehen, Einstellungen und Laufbahn-Ergebnis. Sie benutzt ausschliesslich
 * öffentliche Abfragen und bildet daraus Hashes und Klartextzeilen.
 *
 * <p>Regeln dieser Klasse, wie in {@link StateDigest}:
 *
 * <ul>
 *   <li>Nie die Textform eines Records: Komponenten werden einzeln in fester Reihenfolge gelesen.
 *   <li>Mengen von Kennungen erscheinen alphabetisch sortiert, Mengen und Abbildungen über
 *       Aufzählungen in der Reihenfolge der Aufzählung. Die eigene Reihenfolge dieser Sammlungen
 *       wechselt von einem Start der JVM zum nächsten.
 *   <li>Aufzählungen gehen mit ihrer Ordnungszahl in Hashes ein; Konstantennamen stehen nur im
 *       lesbaren Teil von Klartextzeilen.
 *   <li>Bezeichnungen in Klartextzeilen sind feste deutsche Wörter dieser Klasse.
 * </ul>
 *
 * <p>Besonderheit der Laufbahn: Die Summe einer Wirkung über gekaufte Knoten hängt im letzten Bit
 * von der Reihenfolge der Knotenmenge ab, sobald mehr als zwei Knoten derselben Wirkung
 * zusammenkommen. Sollwerte dürfen deshalb nur Laufbahnstände mit höchstens zwei Knoten je Wirkung
 * enthalten; {@link #requireStableSums(Career)} und {@link #sumHazard(Career)} prüfen das.
 */
public final class ApplicationDigest {
    /**
     * Höchste Zahl gekaufter Knoten derselben Wirkung, bei der die Summe nicht von der Reihenfolge
     * der Knotenmenge abhängt.
     */
    public static final int STABLE_NODES_PER_PERK = 2;

    /** Klartext für «trifft zu». */
    private static final String YES = "ja";

    /** Klartext für «trifft nicht zu». */
    private static final String NO = "nein";

    /** Klartext für «nichts vorhanden». */
    private static final String NOTHING = "-";

    /** Vermerk anstelle von Summen der Laufbahn, die nicht bitgleich wären. */
    private static final String SUMS_WITHHELD = "nicht_aufgezeichnet";

    /** Trennzeichen zwischen den Einträgen einer Liste in einer Klartextzeile. */
    private static final String LIST_SEPARATOR = ",";

    private ApplicationDigest() {}

    // ---------------------------------------------------------------------------------------------
    // Hashes
    // ---------------------------------------------------------------------------------------------

    /**
     * Mischt ein ganzes Profil ein: Statistik, Freischaltungen, entdeckte Module, Logbuch,
     * Aussehen, Vorbereitung, Einstellungen und Laufbahn.
     *
     * @param hash Ziel
     * @param profile Profil
     */
    public static void profile(Hash64 hash, Profile profile) {
        hash.add(profile.runs()).add(profile.wins()).add(profile.bestRoom());
        hash.add(profile.bestCycle()).add(profile.totalKills()).add(profile.cores());
        hash.add(profile.maxPressure());
        var unlocks = new TreeSet<>(profile.unlocks());
        hash.add(unlocks.size());
        for (String id : unlocks) hash.add(id);
        for (Item item : Item.values()) hash.add(profile.discovered().contains(item));
        for (Achievement entry : Achievement.values())
            hash.add(profile.achievements().contains(entry));
        cosmetics(hash, profile.cosmetics());
        loadout(hash, profile.loadout());
        settings(hash, profile.settings());
        career(hash, profile.career());
    }

    /**
     * Mischt eine Laufbahn ein: Erfahrung, Erfahrung je Klasse und Waffe in der Reihenfolge der
     * Aufzählungen und die gekauften Knoten alphabetisch.
     *
     * @param hash Ziel
     * @param career Laufbahn
     */
    public static void career(Hash64 hash, Career career) {
        hash.add(career.xp());
        for (DiverClass diver : DiverClass.values()) hash.add(career.xp(diver));
        for (Weapon weapon : Weapon.values()) hash.add(career.weaponXp().getOrDefault(weapon, 0L));
        var nodes = new TreeSet<>(career.nodes());
        hash.add(nodes.size());
        for (String id : nodes) hash.add(id);
    }

    /**
     * Mischt ein Aussehen ein.
     *
     * @param hash Ziel
     * @param cosmetics Aussehen
     */
    public static void cosmetics(Hash64 hash, Cosmetics cosmetics) {
        hash.add(cosmetics.suit()).add(cosmetics.helmet());
        hash.add(cosmetics.visor()).add(cosmetics.trim());
    }

    /**
     * Mischt eine Vorbereitung ein.
     *
     * @param hash Ziel
     * @param loadout Vorbereitung
     */
    public static void loadout(Hash64 hash, Loadout loadout) {
        hash.ordinal(loadout.diver()).ordinal(loadout.weapon()).ordinal(loadout.module());
        hash.add(loadout.pressure()).add(loadout.explorer());
    }

    /**
     * Mischt Einstellungen ein.
     *
     * @param hash Ziel
     * @param settings Einstellungen
     */
    public static void settings(Hash64 hash, Settings settings) {
        hash.add(settings.masterVolume()).add(settings.musicVolume());
        hash.add(settings.reducedMotion()).add(settings.fullscreen()).add(settings.explorer());
        hash.add(settings.screenShake()).add(settings.retroFilter());
        hash.add(settings.damageNumbers());
    }

    // ---------------------------------------------------------------------------------------------
    // Klartext
    // ---------------------------------------------------------------------------------------------

    /**
     * Kanonische Klartextform der gespeicherten Werte eines Profils über mehrere Zeilen.
     *
     * @param profile Profil
     * @return Zeilen für Statistik, Freischaltungen, entdeckte Module, Logbuch, Aussehen,
     *     Vorbereitung, Einstellungen und Laufbahn
     */
    public static List<String> profileText(Profile profile) {
        var lines = new ArrayList<String>();
        lines.add("stand " + progressText(profile));
        lines.add("freischaltungen=" + joined(new TreeSet<>(profile.unlocks())));
        lines.add("entdeckt=" + names(profile.discovered()));
        lines.add("logbuch=" + names(profile.achievements()));
        lines.add("aussehen " + cosmeticsText(profile.cosmetics()));
        lines.add("vorbereitung " + loadoutText(profile.loadout()));
        lines.add("einstellungen " + settingsText(profile.settings()));
        lines.addAll(careerText(profile.career()));
        return lines;
    }

    /**
     * Zählwerte eines Profils in einer Zeile, etwa für die Verbuchung nach jedem Raum.
     *
     * @param profile Profil
     * @return Tauchgänge, Siege, Bestwerte, Abschüsse, Datenkerne und höchste Druckstufe
     */
    public static String progressText(Profile profile) {
        var text = new StringJoiner(" ");
        text.add("tauchgaenge=" + profile.runs()).add("siege=" + profile.wins());
        text.add("raum_max=" + profile.bestRoom()).add("zyklus_max=" + profile.bestCycle());
        text.add("abschuesse=" + profile.totalKills()).add("kerne=" + profile.cores());
        return text.add("druckstufe_max=" + profile.maxPressure()).toString();
    }

    /**
     * Kanonische Klartextform einer Laufbahn über mehrere Zeilen.
     *
     * @param career Laufbahn
     * @return Zeilen für Rang, Erfahrung und Rang je Klasse, Meisterschaft je Waffe und gekaufte
     *     Knoten
     */
    public static List<String> careerText(Career career) {
        var divers = new StringJoiner(LIST_SEPARATOR);
        for (DiverClass diver : DiverClass.values())
            divers.add(diver.name() + ":" + career.xp(diver) + "/" + career.rank(diver));
        var weapons = new StringJoiner(LIST_SEPARATOR);
        for (Weapon weapon : Weapon.values())
            weapons.add(
                    weapon.name()
                            + ":"
                            + career.weaponXp().getOrDefault(weapon, 0L)
                            + "/"
                            + career.mastery(weapon)
                            + "/"
                            + career.masteryProgress(weapon));
        return List.of(
                "laufbahn erfahrung="
                        + career.xp()
                        + " rang="
                        + career.rank()
                        + " anteil="
                        + Career.rankProgress(career.xp()),
                "klassen erfahrung/rang " + divers,
                "meisterschaft erfahrung/stufe/anteil " + weapons,
                "knoten=" + joined(new TreeSet<>(career.nodes())));
    }

    /**
     * Klartext dessen, was ein Profil für den nächsten Tauchgang bedeutet: Vorräte an Modulen,
     * aktiven Modulen und Waffen, Startvorteile, Zustand der Skill-Bäume und Verstärkungen je
     * Klasse.
     *
     * @param profile Profil; summiert seine Laufbahn eine Wirkung aus mehr als {@value
     *     #STABLE_NODES_PER_PERK} Knoten, steht statt der Verstärkungen ein Vermerk
     * @return Zeilen in fester Reihenfolge
     * @throws IllegalStateException beim Aufzeichnen mit einer solchen Laufbahn
     */
    public static List<String> derivedText(Profile profile) {
        var lines = new ArrayList<String>();
        lines.add("modulvorrat=" + names(profile.itemPool()));
        var modules = new ArrayList<ActiveModule>();
        for (ActiveModule module : ActiveModule.values())
            if (profile.owns(module)) modules.add(module);
        lines.add("aktive_module=" + names(modules));
        Optional<String> hazard = sumHazard(profile.career());
        for (DiverClass diver : DiverClass.values())
            lines.add(
                    "klasse "
                            + diver.name()
                            + " spielbar="
                            + yesNo(profile.owns(diver))
                            + " waffenvorrat="
                            + names(profile.weaponPool(diver))
                            + " verstaerkung "
                            + (hazard.isPresent() ? SUMS_WITHHELD : metaText(profile.meta(diver))));
        hazard.ifPresent(reason -> lines.add(SUMS_WITHHELD + ": " + reason));
        lines.add(
                "startvorteile leben="
                        + profile.bonusHealth()
                        + " sets="
                        + profile.bonusKits()
                        + " schrott="
                        + profile.startSalvage());
        lines.add("baeume offen/gekauft/punkte " + treesText(profile));
        return lines;
    }

    private static String treesText(Profile profile) {
        var trees = new StringJoiner(LIST_SEPARATOR);
        for (SkillTree tree : SkillTree.values())
            trees.add(
                    tree.name()
                            + ":"
                            + yesNo(tree.open(profile))
                            + "/"
                            + profile.career().owned(tree)
                            + "/"
                            + profile.career().points(tree));
        return trees.toString();
    }

    /**
     * @param cosmetics Aussehen
     * @return die vier Indizes in fester Reihenfolge
     */
    public static String cosmeticsText(Cosmetics cosmetics) {
        return "anzug="
                + cosmetics.suit()
                + " helm="
                + cosmetics.helmet()
                + " visier="
                + cosmetics.visor()
                + " metall="
                + cosmetics.trim();
    }

    /**
     * @param loadout Vorbereitung
     * @return Klasse, Waffe, Modul, Druckstufe und Entdeckermodus
     */
    public static String loadoutText(Loadout loadout) {
        return "klasse="
                + loadout.diver().name()
                + " waffe="
                + loadout.weapon().name()
                + " modul="
                + loadout.module().name()
                + " druckstufe="
                + loadout.pressure()
                + " entdecker="
                + yesNo(loadout.explorer());
    }

    /**
     * @param settings Einstellungen
     * @return alle acht Werte in fester Reihenfolge
     */
    public static String settingsText(Settings settings) {
        var text = new StringJoiner(" ");
        text.add("lautstaerke=" + settings.masterVolume()).add("musik=" + settings.musicVolume());
        text.add("ruhig=" + yesNo(settings.reducedMotion()));
        text.add("vollbild=" + yesNo(settings.fullscreen()));
        text.add("entdecker=" + yesNo(settings.explorer()));
        text.add("wackeln=" + settings.screenShake());
        text.add("roehrenfilter=" + yesNo(settings.retroFilter()));
        return text.add("schadenszahlen=" + yesNo(settings.damageNumbers())).toString();
    }

    /**
     * @param report Laufbahn-Ergebnis eines Tauchgangs
     * @return Erfahrung, Ränge und neue Meisterschaften in der gemeldeten Reihenfolge
     */
    public static String reportText(GameService.CareerReport report) {
        var text = new StringJoiner(" ");
        text.add("erfahrung=" + report.xp()).add("rang=" + report.rank());
        text.add("rangaufstiege=" + report.rankUps()).add("klassenrang=" + report.classRank());
        text.add("klassenaufstiege=" + report.classRankUps());
        var weapons = new StringJoiner(LIST_SEPARATOR);
        for (Weapon weapon : report.masteryUps()) weapons.add(weapon.name());
        return text.add("neue_meisterschaft=" + orNothing(weapons.toString())).toString();
    }

    /**
     * Klartext der Verstärkungen eines Tauchgangs: der Hash über alle Werte und dahinter nur die
     * Werte, die von «keine Verstärkung» abweichen.
     *
     * @param meta Verstärkungen
     * @return eine Zeile ohne Zeilenumbruch
     */
    public static String metaText(MetaBonus meta) {
        var hash = new Hash64();
        StateDigest.meta(hash, meta);
        var text = new StringJoiner(" ");
        text.add("hash=" + hash.hex());
        MetaBonus none = MetaBonus.NONE;
        differing(text, "schaden", meta.damage(), none.damage());
        differing(text, "angriffstempo", meta.attackSpeed(), none.attackSpeed());
        differing(text, "flaeche", meta.area(), none.area());
        differing(text, "ueberladung", meta.xpGain(), none.xpGain());
        differing(text, "sammelradius", meta.pickup(), none.pickup());
        differing(text, "krit", meta.crit(), none.crit());
        differing(text, "karten", meta.choices(), none.choices());
        differing(text, "leben", meta.health(), none.health());
        differing(text, "erlittener_schaden", meta.armor(), none.armor());
        differing(text, "lauftempo", meta.move(), none.move());
        differing(text, "energie", meta.energy(), none.energy());
        differing(text, "abklingzeit", meta.cooldown(), none.cooldown());
        differing(text, "modulschaden", meta.abilityDamage(), none.abilityDamage());
        differing(text, "kritschaden", meta.critDamage(), none.critDamage());
        differing(text, "brand", meta.burn(), none.burn());
        differing(text, "geschosse", meta.projectiles(), none.projectiles());
        differing(text, "kreiselmesser", meta.orbitals(), none.orbitals());
        differing(text, "sets", meta.kits(), none.kits());
        differing(text, "startstufen", meta.startLevel(), none.startLevel());
        differing(text, "waffenstufe", meta.startWeaponLevel(), none.startWeaponLevel());
        differing(text, "seltene_module", meta.startRare(), none.startRare());
        differing(text, "schwarm", meta.hordes(), none.hordes());
        for (Weapon weapon : Weapon.values())
            differing(text, "meister_" + weapon.name(), meta.mastery(weapon), none.mastery(weapon));
        return text.toString();
    }

    private static void differing(StringJoiner text, String label, double value, double neutral) {
        if (Double.doubleToRawLongBits(value) != Double.doubleToRawLongBits(neutral))
            text.add(label + "=" + value);
    }

    private static void differing(StringJoiner text, String label, int value, int neutral) {
        if (value != neutral) text.add(label + "=" + value);
    }

    /**
     * Namen von Aufzählungskonstanten in der Reihenfolge ihrer Aufzählung, unabhängig von der
     * Reihenfolge der Sammlung.
     *
     * @param values Konstanten einer Aufzählung
     * @return Namen mit Komma getrennt oder {@code -} für eine leere Sammlung
     */
    public static String names(Collection<? extends Enum<?>> values) {
        var sorted = new ArrayList<Enum<?>>(values);
        sorted.sort(Comparator.comparingInt(Enum::ordinal));
        var text = new StringJoiner(LIST_SEPARATOR);
        for (Enum<?> value : sorted) text.add(value.name());
        return orNothing(text.toString());
    }

    /**
     * @param values Texte in der gewünschten Reihenfolge
     * @return Texte mit Komma getrennt oder {@code -} für eine leere Sammlung
     */
    public static String joined(Collection<String> values) {
        return orNothing(String.join(LIST_SEPARATOR, values));
    }

    /**
     * @param value Wahrheitswert
     * @return {@code ja} oder {@code nein}
     */
    public static String yesNo(boolean value) {
        return value ? YES : NO;
    }

    // ---------------------------------------------------------------------------------------------
    // Schutz vor der Laufbahn-Falle
    // ---------------------------------------------------------------------------------------------

    /**
     * Sucht eine Wirkung, deren Summe aus mehr als {@value #STABLE_NODES_PER_PERK} gekauften Knoten
     * entstünde. Gezählt wird wie in der Laufbahn: Knoten der Kontobäume wirken immer, Knoten eines
     * Klassenbaums nur für dessen Klasse.
     *
     * @param career Laufbahn
     * @return Beschreibung der ersten solchen Wirkung oder leer, wenn alle Summen stabil sind
     */
    public static Optional<String> unstableSum(Career career) {
        for (SkillTree.Perk perk : SkillTree.Perk.values()) {
            int account = 0;
            int largestClass = 0;
            for (SkillTree tree : SkillTree.values()) {
                int owned = owned(career, tree, perk);
                if (tree.classTree()) largestClass = Math.max(largestClass, owned);
                else account += owned;
            }
            if (account + largestClass > STABLE_NODES_PER_PERK)
                return Optional.of(
                        "Laufbahnstand summiert die Wirkung "
                                + perk.name()
                                + " aus mehr als "
                                + STABLE_NODES_PER_PERK
                                + " Knoten; die Summe wäre zwischen zwei Starts nicht bitgleich");
        }
        return Optional.empty();
    }

    /**
     * Stellt sicher, dass keine Summe einer Wirkung aus mehr als {@value #STABLE_NODES_PER_PERK}
     * gekauften Knoten entsteht. Für Laufbahnstände, die der Harness selbst baut.
     *
     * @param career Laufbahn, deren Summen in einen Sollwert eingehen sollen
     * @throws IllegalStateException wenn eine Wirkung aus mehr Knoten summiert würde
     */
    public static void requireStableSums(Career career) {
        unstableSum(career)
                .ifPresent(
                        hazard -> {
                            throw new IllegalStateException(hazard);
                        });
    }

    /**
     * Prüft einen Laufbahnstand, den nicht der Harness, sondern der Controller hergestellt hat,
     * etwa durch Käufe. Beim Aufzeichnen ist ein instabiler Stand ein Fehler: Er darf nie in einen
     * Sollwert gelangen. Beim Vergleichen liefert die Methode die Beschreibung; der Aufrufer
     * schreibt dann einen Vermerk statt der Summen, und der Vergleich zeigt die erste abweichende
     * Zeile davor, an der die Käufe anders ausgegangen sind.
     *
     * @param career Laufbahn
     * @return Beschreibung der instabilen Summe oder leer
     * @throws IllegalStateException beim Aufzeichnen mit instabiler Summe
     */
    public static Optional<String> sumHazard(Career career) {
        Optional<String> hazard = unstableSum(career);
        if (hazard.isPresent() && Boolean.getBoolean(GoldenFile.RECORD_PROPERTY))
            throw new IllegalStateException(hazard.get());
        return hazard;
    }

    private static int owned(Career career, SkillTree tree, SkillTree.Perk perk) {
        int count = 0;
        for (SkillTree.SkillNode node : tree.nodes())
            if (node.perk() == perk && career.nodes().contains(node.id())) count++;
        return count;
    }

    private static String orNothing(String text) {
        return text == null || text.isEmpty() ? NOTHING : text;
    }
}
