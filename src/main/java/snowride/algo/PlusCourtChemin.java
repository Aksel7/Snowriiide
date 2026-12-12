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
     * Calcule l'itinéraire optimal entre deux points selon un critère.
     * @param d        domaine (graphe)
     * @param depart   point de départ, non null
     * @param arrivee  point d'arrivée, non null
     * @param critere  critère à minimiser (durée, longueur, nombre de remontées)
     * @param filtre   segments autorisés (état, niveau max, types de remontées exclus)
     * @return l'itinéraire optimal, ou null s'il n'en existe aucun avec ce filtre
     * @throws IllegalArgumentException si un point est null ou n'appartient pas au domaine
     */
    public Itineraire calculer(Domaine d, Point depart, Point arrivee, Critere critere, Filtre filtre) {
        verifierPoint(d, depart, "départ");
        verifierPoint(d, arrivee, "arrivée");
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

    /** Refuse un point null ou étranger au domaine (évite une NullPointerException dans l'algorithme). */
    static void verifierPoint(Domaine d, Point p, String role) {
        if (p == null) throw new IllegalArgumentException("Point de " + role + " non renseigné");
        if (p.getIndex() < 0 || p.getIndex() >= d.nbPoints() || d.getPoints().get(p.getIndex()) != p)
            throw new IllegalArgumentException("Le point " + p.getId() + " n'appartient pas au domaine " + d.getNom());
    }

    /** Poids du critère multiplié par un grand facteur, plus la durée pour départager les égalités. */
    static long cle(Critere c, Segment s) {
        return c.poids(s) * 1_000_000L + s.duree();
    }
}
