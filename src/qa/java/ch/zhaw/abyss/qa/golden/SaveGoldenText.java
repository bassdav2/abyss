package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.Weapon;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * Kanonische Klartextformen für die Spielstand-Sollwerte: das Profil in festen Gruppen, die
 * Raum-Sicherung mit Prüfwert, Fehler beim Laden und der Unterschied zu einer Grundlage. Die
 * Bezeichnungen sind feste deutsche Wörter dieser Klasse; Mengen stehen sortiert, Abbildungen in
 * der Reihenfolge der Aufzählung. Namen von Aufzählungskonstanten stehen im Klartext, weil genau
 * diese Namen in den Spielstand-Dateien stehen.
 *
 * <p>Diese Klasse ist die einzige des Harness, die die Komponenten von Profil, Laufbahn, Aussehen,
 * Vorbereitung und Einstellungen liest. Die Raum-Sicherung liest {@link StateDigest}.
 */
final class SaveGoldenText {
    /** Trenner zwischen Kontext und Inhalt sowie zwischen Gruppen einer Zeile. */
    static final String SEPARATOR = " | ";

    /** Klartext für «nichts vorhanden». */
    static final String NOTHING = "-";

    /** Klartext für «kein Unterschied zur Grundlage». */
    static final String UNCHANGED = "unverändert";

    /** Klartext für «trifft zu». */
    private static final String YES = "ja";

    /** Klartext für «trifft nicht zu». */
    private static final String NO = "nein";

    /** Trenner zwischen den Angaben einer Raum-Sicherung im Klartext von {@link StateDigest}. */
    private static final String TOKEN_SEPARATOR = " ";

    /**
     * Wurzelpaket des Projekts. Meldungen von Ausnahmen gehen nur in Sollwerte ein, wenn das
     * Projekt sie geworfen hat; Meldungen der Laufzeitbibliothek können je JDK anders lauten und
     * enthalten bei fehlenden Konstanten den vollen Klassennamen.
     */
    private static final String PROJECT_PACKAGE = "ch.zhaw.abyss.";

    private SaveGoldenText() {}

    // ---------------------------------------------------------------------------------------------
    // Profil
    // ---------------------------------------------------------------------------------------------

    /**
     * Kanonische Klartextform eines Profils in acht Gruppen fester Reihenfolge: Statistik,
     * Freischaltungen, entdeckte Module, Erfolge, Aussehen, Vorbereitung, Einstellungen, Laufbahn.
     *
     * @param profile Profil
     * @return eine Zeile je Gruppe
     */
    static List<String> profile(Profile profile) {
        return List.of(
                statistics(profile),
                "freischaltungen=" + sorted(profile.unlocks()),
                "entdeckt=" + discovered(profile),
                "erfolge=" + achievements(profile),
                cosmetics(profile.cosmetics()),
                loadout(profile.loadout()),
                settings(profile.settings()),
                career(profile.career()));
    }

    /**
     * @param profile Profil
     * @return alle Gruppen in einer Zeile
     */
    static String profileLine(Profile profile) {
        return String.join(SEPARATOR, profile(profile));
    }

    private static String statistics(Profile profile) {
        var text = new StringJoiner(" ");
        text.add("statistik").add("tauchgaenge=" + profile.runs()).add("siege=" + profile.wins());
        text.add("bester-raum=" + profile.bestRoom()).add("bester-zyklus=" + profile.bestCycle());
        text.add("abschuesse=" + profile.totalKills()).add("kerne=" + profile.cores());
        return text.add("hoechste-druckstufe=" + profile.maxPressure()).toString();
    }

    private static String discovered(Profile profile) {
        var names = new StringJoiner(",");
        for (Item item : Item.values())
            if (profile.discovered().contains(item)) names.add(item.name());
        return orNothing(names.toString());
    }

    private static String achievements(Profile profile) {
        var names = new StringJoiner(",");
        for (Achievement achievement : Achievement.values())
            if (profile.achievements().contains(achievement)) names.add(achievement.name());
        return orNothing(names.toString());
    }

    private static String cosmetics(Cosmetics cosmetics) {
        return "aussehen anzug="
                + cosmetics.suit()
                + " helm="
                + cosmetics.helmet()
                + " visier="
                + cosmetics.visor()
                + " metall="
                + cosmetics.trim();
    }

    private static String loadout(Loadout loadout) {
        var text = new StringJoiner(" ");
        text.add("vorbereitung").add("klasse=" + loadout.diver().name());
        text.add("waffe=" + loadout.weapon().name()).add("modul=" + loadout.module().name());
        text.add("druckstufe=" + loadout.pressure());
        return text.add("entdecker=" + yesNo(loadout.explorer())).toString();
    }

