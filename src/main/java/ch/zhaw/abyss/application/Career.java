package ch.zhaw.abyss.application;

import ch.zhaw.abyss.application.SkillTree.Perk;
import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.MetaBonus;
import ch.zhaw.abyss.domain.Weapon;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Unveränderlicher Stand der Talente: Erfahrung des Kontos und je Klasse, Waffenmeisterschaft und
 * gekaufte Knoten der Skill-Bäume. Jeder Rang bringt einen Punkt; Kontobäume teilen sich die Punkte
 * des Kontorangs, Klassenbäume nutzen den Rang ihrer Klasse.
 *
 * <p>Nicht zuständig für die Rangkurve ({@link RankCurve}) und die Schwellen der Meisterschaft
 * ({@link WeaponMastery}).
 *
 * <p>Muster: Information Expert (Stand der Talente), Mitspieler {@link RankCurve}, {@link
 * WeaponMastery}, {@link SkillTree}.
 *
 * @param xp Erfahrung des Kontos
 * @param diverXp Erfahrung je Klasse
 * @param weaponXp Meisterschaftserfahrung je Waffe
 * @param nodes gekaufte Knoten
 */
public record Career(
        long xp, Map<DiverClass, Long> diverXp, Map<Weapon, Long> weaponXp, Set<String> nodes) {
    /** Leerer Stand der Talente. */
    public static final Career NEW = new Career(0, Map.of(), Map.of(), Set.of());

    /** Kleinster Faktor auf erlittenen Schaden, den Knoten der Panzerung erreichen: {@value}. */
    private static final double MIN_DAMAGE_TAKEN_FACTOR = .3;

    /** Kleinster Faktor auf Abklingzeiten, den Knoten der Abklingzeit erreichen: {@value}. */
    private static final double MIN_COOLDOWN_FACTOR = .3;

    /**
     * Prüft und kopiert die Werte; Nullwerte und unbekannte Knoten werden verworfen.
     *
     * @throws IllegalArgumentException wenn die Erfahrung des Kontos negativ ist
     */
    public Career {
        if (xp < 0) throw new IllegalArgumentException("Ungültige Talentdaten");
        var divers = new EnumMap<DiverClass, Long>(DiverClass.class);
        if (diverXp != null)
            diverXp.forEach(
                    (diver, value) -> {
                        if (value > 0) divers.put(diver, value);
                    });
        var weapons = new EnumMap<Weapon, Long>(Weapon.class);
        if (weaponXp != null)
            weaponXp.forEach(
                    (weapon, value) -> {
                        if (value > 0) weapons.put(weapon, value);
                    });
        diverXp = Map.copyOf(divers);
        weaponXp = Map.copyOf(weapons);
        var known = new HashSet<String>();
        if (nodes != null)
            for (String id : nodes) if (SkillNode.find(id).isPresent()) known.add(id);
        nodes = Set.copyOf(known);
    }

    /**
     * Nennt die Erfahrung, die der nächste Aufstieg ab einem Rang braucht. Einstieg für die Tests
     * ({@code CareerTest}, {@code ProgressionGolden}, {@code TablesCareer}).
     *
     * @param rank aktueller Rang
     * @return Erfahrung vom Rang zum nächsten Rang
     */
    public static long xpForRank(int rank) {
        return RankCurve.xpForRank(rank);
    }

    /**
     * Rechnet gesammelte Erfahrung in den erreichten Rang um; siehe {@link RankCurve}.
     *
     * @param xp gesammelte Erfahrung
     * @return erreichter Rang
     */
    public static int rankFor(long xp) {
        return RankCurve.rankFor(xp);
    }

    /**
     * Rechnet gesammelte Erfahrung in den Fortschritt zum nächsten Rang um, etwa für den
     * Rangbalken.
     *
     * @param xp gesammelte Erfahrung
     * @return Anteil 0 bis 1 auf dem Weg zum nächsten Rang
     */
    public static double rankProgress(long xp) {
        return RankCurve.rankProgress(xp);
    }

    /** Rang des Kontos. */
    public int rank() {
        return rankFor(xp);
    }

    /** Rang einer Klasse. */
    public int rank(DiverClass diver) {
        return rankFor(diverXp.getOrDefault(diver, 0L));
    }

    /**
     * Liefert die Erfahrung einer Klasse.
     *
     * @param diver Klasse
     * @return Erfahrung der Klasse, 0 ohne Eintrag
     */
    public long xp(DiverClass diver) {
        return diverXp.getOrDefault(diver, 0L);
    }

    /**
     * Liefert die Meisterschaftsstufe einer Waffe; die Schwellen kennt {@link WeaponMastery}.
     *
     * @param weapon Waffe
     * @return Meisterschaftsstufe 0 bis 10
     */
    public int mastery(Weapon weapon) {
        long value = weaponXp.getOrDefault(weapon, 0L);
        return WeaponMastery.levelFor(value);
    }

    /**
     * Liefert den Fortschritt einer Waffe zur nächsten Meisterschaftsstufe.
     *
     * @param weapon Waffe
     * @return Anteil 0 bis 1 zur nächsten Meisterschaftsstufe, 1 auf der Höchststufe
     */
    public double masteryProgress(Weapon weapon) {
        long value = weaponXp.getOrDefault(weapon, 0L);
        return WeaponMastery.progress(value);
    }

    /**
     * Zählt die gekauften Knoten eines Baums.
     *
     * @param tree Baum
     * @return Anzahl gekaufter Knoten dieses Baums
     */
    public int owned(SkillTree tree) {
        int count = 0;
        for (String id : nodes)
            if (SkillNode.find(id).map(node -> node.tree() == tree).orElse(false)) count++;
        return count;
    }

    /** Ausgegebene Punkte des Kontos, zu dem der Baum gehört (alle Kontobäume oder er allein). */
    private int spent(SkillTree tree) {
        int sum = 0;
        for (String id : nodes) {
            var node = SkillNode.find(id).orElseThrow();
            boolean same = tree.classTree() ? node.tree() == tree : !node.tree().classTree();
            if (same) sum += node.cost();
        }
        return sum;
    }

    /**
     * Verfügbare Punkte für einen Baum: Kontobäume teilen sich den Kontorang, Klassenbäume nutzen
     * den Rang ihrer Klasse.
     *
     * @param tree Baum
     * @return freie Punkte
     */
    public int points(SkillTree tree) {
        int earned = tree.classTree() ? rank(tree.diver()) : rank();
        return Math.max(0, earned - spent(tree));
    }

    /**
     * Prüft, ob alle Voraussetzungen eines Knotens gekauft sind.
     *
     * @param node Knoten
     * @return {@code true}, wenn alle Voraussetzungen gekauft sind
     */
    public boolean reachable(SkillNode node) {
        return nodes.containsAll(node.requires());
    }

    /**
     * Prüft: noch nicht gekauft, Baum offen, Voraussetzungen erfüllt, genug freie Punkte.
     *
     * @param node Knoten
     * @param profile Profil für die Öffnung des Baums
     * @return {@code true}, wenn der Knoten jetzt gekauft werden kann
     */
    public boolean canBuy(SkillNode node, Profile profile) {
        return !nodes.contains(node.id())
                && node.tree().open(profile)
                && reachable(node)
                && points(node.tree()) >= node.cost();
    }

    /**
     * Kauft einen Knoten, ohne die Kaufbedingungen zu prüfen.
     *
     * @param node Knoten
     * @return Stand der Talente mit dem gekauften Knoten
     */
    public Career with(SkillNode node) {
        var copy = new HashSet<>(nodes);
        copy.add(node.id());
        return new Career(xp, diverXp, weaponXp, copy);
    }

    /**
     * Verbucht Erfahrung eines Tauchgangs. Die Meisterschaft erhält den Aufschlag der Kontoknoten
     * und wird je Waffe gerundet.
     *
     * @param gained Erfahrung für Konto und Klasse; negative zählen 0
     * @param diver gespielte Klasse
     * @param weaponGains Meisterschaftserfahrung je Waffe vor Boni
     * @return neuer Stand der Talente
     */
    public Career gain(long gained, DiverClass diver, Map<Weapon, Integer> weaponGains) {
        var divers = new EnumMap<DiverClass, Long>(DiverClass.class);
        divers.putAll(diverXp);
        divers.merge(diver, Math.max(0, gained), Long::sum);
        var weapons = new EnumMap<Weapon, Long>(Weapon.class);
        weapons.putAll(weaponXp);
        double factor = 1 + sum(Perk.MASTERY_XP, null);
        weaponGains.forEach(
                (weapon, kills) -> weapons.merge(weapon, Math.round(kills * factor), Long::sum));
        return new Career(xp + Math.max(0, gained), divers, weapons, nodes);
    }

    /**
     * Summe einer Wirkung über gekaufte Knoten der Kontobäume und des Klassenbaums. Die Summe läuft
     * in der Folge von {@code Set.copyOf}, die je Programmstart wechselt; ab drei Summanden kann
     * das letzte Bit schwanken.
     *
     * @param perk Wirkung
     * @param diver tauchende Klasse oder {@code null} nur für Kontobäume
     * @return Summe der Stärken
     */
    public double sum(Perk perk, DiverClass diver) {
        double total = 0;
        for (String id : nodes) {
            var node = SkillNode.find(id).orElseThrow();
            if (node.perk() != perk) continue;
            if (node.tree().classTree() && node.tree().diver() != diver) continue;
            total += node.amount();
        }
        return total;
    }

    /**
     * Rechnet den Stand der Talente in Verstärkungen für einen Tauchgang um. Faktoren sind 1 plus
     * Summe, Minderungen 1 minus Summe mit Untergrenze, Anzahlen die abgeschnittene Summe.
     *
     * @param diver tauchende Klasse
     * @return Verstärkungen
     */
    public MetaBonus bonus(DiverClass diver) {
        var mastery = new EnumMap<Weapon, Integer>(Weapon.class);
        for (var weapon : Weapon.values()) mastery.put(weapon, mastery(weapon));
        return MetaBonus.builder()
                .damage(1 + sum(Perk.DAMAGE, diver))
                .attackSpeed(1 + sum(Perk.ATTACK_SPEED, diver))
                .area(1 + sum(Perk.AREA, diver))
                .xpGain(1 + sum(Perk.XP, diver))
                .pickup(1 + sum(Perk.PICKUP, diver))
                .crit(sum(Perk.CRIT, diver))
                .choices((int) sum(Perk.CHOICE, diver))
                .health(sum(Perk.HEALTH, diver))
                .armor(Math.max(MIN_DAMAGE_TAKEN_FACTOR, 1 - sum(Perk.ARMOR, diver)))
                .move(1 + sum(Perk.MOVE, diver))
                .energy(sum(Perk.ENERGY, diver))
                .cooldown(Math.max(MIN_COOLDOWN_FACTOR, 1 - sum(Perk.COOLDOWN, diver)))
                .abilityDamage(1 + sum(Perk.ABILITY, diver))
                .critDamage(sum(Perk.CRIT_DAMAGE, diver))
                .burn(sum(Perk.BURN, diver))
                .projectiles((int) sum(Perk.PROJECTILE, diver))
                .orbitals((int) sum(Perk.ORBITAL, diver))
                .kits((int) sum(Perk.KITS, diver))
                .startLevel((int) sum(Perk.START_LEVEL, diver))
                .startWeaponLevel((int) sum(Perk.START_WEAPON, diver))
                .startRare((int) sum(Perk.START_RARE, diver))
                .hordes(1 + sum(Perk.HORDES, diver))
                .mastery(mastery)
                .build();
    }
}
