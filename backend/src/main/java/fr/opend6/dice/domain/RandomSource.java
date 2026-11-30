package fr.opend6.dice.domain;

@FunctionalInterface
public interface RandomSource {

    /** Renvoie une valeur entre 1 et 6. */
    int rollD6();
}