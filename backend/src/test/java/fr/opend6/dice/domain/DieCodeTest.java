package fr.opend6.dice.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import fr.opend6.dice.domain.DieCode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DieCodeTest {

    @ParameterizedTest
    @CsvSource({
            "3D,      3, 0",
            "3D+2,    3, 2",
            "5D+4,    6, 1",   // exemple du livre p.25
            "4d-1,    3, 2",
            "' 2D + 1 ', 2, 1"
    })
    void analyse_et_normalise(String notation, int des, int pips) {
        DieCode code = DieCode.parse(notation);
        assertThat(code.dice()).isEqualTo(des);
        assertThat(code.pips()).isEqualTo(pips);
    }

    @Test
    void addition_exemple_medecine_p25() {
        // Savoir 3D+2 + 2D+2 dépensés en Médecine = 5D+4 = 6D+1
        assertThat(DieCode.parse("3D+2").plus(DieCode.parse("2D+2"))).isEqualTo(DieCode.parse("6D+1"));
    }

    @Test
    void malus_borne_a_zero() {
        assertThat(DieCode.parse("1D+1").minusDice(2)).isEqualTo(DieCode.ZERO);
        assertThat(DieCode.parse("5D+1").minusDice(2).toString()).isEqualTo("3D+1"); // exemple p.100
    }

    @Test
    void valeur_fixe_pnj_p101() {
        assertThat(DieCode.parse("3D+1").fixedValue()).isEqualTo(10);
    }

    @Test
    void affichage() {
        assertThat(DieCode.ofDice(4).toString()).isEqualTo("4D");
        assertThat(new DieCode(2, 4).toString()).isEqualTo("3D+1");
    }

    @Test
    void notation_invalide() {
        assertThatThrownBy(() -> DieCode.parse("trois dés")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new DieCode(0, -1)).isInstanceOf(IllegalArgumentException.class);
    }
}