    private static String settings(Settings settings) {
        var text = new StringJoiner(" ");
        text.add("einstellungen").add("lautstaerke=" + settings.masterVolume());
        text.add("musik=" + settings.musicVolume()).add("ruhig=" + yesNo(settings.reducedMotion()));
        text.add("vollbild=" + yesNo(settings.fullscreen()));
        text.add("entdecker=" + yesNo(settings.explorer()));
        text.add("wackeln=" + settings.screenShake());
        text.add("roehrenfilter=" + yesNo(settings.retroFilter()));
        return text.add("schadenszahlen=" + yesNo(settings.damageNumbers())).toString();
    }

    private static String career(Career career) {
        var divers = new StringJoiner(",");
        for (DiverClass diver : DiverClass.values())
            if (career.xp(diver) != 0) divers.add(diver.name() + ":" + career.xp(diver));
        var weapons = new StringJoiner(",");
        for (Weapon weapon : Weapon.values()) {
            long xp = career.weaponXp().getOrDefault(weapon, 0L);
            if (xp != 0) weapons.add(weapon.name() + ":" + xp);
        }
        var text = new StringJoiner(" ");
        text.add("laufbahn").add("erfahrung=" + career.xp());
        text.add("klassen=" + orNothing(divers.toString()));
        text.add("waffen=" + orNothing(weapons.toString()));
        return text.add("knoten=" + sorted(career.nodes())).toString();
    }

    /**
     * Was ein Tauchgang am Profil ändert: Statistik, Erfolge und Laufbahn.
     *
     * @param profile Profil
     * @return die drei Gruppen in einer Zeile
     */
    static String progress(Profile profile) {
        return statistics(profile)
                + SEPARATOR
                + "erfolge="
                + achievements(profile)
                + SEPARATOR
                + career(profile.career());
    }

    /**
     * Was das Profil einem neuen oder fortgesetzten Tauchgang mitgibt: Zusatzleben, Reparatursets,
     * Startschrott, die Module im Bergungspool und je Klasse die Waffen der Waffenkisten.
     *
     * @param profile Profil
     * @return eine Zeile
     */
    static String supplies(Profile profile) {
        var text = new StringJoiner(" ");
        text.add("vorrat").add("zusatzleben=" + profile.bonusHealth());
        text.add("zusatzsets=" + profile.bonusKits());
        text.add("startschrott=" + profile.startSalvage());
        var items = new StringJoiner(",");
        for (Item item : Item.values())
            if (profile.itemPool().contains(item)) items.add(item.name());
        text.add("module=" + orNothing(items.toString()));
        for (DiverClass diver : DiverClass.values()) {
            var weapons = new StringJoiner(",");
            for (Weapon weapon : Weapon.values())
                if (profile.weaponPool(diver).contains(weapon)) weapons.add(weapon.name());
            text.add("waffen-" + diver.name() + "=" + orNothing(weapons.toString()));
        }
        return text.toString();
    }

    /**
     * Die dauerhaften Verstärkungen aus der Laufbahn, je Klasse ein Hash. Nur für Laufbahnen mit
     * höchstens zwei Knoten je Wirkung aufrufen: Die Summe über mehr Knoten hängt von der
     * Reihenfolge einer Menge ab und kann zwischen zwei Programmstarts im letzten Bit kippen.
     *
     * @param profile Profil
     * @return eine Zeile
     */
    static String bonuses(Profile profile) {
        var text = new StringJoiner(" ");
        text.add("verstaerkung");
        for (DiverClass diver : DiverClass.values()) {
            var hash = new Hash64();
            StateDigest.meta(hash, profile.meta(diver));
            text.add(diver.name() + "=" + hash.hex());
        }
        return text.toString();
    }

    // ---------------------------------------------------------------------------------------------
    // Raum-Sicherung
    // ---------------------------------------------------------------------------------------------

    /**
     * Klartext einer Raum-Sicherung mit Prüfwert. Der Prüfwert erfasst auch, was der Klartext nicht
     * zeigt, etwa Module mit negativer Stufe.
     *
     * @param checkpoint Raum-Sicherung
     * @return eine Zeile
     */
    static String checkpoint(RunCheckpoint checkpoint) {
        return StateDigest.checkpointText(checkpoint) + SEPARATOR + checksum(checkpoint);
    }

    /**
     * @param checkpoint Raum-Sicherung
     * @return Prüfwert über alle Angaben der Raum-Sicherung
     */
    static String checksum(RunCheckpoint checkpoint) {
        var hash = new Hash64();
        StateDigest.checkpoint(hash, checkpoint);
        return "pruefwert=" + hash.hex();
    }

