package test;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.algo.*;
import snowride.controleur.ControleurUsager;
import snowride.modele.Domaine;
import snowride.vue.VueConsole;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestsCasLimites {

    @Test @DisplayName("TL-01 Aucun itinéraire possible")
    void tl01() throws Exception {
        VueTest vue = new VueTest("V1", "V4", "1", "");
        new ControleurUsager(vue, Outils.charger("valperdu")).rechercherItineraire();
        assertTrue(vue.chemins.isEmpty());
        assertTrue(vue.tout().contains("Aucun itinéraire"), vue.tout());
    }

    @Test @DisplayName("TL-02 Point de départ inconnu")
    void tl02() throws Exception {
        VueTest vue = new VueTest("P9", "");
        new ControleurUsager(vue, Outils.charger("petitval")).rechercherItineraire();
        assertTrue(vue.erreurs.get(0).contains("Point inconnu : P9"), vue.erreurs.toString());
        assertTrue(vue.chemins.isEmpty());
    }

    @Test @DisplayName("TL-03 Mauvaises saisies dans un menu")
    void tl03() {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        VueConsole console = new VueConsole(new BufferedReader(new StringReader("abc\n\n-1\n99\n2\n")),
                new PrintStream(sortie, true, StandardCharsets.UTF_8));
        int choix = console.choisir("Menu", List.of("Un", "Deux", "Trois"));
        assertEquals(1, choix);
        String texte = sortie.toString(StandardCharsets.UTF_8);
        assertEquals(4, texte.split("choix invalide", -1).length - 1);
    }

    @Test @DisplayName("TL-04 Critères impossibles à respecter")
    void tl04() throws Exception {
        VueTest vue = new VueTest("P3", "P1", "1", ",");
        new ControleurUsager(vue, Outils.charger("petitval")).rechercherItineraire();
        assertTrue(vue.chemins.isEmpty());
        assertTrue(vue.erreurs.get(0).contains("aucun niveau"), vue.erreurs.toString());
    }

    @Test @DisplayName("TL-05 Domaine presque vide")
    void tl05() throws Exception {
        Domaine d = Outils.charger("minimal");
        assertEquals(1, d.nbPoints());
        assertNull(new RechercheParcours(d).rechercher(d.trouverPoint("M1"), 1, 60, new Contraintes()));
        assertEquals("M1", Outils.ids(new Accessibilite(d).analyser().getAccessibles()));
    }

    @Test @DisplayName("TL-06 Parcours impossible à trouver")
    void tl06() throws Exception {
        VueTest vue = new VueTest("P1", "1", "5", "");
        new ControleurUsager(vue, Outils.charger("petitval")).rechercherParcours();
        assertTrue(vue.chemins.isEmpty());
        assertTrue(vue.tout().contains("Aucun parcours"), vue.tout());
        Domaine d = Outils.charger("petitval");
        Chemin plusCourte = new RechercheParcours(d).rechercher(d.trouverPoint("P1"), 1, 12, new Contraintes());
        assertEquals(12.0, plusCourte.duree(), 1e-9);   // la boucle la plus courte (R3, S5) fait 12 min
    }
}
