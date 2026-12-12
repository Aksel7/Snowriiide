package snowride.algo;

import snowride.modele.*;

import java.util.*;

// un point est accessible si on peut y aller depuis une entree et en revenir, donc 2 BFS (aller et retour)
public class Accessibilite {
    private final Domaine domaine;

    public Accessibilite(Domaine domaine) {
        this.domaine = domaine;
    }

    public RapportAccessibilite analyser() {
        Set<Point> atteignables = bfs(true);
        Set<Point> retour = bfs(false);
        return new RapportAccessibilite(atteignables, retour, domaine.getPoints());
    }

    // on ferme le segment juste le temps du calcul puis on remet son etat d'avant
    public RapportImpact simulerFermeture(Segment s) {
        RapportAccessibilite avant = analyser();
        Etat etatInitial = s.getEtat();
        s.fermer();
        RapportAccessibilite apres;
        try {
            apres = analyser();
        } finally {
            // comme ca on remet l'etat meme si l'analyse plante
            s.setEtat(etatInitial);
        }
        return new RapportImpact(s, avant, apres);
    }

    // direct = on suit les segments dans leur sens (aller), sinon a l'envers (retour)
    private Set<Point> bfs(boolean direct) {
        Set<Point> vus = new HashSet<>();
        Deque<Point> file = new ArrayDeque<>();
        // on part de tous les points d'acces en meme temps
        for (Point p : domaine.getPointsAcces()) {
            vus.add(p);
            file.add(p);
        }
        while (!file.isEmpty()) {
            Point u = file.poll();
            List<Segment> voisins = direct ? domaine.getSortants(u) : domaine.getEntrants(u);
            for (Segment s : voisins) {
                if (!s.estOuvert()) continue;
                Point v = direct ? s.getExtremite() : s.getOrigine();
                // add renvoie faux si deja vu, donc on le remet pas dans la file
                if (vus.add(v)) file.add(v);
            }
        }
        return vus;
    }
}
