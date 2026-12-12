package snowride.donnees;

import snowride.exceptions.FormatFichierException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// lecture des csv du projet : separateur ";", en UTF-8, 1ere ligne = en-tete, # = commentaire
class LecteurCsv {

    static class Ligne {
        final int numero;        // pour pouvoir citer la ligne dans les erreurs
        final String[] champs;

        Ligne(int numero, String[] champs) {
            this.numero = numero;
            this.champs = champs;
        }
    }

    // si le fichier est pas obligatoire et qu'il existe pas on renvoie une liste vide
    static List<Ligne> lire(Path chemin, int nbColonnes, boolean obligatoire) throws FormatFichierException {
        String nom = chemin.getFileName().toString();
        List<Ligne> res = new ArrayList<>();
        if (!Files.exists(chemin)) {
            if (obligatoire) throw new FormatFichierException(nom, 0, "fichier introuvable");
            return res;
        }
        List<String> lignes;
        try {
            lignes = Files.readAllLines(chemin, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new FormatFichierException(nom, 0, "lecture impossible (" + e.getMessage() + ")");
        }
        for (int i = 1; i < lignes.size(); i++) {          // on saute l'en-tete
            String l = lignes.get(i).replace("\uFEFF", "").trim();
            if (l.isEmpty() || l.startsWith("#")) continue;
            // le -1 garde les colonnes vides a la fin ("a;b;" fait bien 3 colonnes)
            String[] champs = l.split(";", -1);
            for (int k = 0; k < champs.length; k++) champs[k] = champs[k].trim();
            if (champs.length != nbColonnes)
                throw new FormatFichierException(nom, i + 1,
                        nbColonnes + " colonnes attendues, " + champs.length + " trouvées");
            res.add(new Ligne(i + 1, champs));   // +1 pour compter les lignes a partir de 1
        }
        return res;
    }

    // accepte 2,5 et 2.5
    static double reel(String texte, String fichier, int ligne, String colonne) throws FormatFichierException {
        try {
            return Double.parseDouble(texte.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new FormatFichierException(fichier, ligne, colonne + " doit être un nombre (lu : \"" + texte + "\")");
        }
    }

    static int entier(String texte, String fichier, int ligne, String colonne) throws FormatFichierException {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            throw new FormatFichierException(fichier, ligne, colonne + " doit être un entier (lu : \"" + texte + "\")");
        }
    }
}
