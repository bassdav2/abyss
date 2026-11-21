package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.HEIGHT;
import static ch.zhaw.abyss.ui.art.RoomArt.PX;

import ch.zhaw.abyss.domain.Platform;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RoomTheme;

import java.util.ArrayList;
import java.util.Random;

/**
 * Malt einen Raumstreifen in der festen Folge der Malschritte und besitzt dafür den einzigen
 * Zufallsstrom des Raums.
 *
 * <p>Muster: Erbauer (als Methodenobjekt je Raumbild), Produkt {@link RoomArt}.
 */
final class RoomArtBuilder {
    private final RoomPlan plan;
    private final RoomArt art;
    private final RoomCanvas canvas;
    private final HullPainter hull;
    private final DeckPainter deck;
    private final RoomDetailPainter details;
    private final RoomDecor decor;
    private final Random random;
    private final int width;
    private final int[] pixels;

    RoomArtBuilder(RoomPlan plan, long seed) {
        this.plan = plan;
        width = (int) Math.round(plan.layout().width() * PX);
        var scheme = RoomScheme.forPlan(plan);
        art = new RoomArt(width, scheme);
        random = new Random(seed * 1_000_003L + plan.depth() * 97L + plan.branch() * 13L);
        pixels = art.pixels();
        canvas = new RoomCanvas(new Painter(width, HEIGHT), random, scheme, art);
        hull = new HullPainter(canvas);
        deck = new DeckPainter(canvas);
        details = new RoomDetailPainter(canvas);
        decor = new RoomDecor(canvas);
    }

    RoomArt build() {
        paint(plan, random);
        return art;
    }

    private void paint(RoomPlan plan, Random r) {
        var p = canvas.painter();
        var theme = plan.theme();
        boolean bigWindows =
                theme == RoomTheme.OBSERVATORY
                        || theme == RoomTheme.AQUARIUM
                        || theme == RoomTheme.BRIDGE
                        || theme == RoomTheme.HATCHERY
                        || theme == RoomTheme.GARDEN;
        hull.wall(p, r);
        int ribSpacing = 88 + r.nextInt(3) * 8;
        var ribs = new ArrayList<Integer>();
        for (int x = 40 + r.nextInt(30); x < width - 40; x += ribSpacing + r.nextInt(12) - 6)
            ribs.add(x);
        hull.windowsBetween(p, r, ribs, bigWindows, theme);
        for (int x : ribs) hull.rib(p, x, r);
        hull.ceiling(p, r);
        hull.wainscot(p, r);
        decor.props(p, r, plan);
        details.signage(p, r, plan);
        deck.floor(p, r);
        for (Platform platform : plan.layout().platforms()) deck.catwalk(p, platform, r);
        hull.leftDoor(p);
        hull.rightFrame(p);
        details.grime(p, r, plan);
        System.arraycopy(p.color, 0, pixels, 0, pixels.length);
        details.foregroundLayer(r, plan);
    }
}
