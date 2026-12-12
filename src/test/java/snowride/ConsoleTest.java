package snowride;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import snowride.controller.ControleurPrincipal;
import snowride.io.ChargeurDomaine;
import snowride.model.Domaine;
import snowride.view.FinDeSaisieException;
import snowride.view.VueConsole;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests fonctionnels joués dans la vraie vue console (TI-01, TF et TL du plan de tests).
 * Les saisies sont écrites à l'avance ; chaque trace est gardée dans target/scenarios-console/
 * pour les captures d'écran du rendu final.
 *
 * <p>Le dossier des domaines est une copie temporaire qui ne contient que petitval
 * (et les autres jeux demandés), donc petitval est le choix 1 du premier menu.</p>
 */
class ConsoleTest {
    @TempDir Path racine;

    /** Rejoue les saisies et renvoie tout l'affichage. */
    private String jouer(String nom, String... saisies) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(out, true, StandardCharsets.UTF_8);
        byte[] in = (String.join("\n", saisies) + "\n").getBytes(StandardCharsets.UTF_8);
        VueConsole vue = new VueConsole(new ByteArrayInputStream(in), ps, true);
        try {
            new ControleurPrincipal(vue, racine).lancer();
        } catch (FinDeSaisieException e) {
            ps.println("(fin des saisies)");
        }
        String trace = out.toString(StandardCharsets.UTF_8);
        try {
            Path dir = Paths.get("target", "scenarios-console");
            Files.createDirectories(dir);
            Files.writeString(dir.resolve(nom + ".txt"), trace, StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // la trace n'est qu'une aide pour les captures
        }
        assertFalse(trace.contains("Exception"), "une trace Java est visible :\n" + trace);
        return trace;
    }

    @BeforeEach
    void preparer() { Donnees.copier("petitval", racine); }

    @Test @DisplayName("TI-01 ★ De la lecture des fichiers à l'affichage")
    void ti01() {
        String t = jouer("TI-01", "1", "1", "", "2", "SOMA", "BASE", "6", "5");
        assertTrue(t.contains("P1"));
        assertTrue(t.contains("(cumul 150 s"));
        assertTrue(t.contains("(cumul 400 s"));
        assertTrue(t.contains("Total : 540 s (9 min 00)"), t);
    }

    @Test @DisplayName("TF-01 ★ UC1 Choisir un domaine et un profil")
    void tf01() {
        String t = jouer("TF-01", "1", "1", "alice", "6", "5");
        assertTrue(t.contains("Choisir un domaine skiable"));
        assertTrue(t.contains("Menu usager (alice)"));
    }

    @Test @DisplayName("TF-02 UC1, données incorrectes")
    void tf02() {
        Donnees.copier("invalides/06_point_inconnu", racine);   // choix 1 ; petitval devient le choix 2
        String t = jouer("TF-02", "1", "3");
        assertTrue(t.contains("pistes.txt ligne 15 : point SANI inconnu"), t);
        assertEquals(2, t.split("Choisir un domaine skiable", -1).length - 1, "retour au choix du domaine");
    }

    @Test @DisplayName("TF-03 ★ UC3 Fermer une piste")
    void tf03() {
        String t = jouer("TF-03", "1", "2", "g", "2", "P2", "o", "7",
                "2", "1", "u", "2", "SOMA", "BASE", "6", "5");
        assertTrue(t.contains("est maintenant FERMÉE"));
        assertTrue(t.contains("Total : 1595 s"), t);
    }

    @Test @DisplayName("TF-04 ★ UC5 Étudier une fermeture")
    void tf04() {
        String t = jouer("TF-04", "1", "2", "g", "4", "L4", "7", "5");
        assertTrue(t.contains("Points inaccessibles depuis un point d'accès : [SOMB]"), t);
        assertTrue(t.contains("sans retour possible : [COL, CUL]"));
        assertTrue(t.contains("Segments inutilisables : [L3, P5, P6]"));
        assertTrue(t.contains("L4 reste OUVERT"));
    }

    @Test @DisplayName("TF-05 ★ UC7 Rechercher un itinéraire")
    void tf05() {
        String t = jouer("TF-05", "1", "1", "", "2", "SOMA", "BASE", "6", "5");
        assertTrue(t.contains("Itinéraire Aiguille (SOMA) → Village (BASE)"));
        assertTrue(t.contains("Total : 540 s"));
    }

