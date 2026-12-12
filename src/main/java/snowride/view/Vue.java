package snowride.view;

import snowride.model.*;
import java.util.List;

/**
 * Interface de la vue (patron MVC). Les contrôleurs ne connaissent que cette interface :
 * on peut remplacer la console par une IHM graphique (ou par une fausse vue de test)
 * sans modifier ni les contrôleurs ni les classes métier.
 *
 * <p>Les méthodes de saisie garantissent une réponse valide : c'est la vue qui redemande
 * en cas de saisie incorrecte. Si l'entrée est épuisée, elles lèvent {@link FinDeSaisieException}.</p>
 */
public interface Vue {

    /** Affiche un titre de section. */
    void afficherTitre(String titre);

    /** Affiche un message d'information. */
    void afficherMessage(String message);

    /** Affiche un message d'erreur compréhensible (jamais de trace Java). */
    void afficherErreur(String message);

    /**
     * Présente un menu et renvoie le choix de l'utilisateur.
     * @return l'indice de l'option choisie, de 0 à options.size() - 1
     */
    int choisir(String titre, List<String> options);

    /** @return le texte saisi, sans espaces autour (éventuellement vide) */
    String saisirTexte(String invite);

    /** @return un entier compris entre min et max (la vue redemande sinon) */
    int saisirEntier(String invite, int min, int max);

    /** @return vrai si l'utilisateur répond oui */
    boolean confirmer(String question);

    /** Affiche la description complète du domaine (points, pistes, remontées et leur état). */
    void afficherDomaine(Domaine d);

    /** Affiche une liste de pistes ou remontées. */
    void afficherSegments(String titre, List<Segment> segments);

    /** Affiche un itinéraire ou un parcours étape par étape, avec les totaux. */
    void afficherChemin(Chemin c);

    /** Indique qu'une recherche n'a donné aucun résultat, avec la raison. */
    void afficherAucunResultat(String raison);

    /** Affiche un rapport d'accessibilité ou d'impact d'une fermeture. */
    void afficherRapportImpact(String titre, RapportImpact r);

    /** Affiche le débit maximal entre deux points et les remontées qui le limitent. */
    void afficherRapportCapacite(RapportCapacite r);

    /** Affiche les itinéraires du front de Pareto (extension multicritère). */
    void afficherFrontPareto(List<Itineraire> front);

    /** Affiche les critères de recherche de la session. */
    void afficherCriteres(Criteres c);
}
