package fr.opend6.dice.domain;

/**
 * Les deux options proposées par le D6 intégral (p.98) quand le Dé Libre fait 1 au premier lancer.
 */
public enum CriticalFailureRule {
    /** Le Dé Libre ne compte pas et annule en plus le dé normal le plus élevé. */
    CANCEL_WILD_AND_HIGHEST,
    /** Le Dé Libre compte normalement, mais un incident imprévu survient (à la charge du MJ). */
    COUNT_AND_COMPLICATION
}
