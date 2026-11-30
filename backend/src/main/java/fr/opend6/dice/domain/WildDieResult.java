package fr.opend6.dice.domain;

import java.util.List;

/**
 * Résultat d'un Dé Libre (p.97-98).
 * <ul>
 *   <li>2 à 5 : s'ajoute normalement ;</li>
 *   <li>6 : s'ajoute et on relance, tant que l'on obtient des 6 (explosion) ;</li>
 *   <li>1 au premier lancer : échec critique (un 1 après un 6 n'en est pas un).</li>
 * </ul>
 *
 * @param rolls      les valeurs successives obtenues (plusieurs si explosion)
 * @param criticalFailure vrai si le premier lancer vaut 1
 * @param counted        faux si la politique d'échec critique a retiré ce dé de la somme
 */
public record WildDieResult(List<Integer> rolls, boolean criticalFailure, boolean counted) {

    public WildDieResult {
        rolls = List.copyOf(rolls);
    }

    public int sum() {
        return rolls.stream().mapToInt(Integer::intValue).sum();
    }

    public int countedValue() {
        return counted ? sum() : 0;
    }

    public boolean exploded() {
        return rolls.size() > 1;
    }
}
