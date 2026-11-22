package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;

import java.util.Random;

/**
 * Ein Domänenereignis samt den Werten, die jede Reaktion darauf braucht: Lage in Pixeln, Stärke des
 * Kamerawackelns und Zufallsstrom der Effekte. Entsteht je Ereignis neu.
 *
 * <p>Muster: Pure Fabrication (Parameterobjekt aus {@link EventEffects} gelöst).
 *
 * @param event Domänenereignis
 * @param run laufender Tauchgang
 * @param settings Einstellungen
 * @param x horizontale Lage des Ereignisses in Pixeln der Pixelwelt
 * @param y vertikale Lage des Ereignisses in Pixeln der Pixelwelt
 * @param shake Faktor des Kamerawackelns aus den Einstellungen; 0 bei reduzierter Bewegung
 * @param random Zufallsstrom der Effekte ({@link Effects#random()}), dasselbe Exemplar
 */
record EventContext(
        GameEvent event,
        GameRun run,
        Settings settings,
        double x,
        double y,
        double shake,
        Random random) {
    /** Pixel je Welteinheit ({@link WorldUnits#PIXELS_PER_UNIT}). */
    private static final double PX = WorldUnits.PIXELS_PER_UNIT;

    /**
     * Liefert die horizontale Lage der Figur, gelesen beim Aufruf.
     *
     * @return Mitte der Figur in Pixeln der Pixelwelt
     */
    double playerX() {
        return run.view().player().x() * PX;
    }

    /**
     * Liefert die vertikale Lage der Figurmitte, gelesen beim Aufruf.
     *
     * @return Mitte der Figur in Pixeln der Pixelwelt
     */
    double playerY() {
        return run.view().player().centerY() * PX;
    }
}
