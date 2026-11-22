package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.GameService;

/**
 * Empfänger, auf die Escape und die Taste eines Bildschirms wirken: Bildschirmwechsel, Tauchgang im
 * Fenster und Anwendungsdienst.
 *
 * <p>Muster: Parameterobjekt der Zustände {@link Screen#escape(KeyContext)} und {@link
 * Screen#key(KeyRouter.Press, int, KeyContext)}, gebaut von {@link KeyRouter}.
 *
 * @param screens Bildschirmzustand des Fensters mit den Wechseln
 * @param session Tauchgang im Fenster mit Auftakt und Siegesszene
 * @param service Anwendungsdienst, etwa für die zuletzt gewählte Ausrüstung
 */
record KeyContext(ScreenFlow screens, RunSession session, GameService service) {}
