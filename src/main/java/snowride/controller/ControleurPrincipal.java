package snowride.controller;

import snowride.algo.Accessibilite;
import snowride.algo.Filtre;
import snowride.io.*;
import snowride.model.*;
import snowride.view.Vue;

import java.io.File;
import java.nio.file.Path;
import java.util.*;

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
            if (dossier == null) {
                vue.afficherMessage("Au revoir.");
                return;
            }
            Domaine d = charger(dossier);
            if (d == null) continue;
            boolean continuer = travailler(d, dossier);
            if (!continuer) {
                vue.afficherMessage("Au revoir.");
                return;
            }
        }
    }

    /**
     * Cherche les dossiers de domaines : ceux qui contiennent un domaine.txt,
     * directement dans la racine (petitval...) ou un niveau plus bas (invalides/01_...).
     */
    List<Path> dossiersDomaines() {
        List<Path> resultat = new ArrayList<Path>();
        File[] niveau1 = racine.toFile().listFiles();
        if (niveau1 == null) {
            vue.afficherErreur("Impossible de lire le dossier " + racine);
            return resultat;
        }
        for (File f1 : niveau1) {
            if (!f1.isDirectory()) continue;
            if (new File(f1, "domaine.txt").isFile()) resultat.add(f1.toPath());
            File[] niveau2 = f1.listFiles();
            if (niveau2 == null) continue;
            for (File f2 : niveau2) {
                if (f2.isDirectory() && new File(f2, "domaine.txt").isFile()) resultat.add(f2.toPath());
            }
        }
        Collections.sort(resultat);   // ordre alphabétique
        return resultat;
    }

    private Path choisirDossier() {
        List<Path> dossiers = dossiersDomaines();
        if (dossiers.isEmpty()) {
            vue.afficherErreur("Aucun domaine trouvé dans " + racine.toAbsolutePath()
                    + ". Lancez le programme depuis la racine du projet ou passez le dossier en argument.");
            return null;
        }
        List<String> options = new ArrayList<String>();
        for (Path p : dossiers) {
            String nom = racine.relativize(p).toString().replace('\\', '/');
            options.add(nom);
        }
        options.add("Quitter");
        int c = vue.choisir("Choisir un domaine skiable", options);
        if (c == dossiers.size()) return null;   // dernier choix : Quitter
        return dossiers.get(c);
    }

    /** Charge le domaine et affiche les erreurs éventuelles ; null si le chargement échoue. */
    Domaine charger(Path dossier) {
        try {
            Domaine d = new ChargeurDomaine().charger(dossier);
            int nbPistes = 0;
            for (Segment s : d.getSegments()) {
                if (s.estPiste()) nbPistes++;
            }
            int nbRemontees = d.getSegments().size() - nbPistes;
            vue.afficherMessage("Domaine « " + d.getNom() + " » chargé : " + d.nbPoints() + " points, "
                    + nbPistes + " pistes, " + nbRemontees + " remontées.");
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
            List<String> options = Arrays.asList("Reprendre la session active", "Nouvelle session",
                    "Changer de session", "Changer de domaine", "Quitter");
            int c = vue.choisir("Sessions sur " + d.getNom() + " (active : " + a.getNom() + ", " + a.getProfil() + ")",
                    options);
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
        int p = vue.choisir("Profil de la nouvelle session", Arrays.asList("Usager", "Gestionnaire"));
        Profil profil = Profil.USAGER;
        String prefixe = "usager";
        if (p == 1) {
            profil = Profil.GESTIONNAIRE;
            prefixe = "gestionnaire";
        }
        String nom = vue.saisirTexte("Nom de la session (vide = automatique)");
        if (nom.isEmpty()) nom = prefixe + (sessions.getSessions().size() + 1);
        return sessions.nouvelleSession(nom, profil, d);
    }

    private void changerSession(GestionSessions sessions, Path dossier) {
        List<Session> liste = sessions.getSessions();
        List<String> options = new ArrayList<String>();
        for (Session s : liste) options.add(s.getNom() + " (" + s.getProfil() + ")");
        Session choisie = liste.get(vue.choisir("Choisir une session", options));
        sessions.changerSession(choisie);
        ouvrir(choisie, dossier);
    }

    /** Ouvre le menu qui correspond au profil de la session. */
    private void ouvrir(Session s, Path dossier) {
        vue.afficherMessage("Session « " + s.getNom() + " » (" + s.getProfil() + ")");
        if (s.getProfil() == Profil.GESTIONNAIRE) new ControleurGestionnaire(vue, s, dossier).lancer();
        else new ControleurUsager(vue, s).lancer();
    }
}
