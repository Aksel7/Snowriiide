package snowride;

import snowride.controleur.ControleurPrincipal;
import snowride.vue.VueConsole;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        Path donnees = Path.of(args.length > 0 ? args[0] : "donnees");
        new ControleurPrincipal(new VueConsole(), donnees).lancer();
    }
}
