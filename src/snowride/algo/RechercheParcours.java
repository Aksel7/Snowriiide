package snowride.algo;

import snowride.modele.*;

import java.util.*;

/**
 * Recherche d'un parcours de glisse qui part d'un point et y revient (circuit).
 * <p>
 * Méthode : exploration en profondeur (DFS) avec retour arrière et élagage, adaptée du parcours
 * en profondeur vu en cours. Un même segment n'est pas emprunté deux fois dans un parcours,
 * et on abandonne une branche dès que la durée dépasse la durée maximale.
 * Parmi les circuits valides on garde celui qui a le plus de descentes, puis le plus court.
 * <p>
 * Complexité : exponentielle dans le pire cas (on énumère des circuits), mais la durée
 * maximale limite fortement la profondeur. Un plafond sur le nombre d'étapes explorées
 * évite de bloquer le programme sur un très grand domaine.
 */
public class RechercheParcours {
    /** Nombre maximal d'étapes explorées avant d'arrêter la recherche. */
    public static final long LIMITE_EXPLORATION = 2_000_000;

    private final Domaine domaine;
    private Chemin meilleur;
    private long explorees;
    private boolean limiteAtteinte;

    public RechercheParcours(Domaine domaine) {
        this.domaine = domaine;
    }

    /**
     * @param depart         point de départ et d'arrivée du parcours
     * @param minDescentes   nombre minimal de descentes (pistes)
     * @param dureeMax       durée maximale en minutes
     * @param contraintes    niveaux et types de remontées autorisés
     * @return le meilleur parcours trouvé, ou null si aucun ne respecte les contraintes
     */
    public Chemin rechercher(Point depart, int minDescentes, double dureeMax, Contraintes contraintes) {
        meilleur = null;
        explorees = 0;
        limiteAtteinte = false;
        Chemin courant = new Chemin(depart, domaine.getVitesses());
        explorer(depart, courant, new ArrayList<>(), new HashSet<>(), 0, minDescentes, dureeMax, contraintes);
        return meilleur;
    }

    /** @return vrai si la dernière recherche a été arrêtée par le plafond d'exploration */
    public boolean limiteAtteinte() { return limiteAtteinte; }

    private void explorer(Point depart, Chemin courant, List<Segment> pile, Set<Segment> utilises,
                          double duree, int minDescentes, double dureeMax, Contraintes contraintes) {
        if (++explorees > LIMITE_EXPLORATION) {
            limiteAtteinte = true;
            return;
        }
        Point ici = pile.isEmpty() ? depart : pile.get(pile.size() - 1).getExtremite();
        if (!pile.isEmpty() && ici == depart) {
            int descentes = 0;
            for (Segment s : pile) if (!s.estRemontee()) descentes++;
            if (descentes >= minDescentes) proposer(depart, pile, descentes, duree);
        }
        for (Segment s : domaine.getSortants(ici)) {
            if (!contraintes.autorise(s) || utilises.contains(s)) continue;
            double d = duree + s.duree(domaine.getVitesses());
            if (d > dureeMax + 1e-9) continue;
            pile.add(s);
            utilises.add(s);
            explorer(depart, courant, pile, utilises, d, minDescentes, dureeMax, contraintes);
            pile.remove(pile.size() - 1);
            utilises.remove(s);
        }
    }

    /** Garde le circuit s'il est meilleur que le meilleur actuel. */
    private void proposer(Point depart, List<Segment> pile, int descentes, double duree) {
        if (meilleur != null) {
            int md = meilleur.nbDescentes();
            if (descentes < md) return;
            if (descentes == md && duree >= meilleur.duree() - 1e-9) return;
        }
        Chemin c = new Chemin(depart, domaine.getVitesses());
        for (Segment s : pile) c.ajouter(s);
        meilleur = c;
    }
}
