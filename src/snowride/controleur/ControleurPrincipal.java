package snowride.controleur;

import snowride.donnees.ChargeurDomaine;
import snowride.exceptions.DonneesIncoherentesException;
import snowride.exceptions.FormatFichierException;
import snowride.modele.Domaine;
import snowride.vue.Vue;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// on choisit un domaine puis un profil (usager ou gestionnaire), chacun a son controleur
public class ControleurPrincipal {
    private final Vue vue;
    private final Path dossierDonnees;
    private Domaine domaine;
    private Path dossierDomaine;      // pour savoir ou sauvegarder etat.txt

    // dossierDonnees contient un sous-dossier par domaine
    public ControleurPrincipal(Vue vue, Path dossierDonnees) {
        this.vue = vue;
        this.dossierDonnees = dossierDonnees;
    }

    public Domaine getDomaine() { return domaine; }

    public void lancer() {
        vue.afficherTitre("SnowRide – gestion d'un domaine skiable");
        if (!choisirDomaine()) return;
        while (true) {
            int choix = vue.choisir("Session – domaine " + domaine.getNom(),
                    List.of("Profil usager (borne interactive)", "Profil gestionnaire", "Changer de domaine", "Quitter"));
            switch (choix) {
                case 0: new ControleurUsager(vue, domaine).lancer(); break;
                case 1: new ControleurGestionnaire(vue, domaine, dossierDomaine).lancer(); break;
                case 2: if (!choisirDomaine()) return; break;
                default:   // Quitter ou fin de saisie
                    vue.afficherMessage("Au revoir.");
                    return;
            }
        }
    }

    // un domaine = un sous-dossier qui contient un domaine.txt
    public List<Path> domainesDisponibles() {
        List<Path> res = new ArrayList<>();
        try (DirectoryStream<Path> contenu = Files.newDirectoryStream(dossierDonnees)) {
            for (Path p : contenu)
                if (Files.isRegularFile(p.resolve("domaine.txt"))) res.add(p);
        } catch (IOException e) {
            vue.afficherErreur("dossier de données illisible : " + dossierDonnees);
        }
        Collections.sort(res);   // l'ordre du systeme de fichiers est pas garanti
        return res;
    }

    // on redemande tant que le chargement rate, renvoie faux si l'utilisateur quitte
    private boolean choisirDomaine() {
        while (true) {
            List<Path> dossiers = domainesDisponibles();
            List<String> options = new ArrayList<>();
            for (Path p : dossiers) options.add(p.getFileName().toString());
            options.add("Autre dossier (saisir le chemin)");
            options.add("Quitter");
            int choix = vue.choisir("Choix du domaine", options);
            if (choix < 0 || choix == options.size() - 1) return false;   // Quitter = derniere option
            Path dossier;
            if (choix == dossiers.size()) {
                // Autre dossier = juste apres les domaines trouves
                String t = vue.lireTexte("Chemin du dossier du domaine");
                if (t == null || t.isEmpty()) continue;
                dossier = Path.of(t);
            } else {
                dossier = dossiers.get(choix);
            }
            if (charger(dossier)) return true;
        }
    }

    public boolean charger(Path dossier) {
        try {
            domaine = new ChargeurDomaine().charger(dossier);
            dossierDomaine = dossier;
            vue.afficherMessage("Domaine " + domaine.getNom() + " chargé : " + domaine.nbPoints() + " points, "
                    + domaine.getPistes().size() + " pistes, " + domaine.getRemontees().size() + " remontées.");
            vue.afficherAvertissements(domaine.getAvertissements());
            return true;
        } catch (FormatFichierException | DonneesIncoherentesException e) {
            vue.afficherErreur("chargement refusé – " + e.getMessage());
            return false;
        }
    }
}
