package snowride.vue;

import snowride.algo.*;
import snowride.modele.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

// la vue du MVC, les controleurs passent que par la donc on pourrait faire une autre interface facilement
public interface Vue {
    void afficherTitre(String titre);
    void afficherMessage(String message);
    void afficherErreur(String message);

    // renvoie l'indice choisi (a partir de 0), ou -1 si plus rien a lire
    int choisir(String titre, List<String> options);

    // null si plus rien a lire
    String lireTexte(String question);

    void afficherPoints(Collection<Point> points);
    void afficherSegments(String titre, List<? extends Segment> segments, Map<Niveau, Double> vitesses);
    void afficherChemin(String titre, Chemin chemin);
    void afficherAccessibilite(RapportAccessibilite rapport);
    void afficherImpact(RapportImpact rapport);
    void afficherCapacite(RapportCapacite rapport);
    void afficherAvertissements(List<String> avertissements);
}
