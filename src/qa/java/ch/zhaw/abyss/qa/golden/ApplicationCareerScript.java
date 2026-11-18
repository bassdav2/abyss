package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.DiverClass;

import java.util.List;
import java.util.StringJoiner;

/**
 * Festes Drehbuch für ein fortgeschrittenes Profil: Ausgehend von einem Profil mit Datenkernen und
 * Laufbahnerfahrung kauft es über den Controller Freischaltungen im Archiv und Knoten der
 * Skill-Bäume, in fester Reihenfolge und mit absichtlich eingestreuten Versuchen, die scheitern
 * müssen (fehlende Voraussetzung, geschlossener Baum, Doppelkauf, zu wenig Kerne oder Punkte).
 *
 * <p>Das Drehbuch dient zweimal: als Kaufprotokoll in den Tabellen der Laufbahn und als
 * Ausgangslage für Tauchgänge mit Verstärkungen aus der Laufbahn. Die gekauften Knoten sind so
 * gewählt, dass für keine Klasse mehr als zwei Knoten derselben Wirkung zusammenkommen; nur dann
 * sind die Summen der Laufbahn von einem Start der JVM zum nächsten bitgleich.
 */
final class ApplicationCareerScript {
    /** Datenkerne zu Beginn: reichen für alle Käufe des Drehbuchs bis auf den letzten Versuch. */
    private static final int STARTING_CORES = 170;

    /** Laufbahnerfahrung zu Beginn: Rang 38, genau so viele Punkte, wie die Kontobäume kosten. */
    private static final long STARTING_CAREER_XP = 125_000;

    /** Erfahrung der Mechanikerin zu Beginn: Rang 16, genau die Punkte ihres Klassenbaums. */
    private static final long STARTING_MECHANIC_XP = 24_400;

    /** Höchste wählbare Druckstufe zu Beginn. */
    private static final int STARTING_MAX_PRESSURE = 2;

    /** Käufe im Archiv in dieser Reihenfolge; mehrere Versuche sollen scheitern. */
    private static final List<String> UNLOCK_ATTEMPTS =
            List.of(
                    "perk:hull2",
                    "perk:hull1",
                    "perk:hull2",
                    "perk:hull1",
                    "perk:kit",
                    "perk:scrap",
                    "diver:HARPOONER",
                    "diver:WELDER",
                    "diver:TITAN",
                    "diver:SPARK",
                    "weapon:GRAPPLE",
                    "module:OVERDRIVE",
                    "module:CRYO",
                    "item:CHAIN_REACTION",
                    "item:COMPASS",
                    "cosmetic:suit:5",
                    "cosmetic:helmet:3",
                    "perk:hull3");

    /** Käufe in den Skill-Bäumen in dieser Reihenfolge; mehrere Versuche sollen scheitern. */
    private static final List<String> NODE_ATTEMPTS =
            List.of(
                    "a.forge1",
                    "d.magnet",
                    "d.xp1",
                    "d.xp1",
                    "d.magnet",
                    "d.xp2",
                    "d.choice",
                    "a.forge1",
                    "d.start",
                    "a.forge1",
                    "d.hp1",
                    "d.armor1",
                    "d.area",
                    "a.forge2",
                    "a.master",
                    "a.hollow",
                    "a.loot",
                    "a.rotor",
                    "a.blast",
                    "a.double",
                    "b.cores1",
                    "b.cores2",
                    "b.bait",
                    "m.2",
                    "m.1",
                    "m.2",
                    "m.3",
                    "m.4",
                    "m.5",
                    "m.6",
                    "m.7",
                    "m.cap",
                    "m.cap",
                    "h.1",
                    "d.dmg1");

    private ApplicationCareerScript() {}

    /**
     * @return Profil, mit dem das Drehbuch beginnt: ein Sieg, Datenkerne und Laufbahnerfahrung,
     *     aber noch nichts gekauft
     */
    static Profile startingProfile() {
        return ApplicationProfileSketch.fresh()
                .wins(1)
                .maxPressure(STARTING_MAX_PRESSURE)
                .cores(STARTING_CORES)
                .careerXp(STARTING_CAREER_XP)
                .classXp(DiverClass.MECHANIC, STARTING_MECHANIC_XP)
                .build();
    }

    /**
     * Führt alle Käufe des Drehbuchs über den Controller aus.
     *
     * @param service Controller über einem Speicher mit dem {@link #startingProfile()}
     * @param protocol Protokoll, an das je Kaufversuch eine Zeile angehängt wird
     */
    static void perform(GameService service, List<String> protocol) {
        for (String id : UNLOCK_ATTEMPTS) {
            boolean bought = service.purchase(Unlock.find(id).orElseThrow());
            protocol.add(
                    "archiv kauf="
                            + id
                            + " ergebnis="
                            + ApplicationDigest.yesNo(bought)
                            + " kerne_danach="
                            + service.profile().cores());
        }
        for (String id : NODE_ATTEMPTS) {
            boolean bought = service.purchase(SkillNode.find(id).orElseThrow());
            protocol.add(
                    "baum kauf="
                            + id
                            + " ergebnis="
                            + ApplicationDigest.yesNo(bought)
                            + " punkte_danach="
                            + pointsText(service.profile()));
        }
    }

    /** Freie Punkte je Baum in der Reihenfolge der Bäume. */
    private static String pointsText(Profile profile) {
        var text = new StringJoiner(",");
        for (SkillTree tree : SkillTree.values())
            text.add(tree.name() + ":" + profile.career().points(tree));
        return text.toString();
    }
}
