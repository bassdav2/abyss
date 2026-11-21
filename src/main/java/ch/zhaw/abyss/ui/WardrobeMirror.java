package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.List;
import java.util.Map;

/**
 * Zeichnet den Spiegel des Bildschirms Aussehen: die grosse Figur im Entwurf des Aussehens und
 * darunter Vorschauen für Angriff, Laufen und Springen.
 *
 * <p>Muster: Pure Fabrication (aus {@link WardrobeScreen} gelöst).
 */
final class WardrobeMirror {
    private final Navigator nav;

    WardrobeMirror(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g, Frame f, Cosmetics look, DiverClass diver, Weapon weapon) {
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
}
