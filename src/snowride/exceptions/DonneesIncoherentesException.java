package snowride.exceptions;

// fichier bien ecrit mais contenu qui a pas de sens (id en double, point inconnu, longueur negative...)
public class DonneesIncoherentesException extends Exception {
    public DonneesIncoherentesException(String message) {
        super(message);
    }
}
