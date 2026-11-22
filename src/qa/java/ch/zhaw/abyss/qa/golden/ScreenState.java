package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.TreeSet;

/**
 * Klartext des Zustands, den die Bordsystem-Bildschirme verändern: Profil, laufender Tauchgang und
 * Buchführung des Anwendungsdienstes. Jeder Teil ist eine geordnete Abbildung von festen deutschen
 * Bezeichnungen auf Werte. Die Sollwerte halten nach jeder simulierten Eingabe nur die Werte fest,
 * die sich geändert haben ({@link #changes(Map, Map)}); so steht in der Zeile eines Kaufs genau,
 * was er gekostet und gebracht hat.
 *
 * <p>Mengen und Abbildungen erscheinen sortiert oder in der Reihenfolge ihrer Aufzählung, nie in
 * ihrer eigenen. Listen stehen in eckigen Klammern; bei Änderungen werden nur hinzugekommene
 * ({@code +}) und weggefallene ({@code -}) Einträge genannt.
 */
public final class ScreenState {
    /** Klartext für «trifft zu». */
    private static final String YES = "ja";

    /** Klartext für «trifft nicht zu». */
    private static final String NO = "nein";

    /** Klartext für «nichts vorhanden» und «nichts geändert». */
    public static final String NOTHING = "-";

    /** Beginn einer Liste im Klartext. */
    private static final String LIST_OPEN = "[";

    /** Ende einer Liste im Klartext. */
    private static final String LIST_CLOSE = "]";

    /** Trenner zwischen Listeneinträgen. */
    private static final String LIST_SEPARATOR = ",";

    private ScreenState() {}

    /**
     * @param profile Profil
     * @return Fortschritt, Freischaltungen, Aussehen, Vorbereitung, Einstellungen und Laufbahn
     */
    public static Map<String, String> profile(Profile profile) {
        var facets = new LinkedHashMap<String, String>();
        facets.put("kerne", Integer.toString(profile.cores()));
        facets.put("tauchgaenge", Integer.toString(profile.runs()));
        facets.put("siege", Integer.toString(profile.wins()));
        facets.put("weitester", profile.bestRoom() + "/" + profile.bestCycle());
        facets.put("abschuesse", Integer.toString(profile.totalKills()));
        facets.put("druckstufen", Integer.toString(profile.maxPressure()));
        facets.put("frei", list(new TreeSet<>(profile.unlocks())));
        facets.put("entdeckt", list(names(Item.values(), profile.discovered()::contains)));
        facets.put("erfolge", list(names(Achievement.values(), profile.achievements()::contains)));
        var look = profile.cosmetics();
        facets.put(
                "aussehen",
                look.suit() + "/" + look.helmet() + "/" + look.visor() + "/" + look.trim());
        var loadout = profile.loadout();
        facets.put(
                "auswahl",
                loadout.diver().name()
                        + "/"
                        + loadout.weapon().name()
                        + "/"
                        + loadout.module().name()
                        + "/"
                        + loadout.pressure()
                        + "/"
                        + yesNo(loadout.explorer()));
        facets.put("optionen", settings(profile.settings()));
        career(facets, profile);
        return facets;
    }

    private static void career(Map<String, String> facets, Profile profile) {
        var career = profile.career();
        facets.put("laufbahn", career.xp() + "/rang" + career.rank());
        facets.put("knoten", list(new TreeSet<>(career.nodes())));
        var classes = new ArrayList<String>();
        for (DiverClass diver : DiverClass.values())
            if (career.xp(diver) > 0) classes.add(diver.name() + ":" + career.xp(diver));
        facets.put("klassen", list(classes));
        var mastery = new ArrayList<String>();
        for (Weapon weapon : Weapon.values())
            if (career.weaponXp().getOrDefault(weapon, 0L) > 0)
                mastery.add(weapon.name() + ":" + career.weaponXp().get(weapon));
        facets.put("meisterschaft", list(mastery));
    }

    /**
     * @param settings Einstellungen
     * @return alle acht Werte in fester Reihenfolge, Gleitkommazahlen in der kürzesten eindeutigen
     *     Dezimalform
     */
    public static String settings(Settings settings) {
        var text = new StringJoiner(" ");
        text.add("laut=" + settings.masterVolume()).add("musik=" + settings.musicVolume());
        text.add("ruhig=" + yesNo(settings.reducedMotion()));
        text.add("vollbild=" + yesNo(settings.fullscreen()));
        text.add("entdecker=" + yesNo(settings.explorer()));
        text.add("wackeln=" + settings.screenShake());
        text.add("roehre=" + yesNo(settings.retroFilter()));
        text.add("zahlen=" + yesNo(settings.damageNumbers()));
        return text.toString().replace(' ', ';');
    }

