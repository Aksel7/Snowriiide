package snowride.view;

/** L'entrée de l'utilisateur est terminée (fin de fichier, Ctrl+D) : le programme s'arrête proprement. */
public class FinDeSaisieException extends RuntimeException {
    public FinDeSaisieException() { super("Fin de la saisie"); }
}
