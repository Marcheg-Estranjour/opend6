package fr.opend6.dice.infrastructure;

import fr.opend6.dice.domain.DiceRoller;
import fr.opend6.dice.domain.CriticalFailureRule;
import fr.opend6.dice.domain.RandomSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DiceConfiguration {

    @Bean
    public DiceRoller lanceurDeDes(
            @Value("${opend6.dice.critical-failure-rule:CANCEL_WILD_AND_HIGHEST}")
            CriticalFailureRule politique) {
        return new DiceRoller(RandomSource.standard(), politique);
    }
}