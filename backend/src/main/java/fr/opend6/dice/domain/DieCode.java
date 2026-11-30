package fr.opend6.dice.domain;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Code-Dé du Système D6 : un nombre de dés à six faces plus des « pips » (bonus fixes).
 * <p>
 * Règle (D6 intégral p.25) : 1D = 3 pips. Une valeur de +3 ou plus n'apparaît jamais
 * sur une fiche : elle est convertie en dés. Ex. 5D+4 devient 6D+1.
 * La forme est donc toujours normalisée : 0 &lt;= pips &lt;= 2.
 */
public record DieCode(int dice, int pips) implements Comparable<DieCode> {

    public static final int PIPS_PER_DIE = 3;
    public static final DieCode ZERO = new DieCode(0, 0);

    private static final Pattern FORMAT =
            Pattern.compile("^\\s*(\\d+)\\s*[dD]\\s*(?:([+-])\\s*(\\d+))?\\s*$");

    public DieCode {
        int total = dice * PIPS_PER_DIE + pips;
        if (total < 0) {
            throw new IllegalArgumentException("Un Code-Dé ne peut pas être négatif : " + dice + "D" + pips);
        }
        dice = total / PIPS_PER_DIE;
        pips = total % PIPS_PER_DIE;
    }

    public static DieCode ofDice(int dice) {
        return new DieCode(dice, 0);
    }

    /** Construit un Code-Dé à partir d'un nombre total de pips (1D = 3 pips). */
    public static DieCode ofPips(int totalPips) {
        return new DieCode(0, totalPips);
    }

    /** Analyse une notation du type "3D", "3D+2", "4d-1". */
    public static DieCode parse(String notation) {
        if (notation == null) {
            throw new IllegalArgumentException("Notation de Code-Dé absente");
        }
        Matcher m = FORMAT.matcher(notation);
        if (!m.matches()) {
            throw new IllegalArgumentException("Notation de Code-Dé invalide : '" + notation + "'");
        }
        int dice = Integer.parseInt(m.group(1));
        int pips = m.group(3) == null ? 0 : Integer.parseInt(m.group(3));
        if ("-".equals(m.group(2))) {
            pips = -pips;
        }
        return new DieCode(dice, pips);
    }

    public int totalPips() {
        return dice * PIPS_PER_DIE + pips;
    }

    public DieCode plus(DieCode other) {
        return ofPips(totalPips() + other.totalPips());
    }

    /** Soustraction bornée à 0D (un malus ne peut pas rendre un code négatif). */
    public DieCode minus(DieCode other) {
        return ofPips(Math.max(0, totalPips() - other.totalPips()));
    }

    /** Malus de N dés (actions multiples, compétence approchante...), borné à 0D. */
    public DieCode minusDice(int diceCount) {
        return minus(ofDice(diceCount));
    }

    /**
     * Valeur fixe d'un PNJ pour éviter un jet en opposition (p.101) :
     * dés x 3 + pips. Ex. 3D+1 donne 10,
     * qui refait le calcul de totalPips()
     */
    public int fixedValue() {
    	return dice * 3 + pips;
    }

    @Override
    public int compareTo(DieCode other) {
        return Integer.compare(totalPips(), other.totalPips());
    }

    @Override
    public String toString() {
        return pips == 0 ? dice + "D" : dice + "D+" + pips;
    }
}
