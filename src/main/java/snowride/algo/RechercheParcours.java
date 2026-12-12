package snowride.algo;

import snowride.model.*;
import java.util.*;

/**
 * Parcours de glisse de N descentes, avec ou sans retour au point de départ.
 *
 * <p>Le graphe est « déplié » en états (point, nombre de descentes déjà faites) :
 * une piste fait passer de (u, k) à (v, k+1), une remontée de (u, k) à (v, k).
 * L'état d'arrivée est (départ, N) avec retour, ou (n'importe quel point, N) sans retour.</p>
 *
 * <p>Sur ce graphe d'états on applique un Dijkstra à étiquettes (label-setting) :
 * chaque étiquette garde le coût selon le critère, la durée et la longueur cumulées.
 * Les bornes de durée et de longueur sont vérifiées <em>pendant</em> la recherche
 * (une étiquette qui dépasse une borne est abandonnée), et une étiquette n'est supprimée
 * que si une autre est au moins aussi bonne sur toutes les grandeurs utiles (dominance).
 * Comme les étiquettes sortent du tas par coût croissant, la première qui atteint
 * l'état final est le meilleur parcours qui respecte les bornes.</p>
 *
 * <p>Sans borne et sans parcours varié, une seule grandeur compte : c'est exactement Dijkstra,
 * en O((N+1)(n+m) log((N+1)n)). Avec des bornes (problème de plus court chemin sous contrainte
 * de ressource, NP-difficile en général) ou avec l'option « parcours varié » (chaque piste
 * au plus une fois, mémorisé dans un BitSet), le nombre d'étiquettes peut croître : il est
 * limité à {@link #MAX_ETIQUETTES}.</p>
 */
public class RechercheParcours {

    /** Garde-fou : au-delà, la recherche est abandonnée avec un message clair. */
    public static final int MAX_ETIQUETTES = 500_000;

    /** Étiquette : un chemin partiel arrivant dans un état. */
    private static final class Etiquette {
        final int etat;
        final long cle;
        final int duree, longueur;
        final BitSet pistes;      // pistes déjà empruntées (parcours varié), sinon null
        final Etiquette pred;
        final Segment segment;    // segment qui a mené ici (null pour l'étiquette de départ)
        boolean morte;

        Etiquette(int etat, long cle, int duree, int longueur, BitSet pistes, Etiquette pred, Segment segment) {
            this.etat = etat; this.cle = cle; this.duree = duree; this.longueur = longueur;
            this.pistes = pistes; this.pred = pred; this.segment = segment;
        }
    }

    /**
     * Cherche un parcours de criteres.getNbDescentes() descentes depuis depart.
     * @param d        domaine
     * @param depart   point de départ, non null
     * @param criteres critères de la session (critère optimisé, filtres, bornes, parcours varié)
     * @param retour   vrai si le parcours doit revenir au point de départ
     * @return le parcours le meilleur selon le critère qui respecte toutes les contraintes,
     *         ou null s'il n'en existe aucun
     * @throws IllegalStateException si les critères sont incohérents ou si la recherche dépasse la limite
     */
    public Parcours chercher(Domaine d, Point depart, Criteres criteres, boolean retour) {
        criteres.valider();
        return chercher(d, depart, criteres.getNbDescentes(), retour, criteres.getCritere(),
                Filtre.depuis(criteres), criteres.getDureeMax(), criteres.getLongueurMax(),
                criteres.isParcoursVarie());
    }

    /** Recherche sans borne ni parcours varié (utilisée par les tests). */
    Parcours chercher(Domaine d, Point depart, int nbDescentes, boolean retour,
                      Critere critere, Filtre filtre) {
        return chercher(d, depart, nbDescentes, retour, critere, filtre, 0, 0, false);
    }

