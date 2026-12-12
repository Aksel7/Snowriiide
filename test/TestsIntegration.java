package test;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.algo.*;
import snowride.controleur.ControleurPrincipal;
import snowride.controleur.ControleurUsager;
import snowride.modele.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class TestsIntegration {

    @Test @DisplayName("TI-01 Changer de domaine sans mélanger les données")
    void ti01() throws Exception {
        VueTest vue = new VueTest();
        ControleurPrincipal cp = new ControleurPrincipal(vue, Outils.DONNEES);
        assertTrue(cp.charger(Outils.DONNEES.resolve("petitval")));
        cp.getDomaine().trouverSegment("S3").fermer();
        assertTrue(cp.charger(Outils.DONNEES.resolve("grandecombe")));
        assertNull(cp.getDomaine().getPoint("P1"));
        assertEquals(56, cp.getDomaine().nbPoints());
        assertTrue(cp.charger(Outils.DONNEES.resolve("petitval")));
        assertTrue(cp.getDomaine().trouverSegment("S3").estOuvert());
    }

    @Test @DisplayName("TI-02 Temps de réponse sur grandecombe")
    void ti02() throws Exception {
        long debut = System.nanoTime();
        Domaine d = Outils.charger("grandecombe");
        List<Point> pts = new ArrayList<>(d.getPoints());
        Random rnd = new Random(42);
        PlusCourtChemin pcc = new PlusCourtChemin(d);
        for (int i = 0; i < 100; i++)
            pcc.rechercher(pts.get(rnd.nextInt(pts.size())), pts.get(rnd.nextInt(pts.size())), Critere.DUREE);
        double ms = (System.nanoTime() - debut) / 1e6;
        System.out.println("    TI-02 : chargement + 100 recherches en " + Math.round(ms) + " ms");
        assertTrue(ms < 1000, "trop lent : " + ms + " ms");
    }

    @Test @DisplayName("TI-03 Vue remplaçable (MVC)")
    void ti03() throws Exception {
        VueTest vue = new VueTest("P3", "P1", "1", "");
        new ControleurUsager(vue, Outils.charger("petitval")).rechercherItineraire();
        assertEquals(1, vue.chemins.size());
        assertEquals("S1, S3", vue.chemins.get(0).identifiants());
    }
}
