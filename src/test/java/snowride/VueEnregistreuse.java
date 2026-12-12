package snowride;

import snowride.model.*;
import snowride.view.FinDeSaisieException;
import snowride.view.Vue;

import java.util.*;

/**
 * Fausse vue pour les tests d'intégration (TI-04) : elle répond avec des réponses écrites
 * à l'avance et garde tout ce que les contrôleurs lui envoient. Elle prouve que les contrôleurs
 * ne dépendent que de l'interface Vue.
 */
class VueEnregistreuse implements Vue {
    private final Deque<String> reponses;
    final List<String> messages = new ArrayList<>();
    final List<String> erreurs = new ArrayList<>();
    final List<Chemin> chemins = new ArrayList<>();
    final List<String> aucunResultat = new ArrayList<>();
    final List<RapportImpact> rapports = new ArrayList<>();
    final List<RapportCapacite> capacites = new ArrayList<>();

    VueEnregistreuse(String... reponses) { this.reponses = new ArrayDeque<>(List.of(reponses)); }

    private String suivante() {
        if (reponses.isEmpty()) throw new FinDeSaisieException();
        return reponses.poll();
    }

    @Override public void afficherTitre(String titre) { messages.add(titre); }
    @Override public void afficherMessage(String message) { messages.add(message); }
    @Override public void afficherErreur(String message) { erreurs.add(message); }
    @Override public int choisir(String titre, List<String> options) { return Integer.parseInt(suivante()) - 1; }
    @Override public String saisirTexte(String invite) { return suivante(); }
    @Override public int saisirEntier(String invite, int min, int max) { return Integer.parseInt(suivante()); }
    @Override public boolean confirmer(String question) { return suivante().equals("o"); }
    @Override public void afficherDomaine(Domaine d) { messages.add("domaine " + d.getNom()); }
    @Override public void afficherSegments(String titre, List<Segment> segments) { messages.add(titre); }
    @Override public void afficherChemin(Chemin c) { chemins.add(c); }
    @Override public void afficherAucunResultat(String raison) { aucunResultat.add(raison); }
    @Override public void afficherRapportImpact(String titre, RapportImpact r) { rapports.add(r); }
    @Override public void afficherRapportCapacite(RapportCapacite r) { capacites.add(r); }
    @Override public void afficherFrontPareto(List<Itineraire> front) { messages.add("front " + front.size()); }
    @Override public void afficherCriteres(Criteres c) { messages.add("criteres"); }
}
