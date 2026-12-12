package snowride.exceptions;

/**
 * Levée quand une saisie de l'utilisateur ou un critère de recherche est invalide.
 */
public class SaisieInvalideException extends Exception {
    public SaisieInvalideException(String message) {
        super(message);
    }
}
