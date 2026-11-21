package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.IconStyle.silhouette;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Spinde der Vorbereitung, je einen pro Taucherklasse, und wählt oder kauft eine
 * Klasse beim Auslösen.
 *
 * <p>Muster: Pure Fabrication (aus {@link LoadoutScreen} gelöst), Mitspieler {@link LoadoutDraft}.
 */
final class DiverLockers {
    private final Navigator nav;
    private final LoadoutDraft draft;

    DiverLockers(Navigator nav, LoadoutDraft draft) {
        this.nav = nav;
        this.draft = draft;
    }

    /** Klassenname ohne Artikel, etwa für die Spindschilder. */
    private static String shortName(DiverClass diver) {
        String title = diver.title();
        int space = title.indexOf(' ');
        return (space > 0 ? title.substring(space + 1) : title).toUpperCase();
    }

    DiverClass draw(Gui g, GameService service, Profile profile, Frame f) {
        // Spinde mit den Klassen
        var divers = DiverClass.values();
        DiverClass shown = draft.current().diver();
        for (int i = 0; i < divers.length; i++) {
            var diver = divers[i];
            int x = 16 + i * 122, y = 70;
            boolean owned = profile.owns(diver);
            boolean selected = draft.current().diver() == diver;
            int accent = selected ? Pal.RUST_6 : owned ? Pal.STEEL_5 : Pal.RED_3;
            String id = "diver." + i;
            if (g.card(id, x, y, 114, 178, accent, true)) pickDiver(service, diver, owned);
            if (g.focused(id)) shown = diver;
            // Spindrückwand, Lampe, Figur
            lockerBack(f, x, y, selected);
            var sprite =
                    nav.bank()
                            .diver(profile.cosmetics(), diver.weapon(), diver)
                            .get(DiverArt.Anim.IDLE)
                            .get(selected ? ((int) (g.time() * 4)) % 4 : 0);
            if (owned) g.sprite(sprite, x + 57, y + 152, 2);
            else {
                g.sprite(silhouette(sprite), x + 57, y + 152, 2);
                g.icon(IconArt.misc("lock"), x + 41, y + 70, 2);
            }
            f.fill(x + 8, y + 156, 98, 14, 0xFF151B22);
            g.center(x + 57, y + 159, shortName(diver), selected ? Pal.RUST_6 : Gui.DIM);
        }
        return shown;
    }

    private static void lockerBack(Frame f, int x, int y, boolean selected) {
        f.fill(x + 8, y + 22, 98, 132, 0xFF0B1118);
        for (int yy = y + 30; yy < y + 152; yy += 12) f.fill(x + 12, yy, 90, 2, 0xFF111922);
        f.fill(x + 44, y + 22, 26, 4, selected ? Pal.RUST_6 : 0xFF2A3440);
        if (selected) f.addRect(x + 20, y + 26, 74, 124, 0xFFFFD890, .10);
    }

    private void pickDiver(GameService service, DiverClass diver, boolean owned) {
        if (owned) draft.replace(draft.current().withDiver(diver));
        else
            Unlock.find(Unlock.of(diver))
                    .ifPresent(
                            unlock -> {
                                if (service.purchase(unlock)) {
                                    draft.replace(draft.current().withDiver(diver));
                                    nav.toast(diver.title() + " freigeschaltet");
                                } else nav.toast("Nicht genug Kerne");
                            });
    }
}
