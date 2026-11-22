package ch.zhaw.abyss.domain;

/**
 * Rezept einer Evolution: Ein ausgereiztes Upgrade verschmilzt mit einem installierten Partner.
 *
 * <p>Nicht zuständig für die Prüfung, ob eine Figur das Rezept erfüllt; sie steht samt
 * Kataloggrenze in {@link OfferGenerator#evolvable(Player, Item)}.
 *
 * @param base Upgrade, das auf seiner Höchststufe laut Katalog stehen muss
 * @param partner Upgrade, das mindestens einmal installiert sein muss
 */
record EvolutionRecipe(Item base, Item partner) {}
