package snowride.algo;

import snowride.model.*;
import java.util.*;

/**
 * Parcours de glisse de N descentes, avec ou sans retour au point de départ.
 *
 * Idée : on « déplie » le graphe en états (point, nombre de descentes déjà faites).
 *   - une piste fait passer de (u, k) à (v, k+1)
 *   - une remontée fait passer de (u, k) à (v, k)
 * L'état d'arrivée est (départ, N) avec retour, ou (n'importe quel point, N) sans retour.
 *
 * Sur ce graphe d'états on applique Dijkstra, mais au lieu d'une seule distance par état
 * on garde des « étiquettes » : chacune est un chemin partiel avec son coût, sa durée et
 * sa longueur. Ainsi on peut abandonner un chemin dès qu'il dépasse la durée ou la longueur
 * maximale demandée. Une étiquette n'est supprimée que si une autre étiquette du même état
 * est au moins aussi bonne sur tout ce qui compte (on dit qu'elle la « domine »).
 * Les étiquettes sortent du tas par coût croissant : la première qui atteint l'état final
 * est donc le meilleur parcours qui respecte les contraintes.
 *
 * Option « parcours varié » : chaque étiquette retient les pistes déjà prises
 * (un tableau de booléens) et refuse de reprendre la même piste.
 *
 * Complexité : sans bornes ni parcours varié, c'est un Dijkstra sur (N+1)n états :
 * O((N+1)(n+m) log((N+1)n)). Avec des bornes ou le parcours varié, le nombre d'étiquettes
 * peut grossir (problème difficile en général) : on le limite à MAX_ETIQUETTES.
 */
public class RechercheParcours {

    /** Garde-fou : au-delà, la recherche est abandonnée avec un message clair. */
    public static final int MAX_ETIQUETTES = 500_000;

    /** Un chemin partiel qui arrive dans un état (point, descentes). */
    private static class Etiquette implements Comparable<Etiquette> {
        final int etat;
        final long cle;           // coût selon le critère choisi
        final int duree;          // durée cumulée en secondes
        final int longueur;       // longueur cumulée en mètres
        final boolean[] pistes;   // pistes déjà prises (parcours varié), sinon null
        final Etiquette precedente;
        final Segment segment;    // segment qui a mené ici (null pour la première étiquette)
        boolean morte = false;    // vrai si une autre étiquette la domine

        Etiquette(int etat, long cle, int duree, int longueur, boolean[] pistes,
                  Etiquette precedente, Segment segment) {
            this.etat = etat;
            this.cle = cle;
            this.duree = duree;
            this.longueur = longueur;
            this.pistes = pistes;
            this.precedente = precedente;
            this.segment = segment;
        }

        @Override
        public int compareTo(Etiquette autre) {
            return Long.compare(this.cle, autre.cle);
        }
    }

    /**
     * Cherche un parcours de criteres.getNbDescentes() descentes depuis depart.
     * @param d        domaine
     * @param depart   point de départ, non null
     * @param criteres critères de la session (critère optimisé, filtres, bornes, parcours varié)
     * @param retour   vrai si le parcours doit revenir au point de départ
     * @return le meilleur parcours selon le critère qui respecte toutes les contraintes,
     *         ou null s'il n'en existe aucun
     * @throws IllegalStateException si les critères sont incohérents ou si la recherche dépasse la limite
     */
    public Parcours chercher(Domaine d, Point depart, Criteres criteres, boolean retour) {
        criteres.valider();
        return chercher(d, depart, criteres.getNbDescentes(), retour, criteres.getCritere(),
                Filtre.depuis(criteres), criteres.getDureeMax(), criteres.getLongueurMax(),
                criteres.isParcoursVarie());
    }

    /** Recherche sans borne ni parcours varié (utilisée par les tests). */
    Parcours chercher(Domaine d, Point depart, int nbDescentes, boolean retour,
                      Critere critere, Filtre filtre) {
        return chercher(d, depart, nbDescentes, retour, critere, filtre, 0, 0, false);
    }

