package snowride.algo;

import snowride.modele.*;

import java.util.*;

/**
 * Calcul du nombre maximal de skieurs par heure qui peuvent aller d'un point à un autre.
 * <p>
 * Le domaine est vu comme un réseau de transport : les remontées ouvertes sont des arcs
 * limités par leur capacité, les pistes ne sont pas limitées. On calcule un flot maximal
 * avec l'algorithme d'Edmonds-Karp (Ford-Fulkerson avec chemins augmentants trouvés par BFS).
 * <p>
 * Source : Cormen et al., Introduction to Algorithms, chapitre 26.2.
 * Complexité : O(V · A²) ; ici on utilise une matrice de capacités (V²), suffisante pour
 * des domaines de quelques centaines de points.
 * La coupe minimale (théorème flot max / coupe min) donne les remontées qui limitent le débit.
 */
public class AnalyseCapacite {
    /** Capacité utilisée pour une piste (considérée comme illimitée). */
    private static final long INFINI = 1_000_000_000L;

    private final Domaine domaine;

    public AnalyseCapacite(Domaine domaine) {
        this.domaine = domaine;
    }

    /** Débit maximal avec les capacités actuelles. */
    public RapportCapacite debitMax(Point source, Point puits) {
        return debitMax(source, puits, Collections.emptyMap());
    }

    /**
     * Débit maximal en remplaçant certaines capacités, sans modifier le domaine
     * (utile pour étudier une amélioration).
     *
     * @param surcharges identifiant de remontée -> nouvelle capacité (skieurs/h)
     */
    public RapportCapacite debitMax(Point source, Point puits, Map<String, Integer> surcharges) {
        List<Point> pts = new ArrayList<>(domaine.getPoints());
        Map<Point, Integer> index = new HashMap<>();
        for (int i = 0; i < pts.size(); i++) index.put(pts.get(i), i);
        int n = pts.size();
        long[][] cap = new long[n][n];

        for (Segment s : domaine.getSegments()) {
            if (!s.estOuvert()) continue;
            int u = index.get(s.getOrigine()), v = index.get(s.getExtremite());
            long c;
            if (s instanceof Remontee) {
                Integer sur = surcharges.get(s.getId());
                c = sur != null ? sur : ((Remontee) s).getCapacite();
            } else {
                c = INFINI;
            }
            cap[u][v] = Math.min(INFINI, cap[u][v] + c);   // arcs parallèles : capacités additionnées
        }

        int s = index.get(source), t = index.get(puits);
        long debit = 0;
        if (s != t) {
            int[] parent = new int[n];
            while (bfs(cap, s, t, parent)) {
                long delta = Long.MAX_VALUE;
                for (int v = t; v != s; v = parent[v]) delta = Math.min(delta, cap[parent[v]][v]);
                for (int v = t; v != s; v = parent[v]) {
                    cap[parent[v]][v] -= delta;
                    cap[v][parent[v]] += delta;
                }
                debit += delta;
                if (debit >= INFINI) break;   // aucune remontée ne limite (ex. que des pistes)
            }
        }

        // coupe minimale : points encore atteignables depuis la source dans le graphe résiduel
        boolean[] cote = new boolean[n];
        Deque<Integer> file = new ArrayDeque<>();
        file.add(s);
        cote[s] = true;
        while (!file.isEmpty()) {
            int u = file.poll();
            for (int v = 0; v < n; v++)
                if (!cote[v] && cap[u][v] > 0) { cote[v] = true; file.add(v); }
        }
        List<Remontee> coupe = new ArrayList<>();
        for (Remontee r : domaine.getRemontees()) {
            if (!r.estOuvert()) continue;
            if (cote[index.get(r.getOrigine())] && !cote[index.get(r.getExtremite())]) coupe.add(r);
        }
        return new RapportCapacite(source, puits, debit, coupe);
    }

    /** BFS dans le graphe résiduel ; remplit parent et renvoie vrai si t est atteint. */
    private boolean bfs(long[][] cap, int s, int t, int[] parent) {
        Arrays.fill(parent, -1);
        parent[s] = s;
        Deque<Integer> file = new ArrayDeque<>();
        file.add(s);
        while (!file.isEmpty()) {
            int u = file.poll();
            for (int v = 0; v < cap.length; v++) {
                if (parent[v] == -1 && cap[u][v] > 0) {
                    parent[v] = u;
                    if (v == t) return true;
                    file.add(v);
                }
            }
        }
        return false;
    }
}
