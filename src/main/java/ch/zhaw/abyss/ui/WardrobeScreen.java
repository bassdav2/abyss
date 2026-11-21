package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.W;
import static ch.zhaw.abyss.ui.ScreenChrome.backButton;
import static ch.zhaw.abyss.ui.ScreenChrome.cores;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.List;
import java.util.Map;

/**
 * Zeichnet den Bildschirm Aussehen mit Spiegel, vier Wahlschaltern und Kauftasten und hält den
 * Entwurf des Aussehens bis zum Übernehmen.
 *
 * <p>Muster: Pure Fabrication (aus {@link MenuScreens} gelöst), Mitspieler {@link LoadoutDraft}.
 */
final class WardrobeScreen {
    private final Navigator nav;
    private final LoadoutDraft draft;
    private Cosmetics look;

    WardrobeScreen(Navigator nav, LoadoutDraft draft) {
        this.nav = nav;
        this.draft = draft;
    }

    void open() {
        look = nav.service().profile().cosmetics();
    }

    void draw(Gui g) {
        var service = nav.service();
        var profile = service.profile();
        var f = g.frame();
        g.header("AUSSEHEN", "DEIN ANZUG. DEINE FARBEN.", Tone.TEAL);
        cores(g, profile.cores());
        var diver = draft.current() != null ? draft.current().diver() : profile.loadout().diver();
        var weapon =
                draft.current() != null ? draft.current().weapon() : profile.loadout().weapon();
        mirror(g, f, diver, weapon);
        boolean allOwned = selectors(g, service, profile);
        foot(g);
        footerButtons(g, service, allOwned);
        g.prefer("look.0");
    }

    private void mirror(Gui g, Frame f, DiverClass diver, Weapon weapon) {
        var anims = nav.bank().diver(look, weapon, diver);
        // Spiegel
        g.panel(16, 68, 336, 412);
        g.screen(28, 80, 312, 284, Tone.TEAL);
        f.addRect(80, 96, 208, 256, 0xFFB8E0FF, .05);
        var idle = anims.get(DiverArt.Anim.IDLE);
        g.sprite(idle.get(((int) (g.time() * 4)) % idle.size()), 184, 352, 6);
        previews(g, anims, weapon);
    }

    /** Zeichnet unter dem Spiegel die kleinen Vorschauen für Angriff, Laufen und Springen. */
    private static void previews(Gui g, Map<DiverArt.Anim, List<Sprite>> anims, Weapon weapon) {
        var attack = anims.get(DiverArt.of(weapon.combo().getFirst().style()));
        var run = anims.get(DiverArt.Anim.RUN);
        var jump = anims.get(DiverArt.Anim.JUMP);
        g.sprite(attack.get(((int) (g.time() * 8)) % attack.size()), 84, 466, 2);
        g.sprite(run.get(((int) (g.time() * 10)) % run.size()), 184, 466, 2);
        g.sprite(jump.get(((int) (g.time() * 3)) % jump.size()), 284, 466, 2);
    }

    private boolean selectors(Gui g, GameService service, Profile profile) {
        // Wahlschalter
        String[] categories = {"suit", "helmet", "visor", "trim"};
        String[] titles = {"ANZUGFARBE", "HELMFORM", "VISIERFARBE", "METALLTON"};
        String[][] names = {
            DiverArt.SUIT_NAMES, DiverArt.HELMET_NAMES, DiverArt.VISOR_NAMES, DiverArt.TRIM_NAMES
        };
        int[] values = {look.suit(), look.helmet(), look.visor(), look.trim()};
        boolean allOwned = true;
        for (int c = 0; c < 4; c++) {
            int y = 68 + c * 94;
            g.panel(368, y, 576, 86);
            String id = Cosmetics.unlockId(categories[c], values[c]);
            boolean owned = profile.owns(id);
            allOwned &= owned;
            stepSlot(g, c, y, owned, names[c]);
            g.text(404, y + 16, titles[c], Pal.TEAL_5);
            valueLabel(g, y, names[c], values[c], owned);
            if (!owned) {
                var unlock = Unlock.find(id).orElseThrow();
                g.text(748, y + 16, "GESPERRT", Pal.RED_4);
                if (g.button(
                        "buy." + c,
                        748,
                        y + 38,
                        184,
                        30,
                        unlock.cost() + " ♦ KAUFEN",
                        Tone.AMBER,
                        profile.canBuy(unlock))) {
                    if (service.purchase(unlock)) nav.toast("Freigeschaltet");
                }
            }
        }
        return allOwned;
    }

    /** Zeichnet den Wahlschalter einer Kategorie und blättert das Aussehen beim Auslösen um. */
    private void stepSlot(Gui g, int c, int y, boolean owned, String[] names) {
        int delta = g.stepper("look." + c, 370, y + 2, owned ? 572 : 360, 82);
        if (delta != 0) look = cycle(look, c, delta, names.length);
    }

    /** Zeichnet den gewählten Namen einer Kategorie und seine Nummer von allen. */
    private static void valueLabel(Gui g, int y, String[] names, int value, boolean owned) {
        g.big(404, y + 40, names[value].toUpperCase(), owned ? Gui.TEXT : Gui.MUTED, 2);
        g.text(660, y + 16, (value + 1) + "/" + names.length, Gui.DIM);
    }

    private void footerButtons(Gui g, GameService service, boolean allOwned) {
        if (backButton(g)) leaveWardrobe();
        if (g.button(
                "apply", W - 16 - 200, FOOT + 2, 200, 38, "ÜBERNEHMEN", Tone.AMBER, allOwned)) {
            if (service.cosmetics(look)) {
                nav.toast("Aussehen gespeichert");
                leaveWardrobe();
            }
        }
        if (!allOwned) g.right(W - 232, FOOT + 16, "ERST FREISCHALTEN", Pal.RED_4);
    }

    private void leaveWardrobe() {
        look = null;
        if (draft.current() != null) nav.loadout();
        else nav.title();
    }

    private static Cosmetics cycle(Cosmetics look, int category, int delta, int count) {
        return switch (category) {
            case 0 ->
                    new Cosmetics(
                            Math.floorMod(look.suit() + delta, count),
                            look.helmet(),
                            look.visor(),
                            look.trim());
            case 1 ->
                    new Cosmetics(
                            look.suit(),
                            Math.floorMod(look.helmet() + delta, count),
                            look.visor(),
                            look.trim());
            case 2 ->
                    new Cosmetics(
                            look.suit(),
                            look.helmet(),
                            Math.floorMod(look.visor() + delta, count),
                            look.trim());
            default ->
                    new Cosmetics(
                            look.suit(),
                            look.helmet(),
                            look.visor(),
                            Math.floorMod(look.trim() + delta, count));
        };
    }
}
