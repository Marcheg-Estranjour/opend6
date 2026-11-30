package fr.opend6.dice.domain;

public final class MultipleActions {

    private static final int PIPS_PER_DIE = 3;

    private MultipleActions() {
    }

    public static DieCode apply(DieCode dieCode, int actions) {
        int penalty = (actions - 1) * PIPS_PER_DIE;
        return DieCode.ofPips(dieCode.totalPips() - penalty);
    }
}