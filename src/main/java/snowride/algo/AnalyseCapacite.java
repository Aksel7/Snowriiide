package snowride.algo;

import snowride.model.*;
import java.util.*;

/**
 * Débit maximal de skieurs entre deux points (évolution du besoin, rendu 3 section 6).
 *
 * Le domaine est vu comme un réseau de transport : chaque remontée ouverte est un arc de
 * capacité égale à sa capacité horaire, chaque piste un arc de capacité infinie
 * (une piste ne limite pas le débit).
 *
 * Algorithme d'Edmonds-Karp (Ford-Fulkerson où le chemin améliorant est cherché par un BFS) :
 *   1. on cherche dans le « graphe résiduel » un chemin de la source au puits dont tous
 *      les arcs ont encore de la place ;
 *   2. on fait passer sur ce chemin autant de skieurs que le petit arc le permet ;
 *   3. on recommence jusqu'à ce qu'il n'y ait plus de chemin.
 * Le graphe résiduel contient pour chaque arc un « arc inverse » : il permet de défaire
 * un passage décidé plus tôt si c'est utile.
 * Complexité : O(n · m²) avec n points et m segments.
 *
 * Coupe minimale : à la fin, les points encore atteignables depuis la source forment un côté
 * de la coupe. Les remontées qui en sortent sont saturées : ce sont les goulots d'étranglement.
 *
 * Pour étudier une amélioration, on passe des capacités modifiées : le domaine n'est pas touché.
 */
public class AnalyseCapacite {

    /** Capacité « infinie » d'une piste (assez grande, mais sans risque de dépassement). */
    private static final long INFINI = Long.MAX_VALUE / 4;

    /** Débit maximal avec les capacités du domaine. */
    public RapportCapacite debitMax(Domaine d, Point source, Point puits, Filtre filtre) {
        return debitMax(d, source, puits, filtre, new HashMap<Remontee, Integer>());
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
        for (Remontee r : capacitesModifiees.keySet()) {
            if (capacitesModifiees.get(r) <= 0)
                throw new IllegalArgumentException("La capacité de " + r.getId() + " doit être > 0.");
        }

        // --- Construction du graphe résiduel ---
        // Le segment numéro i donne deux arcs : l'arc 2i (sens normal) et l'arc 2i+1 (sens inverse, capacité 0).
        int n = d.nbPoints();
        List<Segment> segments = new ArrayList<Segment>();
        for (Segment s : d.getSegments()) {
            if (filtre.accepte(s)) segments.add(s);
        }
        int m = segments.size();

        int[] origineArc = new int[2 * m];       // index du point de départ de chaque arc
        int[] extremiteArc = new int[2 * m];     // index du point d'arrivée de chaque arc
        long[] capaciteArc = new long[2 * m];    // place restante sur chaque arc
        List<List<Integer>> arcsDuPoint = new ArrayList<List<Integer>>();
        for (int i = 0; i < n; i++) arcsDuPoint.add(new ArrayList<Integer>());

        for (int i = 0; i < m; i++) {
            Segment s = segments.get(i);
            int u = s.getOrigine().getIndex();
            int v = s.getExtremite().getIndex();

            long capacite = INFINI;                          // une piste ne limite pas
            if (s instanceof Remontee) {
                Remontee r = (Remontee) s;
                if (capacitesModifiees.containsKey(r)) capacite = capacitesModifiees.get(r);
                else capacite = r.getCapacite();
            }

            origineArc[2 * i] = u;
            extremiteArc[2 * i] = v;
            capaciteArc[2 * i] = capacite;
            origineArc[2 * i + 1] = v;
            extremiteArc[2 * i + 1] = u;
            capaciteArc[2 * i + 1] = 0;
            arcsDuPoint.get(u).add(2 * i);
            arcsDuPoint.get(v).add(2 * i + 1);
        }
        long[] capaciteInitiale = capaciteArc.clone();

        // --- Boucle d'Edmonds-Karp ---
        int s0 = source.getIndex();
        int t = puits.getIndex();
        long total = 0;
        while (true) {
            // BFS : on cherche un chemin avec de la place, en retenant l'arc qui mène à chaque point
            int[] arcPrecedent = new int[n];
            Arrays.fill(arcPrecedent, -1);
            boolean[] vu = new boolean[n];
            Queue<Integer> file = new LinkedList<Integer>();
            file.add(s0);
            vu[s0] = true;
            while (!file.isEmpty() && !vu[t]) {
                int u = file.poll();
                for (int arc : arcsDuPoint.get(u)) {
                    int v = extremiteArc[arc];
                    if (capaciteArc[arc] > 0 && !vu[v]) {
                        vu[v] = true;
                        arcPrecedent[v] = arc;
                        file.add(v);
                    }
                }
            }
            if (!vu[t]) break;     // plus de chemin : le débit est maximal

            // quantité qu'on peut faire passer = plus petite place restante sur le chemin
            long passage = INFINI;
            int v = t;
            while (v != s0) {
                int arc = arcPrecedent[v];
                passage = Math.min(passage, capaciteArc[arc]);
                v = origineArc[arc];
            }
            if (passage >= INFINI) {
                // chemin fait uniquement de pistes : aucune remontée ne limite le passage
                return new RapportCapacite(source, puits, RapportCapacite.ILLIMITE,
                        new ArrayList<Remontee>(), new HashMap<Remontee, Long>());
            }

            // on retire la place utilisée sur chaque arc, et on l'ajoute sur l'arc inverse
            v = t;
            while (v != s0) {
                int arc = arcPrecedent[v];
                capaciteArc[arc] -= passage;
                capaciteArc[inverse(arc)] += passage;
                v = origineArc[arc];
            }
            total += passage;
        }

        // --- Coupe minimale : points encore atteignables depuis la source ---
        boolean[] cote = new boolean[n];
        Queue<Integer> file = new LinkedList<Integer>();
        file.add(s0);
        cote[s0] = true;
        while (!file.isEmpty()) {
            int u = file.poll();
            for (int arc : arcsDuPoint.get(u)) {
                int v = extremiteArc[arc];
                if (capaciteArc[arc] > 0 && !cote[v]) {
                    cote[v] = true;
                    file.add(v);
                }
            }
        }

        List<Remontee> goulots = new ArrayList<Remontee>();
        Map<Remontee, Long> fluxParRemontee = new LinkedHashMap<Remontee, Long>();
        for (int i = 0; i < m; i++) {
            if (!(segments.get(i) instanceof Remontee)) continue;
            Remontee r = (Remontee) segments.get(i);
            long flux = capaciteInitiale[2 * i] - capaciteArc[2 * i];
            if (flux > 0) fluxParRemontee.put(r, flux);
            boolean sortDeLaCoupe = cote[origineArc[2 * i]] && !cote[extremiteArc[2 * i]];
            if (sortDeLaCoupe) goulots.add(r);
        }
        return new RapportCapacite(source, puits, total, goulots, fluxParRemontee);
    }

    /** Numéro de l'arc inverse : 2i et 2i+1 vont ensemble. */
    private static int inverse(int arc) {
        if (arc % 2 == 0) return arc + 1;
        return arc - 1;
    }
}
