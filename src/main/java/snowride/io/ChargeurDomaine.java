package snowride.io;

import snowride.model.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Lit les fichiers d'un dossier de domaine (domaine.txt, points.txt, pistes.txt,
 * remontees.txt, etat.txt facultatif) et construit le Domaine.
 * Les fichiers sont en UTF-8 (un BOM éventuel est ignoré), champs séparés par « ; »,
 * les espaces autour des champs sont ignorés.
 * Les erreurs de forme arrêtent la lecture (FormatFichierException) ;
 * les règles de cohérence sont confiées au ValidateurDomaine.
 */
public class ChargeurDomaine {

    /** Une ligne utile d'un fichier, avec son numéro pour les messages d'erreur. */
    static class Ligne {
        final int numero; final String[] champs;
        Ligne(int numero, String[] champs) { this.numero = numero; this.champs = champs; }
    }

    public Domaine charger(Path dossier) throws FormatFichierException, DonneesIncoherentesException {
        ValidateurDomaine v = new ValidateurDomaine();
        Map<String, String> params = lireParametres(dossier.resolve("domaine.txt"));
        Map<Niveau, Integer> vitesses = new EnumMap<>(Niveau.class);
        for (Niveau n : Niveau.values()) {
            int vit = entier("domaine.txt", 0, "vitesse_" + n, params.getOrDefault("vitesse_" + n, ""));
            // une vitesse nulle donnerait une durée infinie : erreur signalée, valeur 1 pour continuer la lecture
            if (!v.positif(vit, "domaine.txt", "vitesse_" + n)) vit = 1;
            vitesses.put(n, vit);
        }
        Domaine d = new Domaine(params.getOrDefault("nom", dossier.getFileName().toString()));
        lirePoints(dossier.resolve("points.txt"), d, v);
        lirePistes(dossier.resolve("pistes.txt"), d, vitesses, v);
        lireRemontees(dossier.resolve("remontees.txt"), d, v);
        v.pointAcces(d);
        Path etat = dossier.resolve("etat.txt");
        if (Files.exists(etat)) new GestionEtat().appliquer(etat, d, v);
        v.valider();
        return d;
    }

    private void lirePoints(Path f, Domaine d, ValidateurDomaine v) throws FormatFichierException {
        for (Ligne l : lire(f, 5)) {
            String[] c = l.champs;
            String ou = "points.txt ligne " + l.numero;
            int alt = entier("points.txt", l.numero, "altitude_m", c[3]);
            if (!v.pointUnique(d, c[0], ou) | !v.booleen01(c[4], ou)) continue;
            boolean acces = c[4].equals("1");
            if (c[2].equals("POINT")) {
                d.ajouterPoint(new Point(c[0], c[1], alt, acces));
            } else {
                TypeBatiment t = v.valeurConnue(TypeBatiment.class, c[2], ou, "type");
                if (t != null) d.ajouterPoint(new Batiment(c[0], c[1], alt, acces, t));
            }
        }
    }

    private void lirePistes(Path f, Domaine d, Map<Niveau, Integer> vitesses, ValidateurDomaine v)
            throws FormatFichierException {
        for (Ligne l : lire(f, 7)) {
            String[] c = l.champs;
            String ou = "pistes.txt ligne " + l.numero;
            int lg = entier("pistes.txt", l.numero, "longueur_m", c[5]);
            Point o = v.pointExistant(d, c[2], ou), e = v.pointExistant(d, c[3], ou);
            Niveau niv = v.valeurConnue(Niveau.class, c[4], ou, "niveau");
            Etat et = v.valeurConnue(Etat.class, c[6], ou, "état");
            if (!v.segment(d, c[0], o, e, ou) || niv == null || et == null) continue;
            if (!v.positif(lg, ou, "longueur_m") || !v.descend(c[0], o, e, ou)) continue;
            d.ajouterSegment(new Piste(c[0], c[1], o, e, et, niv, lg, vitesses.get(niv)));
        }
    }

    private void lireRemontees(Path f, Domaine d, ValidateurDomaine v) throws FormatFichierException {
        for (Ligne l : lire(f, 9)) {
            String[] c = l.champs;
            String ou = "remontees.txt ligne " + l.numero;
            int duree = entier("remontees.txt", l.numero, "duree_s", c[5]);
            int attente = entier("remontees.txt", l.numero, "attente_s", c[6]);
            int capacite = entier("remontees.txt", l.numero, "capacite_h", c[8]);
            Point o = v.pointExistant(d, c[2], ou), e = v.pointExistant(d, c[3], ou);
            TypeRemontee t = v.valeurConnue(TypeRemontee.class, c[4], ou, "type");
            Etat et = v.valeurConnue(Etat.class, c[7], ou, "état");
            if (!v.segment(d, c[0], o, e, ou) || t == null || et == null) continue;
            if (!v.positif(duree, ou, "duree_s") || !v.positifOuNul(attente, ou, "attente_s")
                    || !v.positif(capacite, ou, "capacite_h") || !v.monte(c[0], o, e, ou)) continue;
            d.ajouterSegment(new Remontee(c[0], c[1], o, e, et, t, duree, attente, capacite));
        }
    }

    static int entier(String fichier, int ligne, String champ, String texte) throws FormatFichierException {
        try {
            return Integer.parseInt(texte.trim());
        } catch (NumberFormatException ex) {
            String ou = ligne > 0 ? fichier + " ligne " + ligne : fichier;
            throw new FormatFichierException(ou + " : " + champ + " « " + texte + " » n'est pas un entier");
        }
    }

    /** Lit un fichier CSV : ignore les commentaires (#), les lignes vides et la ligne d'en-tête. */
    static List<Ligne> lire(Path f, int nbColonnes) throws FormatFichierException {
        List<String> brut = lignesBrutes(f);
        List<Ligne> r = new ArrayList<>();
        boolean entete = true;
        for (int i = 0; i < brut.size(); i++) {
            String l = brut.get(i).strip();
            if (l.isEmpty() || l.startsWith("#")) continue;
            if (entete) { entete = false; continue; }
            String[] c = l.split(";", -1);
            for (int j = 0; j < c.length; j++) c[j] = c[j].strip();
            if (c.length != nbColonnes)
                throw new FormatFichierException(f.getFileName() + " ligne " + (i + 1) + " : "
                        + nbColonnes + " colonnes attendues, " + c.length + " lues");
            r.add(new Ligne(i + 1, c));
        }
        return r;
    }

    static List<String> lignesBrutes(Path f) throws FormatFichierException {
        if (!Files.exists(f)) throw new FormatFichierException(f.getFileName() + " : fichier absent");
        try {
            List<String> l = new ArrayList<>(Files.readAllLines(f, StandardCharsets.UTF_8));
            // BOM ajouté par certains éditeurs (Bloc-notes, Excel) en tête de fichier
            if (!l.isEmpty() && l.get(0).startsWith("\uFEFF")) l.set(0, l.get(0).substring(1));
            return l;
        } catch (IOException ex) {
            throw new FormatFichierException(f.getFileName() + " : lecture impossible (" + ex.getMessage() + ")");
        }
    }

    private Map<String, String> lireParametres(Path f) throws FormatFichierException {
        Map<String, String> m = new HashMap<>();
        for (String brut : lignesBrutes(f)) {
            String l = brut.strip();
            if (l.isEmpty() || l.startsWith("#") || !l.contains("=")) continue;
            String[] kv = l.split("=", 2);
            m.put(kv[0].trim(), kv[1].trim());
        }
        return m;
    }
}
