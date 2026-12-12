package snowride.algo;

import snowride.model.*;
import java.util.*;

/**
 * Extension : itinéraires multicritères (compromis entre durée, longueur et nombre de remontées).
 *
 * <p>Au lieu d'un seul « meilleur » itinéraire, on calcule le <b>front de Pareto</b> : l'ensemble
 * des itinéraires qu'aucun autre ne bat sur les trois critères à la fois. Algorithme de Martins
 * (1984), généralisation de Dijkstra à plusieurs critères : chaque point garde une liste
 * d'étiquettes non dominées ; on retire du tas l'étiquette la plus petite dans l'ordre
 * lexicographique (durée, longueur, remontées), qui est alors définitive, et on la prolonge.</p>
 *
 * <p>Complexité : polynomiale en le nombre d'étiquettes, mais ce nombre peut être exponentiel dans
 * le pire cas ; en pratique il reste petit sur un domaine skiable. Garde-fou : {@link #MAX_ETIQUETTES}.</p>
 *
 * <p>{@link #compromis} choisit ensuite dans le front l'itinéraire qui minimise une somme pondérée
 * des critères normalisés (chaque critère ramené entre 0 et 1 sur le front), selon les poids de l'usager.</p>
 */
public class RechercheMulticritere {

    public static final int MAX_ETIQUETTES = 200_000;

    private static final class Etiquette {
        final int point;
        final int duree, longueur, remontees;
        final Etiquette pred;
        final Segment segment;
        boolean morte;

        Etiquette(int point, int duree, int longueur, int remontees, Etiquette pred, Segment segment) {
            this.point = point; this.duree = duree; this.longueur = longueur; this.remontees = remontees;
            this.pred = pred; this.segment = segment;
        }

        boolean domine(Etiquette o) {
            return duree <= o.duree && longueur <= o.longueur && remontees <= o.remontees;
        }
    }

    /**
     * @return les itinéraires du front de Pareto, triés par durée croissante ; liste vide si aucun chemin
     */
    public List<Itineraire> frontPareto(Domaine d, Point depart, Point arrivee, Filtre filtre) {
        PlusCourtChemin.verifierPoint(d, depart, "départ");
        PlusCourtChemin.verifierPoint(d, arrivee, "arrivée");
        int n = d.nbPoints();
        List<List<Etiquette>> parPoint = new ArrayList<>();
        for (int i = 0; i < n; i++) parPoint.add(new ArrayList<>());
        Comparator<Etiquette> lexico = Comparator.<Etiquette>comparingInt(e -> e.duree)
                .thenComparingInt(e -> e.longueur).thenComparingInt(e -> e.remontees);
        PriorityQueue<Etiquette> tas = new PriorityQueue<>(lexico);
        Etiquette e0 = new Etiquette(depart.getIndex(), 0, 0, 0, null, null);
        parPoint.get(depart.getIndex()).add(e0);
        tas.add(e0);
        int crees = 1;
        List<Itineraire> front = new ArrayList<>();

        while (!tas.isEmpty()) {
            Etiquette e = tas.poll();
            if (e.morte) continue;
            if (e.point == arrivee.getIndex()) {
                front.add(reconstruire(depart, arrivee, e));
                continue;   // repasser par l'arrivée ne peut que rallonger
            }
            for (Segment s : d.sortants(d.getPoints().get(e.point))) {
                if (!filtre.accepte(s)) continue;
                Etiquette f = new Etiquette(s.getExtremite().getIndex(), e.duree + s.duree(),
                        e.longueur + s.longueur(), e.remontees + s.nbRemontees(), e, s);
                List<Etiquette> l = parPoint.get(f.point);
                boolean dominee = false;
                for (Etiquette g : l) if (g.domine(f)) { dominee = true; break; }
                if (dominee) continue;
                for (Etiquette g : l) if (f.domine(g)) g.morte = true;
                l.removeIf(g -> g.morte);
                l.add(f);
                tas.add(f);
                if (++crees > MAX_ETIQUETTES)
                    throw new IllegalStateException("Recherche multicritère abandonnée : trop d'itinéraires à comparer.");
            }
        }
        return front;
    }

