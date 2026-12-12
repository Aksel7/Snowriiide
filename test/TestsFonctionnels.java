package test;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.controleur.ControleurGestionnaire;
import snowride.controleur.ControleurUsager;
import snowride.modele.*;
import snowride.vue.VueConsole;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestsFonctionnels {

    @Test @DisplayName("TF-01 Consulter les pistes et remontées ouvertes")
    void tf01() throws Exception {
        Domaine d = Outils.charger("petitval");
        VueTest vue = new VueTest();
        ControleurUsager cu = new ControleurUsager(vue, d);
        cu.consulter();
        assertEquals(6, vue.listes.get(0).size());
        assertEquals(3, vue.listes.get(1).size());
        d.trouverSegment("S3").fermer();
        cu.consulter();
        assertEquals(5, vue.listes.get(2).size());
    }

    @Test @DisplayName("TF-02 Rechercher un itinéraire")
    void tf02() throws Exception {
        VueTest vue = new VueTest("P3", "P1", "1", "");
        new ControleurUsager(vue, Outils.charger("petitval")).rechercherItineraire();
        assertEquals("S1, S3", vue.chemins.get(0).identifiants());
        assertEquals(8.0, vue.chemins.get(0).duree(), 1e-9);
    }

    @Test @DisplayName("TF-03 Rechercher un itinéraire selon son niveau")
    void tf03() throws Exception {
        VueTest vue = new VueTest("P3", "P1", "1", "VERTE,BLEUE");
        new ControleurUsager(vue, Outils.charger("petitval")).rechercherItineraire();
        assertEquals("S2, S4, S5", vue.chemins.get(0).identifiants());
        assertEquals(17.0, vue.chemins.get(0).duree(), 1e-9);
    }

    @Test @DisplayName("TF-04 Rechercher un parcours de glisse")
    void tf04() throws Exception {
        VueTest vue = new VueTest("P1", "2", "30", "");
        new ControleurUsager(vue, Outils.charger("petitval")).rechercherParcours();
        assertEquals(1, vue.chemins.size());
        var c = vue.chemins.get(0);
        assertEquals("P1", c.getArrivee().getId());
        assertTrue(c.nbDescentes() >= 2 && c.duree() <= 30);
    }

    @Test @DisplayName("TF-05 Un gestionnaire ferme une piste")
    void tf05() throws Exception {
        Domaine d = Outils.charger("petitval");
        VueTest vueG = new VueTest("S3");
        new ControleurGestionnaire(vueG, d, Outils.DONNEES.resolve("petitval")).changerEtat();
        assertTrue(vueG.messages.get(0).contains("fermé"), vueG.messages.toString());
        VueTest vueU = new VueTest("P3", "P1", "1", "");
        new ControleurUsager(vueU, d).rechercherItineraire();
        assertEquals(12.0, vueU.chemins.get(0).duree(), 1e-9);
    }

    @Test @DisplayName("TF-06 Fermer puis rouvrir une remontée")
    void tf06() throws Exception {
        Domaine d = Outils.charger("petitval");
        Point p3 = d.trouverPoint("P3");
        ControleurGestionnaire cg = new ControleurGestionnaire(new VueTest("R2", "R2"), d, Outils.DONNEES.resolve("petitval"));
        cg.changerEtat();
        assertFalse(new snowride.algo.Accessibilite(d).analyser().getAccessibles().contains(p3));
        cg.changerEtat();
        assertTrue(new snowride.algo.Accessibilite(d).analyser().getAccessibles().contains(p3));
    }

    @Test @DisplayName("TF-07 Étudier l'impact d'une fermeture avant de la faire")
    void tf07() throws Exception {
        Domaine d = Outils.charger("petitval");
        VueTest vue = new VueTest("R1");
        new ControleurGestionnaire(vue, d, Outils.DONNEES.resolve("petitval")).simulerFermeture();
        assertEquals("P2, P3", Outils.ids(vue.impacts.get(0).getPointsPerdus()));
        assertTrue(d.trouverSegment("R1").estOuvert());
    }

    @Test @DisplayName("TF-08 Un usager ne peut pas faire les actions du gestionnaire")
    void tf08() throws Exception {
        VueTest vue = new VueTest("4");
        new ControleurUsager(vue, Outils.charger("petitval")).lancer();
        List<String> menu = vue.menus.get(0);
        for (String option : menu) assertFalse(option.toLowerCase().contains("fermer"), option);
        // saisie forcée d'un numéro absent du menu : refusée par la vue console
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        VueConsole console = new VueConsole(new BufferedReader(new StringReader("5\n4\n")),
                new PrintStream(sortie, true, StandardCharsets.UTF_8));
        int choix = console.choisir("Menu usager", menu);
        assertEquals(3, choix);
        assertTrue(sortie.toString(StandardCharsets.UTF_8).contains("choix invalide"));
    }
}
