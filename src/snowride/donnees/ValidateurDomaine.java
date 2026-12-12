package snowride.donnees;

import snowride.algo.Accessibilite;
import snowride.algo.RapportAccessibilite;
import snowride.exceptions.DonneesIncoherentesException;
import snowride.modele.*;

// verifie le domaine apres chargement : les erreurs bloquent, les avertissements sont juste signales
public class ValidateurDomaine {

    // les doublons et points inconnus sont deja geres dans Domaine/ChargeurDomaine
    public void valider(Domaine d) throws DonneesIncoherentesException {
        for (Segment s : d.getSegments()) {
            if (s.getOrigine() == s.getExtremite())
                throw new DonneesIncoherentesException("Le segment " + s.getId() + " part et arrive au même point ("
                        + s.getOrigine().getId() + ")");
            if (s instanceof Piste) {
                // une piste qui monte c'est bizarre mais pas bloquant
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
        // une vitesse a 0 ferait une division par zero dans Piste.duree()
        for (Niveau n : Niveau.values())
            if (d.getVitesses().get(n) <= 0)
                throw new DonneesIncoherentesException("La vitesse du niveau " + n + " doit être positive");
        if (d.getPointsAcces().isEmpty())
            throw new DonneesIncoherentesException("Le domaine n'a aucun point d'accès");

        // on previent si des points sont inutilisables avec l'etat de depart
        RapportAccessibilite r = new Accessibilite(d).analyser();
        for (Point p : r.getSansRetour())
            d.ajouterAvertissement("Le point " + p.getId() + " est atteignable mais on ne peut pas en revenir");
        for (Point p : r.getInatteignables())
            d.ajouterAvertissement("Le point " + p.getId() + " n'est pas atteignable");
    }
}
