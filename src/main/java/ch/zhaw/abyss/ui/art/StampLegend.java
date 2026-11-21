package ch.zhaw.abyss.ui.art;

/**
 * Zeichenlegende eines Stempels: löst ein Zeichen einer Bitmap in eine Farbe auf und malt das
 * Pixel, leuchtend oder deckend.
 *
 * <p>Muster: Pure Fabrication (aus {@link Painter} gelöst), Mitspieler {@link Stamp}.
 */
final class StampLegend {
    /** Einträge je Legendenpaar: Zeichen, dann Farbe. */
    private static final int PAIR_LENGTH = 2;

    /** Einziger Grossbuchstabe, der nicht leuchtet. */
    private static final char UNLIT_CAPITAL = 'O';

    private final Object[] colors;

    StampLegend(Object[] colors) {
        this.colors = colors;
    }

    void paint(Painter painter, char ch, int x, int y) {
        for (int i = 0; i < colors.length; i += PAIR_LENGTH)
            if (((String) colors[i]).charAt(0) == ch) {
                int c = (Integer) colors[i + 1];
                if (Character.isUpperCase(ch) && ch != UNLIT_CAPITAL) painter.light(x, y, c);
                else painter.px(x, y, c);
                break;
            }
    }
}
