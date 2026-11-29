package snowride.io;

/** Saisie de l'utilisateur impossible à interpréter (choix de menu, identifiant inconnu...). */
public class SaisieInvalideException extends Exception {
    public SaisieInvalideException(String message) { super(message); }
}
