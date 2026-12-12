package snowride.controller;

import snowride.algo.Accessibilite;
import snowride.algo.Filtre;
import snowride.io.*;
import snowride.model.*;
import snowride.view.Vue;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * Contrôleur d'entrée : choix du domaine (chargé par {@link ChargeurDomaine}), création des sessions
 * simulées (un gestionnaire, un ou plusieurs usagers) et passage d'une session à l'autre.
 * Toutes les sessions d'un domaine partagent le même objet {@link Domaine} : une fermeture
 * décidée par un gestionnaire est vue tout de suite par les usagers.
 */
public class ControleurPrincipal {
    private final Vue vue;
    private final Path racine;

    /**
     * @param vue    vue utilisée pour tous les échanges
     * @param racine dossier qui contient un sous-dossier par domaine (data/domaines)
     */
    public ControleurPrincipal(Vue vue, Path racine) {
        this.vue = vue;
        this.racine = racine;
    }

    /** Boucle principale : choisir un domaine, puis travailler dessus jusqu'à « changer de domaine » ou « quitter ». */
    public void lancer() {
        vue.afficherTitre("SnowRide : gestion d'un domaine skiable");
        while (true) {
            Path dossier = choisirDossier();
            if (dossier == null) { vue.afficherMessage("Au revoir."); return; }
            Domaine d = charger(dossier);
            if (d == null) continue;
            if (!travailler(d, dossier)) { vue.afficherMessage("Au revoir."); return; }
        }
    }

    /** @return les dossiers de domaines (ceux qui contiennent un domaine.txt), y compris ceux de invalides/ */
    List<Path> dossiersDomaines() {
        List<Path> r = new ArrayList<>();
        try (Stream<Path> s = Files.walk(racine, 2)) {
            s.filter(p -> Files.isRegularFile(p.resolve("domaine.txt"))).sorted().forEach(r::add);
        } catch (IOException e) {
            vue.afficherErreur("Impossible de lire le dossier " + racine + " : " + e.getMessage());
        }
        return r;
    }

    private Path choisirDossier() {
        List<Path> dossiers = dossiersDomaines();
        if (dossiers.isEmpty()) {
            vue.afficherErreur("Aucun domaine trouvé dans " + racine.toAbsolutePath()
                    + ". Lancez le programme depuis la racine du projet ou passez le dossier en argument.");
            return null;
        }
        List<String> options = dossiers.stream().map(p -> racine.relativize(p).toString().replace('\\', '/'))
                .collect(Collectors.toList());
        options.add("Quitter");
        int c = vue.choisir("Choisir un domaine skiable", options);
        return c == dossiers.size() ? null : dossiers.get(c);
    }

    /** Charge le domaine et affiche les erreurs éventuelles ; null si le chargement échoue. */
    Domaine charger(Path dossier) {
        try {
            Domaine d = new ChargeurDomaine().charger(dossier);
            long pistes = d.getSegments().stream().filter(Segment::estPiste).count();
            vue.afficherMessage("Domaine « " + d.getNom() + " » chargé : " + d.nbPoints() + " points, "
                    + pistes + " pistes, " + (d.getSegments().size() - pistes) + " remontées.");
            avertirSiNonConnexe(d);
            return d;
        } catch (FormatFichierException e) {
            vue.afficherErreur("Fichier mal formé, domaine non chargé : " + e.getMessage());
        } catch (DonneesIncoherentesException e) {
            vue.afficherErreur("Données incohérentes, domaine non chargé (" + e.getErreurs().size() + " erreur(s)) :");
            for (String err : e.getErreurs()) vue.afficherErreur("  " + err);
        }
        return null;
    }

    /** Avertit si une partie du domaine n'est pas accessible depuis les points d'accès (cas « valperdu »). */
    private void avertirSiNonConnexe(Domaine d) {
        RapportImpact r = new Accessibilite().analyser(d, new Filtre());
        if (!r.getPointsInaccessibles().isEmpty() || !r.getPointsSansRetour().isEmpty())
            vue.afficherMessage("Attention : domaine pas entièrement accessible (" + r.getPointsInaccessibles().size()
                    + " point(s) inaccessible(s), " + r.getPointsSansRetour().size()
                    + " sans retour). Détails dans le menu gestionnaire.");
    }

    /**
     * Menu des sessions sur un domaine.
     * @return faux si l'utilisateur veut quitter le programme, vrai pour changer de domaine
     */
    private boolean travailler(Domaine d, Path dossier) {
        GestionSessions sessions = new GestionSessions();
        ouvrir(nouvelleSession(sessions, d), dossier);
        while (true) {
            Session a = sessions.getActive();
            int c = vue.choisir("Sessions sur " + d.getNom() + " (active : " + a.getNom() + ", " + a.getProfil() + ")",
                    List.of("Reprendre la session active", "Nouvelle session", "Changer de session",
                            "Changer de domaine", "Quitter"));
            switch (c) {
                case 0: ouvrir(a, dossier); break;
                case 1: ouvrir(nouvelleSession(sessions, d), dossier); break;
                case 2: changerSession(sessions, dossier); break;
                case 3: return true;
                default: return false;
            }
        }
    }

    private Session nouvelleSession(GestionSessions sessions, Domaine d) {
        int p = vue.choisir("Profil de la nouvelle session", List.of("Usager", "Gestionnaire"));
        Profil profil = p == 0 ? Profil.USAGER : Profil.GESTIONNAIRE;
        String nom = vue.saisirTexte("Nom de la session (vide = automatique)");
        if (nom.isEmpty()) nom = (profil == Profil.USAGER ? "usager" : "gestionnaire") + (sessions.getSessions().size() + 1);
        return sessions.nouvelleSession(nom, profil, d);
    }

    private void changerSession(GestionSessions sessions, Path dossier) {
        List<Session> l = sessions.getSessions();
        List<String> options = l.stream().map(s -> s.getNom() + " (" + s.getProfil() + ")").collect(Collectors.toList());
        Session s = l.get(vue.choisir("Choisir une session", options));
        sessions.changerSession(s);
        ouvrir(s, dossier);
    }

    /** Ouvre le menu qui correspond au profil de la session. */
    private void ouvrir(Session s, Path dossier) {
        vue.afficherMessage("Session « " + s.getNom() + " » (" + s.getProfil() + ")");
        if (s.getProfil() == Profil.GESTIONNAIRE) new ControleurGestionnaire(vue, s, dossier).lancer();
        else new ControleurUsager(vue, s).lancer();
    }
}
