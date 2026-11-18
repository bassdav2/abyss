package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Weapon;

import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Bauplan eines Profils für konstruierte Ausgangslagen. Die Anwendungsschicht ändert Profile nur
 * über ihren Controller; ein Golden-Lauf, der mit einem fortgeschrittenen Profil beginnen soll,
 * baut es deshalb über den öffentlichen Konstruktor, so wie es der Speicher beim Laden tut.
 *
 * <p>Ohne weitere Angaben entsteht das leere Profil des ersten Starts.
 */
public final class ApplicationProfileSketch {
    private int wins;
    private int totalKills;
    private int cores;
    private int maxPressure;
    private final Set<String> unlocks = new HashSet<>();
    private final Set<Item> discovered = EnumSet.noneOf(Item.class);
    private final Set<Achievement> achievements = EnumSet.noneOf(Achievement.class);
    private long careerXp;
    private final Map<DiverClass, Long> diverXp = new EnumMap<>(DiverClass.class);
    private final Map<Weapon, Long> weaponXp = new EnumMap<>(Weapon.class);
    private final Set<String> nodes = new HashSet<>();

    private ApplicationProfileSketch() {}

    /**
     * @return Bauplan des leeren Profils
     */
    public static ApplicationProfileSketch fresh() {
        return new ApplicationProfileSketch();
    }

    /**
     * @param value eroberte Brücken
     * @return dieser Bauplan
     */
    public ApplicationProfileSketch wins(int value) {
        wins = value;
        return this;
    }

    /**
     * @param value Abschüsse insgesamt
     * @return dieser Bauplan
     */
    public ApplicationProfileSketch kills(int value) {
        totalKills = value;
        return this;
    }

    /**
     * @param value verfügbare Datenkerne
     * @return dieser Bauplan
     */
    public ApplicationProfileSketch cores(int value) {
        cores = value;
        return this;
    }

    /**
     * @param value höchste wählbare Druckstufe
     * @return dieser Bauplan
     */
    public ApplicationProfileSketch maxPressure(int value) {
        maxPressure = value;
        return this;
    }

    /**
     * @param ids Kennungen gekaufter Freischaltungen
     * @return dieser Bauplan
     */
    public ApplicationProfileSketch unlocks(String... ids) {
        unlocks.addAll(List.of(ids));
        return this;
    }

    /**
     * @param items bereits entdeckte Module
     * @return dieser Bauplan
     */
    public ApplicationProfileSketch discovered(Collection<Item> items) {
        discovered.addAll(items);
        return this;
    }

    /**
     * @param entries bereits erreichte Logbuch-Einträge
     * @return dieser Bauplan
     */
    public ApplicationProfileSketch achievements(Achievement... entries) {
        achievements.addAll(List.of(entries));
        return this;
    }

    /**
     * @param value Laufbahnerfahrung
     * @return dieser Bauplan
     */
    public ApplicationProfileSketch careerXp(long value) {
        careerXp = value;
        return this;
    }

    /**
     * @param diver Klasse
     * @param value Erfahrung dieser Klasse
     * @return dieser Bauplan
     */
    public ApplicationProfileSketch classXp(DiverClass diver, long value) {
        diverXp.put(diver, value);
        return this;
    }

    /**
     * @param weapon Waffe
     * @param value Meisterschaftserfahrung dieser Waffe
     * @return dieser Bauplan
     */
    public ApplicationProfileSketch weaponXp(Weapon weapon, long value) {
        weaponXp.put(weapon, value);
        return this;
    }

    /**
     * @param ids Kennungen gekaufter Knoten der Skill-Bäume
     * @return dieser Bauplan
     */
    public ApplicationProfileSketch nodes(String... ids) {
        nodes.addAll(List.of(ids));
        return this;
    }

    /**
     * @return Profil nach diesem Bauplan; alles Übrige wie beim ersten Start
     */
    public Profile build() {
        Profile fresh = Profile.fresh();
        return new Profile(
                fresh.runs(),
                wins,
                fresh.bestRoom(),
                fresh.bestCycle(),
                totalKills,
                cores,
                maxPressure,
                unlocks,
                discovered,
                achievements,
                Cosmetics.DEFAULT,
                Loadout.DEFAULT,
                Settings.DEFAULT,
                new Career(careerXp, diverXp, weaponXp, nodes));
    }
}
