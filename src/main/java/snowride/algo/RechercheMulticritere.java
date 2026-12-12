package snowride.algo;

import snowride.model.*;
import java.util.*;

/**
 * Extension : itinéraires multicritères (compromis entre durée, longueur et nombre de remontées).
 *
 * Au lieu d'un seul « meilleur » itinéraire, on calcule le front de Pareto : l'ensemble des
 * itinéraires qu'aucun autre ne bat sur les trois critères à la fois. (Un itinéraire A « domine »
 * B si A est au moins aussi bon que B sur les trois critères.)
 *
 * Algorithme : celui de Martins (1984), une généralisation de Dijkstra à plusieurs critères.
 * Chaque point garde une liste d'étiquettes (chemins partiels) qu'aucune autre étiquette du
 * même point ne domine. On sort du tas l'étiquette la plus petite dans l'ordre
 * (durée, longueur, remontées) puis on la prolonge par les segments sortants.
 *
 * Complexité : polynomiale en le nombre d'étiquettes, mais ce nombre peut être exponentiel
 * dans le pire cas. Sur un domaine skiable il reste petit. Garde-fou : MAX_ETIQUETTES.
 *
 * Ensuite, compromis() choisit dans le front l'itinéraire qui minimise une somme pondérée
 * des critères (chaque critère est ramené entre 0 et 1 sur le front), selon les poids de l'usager.
 */
public class RechercheMulticritere {

    public static final int MAX_ETIQUETTES = 200_000;

    /** Un chemin partiel qui arrive à un point, avec ses trois totaux. */
    private static class Etiquette implements Comparable<Etiquette> {
        final int point;
        final int duree;
        final int longueur;
        final int remontees;
        final Etiquette precedente;
        final Segment segment;
        boolean morte = false;

        Etiquette(int point, int duree, int longueur, int remontees, Etiquette precedente, Segment segment) {
            this.point = point;
            this.duree = duree;
            this.longueur = longueur;
            this.remontees = remontees;
            this.precedente = precedente;
            this.segment = segment;
        }

        /** Ordre du tas : durée d'abord, puis longueur, puis nombre de remontées. */
        @Override
        public int compareTo(Etiquette autre) {
            if (duree != autre.duree) return Integer.compare(duree, autre.duree);
            if (longueur != autre.longueur) return Integer.compare(longueur, autre.longueur);
            return Integer.compare(remontees, autre.remontees);
        }

        /** Vrai si cette étiquette est au moins aussi bonne que l'autre sur les trois critères. */
        boolean domine(Etiquette autre) {
            return duree <= autre.duree && longueur <= autre.longueur && remontees <= autre.remontees;
        }
    }

    /**
     * @return les itinéraires du front de Pareto, par durée croissante ; liste vide si aucun chemin
     */
    public List<Itineraire> frontPareto(Domaine d, Point depart, Point arrivee, Filtre filtre) {
        PlusCourtChemin.verifierPoint(d, depart, "départ");
        PlusCourtChemin.verifierPoint(d, arrivee, "arrivée");

        int n = d.nbPoints();
        List<List<Etiquette>> parPoint = new ArrayList<List<Etiquette>>();
        for (int i = 0; i < n; i++) parPoint.add(new ArrayList<Etiquette>());

        PriorityQueue<Etiquette> tas = new PriorityQueue<Etiquette>();
        Etiquette premiere = new Etiquette(depart.getIndex(), 0, 0, 0, null, null);
        parPoint.get(depart.getIndex()).add(premiere);
        tas.add(premiere);
        int nbCreees = 1;
        List<Itineraire> front = new ArrayList<Itineraire>();

        while (!tas.isEmpty()) {
            Etiquette e = tas.poll();
            if (e.morte) continue;
            if (e.point == arrivee.getIndex()) {
                front.add(reconstruire(depart, arrivee, e));
                continue;       // repasser par l'arrivée ne ferait que rallonger
            }
            for (Segment s : d.sortants(d.getPoints().get(e.point))) {
                if (!filtre.accepte(s)) continue;
                int point = s.getExtremite().getIndex();
                Etiquette f = new Etiquette(point, e.duree + s.duree(), e.longueur + s.longueur(),
                        e.remontees + s.nbRemontees(), e, s);

                // f est inutile si une étiquette du même point la domine déjà
                List<Etiquette> anciennes = parPoint.get(point);
                boolean dominee = false;
                for (Etiquette g : anciennes) {
                    if (g.domine(f)) dominee = true;
                }
                if (dominee) continue;

                // sinon on garde f et on supprime les étiquettes qu'elle domine
                List<Etiquette> gardees = new ArrayList<Etiquette>();
                for (Etiquette g : anciennes) {
                    if (f.domine(g)) g.morte = true;
                    else gardees.add(g);
                }
                gardees.add(f);
                parPoint.set(point, gardees);
                tas.add(f);

                nbCreees++;
                if (nbCreees > MAX_ETIQUETTES)
                    throw new IllegalStateException("Recherche multicritère abandonnée : trop d'itinéraires à comparer.");
            }
        }
        return front;
    }

