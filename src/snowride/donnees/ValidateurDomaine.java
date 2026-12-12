package snowride.donnees;

import snowride.algo.Accessibilite;
import snowride.algo.RapportAccessibilite;
import snowride.exceptions.DonneesIncoherentesException;
import snowride.modele.*;

/**
 * Vérifie la cohérence d'un domaine chargé.
 * <ul>
 *   <li>Erreurs (chargement refusé) : longueur, durée ou capacité non strictement positive,
 *   attente négative, segment qui part et arrive au même point, aucun point d'accès.</li>
 *   <li>Avertissements (chargement accepté) : piste qui monte, remontée qui descend,
 *   points inaccessibles avec l'état initial.</li>
 * </ul>
 * Les identifiants uniques et les références aux points sont vérifiés pendant la construction
 * du domaine (classe Domaine et ChargeurDomaine).
 */
public class ValidateurDomaine {

    /** @throws DonneesIncoherentesException à la première erreur trouvée */
    public void valider(Domaine d) throws DonneesIncoherentesException {
        for (Segment s : d.getSegments()) {
            if (s.getOrigine() == s.getExtremite())
                throw new DonneesIncoherentesException("Le segment " + s.getId() + " part et arrive au même point ("
                        + s.getOrigine().getId() + ")");
            if (s instanceof Piste) {
                Piste p = (Piste) s;
                if (p.longueur() <= 0)
                    throw new DonneesIncoherentesException("La piste " + p.getId() + " a une longueur invalide : " + p.longueur());
                if (p.getExtremite().getAltitude() > p.getOrigine().getAltitude())
                    d.ajouterAvertissement("La piste " + p.getId() + " monte (" + p.getOrigine().getAltitude()
                            + " m -> " + p.getExtremite().getAltitude() + " m)");
            } else {
                Remontee r = (Remontee) s;
                if (r.getDureeTrajet() <= 0)
                    throw new DonneesIncoherentesException("La remontée " + r.getId() + " a une durée invalide");
                if (r.getAttente() < 0)
                    throw new DonneesIncoherentesException("La remontée " + r.getId() + " a une attente négative");
                if (r.getCapacite() <= 0)
                    throw new DonneesIncoherentesException("La remontée " + r.getId() + " a une capacité invalide : " + r.getCapacite());
                if (r.getExtremite().getAltitude() < r.getOrigine().getAltitude())
                    d.ajouterAvertissement("La remontée " + r.getId() + " descend");
            }
        }
        for (Niveau n : Niveau.values())
            if (d.getVitesses().get(n) <= 0)
                throw new DonneesIncoherentesException("La vitesse du niveau " + n + " doit être positive");
        if (d.getPointsAcces().isEmpty())
            throw new DonneesIncoherentesException("Le domaine n'a aucun point d'accès");

        RapportAccessibilite r = new Accessibilite(d).analyser();
        for (Point p : r.getSansRetour())
            d.ajouterAvertissement("Le point " + p.getId() + " est atteignable mais on ne peut pas en revenir");
        for (Point p : r.getInatteignables())
            d.ajouterAvertissement("Le point " + p.getId() + " n'est pas atteignable");
    }
}