    /**
     * Recherche complète.
     * @param dureeMax    borne de durée en secondes (0 = aucune)
     * @param longueurMax borne de longueur en mètres (0 = aucune)
     * @param varie       vrai pour interdire de reprendre une même piste
     */
    public Parcours chercher(Domaine d, Point depart, int nbDescentes, boolean retour, Critere critere,
                             Filtre filtre, int dureeMax, int longueurMax, boolean varie) {
        PlusCourtChemin.verifierPoint(d, depart, "départ");
        if (nbDescentes < 1) throw new IllegalArgumentException("Il faut au moins une descente.");
        int n = d.nbPoints(), k = nbDescentes + 1;
        Map<Segment, Integer> numeroPiste = new IdentityHashMap<>();
        for (Segment s : d.getSegments()) if (s.estPiste()) numeroPiste.put(s, numeroPiste.size());

        @SuppressWarnings({"unchecked", "rawtypes"})
        List<Etiquette>[] parEtat = new List[n * k];
        PriorityQueue<Etiquette> tas = new PriorityQueue<>(Comparator.comparingLong(e -> e.cle));
        Etiquette e0 = new Etiquette(etat(depart.getIndex(), 0, k), 0, 0, 0, varie ? new BitSet() : null, null, null);
        ajouter(parEtat, e0, dureeMax > 0, longueurMax > 0);
        tas.add(e0);
        int crees = 1;

        while (!tas.isEmpty()) {
            Etiquette e = tas.poll();
            if (e.morte) continue;
            int u = e.etat / k, desc = e.etat % k;
            if (desc == nbDescentes && (!retour || u == depart.getIndex()))
                return reconstruire(d, depart, e, k, retour);
            for (Segment s : d.sortants(d.getPoints().get(u))) {
                if (!filtre.accepte(s)) continue;
                int nd = desc + (s.estPiste() ? 1 : 0);
                if (nd > nbDescentes) continue;
                int duree = e.duree + s.duree(), longueur = e.longueur + s.longueur();
                if ((dureeMax > 0 && duree > dureeMax) || (longueurMax > 0 && longueur > longueurMax)) continue;
                BitSet pistes = e.pistes;
                if (varie && s.estPiste()) {
                    int num = numeroPiste.get(s);
                    if (pistes.get(num)) continue;   // piste déjà prise
                    pistes = (BitSet) pistes.clone();
                    pistes.set(num);
                }
                Etiquette f = new Etiquette(etat(s.getExtremite().getIndex(), nd, k),
                        e.cle + PlusCourtChemin.cle(critere, s), duree, longueur, pistes, e, s);
                if (ajouter(parEtat, f, dureeMax > 0, longueurMax > 0)) {
                    tas.add(f);
                    if (++crees > MAX_ETIQUETTES)
                        throw new IllegalStateException("Recherche abandonnée : trop de possibilités à explorer (plus de "
                                + MAX_ETIQUETTES + "). Réduisez le nombre de descentes ou relâchez les contraintes.");
                }
            }
        }
        return null;
    }

    /**
     * Ajoute l'étiquette si aucune autre étiquette du même état ne la domine,
     * et tue celles qu'elle domine.
     * @return vrai si l'étiquette est gardée
     */
    private static boolean ajouter(List<Etiquette>[] parEtat, Etiquette f, boolean avecDuree, boolean avecLongueur) {
        List<Etiquette> l = parEtat[f.etat];
        if (l == null) { l = new ArrayList<>(); parEtat[f.etat] = l; }
        for (Etiquette g : l) if (!g.morte && domine(g, f, avecDuree, avecLongueur)) return false;
        for (Etiquette g : l) if (!g.morte && domine(f, g, avecDuree, avecLongueur)) g.morte = true;
        l.removeIf(g -> g.morte);
        l.add(f);
        return true;
    }

    /** a domine b : a est au moins aussi bonne que b sur toutes les grandeurs qui comptent. */
    private static boolean domine(Etiquette a, Etiquette b, boolean avecDuree, boolean avecLongueur) {
        if (a.cle > b.cle) return false;
        if (avecDuree && a.duree > b.duree) return false;
        if (avecLongueur && a.longueur > b.longueur) return false;
        if (a.pistes != null) {
            // a doit avoir utilisé un sous-ensemble des pistes de b pour garder au moins autant de choix
            BitSet reste = (BitSet) a.pistes.clone();
            reste.andNot(b.pistes);
            if (!reste.isEmpty()) return false;
        }
        return true;
    }

    private static int etat(int point, int descentes, int k) { return point * k + descentes; }

    private Parcours reconstruire(Domaine d, Point depart, Etiquette e, int k, boolean retour) {
        LinkedList<Segment> chemin = new LinkedList<>();
        Point arrivee = d.getPoints().get(e.etat / k);
        for (Etiquette x = e; x.segment != null; x = x.pred) chemin.addFirst(x.segment);
        return new Parcours(depart, arrivee, chemin, retour);
    }
}
