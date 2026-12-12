package snowride.exceptions;

// fichier manquant ou mal ecrit (mauvais nb de colonnes, texte au lieu d'un nombre...)
public class FormatFichierException extends Exception {
    private final String fichier;
    private final int ligne;   // 0 si c'est le fichier entier qui pose probleme

    public FormatFichierException(String fichier, int ligne, String message) {
        // ex : "pistes.txt, ligne 4 : 7 colonnes attendues, 6 trouvées"
        super(fichier + (ligne > 0 ? ", ligne " + ligne : "") + " : " + message);
        this.fichier = fichier;
        this.ligne = ligne;
    }

    public String getFichier() { return fichier; }
    public int getLigne() { return ligne; }
}
