package fr.opend6.dice.domain;

/**
 * Échelle des niveaux de difficulté (D6 intégral p.93).
 */
public enum DifficultyLevel {
    VERY_EASY(1, 5, "Très facile", "Action que tout le monde peut réussir"),
    EASY(6, 10, "Facile", "À la portée d'un pratiquant occasionnel"),
    MODERATE(11, 15, "Moyen", "À la portée d'un professionnel"),
    DIFFICULT(16, 20, "Difficile", "À la portée d'un très bon professionnel"),
    VERY_DIFFICULT(21, 25, "Très difficile", "Quelques personnes dans une région la réussissent régulièrement"),
    HEROIC(26, 30, "Héroïque", "Quelques personnes dans un pays la réussissent régulièrement"),
    LEGENDARY(31, Integer.MAX_VALUE, "Légendaire", "Les meilleurs experts mondiaux pourraient échouer");

    private final int min;
    private final int max;
    private final String label;
    private final String description;

    DifficultyLevel(int min, int max, String label, String description) {
        this.min = min;
        this.max = max;
        this.label = label;
        this.description = description;
    }

    public static DifficultyLevel forValue(int value) {
        if (value < 1) {
            return VERY_EASY;
        }
        for (DifficultyLevel level : values()) {
            if (value >= level.min && value <= level.max) {
                return level;
            }
        }
        return LEGENDARY;
    }

    public int min() { return min; }
    public int max() { return max; }
    public String label() { return label; }
    public String description() { return description; }
}
