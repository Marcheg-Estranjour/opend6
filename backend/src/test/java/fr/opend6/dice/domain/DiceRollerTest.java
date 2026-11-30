package fr.opend6.dice.domain;

import org.junit.jupiter.api.Test;

import static fr.opend6.dice.domain.CriticalFailureRule.CANCEL_WILD_AND_HIGHEST;
import static fr.opend6.dice.domain.CriticalFailureRule.COUNT_AND_COMPLICATION;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiceRollerTest {

    private static RollResult roll(String code, RollOptions options, CriticalFailureRule rule, int... dice) {
        ScriptedDice source = new ScriptedDice(dice);
        RollResult result = new DiceRoller(source, rule).roll(DieCode.parse(code), options);
        assertThat(source.allConsumed()).as("tous les dés scriptés doivent être utilisés").isTrue();
        return result;
    }

    @Test
    void jet_simple_3D_plus_2() {
        // 2 dés normaux (4, 3) + Dé Libre (5) + 2 pips
        RollResult r = roll("3D+2", RollOptions.NONE, CANCEL_WILD_AND_HIGHEST, 4, 3, 5);
        assertThat(r.total()).isEqualTo(14);
        assertThat(r.normalDice()).containsExactly(4, 3);
        assertThat(r.wildDice()).hasSize(1);
        assertThat(r.criticalFailure()).isFalse();
    }

    @Test
    void de_libre_explose_sur_6_et_un_1_apres_un_6_n_est_pas_critique() {
        RollResult r = roll("2D", RollOptions.NONE, CANCEL_WILD_AND_HIGHEST, 2, 6, 6, 1);
        assertThat(r.wildDice().getFirst().rolls()).containsExactly(6, 6, 1);
        assertThat(r.criticalFailure()).isFalse();
        assertThat(r.total()).isEqualTo(2 + 13);
    }

    @Test
    void echec_critique_annule_le_de_libre_et_le_plus_haut() {
        RollResult r = roll("4D", RollOptions.NONE, CANCEL_WILD_AND_HIGHEST, 5, 6, 2, 1);
        assertThat(r.criticalFailure()).isTrue();
        assertThat(r.cancelledDice()).containsExactly(6);
        assertThat(r.normalDice()).containsExactlyInAnyOrder(5, 2);
        assertThat(r.total()).isEqualTo(7);
    }

    @Test
    void echec_critique_compte_normalement_en_mode_incident() {
        RollResult r = roll("4D", RollOptions.NONE, COUNT_AND_COMPLICATION, 5, 6, 2, 1);
        assertThat(r.criticalFailure()).isTrue();
        assertThat(r.cancelledDice()).isEmpty();
        assertThat(r.total()).isEqualTo(14);
    }

    @Test
    void code_1D_le_seul_de_est_le_de_libre() {
        RollResult r = roll("1D+1", RollOptions.NONE, CANCEL_WILD_AND_HIGHEST, 1);
        assertThat(r.normalDice()).isEmpty();
        assertThat(r.criticalFailure()).isTrue();
        assertThat(r.total()).isEqualTo(1); // seuls les pips restent
    }

    @Test
    void code_0D_seuls_les_pips_comptent() {
        RollResult r = roll("0D+2", RollOptions.NONE, CANCEL_WILD_AND_HIGHEST);
        assertThat(r.total()).isEqualTo(2);
    }

    @Test
    void point_de_personnage_ajoute_un_de_libre() {
        RollResult r = roll("2D", new RollOptions(true, false), CANCEL_WILD_AND_HIGHEST, 3, 4, 5);
        assertThat(r.wildDice()).hasSize(2);
        assertThat(r.total()).isEqualTo(12);
    }

    @Test
    void point_de_destin_double_les_des_mais_pas_les_pips() {
        // 3D+1 -> 6D+1 : 5 normaux + 1 libre
        RollResult r = roll("3D+1", new RollOptions(false, true), CANCEL_WILD_AND_HIGHEST, 1, 2, 3, 4, 5, 2);
        assertThat(r.dieCode().toString()).isEqualTo("6D+1");
        assertThat(r.wildDice()).hasSize(1);
        assertThat(r.total()).isEqualTo(15 + 2 + 1);
    }

    @Test
    void pp_et_pd_sont_incompatibles() {
        assertThatThrownBy(() -> new RollOptions(true, true)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void resolution_et_niveaux_de_reussite() {
        assertThat(Resolution.of(15, 15).success()).isTrue();
        assertThat(Resolution.of(15, 15).tie()).isTrue();
        assertThat(Resolution.of(15, 15).degree()).isEqualTo(SuccessDegree.MINIMAL);
        assertThat(Resolution.of(21, 15).degree()).isEqualTo(SuccessDegree.GOOD);
        assertThat(Resolution.of(5, 20).success()).isFalse();
        assertThat(Resolution.of(5, 20).degree()).isEqualTo(SuccessDegree.SPECTACULAR);
        assertThat(Resolution.of(40, 20).degree()).isEqualTo(SuccessDegree.MEMORABLE);
    }

    @Test
    void niveaux_de_difficulte() {
        assertThat(DifficultyLevel.forValue(12)).isEqualTo(DifficultyLevel.MODERATE);
        assertThat(DifficultyLevel.forValue(35)).isEqualTo(DifficultyLevel.LEGENDARY);
    }
}
