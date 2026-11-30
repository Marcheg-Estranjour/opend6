package fr.opend6.dice.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ResolutionTest {

    @Test
    void reachingTheDifficultyExactlyIsAMinimalSuccess() {
        Resolution resolution = Resolution.of(15, 15);
        assertThat(resolution.success()).isTrue();
        assertThat(resolution.tie()).isTrue();
        assertThat(resolution.degree()).isEqualTo(SuccessDegree.MINIMAL);
    }

    @Test
    void degreeDependsOnTheMargin() {
        assertThat(Resolution.of(21, 15).degree()).isEqualTo(SuccessDegree.GOOD);
        assertThat(Resolution.of(40, 20).degree()).isEqualTo(SuccessDegree.MEMORABLE);
    }

    @Test
    void failureAlsoHasADegree() {
        Resolution resolution = Resolution.of(5, 20);
        assertThat(resolution.success()).isFalse();
        assertThat(resolution.degree()).isEqualTo(SuccessDegree.SPECTACULAR);
    }
}