package snowride.vue;

import snowride.algo.*;
import snowride.modele.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Interface de la vue (patron MVC). Les contrôleurs ne connaissent que cette interface :
 * on peut remplacer la console par une interface graphique sans modifier le modèle
 * ni les contrôleurs.
 */
public interface Vue {
    void afficherTitre(String titre);
    void afficherMessage(String message);
    void afficherErreur(String message);

    /**
     * Affiche une liste d'options numérotées à partir de 1 et renvoie l'option choisie.
     * @return l'indice choisi (0 pour la première option), ou -1 si la saisie est terminée
     */
    int choisir(String titre, List<String> options);

    /** @return le texte saisi, ou null si la saisie est terminée */
    String lireTexte(String question);

    void afficherPoints(Collection<Point> points);
    void afficherSegments(String titre, List<? extends Segment> segments, Map<Niveau, Double> vitesses);
    void afficherChemin(String titre, Chemin chemin);
    void afficherAccessibilite(RapportAccessibilite rapport);
    void afficherImpact(RapportImpact rapport);
    void afficherCapacite(RapportCapacite rapport);
    void afficherAvertissements(List<String> avertissements);
}
