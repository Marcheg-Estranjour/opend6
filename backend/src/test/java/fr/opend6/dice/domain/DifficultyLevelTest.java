package fr.opend6.dice.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DifficultyLevelTest {

    @Test
    void findsTheLevelContainingTheValue() {
        assertThat(DifficultyLevel.forValue(12)).isEqualTo(DifficultyLevel.MODERATE);
        assertThat(DifficultyLevel.forValue(35)).isEqualTo(DifficultyLevel.LEGENDARY);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -3})
    void valuesBelowOneAreVeryEasy(int value) {
        assertThat(DifficultyLevel.forValue(value)).isEqualTo(DifficultyLevel.VERY_EASY);
    }
}