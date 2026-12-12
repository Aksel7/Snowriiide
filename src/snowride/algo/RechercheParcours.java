package snowride.algo;

import snowride.modele.*;

import java.util.*;

// cherche une boucle depuis un point en DFS avec retour arriere, on garde celle avec le plus de descentes
public class RechercheParcours {
    // securite pour pas bloquer le programme, c'est exponentiel dans le pire cas
    public static final long LIMITE_EXPLORATION = 2_000_000;

    private final Domaine domaine;
    private Chemin meilleur;          // meilleure boucle trouvee pour l'instant
    private long explorees;
    private boolean limiteAtteinte;

    public RechercheParcours(Domaine domaine) {
        this.domaine = domaine;
    }

    // renvoie null si aucune boucle ne convient
    public Chemin rechercher(Point depart, int minDescentes, double dureeMax, Contraintes contraintes) {
        meilleur = null;
        explorees = 0;
        limiteAtteinte = false;
        explorer(depart, new ArrayList<>(), new HashSet<>(), 0, minDescentes, dureeMax, contraintes);
        return meilleur;
    }

    // si vrai le resultat est peut-etre pas optimal
    public boolean limiteAtteinte() { return limiteAtteinte; }

    // pile = segments pris dans l'ordre, utilises = les memes en Set pour tester vite
    private void explorer(Point depart, List<Segment> pile, Set<Segment> utilises,
                          double duree, int minDescentes, double dureeMax, Contraintes contraintes) {
        if (++explorees > LIMITE_EXPLORATION) {
            limiteAtteinte = true;
            return;
        }
        Point ici = pile.isEmpty() ? depart : pile.get(pile.size() - 1).getExtremite();
        // on est revenu au depart : c'est une boucle, on regarde si elle est valable
        if (!pile.isEmpty() && ici == depart) {
            int descentes = 0;
            for (Segment s : pile) if (!s.estRemontee()) descentes++;
            if (descentes >= minDescentes) proposer(depart, pile, descentes, duree);
            // on continue quand meme, la boucle peut encore s'agrandir
        }
        for (Segment s : domaine.getSortants(ici)) {
            // jamais deux fois le meme segment dans une boucle
            if (!contraintes.autorise(s) || utilises.contains(s)) continue;
            double d = duree + s.duree(domaine.getVitesses());
            if (d > dureeMax + 1e-9) continue;   // trop long, on coupe la branche
            pile.add(s);
            utilises.add(s);
            explorer(depart, pile, utilises, d, minDescentes, dureeMax, contraintes);
            // retour arriere pour essayer le segment suivant
            pile.remove(pile.size() - 1);
            utilises.remove(s);
        }
    }

    private void proposer(Point depart, List<Segment> pile, int descentes, double duree) {
        if (meilleur != null) {
            int md = meilleur.nbDescentes();
            if (descentes < md) return;
            if (descentes == md && duree >= meilleur.duree() - 1e-9) return;
        }
        // on copie la pile car elle va continuer a bouger
        Chemin c = new Chemin(depart, domaine.getVitesses());
        for (Segment s : pile) c.ajouter(s);
        meilleur = c;
    }
}
