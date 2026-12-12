package snowride.algo;

import snowride.model.*;
import java.util.*;

/**
 * Algorithme de Dijkstra avec une file de priorité (tas binaire).
 *
 * Idée : on garde pour chaque point la plus petite distance trouvée depuis le départ.
 * On traite toujours le point non terminé qui est le plus proche du départ : sa distance
 * est alors définitive (les poids sont positifs ou nuls). Puis on essaie d'améliorer
 * la distance de ses voisins.
 *
 * Complexité : O((n + m) log n) avec les listes d'adjacence du domaine
 * (n points, m segments).
 * En cas d'égalité sur le critère, la durée départage.
 */
public class PlusCourtChemin {

    /** Un point à traiter, rangé dans la file de priorité selon sa distance. */
    private static class Noeud implements Comparable<Noeud> {
        final long distance;
        final int point;   // index du point

        Noeud(long distance, int point) {
            this.distance = distance;
            this.point = point;
        }

        /** La file de priorité sort d'abord le noeud de plus petite distance. */
        @Override
        public int compareTo(Noeud autre) {
            return Long.compare(this.distance, autre.distance);
        }
    }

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
        long[] dist = new long[n];          // meilleure distance connue pour chaque point
        Arrays.fill(dist, Long.MAX_VALUE);
        Segment[] pred = new Segment[n];    // dernier segment du meilleur chemin vers chaque point
        boolean[] fait = new boolean[n];    // vrai quand la distance du point est définitive

        PriorityQueue<Noeud> tas = new PriorityQueue<Noeud>();
        dist[depart.getIndex()] = 0;
        tas.add(new Noeud(0, depart.getIndex()));

        while (!tas.isEmpty()) {
            Noeud courant = tas.poll();
            int u = courant.point;
            if (fait[u]) continue;          // ancienne entrée du tas, déjà traitée
            fait[u] = true;
            if (u == arrivee.getIndex()) break;

            Point pointU = d.getPoints().get(u);
            for (Segment s : d.sortants(pointU)) {
                if (!filtre.accepte(s)) continue;
                int v = s.getExtremite().getIndex();
                long nouvelleDistance = dist[u] + cle(critere, s);
                if (nouvelleDistance < dist[v]) {
                    dist[v] = nouvelleDistance;
                    pred[v] = s;
                    tas.add(new Noeud(nouvelleDistance, v));
                }
            }
        }
        if (!fait[arrivee.getIndex()]) return null;   // arrivée jamais atteinte

        // On remonte de l'arrivée vers le départ en suivant les prédécesseurs.
        LinkedList<Segment> chemin = new LinkedList<Segment>();
        Point x = arrivee;
        while (x != depart) {
            Segment s = pred[x.getIndex()];
            chemin.addFirst(s);
            x = s.getOrigine();
        }
        return new Itineraire(depart, arrivee, chemin);
    }

    /** Refuse un point null ou étranger au domaine (évite une NullPointerException dans l'algorithme). */
    static void verifierPoint(Domaine d, Point p, String role) {
        if (p == null) throw new IllegalArgumentException("Point de " + role + " non renseigné");
        boolean dansLeDomaine = p.getIndex() >= 0 && p.getIndex() < d.nbPoints()
                && d.getPoints().get(p.getIndex()) == p;
        if (!dansLeDomaine)
            throw new IllegalArgumentException("Le point " + p.getId() + " n'appartient pas au domaine " + d.getNom());
    }

    /**
     * Poids d'un segment : le critère choisi, multiplié par un grand facteur,
     * plus la durée pour départager les égalités.
     */
    static long cle(Critere c, Segment s) {
        return c.poids(s) * 1_000_000L + s.duree();
    }
}
