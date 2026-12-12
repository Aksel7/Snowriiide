package snowride.exceptions;

/**
 * Levée quand un fichier de données est absent ou mal formé
 * (mauvais nombre de colonnes, nombre illisible...).
 */
public class FormatFichierException extends Exception {
    private final String fichier;
    private final int ligne;

    /**
     * @param fichier nom du fichier concerné
     * @param ligne   numéro de ligne (1 = en-tête), 0 si l'erreur concerne le fichier entier
     * @param message description de l'erreur
     */
    public FormatFichierException(String fichier, int ligne, String message) {
        super(fichier + (ligne > 0 ? ", ligne " + ligne : "") + " : " + message);
        this.fichier = fichier;
        this.ligne = ligne;
    }

    public String getFichier() { return fichier; }
    public int getLigne() { return ligne; }
}
