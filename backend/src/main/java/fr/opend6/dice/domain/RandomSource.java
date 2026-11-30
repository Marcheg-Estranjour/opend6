package fr.opend6.dice.domain;

import java.security.SecureRandom;
import java.util.random.RandomGenerator;

/**
 * Abstraction du lancer d'un d6. Permet d'injecter des résultats prédéfinis dans les tests.
 */
@FunctionalInterface
public interface RandomSource {

    /** @return une valeur entre 1 et 6 inclus */
    int rollD6();

    static RandomSource standard() {
        RandomGenerator generator = new SecureRandom();
        return () -> generator.nextInt(1, 7);
    }
}
