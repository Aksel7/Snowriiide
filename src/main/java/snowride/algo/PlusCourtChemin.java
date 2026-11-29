package snowride.algo;

import snowride.model.*;
import java.util.*;

/**
 * Algorithme de Dijkstra avec une file de priorité (tas binaire).
 * Complexité : O((n + m) log n) avec les listes d'adjacence du domaine.
 * En cas d'égalité sur le critère, la durée départage.
 */
public class PlusCourtChemin {

    /**
     * @return l'itinéraire optimal, ou null s'il n'en existe aucun avec ce filtre
     */
    public Itineraire calculer(Domaine d, Point depart, Point arrivee, Critere critere, Filtre filtre) {
        int n = d.nbPoints();
        long[] dist = new long[n];
        Arrays.fill(dist, Long.MAX_VALUE);
        Segment[] pred = new Segment[n];
        boolean[] fait = new boolean[n];
        // clé combinée : critère d'abord, durée ensuite pour départager
        PriorityQueue<long[]> tas = new PriorityQueue<>(Comparator.comparingLong(a -> a[0]));
        dist[depart.getIndex()] = 0;
        tas.add(new long[]{0, depart.getIndex()});
        while (!tas.isEmpty()) {
            long[] t = tas.poll();
            int u = (int) t[1];
            if (fait[u]) continue;
            fait[u] = true;
            if (u == arrivee.getIndex()) break;
            for (Segment s : d.sortants(d.getPoints().get(u))) {
                if (!filtre.accepte(s)) continue;
                int v = s.getExtremite().getIndex();
                long nv = dist[u] + cle(critere, s);
                if (nv < dist[v]) {
                    dist[v] = nv;
                    pred[v] = s;
                    tas.add(new long[]{nv, v});
                }
            }
        }
        if (!fait[arrivee.getIndex()]) return null;
        LinkedList<Segment> chemin = new LinkedList<>();
        for (Point x = arrivee; x != depart; x = pred[x.getIndex()].getOrigine()) chemin.addFirst(pred[x.getIndex()]);
        return new Itineraire(depart, arrivee, chemin);
    }

    /** Poids du critère multiplié par un grand facteur, plus la durée pour départager les égalités. */
    static long cle(Critere c, Segment s) {
        return c.poids(s) * 1_000_000L + s.duree();
    }
}
