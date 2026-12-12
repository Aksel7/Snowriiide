package snowride.exceptions;

// l'utilisateur a tape un truc pas valable (point inconnu, niveau inconnu...)
public class SaisieInvalideException extends Exception {
    public SaisieInvalideException(String message) {
        super(message);
    }
}
