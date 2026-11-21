package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RoomTheme;
import ch.zhaw.abyss.ui.art.RoomArt.Foreground;

import java.util.List;
import java.util.Random;

/**
 * Legt die Vordergrundsilhouetten eines Raums fest: Kabel, Rohre, Streben, Ketten und in
 * Maschinenräumen Maschinen, die der Renderer mit eigener Parallaxe vor die Spielebene zeichnet.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomDetailPainter} gelöst), Mitspieler {@link
 * RoomCanvas}.
 */
final class ForegroundPainter {
    /** Breite der Vordergrundebene im Verhältnis zum Streifen; sie zieht schneller vorbei. */
    private static final double FOREGROUND_PARALLAX_FACTOR = 1.3;

    /** Zusätzliche Breite der Vordergrundebene in Pixeln. */
    private static final int FOREGROUND_EXTRA_PX = 200;

    /** Spielraum für die Lage der ersten Vordergrundsilhouette in Pixeln. */
    private static final int FOREGROUND_START_RANGE_PX = 120;

    /** Kleinster Abstand zweier Vordergrundsilhouetten in Pixeln. */
    private static final int FOREGROUND_SPACING_PX = 160;

    /** Spielraum des Abstands zweier Vordergrundsilhouetten in Pixeln. */
    private static final int FOREGROUND_SPACING_RANGE_PX = 180;

    /**
     * Anzahl der Werte des Zugs für die Vordergrundart; die Werte über der letzten Art werden
     * umgedeutet.
     */
    private static final int FOREGROUND_DRAW_COUNT = 9;

    /** Zugwert, der als hängendes Kabel gilt. */
    private static final int EXTRA_CABLE_DRAW = 5;

    /** Zugwert, der als Kette gilt. */
    private static final int EXTRA_CHAIN_DRAW = 6;

    /** Zugwert, der als Strebe gilt. */
    private static final int EXTRA_STRUT_DRAW = 7;

    /** Kleinste Grösse einer Vordergrundsilhouette. */
    private static final int FOREGROUND_SIZE = 10;

    /** Spielraum der Grösse einer Vordergrundsilhouette. */
    private static final int FOREGROUND_SIZE_RANGE = 20;

    /** Lage der ersten Maschinensilhouette in Maschinenräumen in Pixeln. */
    private static final int MACHINE_SILHOUETTE_START_PX = 60;

    /** Abstand zweier Maschinensilhouetten in Pixeln. */
    private static final int MACHINE_SILHOUETTE_SPACING_PX = 220;

    /** Grösse einer Maschinensilhouette. */
    private static final int MACHINE_SILHOUETTE_SIZE = 30;

    /** Breite des Streifens in Pixeln. */
    private final int width;

    private final List<Foreground> foreground;

    /**
     * Übernimmt Breite und die Liste der Vordergrundsilhouetten aus dem Malkontext.
     *
     * @param canvas Malkontext des Raumbilds
     */
    ForegroundPainter(RoomCanvas canvas) {
        width = canvas.width();
        foreground = canvas.foreground();
    }

    /**
     * Legt die Vordergrundsilhouetten über die um den Parallaxenfaktor verbreiterte Ebene und in
     * Maschinen- und Pumpenräumen zusätzlich Maschinen in festem Abstand.
     *
     * <p>Zieht die Lage der ersten Silhouette, dann je Silhouette Art und Grösse und danach den
     * Abstand zur nächsten.
     *
     * @param r Malstrom des Raumbilds
     * @param plan Raumplan; liefert das Thema
     */
    void foregroundLayer(Random r, RoomPlan plan) {
        int w = (int) (width * FOREGROUND_PARALLAX_FACTOR) + FOREGROUND_EXTRA_PX;
        for (int x = r.nextInt(FOREGROUND_START_RANGE_PX);
                x < w;
                x += FOREGROUND_SPACING_PX + r.nextInt(FOREGROUND_SPACING_RANGE_PX)) {
            int kind = r.nextInt(FOREGROUND_DRAW_COUNT);
            if (kind > RoomArt.FOREGROUND_CHAIN)
                kind =
                        kind == EXTRA_CABLE_DRAW
                                ? RoomArt.FOREGROUND_CABLE
                                : kind == EXTRA_CHAIN_DRAW
                                        ? RoomArt.FOREGROUND_CHAIN
                                        : kind == EXTRA_STRUT_DRAW
                                                ? RoomArt.FOREGROUND_STRUT
                                                : RoomArt.FOREGROUND_CABLE;
            foreground.add(
                    new Foreground(kind, x, FOREGROUND_SIZE + r.nextInt(FOREGROUND_SIZE_RANGE)));
        }
        if (plan.theme() == RoomTheme.ENGINE || plan.theme() == RoomTheme.PUMPS)
            for (int x = MACHINE_SILHOUETTE_START_PX; x < w; x += MACHINE_SILHOUETTE_SPACING_PX)
                foreground.add(
                        new Foreground(RoomArt.FOREGROUND_MACHINE, x, MACHINE_SILHOUETTE_SIZE));
    }
}
