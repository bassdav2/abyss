package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.ui.gui.Gui;

/**
 * Ein Bildschirm des Fensters als Zustand der Navigation: zeichnet sein Bordsystem, sagt, wie er
 * Musik, Hintergrund und Eingabe beeinflusst, und führt Escape und seine Tasten aus.
 *
 * <p>Die Vorgaben der {@code default}-Methoden gelten für die Menüs ausserhalb des Tauchgangs;
 * jeder Bildschirm überschreibt nur, worin er abweicht. Die Abfragen ohne Parameter kapseln je
 * einen früheren Vergleich mit einer {@link ScreenId}.
 *
 * <p>Muster: State (Zustand), Kontext {@link ScreenFlow}, konkrete Zustände sind die 16
 * Bildschirmklassen, die {@link Screens} erzeugt.
 */
interface Screen {
    /** Dämpfung der Musik unter Pause, Ausrüstung, Bootskarte und Menüs aus der Pause (0 bis 1). */
    double PAUSE_MUSIC_DAMPING_SHARE = .72;

    /** Dämpfung der Musik unter den Auswahlbildschirmen des Tauchgangs (0 bis 1). */
    double CHOICE_MUSIC_DAMPING_SHARE = .45;

    /**
     * Zeichnet das Bordsystem des Bildschirms in das laufende Bild. Wechselt der Bildschirm dabei,
     * zeichnet dieser Bildschirm sein Bild trotzdem zu Ende.
     *
     * @param gui Oberfläche des laufenden Bildes
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden; nur diese beiden Bildschirme lesen den Wert
     */
    void draw(Gui gui, boolean inGameModal);

    /**
     * Wie stark die Musik unter diesem Bildschirm gedämpft klingt; ohne eigene Angabe gar nicht.
     *
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden
     * @return Dämpfung von 0 (keine) bis 1
     */
    default double musicDamping(boolean inGameModal) {
        return 0;
    }

    /**
     * Ob dieser Bildschirm über der angehaltenen Welt eines Tauchgangs liegt; ohne eigene Angabe
     * nicht. Das Spiel selbst zählt nicht dazu.
     *
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden
     * @return {@code true} für die Bildschirme des Tauchgangs und für Optionen oder Steuerung aus
     *     der Pause
     */
    default boolean overPausedRun(boolean inGameModal) {
        return false;
    }

    /**
     * Führt Escape auf diesem Bildschirm aus; ohne eigene Angabe zum Titel.
     *
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    default void escape(KeyContext context) {
        context.screens().title();
    }

    /**
     * Führt eine Taste auf diesem Bildschirm aus, nachdem das Bordsystem sie schon erhalten hat;
     * ohne eigene Angabe geschieht nichts.
     *
     * @param key gedrückte Taste
     * @param digit vor dem Bordsystem gelesene Nummer, Index ab 0; negativ ohne Nummer
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    default void key(KeyRouter.Press key, int digit, KeyContext context) {}

    /**
     * Ob dieser Bildschirm das laufende Spiel ohne Bordsystem darüber ist; ohne eigene Angabe
     * nicht.
     *
     * @return {@code true} nur für das Spiel
     */
    default boolean showsGame() {
        return false;
    }

    /**
     * Ob dieser Bildschirm ein Bordsystem zeigt, das Maus und Tasten bedient; ohne eigene Angabe
     * ja.
     *
     * @return {@code false} nur für das Spiel
     */
    default boolean showsPanel() {
        return true;
    }

    /**
     * Ob dieser Bildschirm der Titel ist; ohne eigene Angabe nicht.
     *
     * @return {@code true} nur für den Titel
     */
    default boolean showsTitle() {
        return false;
    }

    /**
     * Ob die Titelszene unter diesem Bildschirm abgedunkelt erscheint; ohne eigene Angabe ja.
     *
     * @return {@code false} nur für den Titel
     */
    default boolean dimsTitleScene() {
        return true;
    }

    /**
     * Ob dieser Bildschirm das Ergebnis eines Tauchgangs ist; ohne eigene Angabe nicht.
     *
     * @return {@code true} nur für das Ergebnis
     */
    default boolean showsOutcome() {
        return false;
    }

    /**
     * Ob dieser Bildschirm die Bootskarte ist; ohne eigene Angabe nicht.
     *
     * @return {@code true} nur für die Bootskarte
     */
    default boolean showsMap() {
        return false;
    }
}
