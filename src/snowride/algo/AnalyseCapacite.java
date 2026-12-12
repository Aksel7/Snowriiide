package snowride.algo;

import snowride.modele.*;

import java.util.*;

// debit max de skieurs/h entre deux points = flot max avec Edmonds-Karp, seules les remontees limitent
public class AnalyseCapacite {
    // capacite d'une piste, pas vraiment l'infini mais bien plus que n'importe quelle remontee
    private static final long INFINI = 1_000_000_000L;

    private final Domaine domaine;

    public AnalyseCapacite(Domaine domaine) {
        this.domaine = domaine;
    }

    public RapportCapacite debitMax(Point source, Point puits) {
        return debitMax(source, puits, Collections.emptyMap());
    }

    // surcharges : id de remontee -> capacite a tester a la place, sans modifier le domaine
    public RapportCapacite debitMax(Point source, Point puits, Map<String, Integer> surcharges) {
        // on numerote les points de 0 a n-1 pour utiliser une matrice
        List<Point> pts = new ArrayList<>(domaine.getPoints());
        Map<Point, Integer> index = new HashMap<>();
        for (int i = 0; i < pts.size(); i++) index.put(pts.get(i), i);
        int n = pts.size();
        // cap[u][v] = combien de skieurs/h peuvent encore passer de u a v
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
            // plusieurs segments entre les memes points -> on additionne
            cap[u][v] = Math.min(INFINI, cap[u][v] + c);
        }

        int s = index.get(source), t = index.get(puits);
        long debit = 0;
        if (s != t) {
            int[] parent = new int[n];
            while (bfs(cap, s, t, parent)) {
                // le goulot du chemin = la plus petite capacite restante dessus
                long delta = Long.MAX_VALUE;
                for (int v = t; v != s; v = parent[v]) delta = Math.min(delta, cap[parent[v]][v]);
                // on fait passer delta, et on ajoute l'arc retour pour pouvoir annuler plus tard
                for (int v = t; v != s; v = parent[v]) {
                    cap[parent[v]][v] -= delta;
                    cap[v][parent[v]] += delta;
                }
                debit += delta;
                if (debit >= INFINI) break;   // que des pistes, pas de limite
            }
        }

        // coupe min : les remontees qui sortent de la zone encore atteignable depuis la source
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

    // cherche un chemin de s a t ou il reste de la place, parent[v] = d'ou on arrive en v
    private boolean bfs(long[][] cap, int s, int t, int[] parent) {
        Arrays.fill(parent, -1);   // -1 = pas encore visite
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
