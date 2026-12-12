package snowride;

import snowride.controller.ControleurPrincipal;
import snowride.view.FinDeSaisieException;
import snowride.view.VueConsole;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Point d'entrée : crée la vue console et lance le contrôleur principal.
 * Argument facultatif : le dossier des domaines (par défaut data/domaines).
 */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        Path racine = Paths.get(args.length > 0 ? args[0] : "data/domaines");
        VueConsole vue = new VueConsole();
        try {
            new ControleurPrincipal(vue, racine).lancer();
        } catch (FinDeSaisieException e) {
            vue.afficherMessage("\nFin de la saisie. Au revoir.");
        }
    }
}
