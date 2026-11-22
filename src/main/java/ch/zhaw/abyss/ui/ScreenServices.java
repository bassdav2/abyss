package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.render.SpriteBank;

/**
 * Dienste des Fensters für die Bildschirmklassen: Anwendungsdienst, Tauchgang, Grafikbank,
 * Einstellungen, Meldungen und Beenden. Die Bildschirme enthalten keine Spielregeln, sie rufen nur
 * Anwendungsfälle auf.
 *
 * <p>Muster: Indirection (Rolle zwischen Bildschirmen und Fenster), umgesetzt von {@link
 * GameWindow}.
 */
interface ScreenServices {
    /**
     * Liefert den Anwendungsdienst, über den die Bildschirme alle Anwendungsfälle aufrufen.
     *
     * @return Anwendungsdienst des Fensters
     */
    GameService service();

    /**
     * Liefert den laufenden Tauchgang. Er kann mitten im Zeichnen eines Bildes {@code null} werden,
     * wenn ein Bildschirm zum Titel oder zum Freischalten wechselt; wer ihn braucht, liest ihn
     * einmal am Anfang.
     *
     * @return laufender Tauchgang oder {@code null} ausserhalb eines Tauchgangs
     */
    GameRun run();

    /**
     * Liefert den Sprite-Speicher des Fensters für Vorschauen der Figur.
     *
     * @return Sprite-Speicher
     */
    SpriteBank bank();

    /**
     * Startet einen neuen Tauchgang und wechselt ins Spiel. Lehnt der Dienst den Start ab,
     * erscheint sein Grund als Meldung.
     *
     * @param loadout Ausrüstung des Tauchgangs
     * @param seed Startwert des Zufalls
     */
    void startRun(Loadout loadout, long seed);

    /** Setzt den gespeicherten Tauchgang fort oder meldet, dass keiner vorliegt. */
    void resume();

    /** Beginnt nach einem Sieg den nächsten Durchlauf, wenn der Dienst ihn zulässt. */
    void nextCycle();

    /**
     * Übernimmt Einstellungen in Dienst, Ton und Fenster und speichert sie.
     *
     * @param settings neue Einstellungen
     */
    void applySettings(Settings settings);

    /**
     * Zeigt eine kurze Meldung im HUD.
     *
     * @param text Meldung
     */
    void toast(String text);

    /** Beendet die Anwendung. */
    void quit();
}
