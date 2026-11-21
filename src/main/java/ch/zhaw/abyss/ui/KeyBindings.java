package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.gui.Gui;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * Tastenbelegung einer gedrückten Taste: welche JavaFX-Taste was im Spiel und im Bordsystem
 * bedeutet.
 *
 * <p>Muster: Adapter (aus {@link GameWindow} gelöst).
 */
final class KeyBindings {
    private final KeyEvent event;
    private final KeyCode code;
    private final InputController input;

    KeyBindings(KeyEvent event, InputController input) {
        this.event = event;
        this.code = event.getCode();
        this.input = input;
    }

    public boolean togglesFullScreen() {
        return code == KeyCode.F11;
    }

    public boolean takesScreenshot() {
        return code == KeyCode.F12;
    }

    public boolean escapes() {
        return code == KeyCode.ESCAPE;
    }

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
            default -> -1;
        };
    }

    public boolean togglesInventory() {
        return code == KeyCode.I || code == KeyCode.TAB;
    }

    public boolean togglesMap() {
        return code == KeyCode.M;
    }

    public boolean interacts() {
        return code == KeyCode.E;
    }

    public boolean skipsEnding() {
        return code == KeyCode.SPACE || code == KeyCode.ENTER || code == KeyCode.E;
    }

    public boolean restarts() {
        return code == KeyCode.R;
    }

    /** Übersetzt Tasten in Eingaben für das Bordsystem. */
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

    public void holdInRun() {
        input.down(code);
    }

    public void consume() {
        event.consume();
    }
}
