package snowride.controleur;

import snowride.algo.*;
import snowride.exceptions.SaisieInvalideException;
import snowride.modele.*;
import snowride.vue.Vue;

import java.util.ArrayList;
import java.util.List;

// menu de la borne pour les skieurs : voir ce qui est ouvert, itineraire, parcours de glisse
public class ControleurUsager {
    private final Vue vue;
    private final Domaine domaine;
    private final Saisies saisies;

    public ControleurUsager(Vue vue, Domaine domaine) {
        this.vue = vue;
        this.domaine = domaine;
        this.saisies = new Saisies(vue, domaine);
    }

    public void lancer() {
        List<String> options = List.of("Consulter les pistes et remontées ouvertes", "Rechercher un itinéraire",
                "Rechercher un parcours de glisse", "Retour");
        while (true) {
            int choix = vue.choisir("Menu usager – " + domaine.getNom(), options);
            switch (choix) {
                case 0: consulter(); break;
                case 1: rechercherItineraire(); break;
                case 2: rechercherParcours(); break;
                default: return;   // Retour ou fin de saisie (-1)
            }
        }
    }

    // l'usager voit que ce qui est ouvert
    public void consulter() {
        List<Segment> pistes = new ArrayList<>(), remontees = new ArrayList<>();
        for (Piste p : domaine.getPistes()) if (p.estOuvert()) pistes.add(p);
        for (Remontee r : domaine.getRemontees()) if (r.estOuvert()) remontees.add(r);
        vue.afficherSegments("Pistes ouvertes", pistes, domaine.getVitesses());
        vue.afficherSegments("Remontées ouvertes", remontees, domaine.getVitesses());
    }

    // vide = tous les niveaux, null si la saisie est pas valable
    private Contraintes lireContraintes() {
        String t = vue.lireTexte("Niveaux autorisés (ex : VERTE,BLEUE ; vide = tous)");
        Contraintes c = new Contraintes();
        if (t == null || t.isEmpty()) return c;
        try {
            return c.niveaux(Saisies.niveaux(t));
        } catch (SaisieInvalideException e) {
            vue.afficherErreur(e.getMessage());
            return null;
        }
    }

    public void rechercherItineraire() {
        Point dep = saisies.point("Point de départ");
        if (dep == null) return;
        Point arr = saisies.point("Point d'arrivée");
        if (arr == null) return;
        List<String> libelles = new ArrayList<>();
        for (Critere c : Critere.values()) libelles.add("Minimiser " + c.getLibelle());
        int choix = vue.choisir("Critère", libelles);
        if (choix < 0) return;
        Critere critere = Critere.values()[choix];   // meme ordre que le menu
        Contraintes contraintes = lireContraintes();
        if (contraintes == null) return;

        Chemin c = new PlusCourtChemin(domaine).rechercher(dep, arr, critere, contraintes);
        if (c == null)
            vue.afficherMessage("Aucun itinéraire de " + dep.getId() + " à " + arr.getId()
                    + " avec ces critères et l'état actuel du domaine.");
        else
            vue.afficherChemin("Itinéraire de " + dep.getId() + " à " + arr.getId()
                    + " (" + critere.getLibelle() + ")", c);
    }

    public void rechercherParcours() {
        Point dep = saisies.point("Point de départ et d'arrivée");
        if (dep == null) return;
        Double min = saisies.nombre("Nombre minimal de descentes", 1);
        if (min == null) return;
        Double duree = saisies.nombre("Durée maximale (min)", 1);
        if (duree == null) return;
        Contraintes contraintes = lireContraintes();
        if (contraintes == null) return;

        RechercheParcours rp = new RechercheParcours(domaine);
        Chemin c = rp.rechercher(dep, min.intValue(), duree, contraintes);
        if (c == null)
            vue.afficherMessage("Aucun parcours ne respecte ces contraintes.");
        else
            vue.afficherChemin("Parcours de glisse depuis " + dep.getId(), c);
        // si la recherche a ete coupee le resultat est peut-etre pas le meilleur
        if (rp.limiteAtteinte())
            vue.afficherMessage("(recherche arrêtée avant la fin : domaine trop grand, résultat non garanti optimal)");
    }
}
