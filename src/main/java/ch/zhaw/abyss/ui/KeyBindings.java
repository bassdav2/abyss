package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.gui.Gui;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * Tastenbelegung einer gedrückten Taste: welche JavaFX-Taste was im Spiel und im Bordsystem
 * bedeutet.
 *
 * <p>Muster: Adapter (passt ein JavaFX-{@link KeyEvent} an {@link KeyRouter.Press} an), Mitspieler
 * {@link KeyRouter}.
 */
final class KeyBindings implements KeyRouter.Press {
    /** Ergebnis von {@link #digit()} für eine Taste ohne Ziffer. */
    private static final int NO_DIGIT = -1;

    private final KeyEvent event;
    private final KeyCode code;
    private final InputController input;

    /**
     * Umhüllt eine gedrückte JavaFX-Taste.
     *
     * @param event Tastenereignis des Fensters
     * @param input Eingabe des Spiels, die gehaltene Tasten sammelt
     */
    KeyBindings(KeyEvent event, InputController input) {
        this.event = event;
        this.code = event.getCode();
        this.input = input;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Taste: F11.
     */
    @Override
    public boolean togglesFullScreen() {
        return code == KeyCode.F11;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Taste: F12.
     */
    @Override
    public boolean takesScreenshot() {
        return code == KeyCode.F12;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Taste: Escape.
     */
    @Override
    public boolean escapes() {
        return code == KeyCode.ESCAPE;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Zuerst zählt der Text der Taste: ein Ziffernzeichen ergibt seinen Abstand zum Zeichen «1»,
     * also «1» bis «9» die Werte 0 bis 8 und «0» den Wert -1. Ohne Ziffer im Text gelten die
     * Ziffern- und Ziffernblocktasten 1 bis 6, sonst {@value #NO_DIGIT}.
     */
    @Override
    public int digit() {
        String text = event.getText();
        if (text != null && text.length() == 1 && Character.isDigit(text.charAt(0)))
            return text.charAt(0) - '1';
        return switch (event.getCode()) {
            case DIGIT1, NUMPAD1 -> 0;
            case DIGIT2, NUMPAD2 -> 1;
            case DIGIT3, NUMPAD3 -> 2;
            case DIGIT4, NUMPAD4 -> 3;
            case DIGIT5, NUMPAD5 -> 4;
            case DIGIT6, NUMPAD6 -> 5;
            default -> NO_DIGIT;
        };
    }

    /**
     * {@inheritDoc}
     *
     * <p>Tasten: I und Tabulator.
     */
    @Override
    public boolean togglesInventory() {
        return code == KeyCode.I || code == KeyCode.TAB;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Taste: M.
     */
    @Override
    public boolean togglesMap() {
        return code == KeyCode.M;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Taste: E.
     */
    @Override
    public boolean interacts() {
        return code == KeyCode.E;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Tasten: Leertaste, Enter und E.
     */
    @Override
    public boolean skipsEnding() {
        return code == KeyCode.SPACE || code == KeyCode.ENTER || code == KeyCode.E;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Taste: R.
     */
    @Override
    public boolean restarts() {
        return code == KeyCode.R;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Pfeiltasten und W, A, S, D bewegen den Fokus; Enter, Leertaste und E bestätigen; Rücktaste
     * und Entfernen löschen; jede andere Taste gibt ihren Text ein.
     */
    @Override
    public void sendToMenu(Gui gui) {
        switch (event.getCode()) {
            case UP, W -> gui.nav(Gui.Nav.UP);
            case DOWN, S -> gui.nav(Gui.Nav.DOWN);
            case LEFT, A -> gui.nav(Gui.Nav.LEFT);
            case RIGHT, D -> gui.nav(Gui.Nav.RIGHT);
            case ENTER, SPACE, E -> gui.confirm();
            case BACK_SPACE, DELETE -> gui.backspace();
            default -> gui.type(event.getText());
        }
        event.consume();
    }

    /**
     * {@inheritDoc}
     *
     * <p>Gibt den Tastencode an die Eingabe des Spiels weiter.
     */
    @Override
    public void holdInRun() {
        input.down(code);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Verbraucht das JavaFX-Ereignis.
     */
    @Override
    public void consume() {
        event.consume();
    }
}