    @Test @DisplayName("TF-06 ★ UC8 Rechercher un parcours")
    void tf06() {
        String t = jouer("TF-06", "1", "1", "", "3", "BASE", "3", "o", "6", "5");
        assertTrue(t.contains("Parcours de 3 descente(s)"));
        assertTrue(t.contains("Total : 1082 s"), t);
    }

    @Test @DisplayName("TF-07 UC9 Définir les critères")
    void tf07() {
        String t = jouer("TF-07", "1", "1", "", "5", "4", "-5", "3600", "7", "6", "5");
        assertTrue(t.contains("-5 est hors limites"));
        assertTrue(t.contains("Durée maximale : 3600 s"));
    }

    @Test @DisplayName("TF-08 UC10 Sauvegarder l'état")
    void tf08() throws Exception {
        String t = jouer("TF-08", "1", "2", "g", "2", "L3", "o", "6", "7", "5");
        assertTrue(t.contains("État sauvegardé"));
        Domaine d = new ChargeurDomaine().charger(racine.resolve("petitval"));
        assertFalse(d.trouverSegment("L3").estOuvert());
    }

    @Test @DisplayName("TL-01 ★ Aucun itinéraire à cause d'un filtre")
    void tl01() {
        // critères (5) → niveau max (2) → BLEUE (2) → retour (7) ; itinéraire SOMA → BASE
        String t = jouer("TL-01", "1", "1", "", "5", "2", "2", "7", "2", "SOMA", "BASE", "6", "5");
        assertTrue(t.contains("Aucun résultat : aucun itinéraire"), t);
    }

    @Test @DisplayName("TL-02 ★ Point de départ inconnu")
    void tl02() {
        String t = jouer("TL-02", "1", "1", "", "2", "ZZZ", "SOMA", "BASE", "6", "5");
        assertTrue(t.contains("Point « ZZZ » inconnu"));
        assertTrue(t.contains("Total : 540 s"));
    }

    @Test @DisplayName("TL-03 Saisie invalide dans un menu")
    void tl03() {
        String t = jouer("TL-03", "abc", "", "-1", "99", "1", "1", "", "6", "5");
        assertEquals(4, t.split("invalide : tapez un nombre", -1).length - 1, t);
        assertTrue(t.contains("Menu usager"));
    }

    @Test @DisplayName("TL-04 ★ Point atteignable mais sans retour")
    void tl04() {
        Donnees.copier("valperdu", racine);                     // petitval = 1, valperdu = 2
        String t = jouer("TL-04", "2", "1", "", "2", "GARE", "T1", "2", "T1", "GARE", "6", "5");
        assertTrue(t.contains("Total : 63 s"), t);
        assertTrue(t.contains("Aucun résultat : aucun itinéraire de Cul-de-sac (T1)"));
        assertTrue(t.contains("Attention : domaine pas entièrement accessible"));
    }

    @Test @DisplayName("TL-06 ★ Aucun parcours dans la durée demandée")
    void tl06() {
        String t = jouer("TL-06", "1", "1", "", "5", "4", "100", "7", "3", "BASE", "1", "o", "6", "5");
        assertTrue(t.contains("Aucun résultat : aucun parcours"), t);
    }

    @Test @DisplayName("TL-07 Critères incohérents")
    void tl07() {
        // exclure les 4 types de remontées : le 4e est refusé
        String t = jouer("TL-07", "1", "1", "", "5", "3", "1", "3", "2", "3", "3", "3", "4", "7",
                "3", "BASE", "0", "1", "n", "6", "5");
        assertTrue(t.contains("Tous les types de remontées sont exclus. Modification annulée."), t);
        assertTrue(t.contains("0 est hors limites"));
    }

    @Test @DisplayName("TL-08 Domaine minimal")
    void tl08() {
        Donnees.copier("minimal", racine);                      // minimal = 1
        String t = jouer("TL-08", "1", "1", "", "2", "GARE", "GARE", "3", "GARE", "1", "n", "6", "5");
        assertTrue(t.contains("1 points, 0 pistes, 0 remontées"));
        assertTrue(t.contains("Vous êtes déjà arrivé"));
        assertTrue(t.contains("Aucun résultat : aucun parcours"));
    }

    @Test @DisplayName("Extension multicritère dans la console")
    void multicritere() {
        String t = jouer("EXT-multicritere", "1", "1", "", "4", "LAC", "BASE", "10", "0", "0", "6", "5");
        assertTrue(t.contains("front de Pareto"));
        assertTrue(t.contains("Meilleur compromis"));
    }
}
