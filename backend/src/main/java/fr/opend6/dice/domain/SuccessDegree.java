package fr.opend6.dice.domain;

/**
 * Niveaux de réussite et d'échec (D6 intégral p.101), selon l'écart entre le jet et la difficulté.
 */
public enum SuccessDegree {
    MINIMAL(0, 0, "Réussite / échec minimal"),
    NORMAL(1, 4, "Réussite / échec normal"),
    GOOD(5, 8, "Belle réussite / bel échec"),
    SUPERIOR(9, 12, "Réussite de haut niveau / grand échec"),
    SPECTACULAR(13, 16, "Réussite / échec spectaculaire"),
    MEMORABLE(17, Integer.MAX_VALUE, "Restera dans les mémoires");

    private final int minMargin;
    private final int maxMargin;
    private final String label;

    SuccessDegree(int minMargin, int maxMargin, String label) {
        this.minMargin = minMargin;
        this.maxMargin = maxMargin;
        this.label = label;
    }

    public static SuccessDegree forMargin(int margin) {
        for (SuccessDegree d : values()) {
            if (margin >= d.minMargin && margin <= d.maxMargin) {
                return d;
            }
        }
        throw new IllegalArgumentException("Écart négatif : " + margin);
    }

    public String label() {
        return label;
    }
}
