package snowride.io;

import snowride.model.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Charge un domaine depuis un dossier : domaine.txt, points.txt, pistes.txt, remontees.txt
 * et, s'il existe, etat.txt. Applique les règles de validation du rendu 3.
 */
public class ChargeurDomaine {
    private final List<String> erreurs = new ArrayList<>();

    /** Une ligne utile d'un fichier, avec son numéro pour les messages d'erreur. */
    private static class Ligne {
        final int numero; final String[] champs;
        Ligne(int numero, String[] champs) { this.numero = numero; this.champs = champs; }
    }

    public Domaine charger(Path dossier) throws FormatFichierException, DonneesIncoherentesException {
        erreurs.clear();
        Map<String, String> params = lireParametres(dossier.resolve("domaine.txt"));
        Map<Niveau, Integer> vitesses = new EnumMap<>(Niveau.class);
        for (Niveau n : Niveau.values())
            vitesses.put(n, entier("domaine.txt", 0, "vitesse_" + n, params.getOrDefault("vitesse_" + n, "")));
        Domaine d = new Domaine(params.getOrDefault("nom", dossier.getFileName().toString()));
        lirePoints(dossier.resolve("points.txt"), d);
        lirePistes(dossier.resolve("pistes.txt"), d, vitesses);
        lireRemontees(dossier.resolve("remontees.txt"), d);
        if (d.pointsAcces().isEmpty()) erreurs.add("points.txt : aucun point d'accès");
        Path etat = dossier.resolve("etat.txt");
        if (Files.exists(etat)) new GestionEtat().appliquer(etat, d, erreurs);
        if (!erreurs.isEmpty()) throw new DonneesIncoherentesException(erreurs);
        return d;
    }

    private void lirePoints(Path f, Domaine d) throws FormatFichierException {
        for (Ligne l : lire(f, 5)) {
            String[] c = l.champs;
            String nomF = "points.txt ligne " + l.numero;
            if (d.trouverPoint(c[0]) != null) { erreurs.add(nomF + " : identifiant " + c[0] + " en double"); continue; }
            int alt = entier("points.txt", l.numero, "altitude_m", c[3]);
            if (!c[4].equals("0") && !c[4].equals("1")) erreurs.add(nomF + " : acces doit valoir 0 ou 1");
            boolean acces = c[4].equals("1");
            if (c[2].equals("POINT")) d.ajouterPoint(new Point(c[0], c[1], alt, acces));
            else {
                TypeBatiment t = valeur(TypeBatiment.class, c[2], nomF, "type");
                if (t != null) d.ajouterPoint(new Batiment(c[0], c[1], alt, acces, t));
            }
        }
    }

    private void lirePistes(Path f, Domaine d, Map<Niveau, Integer> vitesses) throws FormatFichierException {
        for (Ligne l : lire(f, 7)) {
            String[] c = l.champs;
            String nomF = "pistes.txt ligne " + l.numero;
            int lg = entier("pistes.txt", l.numero, "longueur_m", c[5]);
            Point o = point(d, c[2], nomF), e = point(d, c[3], nomF);
            Niveau niv = valeur(Niveau.class, c[4], nomF, "niveau");
            Etat et = valeur(Etat.class, c[6], nomF, "état");
            if (!verifierSegment(d, c[0], o, e, nomF) || niv == null || et == null) continue;
            if (lg <= 0) { erreurs.add(nomF + " : longueur_m doit être > 0"); continue; }
            if (o.getAltitude() <= e.getAltitude()) {
                erreurs.add(nomF + " : la piste " + c[0] + " ne descend pas (" + o.getAltitude() + " m → " + e.getAltitude() + " m)");
                continue;
            }
            d.ajouterSegment(new Piste(c[0], c[1], o, e, et, niv, lg, vitesses.get(niv)));
        }
    }

    private void lireRemontees(Path f, Domaine d) throws FormatFichierException {
        for (Ligne l : lire(f, 8)) {
            String[] c = l.champs;
            String nomF = "remontees.txt ligne " + l.numero;
            int duree = entier("remontees.txt", l.numero, "duree_s", c[5]);
            int attente = entier("remontees.txt", l.numero, "attente_s", c[6]);
            Point o = point(d, c[2], nomF), e = point(d, c[3], nomF);
            TypeRemontee t = valeur(TypeRemontee.class, c[4], nomF, "type");
            Etat et = valeur(Etat.class, c[7], nomF, "état");
            if (!verifierSegment(d, c[0], o, e, nomF) || t == null || et == null) continue;
            if (duree <= 0) { erreurs.add(nomF + " : duree_s doit être > 0 (lu " + duree + ")"); continue; }
            if (attente < 0) { erreurs.add(nomF + " : attente_s ne peut pas être négative"); continue; }
            if (o.getAltitude() >= e.getAltitude()) {
                erreurs.add(nomF + " : la remontée " + c[0] + " ne monte pas (" + o.getAltitude() + " m → " + e.getAltitude() + " m)");
                continue;
            }
            d.ajouterSegment(new Remontee(c[0], c[1], o, e, et, t, duree, attente));
        }
    }

    /** Vérifie l'identifiant unique, les deux points existants et différents. */
    private boolean verifierSegment(Domaine d, String id, Point o, Point e, String nomF) {
        boolean ok = true;
        if (d.trouverSegment(id) != null) { erreurs.add(nomF + " : identifiant " + id + " en double"); ok = false; }
        if (o == null || e == null) return false;
        if (o == e) { erreurs.add(nomF + " : départ et arrivée identiques"); ok = false; }
        return ok;
    }

    private Point point(Domaine d, String id, String nomF) {
        Point p = d.trouverPoint(id);
        if (p == null) erreurs.add(nomF + " : point " + id + " inconnu");
        return p;
    }

    private <E extends Enum<E>> E valeur(Class<E> type, String texte, String nomF, String champ) {
        try {
            return Enum.valueOf(type, texte);
        } catch (IllegalArgumentException ex) {
            erreurs.add(nomF + " : " + champ + " " + texte + " inconnu");
            return null;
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
            String l = brut.get(i);
            if (l.isBlank() || l.startsWith("#")) continue;
            if (entete) { entete = false; continue; }
            String[] c = l.split(";", -1);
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
            return Files.readAllLines(f, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new FormatFichierException(f.getFileName() + " : lecture impossible (" + ex.getMessage() + ")");
        }
    }

    private Map<String, String> lireParametres(Path f) throws FormatFichierException {
        Map<String, String> m = new HashMap<>();
        for (String l : lignesBrutes(f)) {
            if (l.isBlank() || l.startsWith("#") || !l.contains("=")) continue;
            String[] kv = l.split("=", 2);
            m.put(kv[0].trim(), kv[1].trim());
        }
        return m;
    }

    /** Accès aux lignes pour GestionEtat (même format de fichier). */
    static List<String[]> lireChamps(Path f, int nbColonnes, List<Integer> numeros) throws FormatFichierException {
        List<String[]> r = new ArrayList<>();
        for (Ligne l : lire(f, nbColonnes)) { r.add(l.champs); numeros.add(l.numero); }
        return r;
    }
}
