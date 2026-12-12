package snowride.donnees;

import snowride.exceptions.FormatFichierException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Lecture des fichiers CSV du projet : séparateur « ; », UTF-8, première ligne = en-tête.
 * Les lignes vides et les lignes commençant par # sont ignorées, les espaces autour
 * des champs sont supprimés.
 */
class LecteurCsv {

    /** Une ligne de données avec son numéro dans le fichier (pour les messages d'erreur). */
    static class Ligne {
        final int numero;
        final String[] champs;

        Ligne(int numero, String[] champs) {
            this.numero = numero;
            this.champs = champs;
        }
    }

    /**
     * Lit un fichier CSV et vérifie le nombre de colonnes de chaque ligne.
     *
     * @param chemin       fichier à lire
     * @param nbColonnes   nombre de colonnes attendu
     * @param obligatoire  si faux, un fichier absent donne une liste vide
     * @throws FormatFichierException si le fichier est absent (et obligatoire) ou mal formé
     */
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
        for (int i = 1; i < lignes.size(); i++) {          // i = 0 : en-tête
            String l = lignes.get(i).replace("﻿", "").trim();
            if (l.isEmpty() || l.startsWith("#")) continue;
            String[] champs = l.split(";", -1);
            for (int k = 0; k < champs.length; k++) champs[k] = champs[k].trim();
            if (champs.length != nbColonnes)
                throw new FormatFichierException(nom, i + 1,
                        nbColonnes + " colonnes attendues, " + champs.length + " trouvées");
            res.add(new Ligne(i + 1, champs));
        }
        return res;
    }

    /** Convertit un champ en nombre réel, avec un message clair en cas d'erreur. */
    static double reel(String texte, String fichier, int ligne, String colonne) throws FormatFichierException {
        try {
            return Double.parseDouble(texte.replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new FormatFichierException(fichier, ligne, colonne + " doit être un nombre (lu : \"" + texte + "\")");
        }
    }

    /** Convertit un champ en entier, avec un message clair en cas d'erreur. */
    static int entier(String texte, String fichier, int ligne, String colonne) throws FormatFichierException {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            throw new FormatFichierException(fichier, ligne, colonne + " doit être un entier (lu : \"" + texte + "\")");
        }
    }
}