    /**
     * @param run laufender Tauchgang oder {@code null}
     * @return Raum, Phase, Vorräte, Ausrüstung, Angebote und ein Hash des gesamten Zustands; leer
     *     ohne Tauchgang
     */
    public static Map<String, String> run(GameRun run) {
        var facets = new LinkedHashMap<String, String>();
        if (run == null) return facets;
        Player player = run.view().player();
        facets.put(
                "raum",
                StateDigest.roomText(run.view().room(), run.view().cycle()).replace(' ', ';'));
        facets.put("phase", run.view().phase().name());
        facets.put("schrott", Integer.toString(player.supplies().salvage()));
        facets.put(
                "sets",
                player.supplies().repairKits() + "/" + player.build().stats().maxRepairKits());
        facets.put("leben", player.health() + "/" + player.maxHealth());
        facets.put("energie", Double.toString(player.supplies().energy()));
        facets.put("stufe", Integer.toString(player.level()));
        facets.put("aufstiege", Integer.toString(run.view().pendingLevelUps()));
        facets.put("waffe", player.build().weapon().name() + ":" + player.build().weaponLevel());
        facets.put(
                "module",
                list(names(Item.values(), item -> player.build().stacks(item) > 0, player)));
        facets.put("angebote", list(offers(run.view().offers())));
        facets.put("stufenwahl", list(offers(run.view().levelOffers())));
        facets.put("handel", list(run.view().deals().stream().map(Enum::name).toList()));
        facets.put("handelGenommen", yesNo(run.view().dealTaken()));
        facets.put("repariert", yesNo(run.view().repaired()));
        facets.put("weg", list(run.view().route().stream().map(String::valueOf).toList()));
        var hash = new Hash64();
        StateDigest.state(hash, run);
        facets.put("zustand", hash.hex());
        return facets;
    }

    /**
     * @param service Anwendungsdienst
     * @return gespeicherter Raumeingang und Abrechnung des letzten Tauchgangs
     */
    public static Map<String, String> service(GameService service) {
        var facets = new LinkedHashMap<String, String>();
        facets.put("gesichert", service.saved().map(ScreenState::saved).orElse(NOTHING));
        facets.put("kernlohn", Integer.toString(service.lastCoreReward()));
        var report = service.lastCareer();
        facets.put(
                "bericht",
                report.xp()
                        + "/rang"
                        + report.rank()
                        + "+"
                        + report.rankUps()
                        + "/klasse"
                        + report.classRank()
                        + "+"
                        + report.classRankUps()
                        + "/"
                        + list(report.masteryUps().stream().map(Enum::name).toList()));
        return facets;
    }

    /** Zyklus, Raum und Hash eines gespeicherten Raumeingangs. */
    private static String saved(RunCheckpoint checkpoint) {
        var hash = new Hash64();
        StateDigest.checkpoint(hash, checkpoint);
        return "zyklus" + checkpoint.cycle() + "/raum" + checkpoint.depth() + "/" + hash.hex();
    }

    /**
     * Nennt, was sich zwischen zwei Ständen geändert hat. Verglichen werden die Bezeichnungen, die
     * in beiden Ständen vorkommen; ob ein ganzer Teil (etwa der Tauchgang) hinzukommt oder
     * wegfällt, zeigt der Aufrufer mit einer eigenen Bezeichnung an.
     *
     * @param before Stand vorher
     * @param after Stand nachher
     * @return geänderte Werte als {@code bezeichnung=wert}, durch Leerzeichen getrennt; Listen nur
     *     mit ihren Zu- und Abgängen; {@code -} ohne Änderung
     */
    public static String changes(Map<String, String> before, Map<String, String> after) {
        var text = new StringJoiner(" ");
        for (var entry : after.entrySet()) {
            String old = before.get(entry.getKey());
            String now = entry.getValue();
            if (old == null || old.equals(now)) continue;
            text.add(
                    entry.getKey()
                            + "="
                            + (isList(old) && isList(now) ? listChange(old, now) : now));
        }
        return text.length() == 0 ? NOTHING : text.toString();
    }

    /**
     * @param facets Stand
     * @return alle Werte als {@code bezeichnung=wert}, durch Leerzeichen getrennt
     */
    public static String text(Map<String, String> facets) {
        var text = new StringJoiner(" ");
        facets.forEach((key, value) -> text.add(key + "=" + value));
        return text.length() == 0 ? NOTHING : text.toString();
    }

    private static String listChange(String old, String now) {
        var before = entries(old);
        var after = entries(now);
        var text = new StringJoiner(LIST_SEPARATOR, LIST_OPEN, LIST_CLOSE);
        for (String entry : after) if (!before.contains(entry)) text.add("+" + entry);
        for (String entry : before) if (!after.contains(entry)) text.add("-" + entry);
        return text.toString();
    }

    private static boolean isList(String value) {
        return value.startsWith(LIST_OPEN) && value.endsWith(LIST_CLOSE);
    }

    private static List<String> entries(String list) {
        String inner = list.substring(LIST_OPEN.length(), list.length() - LIST_CLOSE.length());
        return inner.isEmpty() ? List.of() : Arrays.asList(inner.split(LIST_SEPARATOR));
    }

    private static String list(Iterable<String> entries) {
        var text = new StringJoiner(LIST_SEPARATOR, LIST_OPEN, LIST_CLOSE);
        for (String entry : entries) text.add(entry);
        return text.toString();
    }

    private static <E extends Enum<E>> List<String> names(
            E[] constants, java.util.function.Predicate<E> wanted) {
        var names = new ArrayList<String>();
        for (E constant : constants) if (wanted.test(constant)) names.add(constant.name());
        return names;
    }

    /** Module der Figur mit ihrer Stufe, in der Reihenfolge der Aufzählung. */
    private static List<String> names(
            Item[] constants, java.util.function.Predicate<Item> wanted, Player player) {
        var names = new ArrayList<String>();
        for (Item item : constants)
            if (wanted.test(item)) names.add(item.name() + ":" + player.build().stacks(item));
        return names;
    }

    private static List<String> offers(List<Offer> offers) {
        var texts = new ArrayList<String>();
        for (Offer offer : offers) {
            String subject =
                    offer.item() != null
                            ? offer.item().name()
                            : offer.weapon() != null ? offer.weapon().name() : NOTHING;
            texts.add(offer.type().name() + "/" + subject + "/" + offer.price());
        }
        return texts;
    }

    private static String yesNo(boolean value) {
        return value ? YES : NO;
    }
}
