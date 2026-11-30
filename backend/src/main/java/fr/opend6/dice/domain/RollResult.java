package fr.opend6.dice.domain;

import java.util.List;

/**
 * Détail complet d'un jet, pour pouvoir l'afficher (animation, historique de partie...).
 *
 * @param dieCode     le Code-Dé effectivement lancé (après doublement éventuel par un PD)
 * @param normalDice valeurs des dés normaux retenus
 * @param cancelledDice valeurs des dés normaux annulés par un échec critique
 * @param wildDice  les Dés Libres (1 en temps normal, 2 avec un Point de Personnage)
 * @param pips       bonus fixe ajouté à la somme
 * @param total      somme finale
 */
public record RollResult(
        DieCode dieCode,
        List<Integer> normalDice,
        List<Integer> cancelledDice,
        List<WildDieResult> wildDice,
        int pips,
        int total) {

    public RollResult {
        normalDice = List.copyOf(normalDice);
        cancelledDice = List.copyOf(cancelledDice);
        wildDice = List.copyOf(wildDice);
    }

    public boolean criticalFailure() {
        return wildDice.stream().anyMatch(WildDieResult::criticalFailure);
    }

    /** Confronte le total à un niveau de difficulté (réussite si total >= difficulté, p.96). */
    public Resolution against(int difficulty) {
        return Resolution.of(total, difficulty);
    }
}
