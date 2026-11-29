package snowride.algo;

import snowride.model.*;
import java.util.*;

/**
 * Parcours de glisse de N descentes.
 * On applique Dijkstra sur des états (point, nombre de descentes déjà faites) :
 * une piste fait passer de (u, d) à (v, d+1), une remontée de (u, d) à (v, d).
 * L'état d'arrivée est (départ, N) avec retour, ou (n'importe quel point, N) sans retour.
 * Complexité : O((N+1)(n + m) log((N+1) n)).
 */
public class RechercheParcours {

    /**
     * Cherche un parcours de criteres.getNbDescentes() descentes depuis depart.
     * @param retour vrai si le parcours doit revenir au point de départ
     * @return le parcours le plus court selon le critère, ou null s'il n'en existe aucun
     *         qui respecte les critères (filtres et bornes)
     */
    public Parcours chercher(Domaine d, Point depart, Criteres criteres, boolean retour) {
        criteres.valider();
        if (criteres.isParcoursVarie())
            throw new UnsupportedOperationException("Parcours varié (retour sur trace) : pas encore codé");
        Parcours p = chercher(d, depart, criteres.getNbDescentes(), retour,
                criteres.getCritere(), Filtre.depuis(criteres));
        return p != null && criteres.respecteBornes(p) ? p : null;
    }

    /** Recherche de base, utilisée par la méthode précédente et par les tests. */
    Parcours chercher(Domaine d, Point depart, int nbDescentes, boolean retour,
                      Critere critere, Filtre filtre) {
        int n = d.nbPoints(), k = nbDescentes + 1;
        long[] dist = new long[n * k];
        Arrays.fill(dist, Long.MAX_VALUE);
        Segment[] pred = new Segment[n * k];
        boolean[] fait = new boolean[n * k];
        PriorityQueue<long[]> tas = new PriorityQueue<>(Comparator.comparingLong(a -> a[0]));
        int e0 = etat(depart.getIndex(), 0, k);
        dist[e0] = 0;
        tas.add(new long[]{0, e0});
        while (!tas.isEmpty()) {
            long[] t = tas.poll();
            int e = (int) t[1];
            if (fait[e]) continue;
            fait[e] = true;
            int u = e / k, desc = e % k;
            if (desc == nbDescentes && (!retour || u == depart.getIndex())) {
                return reconstruire(d, depart, e, k, pred, retour);
            }
            for (Segment s : d.sortants(d.getPoints().get(u))) {
                if (!filtre.accepte(s)) continue;
                int nd = desc + (s.estPiste() ? 1 : 0);
                if (nd > nbDescentes) continue;
                int f = etat(s.getExtremite().getIndex(), nd, k);
                long nv = dist[e] + PlusCourtChemin.cle(critere, s);
                if (nv < dist[f]) {
                    dist[f] = nv;
                    pred[f] = s;
                    tas.add(new long[]{nv, f});
                }
            }
        }
        return null;
    }

    private static int etat(int point, int descentes, int k) { return point * k + descentes; }

    private Parcours reconstruire(Domaine d, Point depart, int e, int k, Segment[] pred, boolean retour) {
        LinkedList<Segment> chemin = new LinkedList<>();
        Point arrivee = d.getPoints().get(e / k);
        while (pred[e] != null) {
            Segment s = pred[e];
            chemin.addFirst(s);
            e = etat(s.getOrigine().getIndex(), e % k - (s.estPiste() ? 1 : 0), k);
        }
        return new Parcours(depart, arrivee, chemin, retour);
    }
}
