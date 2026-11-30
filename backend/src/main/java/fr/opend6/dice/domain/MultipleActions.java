package fr.opend6.dice.domain;

public final class MultipleActions {

    private MultipleActions() {
    }

    public static DieCode apply(DieCode dieCode, int actions) {
        if (actions < 1) {
            throw new IllegalArgumentException("actions must be at least 1, got " + actions);
        }
        return dieCode.minusDice(actions - 1);
    }
}