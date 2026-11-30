package fr.opend6.dice.infrastructure;

import java.security.SecureRandom;
import java.util.random.RandomGenerator;

import fr.opend6.dice.domain.RandomSource;

public final class SecureRandomSource implements RandomSource {

    private final RandomGenerator generator = new SecureRandom();

    @Override
    public int rollD6() {
        return generator.nextInt(1, 7);
    }
}