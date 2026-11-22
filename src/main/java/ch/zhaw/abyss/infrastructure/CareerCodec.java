package ch.zhaw.abyss.infrastructure;

import static ch.zhaw.abyss.infrastructure.PropertyReader.LIST_SEPARATOR;
import static ch.zhaw.abyss.infrastructure.PropertyReader.list;
import static ch.zhaw.abyss.infrastructure.PropertyReader.longValue;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Weapon;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Bildet die Talente auf die Einträge der Profildatei ab und zurück; alle Schlüssel der Talente
 * stehen hier.
 *
 * <p>Nicht zuständig für das übrige Profil ({@link ProfileCodec}) und für Datei-E/A ({@link
 * SaveFiles}).
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Data Mapper (Abbildung Talente zu Datei), Mitspieler {@link ProfileCodec}, {@link
 * PropertyReader}.
 */
final class CareerCodec {
    /** Dateischlüssel: XP des Kontos. */
    private static final String KEY_CAREER_XP = "career.xp";

    /** Dateischlüssel: gekaufte Knoten, kommagetrennt. */
    private static final String KEY_CAREER_NODES = "career.nodes";

    /** Dateischlüssel: Anfang des Schlüssels der XP je Klasse, gefolgt vom Namen. */
    private static final String KEY_CAREER_DIVER_PREFIX = "career.diver.";

    /** Dateischlüssel: Anfang des Schlüssels der Meisterschafts-XP je Waffe, gefolgt vom Namen. */
    private static final String KEY_CAREER_WEAPON_PREFIX = "career.weapon.";

    private CareerCodec() {}

    /**
     * Liest die Talente nachsichtig; wirft nie. Fehlende oder unlesbare Werte älterer Profile
     * beginnen bei 0, negative XP werden auf 0 gehoben.
     *
     * @param properties Einträge der Profildatei
     * @return gelesene Talente mit XP je Klasse und Waffe in der Folge der Enum-Konstanten
     */
    static Career read(Properties properties) {
        var divers = new EnumMap<DiverClass, Long>(DiverClass.class);
        for (var diver : DiverClass.values())
            divers.put(
                    diver,
                    Math.max(0, longValue(properties, KEY_CAREER_DIVER_PREFIX + diver.name())));
        var weapons = new EnumMap<Weapon, Long>(Weapon.class);
        for (var weapon : Weapon.values())
            weapons.put(
                    weapon,
                    Math.max(0, longValue(properties, KEY_CAREER_WEAPON_PREFIX + weapon.name())));
        return new Career(
                Math.max(0, longValue(properties, KEY_CAREER_XP)),
                divers,
                weapons,
                new HashSet<>(list(properties, KEY_CAREER_NODES)));
    }

    /**
     * Ergänzt die Einträge um die Talente.
     *
     * @param properties Einträge der Profildatei
     * @param career Talente
     */
    static void write(Properties properties, Career career) {
        properties.setProperty(KEY_CAREER_XP, "" + career.xp());
        career.diverXp()
                .forEach(
                        (diver, xp) ->
                                properties.setProperty(
                                        KEY_CAREER_DIVER_PREFIX + diver.name(), "" + xp));
        career.weaponXp()
                .forEach(
                        (weapon, xp) ->
                                properties.setProperty(
                                        KEY_CAREER_WEAPON_PREFIX + weapon.name(), "" + xp));
        properties.setProperty(
                KEY_CAREER_NODES,
                career.nodes().stream().sorted().collect(Collectors.joining(LIST_SEPARATOR)));
    }
}
