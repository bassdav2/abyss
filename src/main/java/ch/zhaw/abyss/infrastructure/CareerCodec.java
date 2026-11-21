package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.PropertyReader.list;
import static ch.zhaw.abyss.infrastructure.PropertyReader.longValue;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Weapon;

import java.util.EnumMap;
import java.util.Properties;
import java.util.stream.Collectors;

/** Bildet die Talente auf die Einträge der Profildatei ab und zurück. */
final class CareerCodec {
    private CareerCodec() {}

    /** Liest die Laufbahn; fehlende Werte älterer Profile beginnen bei null. */
    static Career read(Properties p) {
        var divers = new EnumMap<DiverClass, Long>(DiverClass.class);
        for (var diver : DiverClass.values())
            divers.put(diver, Math.max(0, longValue(p, "career.diver." + diver.name())));
        var weapons = new EnumMap<Weapon, Long>(Weapon.class);
        for (var weapon : Weapon.values())
            weapons.put(weapon, Math.max(0, longValue(p, "career.weapon." + weapon.name())));
        return new Career(
                Math.max(0, longValue(p, "career.xp")),
                divers,
                weapons,
                new java.util.HashSet<>(list(p, "career.nodes")));
    }

    /**
     * Ergänzt die Einträge um die Talente.
     *
     * @param p Einträge der Profildatei
     * @param career Talente
     */
    static void write(Properties p, Career career) {
        p.setProperty("career.xp", "" + career.xp());
        career.diverXp()
                .forEach((diver, xp) -> p.setProperty("career.diver." + diver.name(), "" + xp));
        career.weaponXp()
                .forEach((weapon, xp) -> p.setProperty("career.weapon." + weapon.name(), "" + xp));
        p.setProperty(
                "career.nodes", career.nodes().stream().sorted().collect(Collectors.joining(",")));
    }
}
