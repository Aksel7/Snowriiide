package snowride.io;

/** Fichier absent ou mal formé (colonne manquante, valeur non numérique). Arrête la lecture. */
public class FormatFichierException extends Exception {
    public FormatFichierException(String message) { super(message); }
}
