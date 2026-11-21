package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.render.SpriteBank;

/**
 * Schnittstelle der Bildschirmklassen zum Fenster: Zugriff auf Dienste und Wechsel zwischen
 * Bildschirmen. Die Bildschirme enthalten keine Spielregeln, sie rufen nur Anwendungsfälle auf.
 *
 * <p>Jeder Wechsel wirkt sofort, auch mitten im Zeichnen eines Bildschirms: Eingaben und Fokus
 * werden zurückgesetzt, und der alte Bildschirm zeichnet sein Bild danach zu Ende.
 *
 * <p>Muster: Indirection (zwischen Bildschirmen und Fenster), Mitspieler {@link GameWindow}, {@link
 * MenuScreens}, {@link RunScreens}.
 */
interface Navigator {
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

    /** Wechselt zum Titel und gibt einen laufenden Tauchgang frei. */
    void title();

    /** Öffnet die Vorbereitung eines Tauchgangs. */
    void loadout();

    /** Öffnet das Aussehen der Figur. */
    void wardrobe();

    /**
     * Öffnet das Freischalten und gibt einen laufenden Tauchgang frei.
     *
     * @param tab Reiter ab 0: die Kategorien der Freischaltungen, danach Sammlung, Erfolge und
     *     Synergien
     */
    void archive(int tab);

    /** Öffnet die Talente mit Rängen, Skill-Bäumen und Waffenmeisterschaft. */
    void career();

    /**
     * Öffnet die Optionen.
     *
     * @param inGame {@code true}, wenn sie aus der Pause eines Tauchgangs geöffnet werden; Escape
     *     führt dann in die Pause zurück
     */
    void settings(boolean inGame);

    /**
     * Öffnet die Steuerung.
     *
     * @param inGame {@code true}, wenn sie aus der Pause eines Tauchgangs geöffnet wird; Escape
     *     führt dann in die Pause zurück
     */
    void help(boolean inGame);

    /** Kehrt ins Spiel zurück; ohne laufenden Tauchgang geschieht nichts. */
    void play();

    /** Öffnet die Pause; ohne laufenden Tauchgang geschieht nichts. */
    void pause();

    /** Öffnet die Wahl des nächsten Raums. */
    void route();

    /** Öffnet Beute, Werkstatt oder Händler des Raums. */
    void reward();

    /** Öffnet den Schrein. */
    void shrine();

    /** Öffnet die Ausrüstung. */
    void inventory();

    /** Öffnet die Bootskarte. */
    void map();

    /** Öffnet das Ergebnis des Tauchgangs; nach dem ersten Sieg läuft zuerst die Siegesszene. */
    void outcome();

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