    /**
     * Unterschied zweier Raum-Sicherungen im Klartext.
     *
     * @param base Grundlage
     * @param actual zu beschreibende Raum-Sicherung
     * @return die Angaben, die von der Grundlage abweichen, und der Prüfwert
     */
    static String checkpointDifference(RunCheckpoint base, RunCheckpoint actual) {
        var baseTokens = List.of(StateDigest.checkpointText(base).split(TOKEN_SEPARATOR));
        var tokens = List.of(StateDigest.checkpointText(actual).split(TOKEN_SEPARATOR));
        return difference(baseTokens, tokens, TOKEN_SEPARATOR) + SEPARATOR + checksum(actual);
    }

    // ---------------------------------------------------------------------------------------------
    // Unterschiede, Fehler, Prüfwerte
    // ---------------------------------------------------------------------------------------------

    /**
     * Beschreibt, worin sich eine Liste von Angaben von einer Grundlage unterscheidet.
     *
     * @param base Angaben der Grundlage
     * @param actual zu beschreibende Angaben in derselben Reihenfolge
     * @param separator Trenner zwischen den abweichenden Angaben
     * @return die abweichenden Angaben oder {@link #UNCHANGED}
     */
    static String difference(List<String> base, List<String> actual, String separator) {
        var changed = new ArrayList<String>();
        for (int index = 0; index < actual.size(); index++)
            if (index >= base.size() || !base.get(index).equals(actual.get(index)))
                changed.add(actual.get(index));
        if (changed.isEmpty() && base.size() == actual.size()) return UNCHANGED;
        return String.join(separator, changed);
    }

    /**
     * Beschreibt einen Fehler beim Laden. Fehler, die das Dateiformat vorsieht, heissen «nicht
     * lesbar»; alles andere ist eine Ausnahme, die der Ladevorgang nicht abfängt. Meldungen stehen
     * nur dabei, wenn das Projekt sie geworfen hat.
     *
     * @param error Ausnahme aus dem Ladevorgang
     * @return eine Zeile ohne Zeilenumbruch
     */
    static String failure(Throwable error) {
        var text = new StringJoiner(" ");
        text.add(error instanceof IOException ? "nicht lesbar:" : "nicht abgefangen:");
        text.add("art=" + error.getClass().getSimpleName());
        if (thrownByProject(error)) text.add("meldung=" + quoted(error.getMessage()));
        Throwable cause = error.getCause();
        if (cause == null) return text.toString();
        text.add("ursache=" + cause.getClass().getSimpleName());
        if (thrownByProject(cause)) text.add("ursachenmeldung=" + quoted(cause.getMessage()));
        return text.toString();
    }

    /**
     * Nur Ausnahmen, die das Projekt ausdrücklich wirft, tragen eine Meldung des Projekts: Es sind
     * genau die beiden Arten unten, geworfen aus einer Klasse des Projekts. Alle anderen Meldungen
     * erzeugt die Laufzeitbibliothek oder die JVM.
     */
    private static boolean thrownByProject(Throwable error) {
        var type = error.getClass();
        if (type != IOException.class && type != IllegalArgumentException.class) return false;
        var trace = error.getStackTrace();
        return error.getMessage() != null
                && trace.length > 0
                && trace[0].getClassName().startsWith(PROJECT_PACKAGE);
    }

    /**
     * @param lines Zeilen, etwa die Einträge einer geschriebenen Datei
     * @return Hash über alle Zeilen in ihrer Reihenfolge
     */
    static String hash(List<String> lines) {
        var hash = new Hash64();
        for (String line : lines) hash.add(line);
        return hash.add(lines.size()).hex();
    }

    /**
     * @param text Meldung oder {@code null}
     * @return Meldung in Anführungszeichen oder {@link #NOTHING}
     */
    static String quoted(String text) {
        return text == null || text.isEmpty() ? NOTHING : "\"" + text + "\"";
    }

    /**
     * @param value Wahrheitswert
     * @return {@code ja} oder {@code nein}
     */
    static String yesNo(boolean value) {
        return value ? YES : NO;
    }

    /**
     * @param text Text oder leerer Text
     * @return der Text oder {@link #NOTHING}
     */
    static String orNothing(String text) {
        return text.isEmpty() ? NOTHING : text;
    }

    private static String sorted(Iterable<String> values) {
        var list = new ArrayList<String>();
        values.forEach(list::add);
        list.sort(null);
        return orNothing(String.join(",", list));
    }
}
