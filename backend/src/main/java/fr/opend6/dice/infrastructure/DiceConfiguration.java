package fr.opend6.dice.infrastructure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import fr.opend6.dice.domain.CriticalFailureRule;
import fr.opend6.dice.domain.DiceRoller;
import fr.opend6.dice.domain.RandomSource;

@Configuration
public class DiceConfiguration {

    @Bean
    RandomSource randomSource() {
        return new SecureRandomSource();
    }

    @Bean
    DiceRoller diceRoller(
            RandomSource randomSource,
            @Value("${opend6.dice.critical-failure-rule:CANCEL_WILD_AND_HIGHEST}")
            CriticalFailureRule rule) {
        return new DiceRoller(randomSource, rule);
    }
}