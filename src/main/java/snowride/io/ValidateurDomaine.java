package snowride.io;

import snowride.model.*;
import java.util.*;

/**
 * Applique les règles de cohérence des données (section 2 du rendu 3).
 * Les erreurs sont rassemblées : le chargeur les signale toutes ensemble
 * dans une DonneesIncoherentesException.
 */
public class ValidateurDomaine {
    private final List<String> erreurs = new ArrayList<>();

    /** Règle 5 : identifiant de point unique. */
    public boolean pointUnique(Domaine d, String id, String ou) {
        if (d.trouverPoint(id) == null) return true;
        erreurs.add(ou + " : identifiant " + id + " en double");
        return false;
    }

    /** Règles 5, 6 et 12 : identifiant unique, points existants et différents. */
    public boolean segment(Domaine d, String id, Point origine, Point extremite, String ou) {
        boolean ok = true;
        if (d.trouverSegment(id) != null) { erreurs.add(ou + " : identifiant " + id + " en double"); ok = false; }
        if (origine == null || extremite == null) return false;
        if (origine == extremite) { erreurs.add(ou + " : départ et arrivée identiques"); ok = false; }
        return ok;
    }

    /** Règle 6 : le point cité existe. */
    public Point pointExistant(Domaine d, String id, String ou) {
        Point p = d.trouverPoint(id);
        if (p == null) erreurs.add(ou + " : point " + id + " inconnu");
        return p;
    }

    /** Règle 9 : le niveau fait partie de l'énumération Niveau (sinon erreur et résultat null). */
    public Niveau niveau(String texte, String ou) {
        for (Niveau n : Niveau.values()) {
            if (n.name().equals(texte)) return n;
        }
        erreurs.add(ou + " : niveau " + texte + " inconnu");
        return null;
    }

    /** Règle 9 : l'état fait partie de l'énumération Etat (sinon erreur et résultat null). */
    public Etat etat(String texte, String ou) {
        for (Etat e : Etat.values()) {
            if (e.name().equals(texte)) return e;
        }
        erreurs.add(ou + " : état " + texte + " inconnu");
        return null;
    }

    /** Règle 9 : le type de remontée est connu (sinon erreur et résultat null). */
    public TypeRemontee typeRemontee(String texte, String ou) {
        for (TypeRemontee t : TypeRemontee.values()) {
            if (t.name().equals(texte)) return t;
        }
        erreurs.add(ou + " : type " + texte + " inconnu");
        return null;
    }

    /** Règle 9 : le type de bâtiment est connu (sinon erreur et résultat null). */
    public TypeBatiment typeBatiment(String texte, String ou) {
        for (TypeBatiment t : TypeBatiment.values()) {
            if (t.name().equals(texte)) return t;
        }
        erreurs.add(ou + " : type " + texte + " inconnu");
        return null;
    }

    /** Règle 4 : valeur strictement positive. */
    public boolean positif(int valeur, String ou, String champ) {
        if (valeur > 0) return true;
        erreurs.add(ou + " : " + champ + " doit être > 0 (lu " + valeur + ")");
        return false;
    }

    /** Règle 4 : valeur positive ou nulle. */
    public boolean positifOuNul(int valeur, String ou, String champ) {
        if (valeur >= 0) return true;
        erreurs.add(ou + " : " + champ + " ne peut pas être négative");
        return false;
    }

    /** Règle 7 : une piste descend strictement. */
    public boolean descend(String id, Point o, Point e, String ou) {
        if (o.getAltitude() > e.getAltitude()) return true;
        erreurs.add(ou + " : la piste " + id + " ne descend pas (" + o.getAltitude() + " m → " + e.getAltitude() + " m)");
        return false;
    }

    /** Règle 8 : une remontée monte strictement. */
    public boolean monte(String id, Point o, Point e, String ou) {
        if (o.getAltitude() < e.getAltitude()) return true;
        erreurs.add(ou + " : la remontée " + id + " ne monte pas (" + o.getAltitude() + " m → " + e.getAltitude() + " m)");
        return false;
    }

    /** Champ acces : 0 ou 1. */
    public boolean booleen01(String texte, String ou) {
        if (texte.equals("0") || texte.equals("1")) return true;
        erreurs.add(ou + " : acces doit valoir 0 ou 1");
        return false;
    }

    /** Règle 10 : au moins un point d'accès. */
    public void pointAcces(Domaine d) {
        if (d.pointsAcces().isEmpty()) erreurs.add("points.txt : aucun point d'accès");
    }

    /** Règle 11 : etat.txt ne cite que des éléments existants. */
    public Segment elementExistant(Domaine d, String id, String ou) {
        Segment s = d.trouverSegment(id);
        if (s == null) erreurs.add(ou + " : élément " + id + " inconnu");
        return s;
    }

    public void ajouter(String erreur) { erreurs.add(erreur); }

    /** Lève l'exception si au moins une règle n'est pas respectée. */
    public void valider() throws DonneesIncoherentesException {
        if (!erreurs.isEmpty()) throw new DonneesIncoherentesException(erreurs);
    }
}
