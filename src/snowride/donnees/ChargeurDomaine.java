package snowride.donnees;

import snowride.exceptions.DonneesIncoherentesException;
import snowride.exceptions.FormatFichierException;
import snowride.modele.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Construit un Domaine à partir d'un dossier de fichiers texte :
 * domaine.txt (clé=valeur), points.txt, pistes.txt, remontees.txt et etat.txt (facultatif).
 * Après la lecture, le domaine est vérifié par ValidateurDomaine puis l'état sauvegardé
 * est appliqué par GestionEtat.
 *
 * <pre>
 * points.txt    : id;nom;type;altitude;acces
 * pistes.txt    : id;nom;depart;arrivee;niveau;longueur;etat
 * remontees.txt : id;nom;depart;arrivee;type;duree;attente;etat;capacite_h
 * etat.txt      : type;id;etat
 * </pre>
 */
public class ChargeurDomaine {

    /**
     * Charge, valide et applique l'état du domaine contenu dans le dossier.
     *
     * @throws FormatFichierException       fichier absent ou mal formé
     * @throws DonneesIncoherentesException données incohérentes
     */
    public Domaine charger(Path dossier) throws FormatFichierException, DonneesIncoherentesException {
        Domaine d = lireParametres(dossier);
        lirePoints(dossier, d);
        lirePistes(dossier, d);
        lireRemontees(dossier, d);
        new ValidateurDomaine().valider(d);
        new GestionEtat().appliquer(d, dossier.resolve("etat.txt"));
        return d;
    }

    private Domaine lireParametres(Path dossier) throws FormatFichierException {
        Path f = dossier.resolve("domaine.txt");
        String nom = dossier.getFileName().toString();
        if (!Files.exists(f)) throw new FormatFichierException("domaine.txt", 0, "fichier introuvable");
        List<String> lignes;
        try {
            lignes = Files.readAllLines(f, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new FormatFichierException("domaine.txt", 0, "lecture impossible");
        }
        Domaine d = null;
        String[][] cles = {{"vitesseVerte", "VERTE"}, {"vitesseBleu", "BLEUE"}, {"vitesseRouge", "ROUGE"}, {"vitesseNoire", "NOIRE"}};
        double[] vitesses = new double[4];
        for (int i = 0; i < lignes.size(); i++) {
            String l = lignes.get(i).replace("﻿", "").trim();
            if (l.isEmpty() || l.startsWith("#")) continue;
            int egal = l.indexOf('=');
            if (egal < 0) throw new FormatFichierException("domaine.txt", i + 1, "ligne cle=valeur attendue");
            String cle = l.substring(0, egal).trim();
            String val = l.substring(egal + 1).trim();
            if (cle.equals("nom")) nom = val;
            for (int k = 0; k < 4; k++)
                if (cle.equals(cles[k][0])) vitesses[k] = LecteurCsv.reel(val, "domaine.txt", i + 1, cle);
        }
        d = new Domaine(nom);
        for (int k = 0; k < 4; k++)
            if (vitesses[k] != 0) d.setVitesse(Niveau.valueOf(cles[k][1]), vitesses[k]);
        return d;
    }

    private void lirePoints(Path dossier, Domaine d) throws FormatFichierException, DonneesIncoherentesException {
        for (LecteurCsv.Ligne l : LecteurCsv.lire(dossier.resolve("points.txt"), 5, true)) {
            String[] c = l.champs;
            int alt = LecteurCsv.entier(c[3], "points.txt", l.numero, "altitude");
            boolean acces = c[4].equalsIgnoreCase("OUI") || c[4].equalsIgnoreCase("TRUE");
            if (!acces && !c[4].equalsIgnoreCase("NON") && !c[4].equalsIgnoreCase("FALSE"))
                throw new FormatFichierException("points.txt", l.numero, "acces doit valoir OUI ou NON");
            Point p = Batiment.estTypeBatiment(c[2])
                    ? new Batiment(c[0], c[1], c[2].toUpperCase(), alt, acces)
                    : new Point(c[0], c[1], c[2].toUpperCase(), alt, acces);
            d.ajouterPoint(p);
        }
    }

    private Point point(Domaine d, String id, String segment, String fichier, int ligne) throws DonneesIncoherentesException {
        Point p = d.getPoint(id);
        if (p == null)
            throw new DonneesIncoherentesException(fichier + ", ligne " + ligne + " : le segment " + segment
                    + " utilise le point " + id + " qui n'existe pas");
        return p;
    }

    private Etat etat(String texte, String fichier, int ligne) throws DonneesIncoherentesException {
        Etat e = Etat.depuisTexte(texte);
        if (e == null)
            throw new DonneesIncoherentesException(fichier + ", ligne " + ligne + " : état inconnu \"" + texte + "\"");
        return e;
    }

    private void lirePistes(Path dossier, Domaine d) throws FormatFichierException, DonneesIncoherentesException {
        for (LecteurCsv.Ligne l : LecteurCsv.lire(dossier.resolve("pistes.txt"), 7, true)) {
            String[] c = l.champs;
            Niveau niveau = Niveau.depuisTexte(c[4]);
            if (niveau == null)
                throw new DonneesIncoherentesException("pistes.txt, ligne " + l.numero + " : niveau inconnu \"" + c[4] + "\"");
            double longueur = LecteurCsv.reel(c[5], "pistes.txt", l.numero, "longueur");
            d.ajouterSegment(new Piste(c[0], c[1], point(d, c[2], c[0], "pistes.txt", l.numero),
                    point(d, c[3], c[0], "pistes.txt", l.numero), niveau, longueur, etat(c[6], "pistes.txt", l.numero)));
        }
    }

    private void lireRemontees(Path dossier, Domaine d) throws FormatFichierException, DonneesIncoherentesException {
        for (LecteurCsv.Ligne l : LecteurCsv.lire(dossier.resolve("remontees.txt"), 9, true)) {
            String[] c = l.champs;
            TypeRemontee type = TypeRemontee.depuisTexte(c[4]);
            if (type == null)
                throw new DonneesIncoherentesException("remontees.txt, ligne " + l.numero + " : type inconnu \"" + c[4] + "\"");
            double duree = LecteurCsv.reel(c[5], "remontees.txt", l.numero, "duree");
            double attente = LecteurCsv.reel(c[6], "remontees.txt", l.numero, "attente");
            int capacite = LecteurCsv.entier(c[8], "remontees.txt", l.numero, "capacite_h");
            d.ajouterSegment(new Remontee(c[0], c[1], point(d, c[2], c[0], "remontees.txt", l.numero),
                    point(d, c[3], c[0], "remontees.txt", l.numero), type, duree, attente,
                    etat(c[7], "remontees.txt", l.numero), capacite));
        }
    }
}
