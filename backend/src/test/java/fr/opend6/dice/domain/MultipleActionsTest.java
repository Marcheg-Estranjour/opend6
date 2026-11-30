package fr.opend6.dice.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MultipleActionsTest {

    private static final DieCode FIVE_D_PLUS_ONE = DieCode.ofPips(16);

    @Test
    void singleActionKeepsTheDieCode() {
        assertThat(MultipleActions.apply(FIVE_D_PLUS_ONE, 1))
            .isEqualTo(FIVE_D_PLUS_ONE);
    }
    
    @Test
    void eachExtraActionRemovesOneDie() {
        assertThat(MultipleActions.apply(FIVE_D_PLUS_ONE, 3))
            .isEqualTo(DieCode.ofPips(10)); // 3D+1, exemple p. 100
    }
    
    @Test
    void penaltyNeverGoesBelowZeroDice() {
        DieCode oneDPlusTwo = DieCode.ofPips(5);

        assertThat(MultipleActions.apply(oneDPlusTwo, 4))
            .isEqualTo(DieCode.ofPips(0));
    }
    
    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsLessThanOneAction(int actions) {
        assertThatThrownBy(() -> MultipleActions.apply(FIVE_D_PLUS_ONE, actions))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("at least 1");
    }
}