    /**
     * Choisit le meilleur compromis du front selon les poids de l'usager.
     * @param front        front de Pareto (non vide)
     * @param poidsDuree    importance de la durée (≥ 0)
     * @param poidsLongueur importance de la longueur (≥ 0)
     * @param poidsRemontees importance du nombre de remontées (≥ 0)
     * @return l'itinéraire du front qui minimise la somme pondérée des critères normalisés
     * @throws IllegalArgumentException si le front est vide, un poids négatif ou tous les poids nuls
     */
    public Itineraire compromis(List<Itineraire> front, int poidsDuree, int poidsLongueur, int poidsRemontees) {
        if (front.isEmpty()) throw new IllegalArgumentException("Aucun itinéraire à départager.");
        if (poidsDuree < 0 || poidsLongueur < 0 || poidsRemontees < 0)
            throw new IllegalArgumentException("Les poids doivent être positifs ou nuls.");
        if (poidsDuree + poidsLongueur + poidsRemontees == 0)
            throw new IllegalArgumentException("Au moins un poids doit être non nul.");
        IntSummaryStatistics sd = front.stream().mapToInt(Chemin::dureeTotale).summaryStatistics();
        IntSummaryStatistics sl = front.stream().mapToInt(Chemin::longueurTotale).summaryStatistics();
        IntSummaryStatistics sr = front.stream().mapToInt(Chemin::nbRemontees).summaryStatistics();
        Itineraire meilleur = null;
        double score = Double.MAX_VALUE;
        for (Itineraire it : front) {
            double v = poidsDuree * norm(it.dureeTotale(), sd)
                    + poidsLongueur * norm(it.longueurTotale(), sl)
                    + poidsRemontees * norm(it.nbRemontees(), sr);
            if (v < score - 1e-12) { score = v; meilleur = it; }
        }
        return meilleur;
    }

    /**
     * Meilleur itinéraire selon un critère, parmi ceux qui respectent des bornes de durée et de longueur.
     * Exact : un itinéraire optimal sous bornes peut toujours être pris dans le front de Pareto
     * (un itinéraire dominé est remplacé par celui qui le domine, aussi bon partout et donc aussi admissible).
     * @param dureeMax    en secondes, 0 = pas de borne
     * @param longueurMax en mètres, 0 = pas de borne
     * @return le meilleur itinéraire admissible, ou null s'il n'y en a aucun
     */
    public Itineraire meilleurSousBornes(List<Itineraire> front, Critere critere, int dureeMax, int longueurMax) {
        Itineraire meilleur = null;
        for (Itineraire it : front) {
            if (dureeMax > 0 && it.dureeTotale() > dureeMax) continue;
            if (longueurMax > 0 && it.longueurTotale() > longueurMax) continue;
            if (meilleur == null || cle(critere, it) < cle(critere, meilleur)) meilleur = it;
        }
        return meilleur;
    }

    private static long cle(Critere c, Chemin it) {
        long v = c == Critere.DUREE ? it.dureeTotale() : c == Critere.LONGUEUR ? it.longueurTotale() : it.nbRemontees();
        return v * 1_000_000L + it.dureeTotale();
    }

    private static double norm(int x, IntSummaryStatistics s) {
        return s.getMax() == s.getMin() ? 0 : (double) (x - s.getMin()) / (s.getMax() - s.getMin());
    }

    private Itineraire reconstruire(Point depart, Point arrivee, Etiquette e) {
        LinkedList<Segment> chemin = new LinkedList<>();
        for (Etiquette x = e; x.segment != null; x = x.pred) chemin.addFirst(x.segment);
        return new Itineraire(depart, arrivee, chemin);
    }
}