    /**
     * Choisit le meilleur compromis du front selon les poids de l'usager.
     * @param front          front de Pareto (non vide)
     * @param poidsDuree     importance de la durée (au moins 0)
     * @param poidsLongueur  importance de la longueur (au moins 0)
     * @param poidsRemontees importance du nombre de remontées (au moins 0)
     * @return l'itinéraire du front qui minimise la somme pondérée des critères normalisés
     * @throws IllegalArgumentException si le front est vide, un poids négatif ou tous les poids nuls
     */
    public Itineraire compromis(List<Itineraire> front, int poidsDuree, int poidsLongueur, int poidsRemontees) {
        if (front.isEmpty()) throw new IllegalArgumentException("Aucun itinéraire à départager.");
        if (poidsDuree < 0 || poidsLongueur < 0 || poidsRemontees < 0)
            throw new IllegalArgumentException("Les poids doivent être positifs ou nuls.");
        if (poidsDuree + poidsLongueur + poidsRemontees == 0)
            throw new IllegalArgumentException("Au moins un poids doit être non nul.");

        // plus petite et plus grande valeur de chaque critère dans le front
        int minDuree = Integer.MAX_VALUE, maxDuree = Integer.MIN_VALUE;
        int minLongueur = Integer.MAX_VALUE, maxLongueur = Integer.MIN_VALUE;
        int minRemontees = Integer.MAX_VALUE, maxRemontees = Integer.MIN_VALUE;
        for (Itineraire it : front) {
            minDuree = Math.min(minDuree, it.dureeTotale());
            maxDuree = Math.max(maxDuree, it.dureeTotale());
            minLongueur = Math.min(minLongueur, it.longueurTotale());
            maxLongueur = Math.max(maxLongueur, it.longueurTotale());
            minRemontees = Math.min(minRemontees, it.nbRemontees());
            maxRemontees = Math.max(maxRemontees, it.nbRemontees());
        }

        Itineraire meilleur = null;
        double meilleurScore = Double.MAX_VALUE;
        for (Itineraire it : front) {
            double score = poidsDuree * normaliser(it.dureeTotale(), minDuree, maxDuree)
                    + poidsLongueur * normaliser(it.longueurTotale(), minLongueur, maxLongueur)
                    + poidsRemontees * normaliser(it.nbRemontees(), minRemontees, maxRemontees);
            if (score < meilleurScore - 1e-12) {   // en cas d'égalité, on garde le premier (le plus rapide)
                meilleurScore = score;
                meilleur = it;
            }
        }
        return meilleur;
    }

    /**
     * Meilleur itinéraire selon un critère, parmi ceux qui respectent des bornes de durée et de longueur.
     * C'est exact : un itinéraire optimal sous bornes peut toujours être pris dans le front de Pareto
     * (un itinéraire dominé est remplacé par celui qui le domine, aussi bon partout, donc aussi admissible).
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

    /** Valeur du critère pour un chemin ; la durée départage les égalités. */
    private static long cle(Critere critere, Chemin chemin) {
        long valeur;
        if (critere == Critere.DUREE) valeur = chemin.dureeTotale();
        else if (critere == Critere.LONGUEUR) valeur = chemin.longueurTotale();
        else valeur = chemin.nbRemontees();
        return valeur * 1_000_000L + chemin.dureeTotale();
    }

    /** Ramène x entre 0 (le plus petit du front) et 1 (le plus grand). */
    private static double normaliser(int x, int min, int max) {
        if (max == min) return 0;
        return (double) (x - min) / (max - min);
    }

    private Itineraire reconstruire(Point depart, Point arrivee, Etiquette fin) {
        LinkedList<Segment> chemin = new LinkedList<Segment>();
        Etiquette x = fin;
        while (x.segment != null) {
            chemin.addFirst(x.segment);
            x = x.precedente;
        }
        return new Itineraire(depart, arrivee, chemin);
    }
}
