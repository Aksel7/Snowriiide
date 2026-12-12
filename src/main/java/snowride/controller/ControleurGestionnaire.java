package snowride.controller;

import snowride.algo.*;
import snowride.io.GestionEtat;
import snowride.model.*;
import snowride.view.Vue;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/**
 * Menu du gestionnaire : consultation du domaine, ouverture et fermeture des pistes et remontées,
 * accessibilité, impact d'une fermeture (simulé, sans modifier le domaine), débit maximal
 * des remontées et sauvegarde de l'état dans etat.txt.
 */
public class ControleurGestionnaire extends ControleurSession {
    private final Path dossier;
    private final Accessibilite accessibilite = new Accessibilite();
    private final AnalyseCapacite capacite = new AnalyseCapacite();

    /**
     * @param dossier dossier du domaine, où etat.txt est sauvegardé
     */
    public ControleurGestionnaire(Vue vue, Session session, Path dossier) {
        super(vue, session);
        this.dossier = dossier;
    }

    @Override
    public void lancer() {
        while (true) {
            List<String> options = Arrays.asList(
                    "Consulter le domaine",
                    "Ouvrir ou fermer une piste ou une remontée",
                    "Analyser l'accessibilité du domaine",
                    "Étudier l'impact d'une fermeture (sans l'appliquer)",
                    "Débit maximal entre deux points (capacité des remontées)",
                    "Sauvegarder l'état du domaine",
                    "Retour");
            int c = vue.choisir("Menu gestionnaire (" + session.getNom() + ")", options);
            switch (c) {
                case 0: vue.afficherDomaine(domaine); break;
                case 1: ouvrirFermer(); break;
                case 2: vue.afficherRapportImpact("Accessibilité de " + domaine.getNom(),
                        accessibilite.analyser(domaine, new Filtre())); break;
                case 3: etudierFermeture(); break;
                case 4: debit(); break;
                case 5: sauvegarder(); break;
                default: return;
            }
        }
    }

    /** UC3 et UC4 : change l'état d'un segment ; avant une fermeture, montre ses conséquences. */
    void ouvrirFermer() {
        Segment s = demanderSegment("Piste ou remontée");
        if (s == null) return;
        String quoi = (s.estPiste() ? "La piste " : "La remontée ") + s.getId() + " (" + s.getNom() + ")";
        if (s.estOuvert()) {
            RapportImpact r = accessibilite.impactFermeture(domaine, s);
            vue.afficherRapportImpact("Conséquences de la fermeture de " + s.getId(), r);
            if (!vue.confirmer("Confirmer la fermeture ?")) { vue.afficherMessage("Rien n'a été modifié."); return; }
            s.fermer();
            vue.afficherMessage(quoi + " est maintenant FERMÉE.");
        } else {
            if (!vue.confirmer(quoi + " est fermée. L'ouvrir ?")) return;
            s.ouvrir();
            vue.afficherMessage(quoi + " est maintenant OUVERTE.");
        }
        vue.afficherMessage("Pensez à sauvegarder l'état pour le retrouver au prochain lancement.");
    }

    /** UC5 : impact simulé, le domaine n'est pas modifié. */
    void etudierFermeture() {
        Segment s = demanderSegment("Élément dont on étudie la fermeture");
        if (s == null) return;
        if (!s.estOuvert()) { vue.afficherMessage(s.getId() + " est déjà fermé."); return; }
        vue.afficherRapportImpact("Impact de la fermeture de " + s.getId() + " (simulation)",
                accessibilite.impactFermeture(domaine, s));
        vue.afficherMessage(s.getId() + " reste " + s.getEtat() + " : rien n'a été modifié.");
    }

    /** Évolution du besoin : débit max, puis simulation d'une amélioration de capacité. */
    void debit() {
        Point a = demanderPoint("Point de départ des skieurs");
        if (a == null) return;
        Point b = demanderPoint("Point d'arrivée");
        if (b == null) return;
        try {
            RapportCapacite avant = capacite.debitMax(domaine, a, b, new Filtre());
            vue.afficherRapportCapacite(avant);
            if (avant.estIllimite() || avant.getDebit() == 0) return;
            while (vue.confirmer("Simuler une augmentation de capacité d'une remontée ?")) {
                Segment s = demanderSegment("Remontée à améliorer");
                if (s == null) return;
                if (!(s instanceof Remontee)) { vue.afficherErreur(s.getId() + " est une piste, pas une remontée."); continue; }
                Remontee r = (Remontee) s;
                int nouvelle = vue.saisirEntier("Nouvelle capacité de " + r.getId() + " (actuelle " + r.getCapacite()
                        + ") en skieurs/h", 1, 100_000);
                Map<Remontee, Integer> modifiees = new HashMap<Remontee, Integer>();
                modifiees.put(r, nouvelle);
                RapportCapacite apres = capacite.debitMax(domaine, a, b, new Filtre(), modifiees);
                vue.afficherRapportCapacite(apres);
                vue.afficherMessage("Débit : " + avant.getDebit() + " → " + apres.getDebit() + " skieurs/h. "
                        + "(simulation : la capacité réelle de " + r.getId() + " n'a pas changé)");
            }
        } catch (IllegalArgumentException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    /** UC10 : écrit etat.txt dans le dossier du domaine. */
    void sauvegarder() {
        Path f = dossier.resolve("etat.txt");
        try {
            new GestionEtat().sauvegarder(f, domaine);
            vue.afficherMessage("État sauvegardé dans " + f + ".");
        } catch (IOException e) {
            vue.afficherErreur("Sauvegarde impossible : " + e.getMessage());
        }
    }
}
