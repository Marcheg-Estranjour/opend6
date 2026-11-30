package fr.opend6.dice.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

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
}