    /**
     * Recherche complète.
     * @param dureeMax    borne de durée en secondes (0 = aucune)
     * @param longueurMax borne de longueur en mètres (0 = aucune)
     * @param varie       vrai pour interdire de reprendre une même piste
     */
    public Parcours chercher(Domaine d, Point depart, int nbDescentes, boolean retour, Critere critere,
                             Filtre filtre, int dureeMax, int longueurMax, boolean varie) {
        PlusCourtChemin.verifierPoint(d, depart, "départ");
        if (nbDescentes < 1) throw new IllegalArgumentException("Il faut au moins une descente.");

        int n = d.nbPoints();
        int k = nbDescentes + 1;                  // valeurs possibles du compteur : 0 à nbDescentes
        boolean avecDuree = dureeMax > 0;
        boolean avecLongueur = longueurMax > 0;

        // pour chaque état, la liste des étiquettes qu'on garde
        List<List<Etiquette>> parEtat = new ArrayList<List<Etiquette>>();
        for (int i = 0; i < n * k; i++) parEtat.add(new ArrayList<Etiquette>());

        PriorityQueue<Etiquette> tas = new PriorityQueue<Etiquette>();
        boolean[] aucunePiste = null;
        if (varie) aucunePiste = new boolean[d.getSegments().size()];
        Etiquette premiere = new Etiquette(numeroEtat(depart.getIndex(), 0, k), 0, 0, 0,
                aucunePiste, null, null);
        ajouter(parEtat, premiere, avecDuree, avecLongueur);
        tas.add(premiere);
        int nbCreees = 1;

        while (!tas.isEmpty()) {
            Etiquette e = tas.poll();
            if (e.morte) continue;                // une meilleure étiquette l'a remplacée
            int u = e.etat / k;                   // point
            int descentes = e.etat % k;           // nombre de descentes déjà faites

            boolean fini = descentes == nbDescentes && (!retour || u == depart.getIndex());
            if (fini) return reconstruire(d, depart, e, k, retour);

            for (Segment s : d.sortants(d.getPoints().get(u))) {
                if (!filtre.accepte(s)) continue;
                int nouvellesDescentes = descentes;
                if (s.estPiste()) nouvellesDescentes++;
                if (nouvellesDescentes > nbDescentes) continue;

                int duree = e.duree + s.duree();
                int longueur = e.longueur + s.longueur();
                if (avecDuree && duree > dureeMax) continue;          // borne dépassée : on abandonne
                if (avecLongueur && longueur > longueurMax) continue;

                boolean[] pistes = e.pistes;
                if (varie && s.estPiste()) {
                    if (pistes[s.getIndex()]) continue;               // piste déjà prise
                    pistes = pistes.clone();                          // copie, pour ne pas modifier celle de e
                    pistes[s.getIndex()] = true;
                }

                int etatSuivant = numeroEtat(s.getExtremite().getIndex(), nouvellesDescentes, k);
                long cle = e.cle + PlusCourtChemin.cle(critere, s);
                Etiquette f = new Etiquette(etatSuivant, cle, duree, longueur, pistes, e, s);
                if (ajouter(parEtat, f, avecDuree, avecLongueur)) {
                    tas.add(f);
                    nbCreees++;
                    if (nbCreees > MAX_ETIQUETTES) {
                        throw new IllegalStateException("Recherche abandonnée : trop de possibilités à explorer"
                                + " (plus de " + MAX_ETIQUETTES + "). Réduisez le nombre de descentes"
                                + " ou relâchez les contraintes.");
                    }
                }
            }
        }
        return null;
    }

    /**
     * Ajoute l'étiquette f à son état, sauf si une étiquette déjà présente la domine.
     * Les étiquettes que f domine sont supprimées.
     * @return vrai si f est gardée
     */
    private static boolean ajouter(List<List<Etiquette>> parEtat, Etiquette f,
                                   boolean avecDuree, boolean avecLongueur) {
        List<Etiquette> anciennes = parEtat.get(f.etat);
        for (Etiquette g : anciennes) {
            if (domine(g, f, avecDuree, avecLongueur)) return false;
        }
        List<Etiquette> gardees = new ArrayList<Etiquette>();
        for (Etiquette g : anciennes) {
            if (domine(f, g, avecDuree, avecLongueur)) g.morte = true;
            else gardees.add(g);
        }
        gardees.add(f);
        parEtat.set(f.etat, gardees);
        return true;
    }

    /** a domine b : a est au moins aussi bonne que b sur tout ce qui compte. */
    private static boolean domine(Etiquette a, Etiquette b, boolean avecDuree, boolean avecLongueur) {
        if (a.cle > b.cle) return false;
        if (avecDuree && a.duree > b.duree) return false;
        if (avecLongueur && a.longueur > b.longueur) return false;
        if (a.pistes != null) {
            // a ne doit pas avoir pris une piste que b n'a pas prise (sinon b a plus de choix devant elle)
            for (int i = 0; i < a.pistes.length; i++) {
                if (a.pistes[i] && !b.pistes[i]) return false;
            }
        }
        return true;
    }

    /** Numéro de l'état (point, descentes) dans les tableaux : point * k + descentes. */
    private static int numeroEtat(int point, int descentes, int k) {
        return point * k + descentes;
    }

    /** Remonte la chaîne des étiquettes précédentes pour retrouver la suite de segments. */
    private Parcours reconstruire(Domaine d, Point depart, Etiquette fin, int k, boolean retour) {
        LinkedList<Segment> chemin = new LinkedList<Segment>();
        Point arrivee = d.getPoints().get(fin.etat / k);
        Etiquette x = fin;
        while (x.segment != null) {
            chemin.addFirst(x.segment);
            x = x.precedente;
        }
        return new Parcours(depart, arrivee, chemin, retour);
    }
}
