package fr.opend6.dice.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Moteur de jet du Système D6 (chapitre 3).
 * <p>
 * Pour un Code-Dé XD+Y : on lance X dés dont exactement un Dé Libre, on additionne, on ajoute Y.
 * <ul>
 *   <li>Point de Destin : on lance 2X dés (toujours un seul Dé Libre) ;</li>
 *   <li>Point de Personnage : on lance un Dé Libre supplémentaire ;</li>
 *   <li>si le code vaut 1D, l'unique dé est le Dé Libre ;</li>
 *   <li>si le code vaut 0D (après malus), seuls les pips comptent.</li>
 * </ul>
 * Classe sans état ni dépendance à Spring : le domaine reste testable isolément.
 */
public class DiceRoller {

    private final RandomSource source;
    private final CriticalFailureRule rule;

    public DiceRoller(RandomSource source, CriticalFailureRule rule) {
        this.source = source;
        this.rule = rule;
    }

    public RollResult roll(DieCode code) {
        return roll(code, RollOptions.NONE);
    }

    public RollResult roll(DieCode code, RollOptions options) {
        int diceCount = options.spendFatePoint() ? code.dice() * 2 : code.dice();
        DieCode rolledCode = new DieCode(diceCount, code.pips());

        if (diceCount == 0) {
            return new RollResult(rolledCode, List.of(), List.of(), List.of(), code.pips(), code.pips());
        }

        List<Integer> normalDice = new ArrayList<>();
        for (int i = 0; i < diceCount - 1; i++) {
            normalDice.add(source.rollD6());
        }

        int wildDiceCount = options.spendCharacterPoint() ? 2 : 1;
        List<WildDieResult> wildDice = new ArrayList<>();
        List<Integer> cancelledDice = new ArrayList<>();

        for (int i = 0; i < wildDiceCount; i++) {
            WildDieResult wildDie = rollWildDie();
            if (wildDie.criticalFailure() && rule == CriticalFailureRule.CANCEL_WILD_AND_HIGHEST) {
                wildDie = new WildDieResult(wildDie.rolls(), true, false);
                normalDice.stream()
                        .max(Comparator.naturalOrder())
                        .ifPresent(highest -> {
                            normalDice.remove(highest); // retire une occurrence (Integer, pas index)
                            cancelledDice.add(highest);
                        });
            }
            wildDice.add(wildDie);
        }

        int total = normalDice.stream().mapToInt(Integer::intValue).sum()
                + wildDice.stream().mapToInt(WildDieResult::countedValue).sum()
                + code.pips();

        return new RollResult(rolledCode, normalDice, cancelledDice, wildDice, code.pips(), total);
    }

    private WildDieResult rollWildDie() {
        List<Integer> rolls = new ArrayList<>();
        int value = source.rollD6();
        rolls.add(value);
        boolean criticalFailure = value == 1;
        while (value == 6) {
            value = source.rollD6();
            rolls.add(value);
        }
        return new WildDieResult(rolls, criticalFailure, true);
    }
}
