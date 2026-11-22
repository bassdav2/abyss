package ch.zhaw.abyss.ui;

/**
 * Dienste des Fensters unter dem früheren Namen der Bildschirmschnittstelle; ohne eigene
 * Operationen.
 *
 * <p>Übergang: Die Angebotskarten ({@link OfferPresentation}, {@link CompactOfferCard}, {@link
 * LargeOfferCard}) nehmen noch diesen Typ. Nehmen sie {@link ScreenServices}, entfällt die
 * Schnittstelle.
 */
interface Navigator extends ScreenServices {}
