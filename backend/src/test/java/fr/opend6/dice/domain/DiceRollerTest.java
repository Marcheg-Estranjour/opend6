package fr.opend6.dice.domain;

import org.junit.jupiter.api.Test;

import static fr.opend6.dice.domain.CriticalFailureRule.CANCEL_WILD_AND_HIGHEST;
import static fr.opend6.dice.domain.CriticalFailureRule.COUNT_AND_COMPLICATION;
import static org.assertj.core.api.Assertions.assertThat;

class DiceRollerTest {

    private static RollResult roll(String code, RollOptions options, CriticalFailureRule rule, int... dice) {
        ScriptedDice source = new ScriptedDice(dice);
        RollResult result = new DiceRoller(source, rule).roll(DieCode.parse(code), options);
        assertThat(source.allConsumed()).as("tous les dés scriptés doivent être utilisés").isTrue();
        return result;
    }

    @Test
    void addsNormalDiceWildDieAndPips() {
        // 2 dés normaux (4, 3) + Dé Libre (5) + 2 pips
        RollResult result = roll("3D+2", RollOptions.NONE, CANCEL_WILD_AND_HIGHEST, 4, 3, 5);
        assertThat(result.total()).isEqualTo(14);
        assertThat(result.normalDice()).containsExactly(4, 3);
        assertThat(result.wildDice()).hasSize(1);
        assertThat(result.criticalFailure()).isFalse();
    }

    @Test
    void wildDieExplodesOnSixAndAOneAfterASixIsNotCritical() {
        RollResult result = roll("2D", RollOptions.NONE, CANCEL_WILD_AND_HIGHEST, 2, 6, 6, 1);
        assertThat(result.wildDice().getFirst().rolls()).containsExactly(6, 6, 1);
        assertThat(result.criticalFailure()).isFalse();
        assertThat(result.total()).isEqualTo(2 + 13);
    }

    @Test
    void criticalFailureCancelsWildDieAndHighestDie() {
        RollResult result = roll("4D", RollOptions.NONE, CANCEL_WILD_AND_HIGHEST, 5, 6, 2, 1);
        assertThat(result.criticalFailure()).isTrue();
        assertThat(result.cancelledDice()).containsExactly(6);
        assertThat(result.normalDice()).containsExactlyInAnyOrder(5, 2);
        assertThat(result.total()).isEqualTo(7);
    }

    @Test
    void criticalFailureCountsNormallyWithComplicationRule() {
        RollResult result = roll("4D", RollOptions.NONE, COUNT_AND_COMPLICATION, 5, 6, 2, 1);
        assertThat(result.criticalFailure()).isTrue();
        assertThat(result.cancelledDice()).isEmpty();
        assertThat(result.total()).isEqualTo(14);
    }

    @Test
    void withOneDieTheOnlyDieIsTheWildDie() {
        RollResult result = roll("1D+1", RollOptions.NONE, CANCEL_WILD_AND_HIGHEST, 1);
        assertThat(result.normalDice()).isEmpty();
        assertThat(result.criticalFailure()).isTrue();
        assertThat(result.total()).isEqualTo(1); // seuls les pips restent
    }

    @Test
    void withZeroDiceOnlyPipsCount() {
        RollResult result = roll("0D+2", RollOptions.NONE, CANCEL_WILD_AND_HIGHEST);
        assertThat(result.total()).isEqualTo(2);
    }

    @Test
    void characterPointAddsAWildDie() {
        RollResult result = roll("2D", new RollOptions(true, false), CANCEL_WILD_AND_HIGHEST, 3, 4, 5);
        assertThat(result.wildDice()).hasSize(2);
        assertThat(result.total()).isEqualTo(12);
    }

    @Test
    void fatePointDoublesDiceButNotPips() {
        // 3D+1 -> 6D+1 : 5 normaux + 1 libre
        RollResult result = roll("3D+1", new RollOptions(false, true), CANCEL_WILD_AND_HIGHEST, 1, 2, 3, 4, 5, 2);
        assertThat(result.dieCode().toString()).isEqualTo("6D+1");
        assertThat(result.wildDice()).hasSize(1);
        assertThat(result.total()).isEqualTo(15 + 2 + 1);
    }
}
