package snowride.algo;

import snowride.model.*;
import java.util.*;

/**
 * Débit maximal de skieurs entre deux points (évolution du besoin, rendu 3 section 6).
 *
 * <p>Le domaine est vu comme un réseau de transport : chaque remontée accessible est un arc
 * de capacité égale à sa capacité horaire, chaque piste un arc de capacité infinie
 * (une piste ne limite pas le débit). On calcule un flot maximal par l'algorithme
 * d'Edmonds-Karp (Ford-Fulkerson où le chemin augmentant est cherché par BFS dans le
 * graphe résiduel). Complexité : O(n · m²) avec n points et m segments.</p>
 *
 * <p>Théorème flot max / coupe min : après le calcul, les points atteignables depuis la source
 * dans le graphe résiduel forment un côté de la coupe minimale ; les remontées qui sortent de
 * ce côté sont saturées et sont les goulots d'étranglement.</p>
 *
 * <p>Pour étudier une amélioration, on passe des capacités modifiées : le domaine n'est pas touché.</p>
 */
public class AnalyseCapacite {

    private static final long INFINI = Long.MAX_VALUE / 4;

    /** Débit maximal avec les capacités du domaine. */
    public RapportCapacite debitMax(Domaine d, Point source, Point puits, Filtre filtre) {
        return debitMax(d, source, puits, filtre, Collections.emptyMap());
    }

    /**
     * Débit maximal avec certaines capacités remplacées (simulation d'une amélioration).
     * @param capacitesModifiees nouvelles capacités (skieurs/h) pour certaines remontées
     * @throws IllegalArgumentException si un point est invalide, si source = puits, ou si une capacité est ≤ 0
     */
    public RapportCapacite debitMax(Domaine d, Point source, Point puits, Filtre filtre,
                                    Map<Remontee, Integer> capacitesModifiees) {
        PlusCourtChemin.verifierPoint(d, source, "départ");
        PlusCourtChemin.verifierPoint(d, puits, "arrivée");
        if (source == puits) throw new IllegalArgumentException("Le départ et l'arrivée doivent être différents.");
        for (Map.Entry<Remontee, Integer> e : capacitesModifiees.entrySet())
            if (e.getValue() <= 0) throw new IllegalArgumentException("La capacité de " + e.getKey().getId() + " doit être > 0.");

        // Graphe résiduel : pour chaque segment accepté, un arc et son arc retour (capacité 0).
        int n = d.nbPoints();
        List<Segment> segs = new ArrayList<>();
        for (Segment s : d.getSegments()) if (filtre.accepte(s)) segs.add(s);
        int m = segs.size();
        int[] de = new int[2 * m], vers = new int[2 * m];
        long[] cap = new long[2 * m];
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < m; i++) {
            Segment s = segs.get(i);
            int u = s.getOrigine().getIndex(), v = s.getExtremite().getIndex();
            de[2 * i] = u; vers[2 * i] = v;
            cap[2 * i] = s instanceof Remontee ? capacitesModifiees.getOrDefault(s, ((Remontee) s).getCapacite()) : INFINI;
            de[2 * i + 1] = v; vers[2 * i + 1] = u; cap[2 * i + 1] = 0;
            adj.get(u).add(2 * i);
            adj.get(v).add(2 * i + 1);
        }
        long[] capInitiale = cap.clone();

        int s0 = source.getIndex(), t = puits.getIndex();
        long total = 0;
        int[] arcPred = new int[n];
        while (true) {
            Arrays.fill(arcPred, -1);
            boolean[] vu = new boolean[n];
            Deque<Integer> file = new ArrayDeque<>();
            file.add(s0); vu[s0] = true;
            while (!file.isEmpty() && !vu[t]) {
                int u = file.poll();
                for (int a : adj.get(u)) {
                    if (cap[a] > 0 && !vu[vers[a]]) {
                        vu[vers[a]] = true;
                        arcPred[vers[a]] = a;
                        file.add(vers[a]);
                    }
                }
            }
            if (!vu[t]) break;
            long delta = INFINI;
            for (int v = t; v != s0; v = de[arcPred[v]]) delta = Math.min(delta, cap[arcPred[v]]);
            if (delta >= INFINI) {
                // chemin fait uniquement de pistes : aucune remontée ne limite le passage
                return new RapportCapacite(source, puits, RapportCapacite.ILLIMITE, List.of(), Map.of());
            }
            for (int v = t; v != s0; v = de[arcPred[v]]) {
                cap[arcPred[v]] -= delta;
                cap[arcPred[v] ^ 1] += delta;
            }
            total += delta;
        }

        // Coupe minimale : côté source = points atteignables dans le résiduel.
        boolean[] cote = new boolean[n];
        Deque<Integer> file = new ArrayDeque<>();
        file.add(s0); cote[s0] = true;
        while (!file.isEmpty()) {
            int u = file.poll();
            for (int a : adj.get(u)) if (cap[a] > 0 && !cote[vers[a]]) { cote[vers[a]] = true; file.add(vers[a]); }
        }
        List<Remontee> goulots = new ArrayList<>();
        Map<Remontee, Long> flux = new LinkedHashMap<>();
        for (int i = 0; i < m; i++) {
            if (!(segs.get(i) instanceof Remontee)) continue;
            Remontee r = (Remontee) segs.get(i);
            long f = capInitiale[2 * i] - cap[2 * i];
            if (f > 0) flux.put(r, f);
            if (cote[de[2 * i]] && !cote[vers[2 * i]]) goulots.add(r);
        }
        return new RapportCapacite(source, puits, total, goulots, flux);
    }
}
