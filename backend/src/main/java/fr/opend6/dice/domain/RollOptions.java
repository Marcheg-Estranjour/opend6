package fr.opend6.dice.domain;

/**
 * Options décidées par le joueur AVANT le jet (p.98).
 *
 * @param spendCharacterPoint dépenser un PP : lance un Dé Libre supplémentaire
 * @param spendFatePoint     dépenser un PD : lance le double du nombre habituel de dés
 */
public record RollOptions(boolean spendCharacterPoint, boolean spendFatePoint) {

    public static final RollOptions NONE = new RollOptions(false, false);

    public RollOptions {
        if (spendCharacterPoint && spendFatePoint) {
            throw new IllegalArgumentException(
                    "Impossible de dépenser à la fois un Point de Personnage et un Point de Destin sur un même jet");
        }
    }
}
