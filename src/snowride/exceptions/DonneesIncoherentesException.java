package snowride.exceptions;

/**
 * Levée quand les données sont bien formées mais incohérentes
 * (identifiant dupliqué, référence vers un point inexistant, valeur impossible...).
 */
public class DonneesIncoherentesException extends Exception {
    public DonneesIncoherentesException(String message) {
        super(message);
    }
}
