package fr.opend6.dice.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class RollOptionsTest {

    @Test
    void cannotSpendCharacterPointAndFatePointTogether() {
        assertThatThrownBy(() -> new RollOptions(true, true))
            .isInstanceOf(IllegalArgumentException.class);
    }
}