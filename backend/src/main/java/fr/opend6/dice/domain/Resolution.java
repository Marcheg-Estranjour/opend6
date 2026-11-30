package fr.opend6.dice.domain;

/**
 * Résolution d'un jet face à un niveau de difficulté, avec niveau de réussite / d'échec (p.101).
 *
 * @param success vrai si total >= difficulté
 * @param margin    total - difficulté (négative en cas d'échec)
 * @param degree    ampleur de la réussite ou de l'échec
 * @param tie  vrai si total == difficulté (option p.97 : le MJ peut faire relancer)
 */
public record Resolution(boolean success, int margin, SuccessDegree degree, boolean tie) {

    public static Resolution of(int total, int difficulty) {
        int margin = total - difficulty;
        return new Resolution(margin >= 0, margin, SuccessDegree.forMargin(Math.abs(margin)), margin == 0);
    }
}
