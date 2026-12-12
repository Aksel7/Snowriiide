package test;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.algo.*;
import snowride.modele.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class TestsAlgorithmes {

    private Chemin cherche(Domaine d, String a, String b, Critere c) throws Exception {
        return new PlusCourtChemin(d).rechercher(d.trouverPoint(a), d.trouverPoint(b), c);
    }

    @Test @DisplayName("TA-01 Plus rapide de P3 à P1")
    void ta01() throws Exception {
        Chemin c = cherche(Outils.charger("petitval"), "P3", "P1", Critere.DUREE);
        assertEquals("S1, S3", c.identifiants());
        assertEquals(8.0, c.duree(), 1e-9);
    }

    @Test @DisplayName("TA-02 Plus court de P3 à P1")
    void ta02() throws Exception {
        Chemin c = cherche(Outils.charger("petitval"), "P3", "P1", Critere.LONGUEUR);
        assertEquals("S1, S4, S5", c.identifiants());
        assertEquals(3300.0, c.longueur(), 1e-9);
    }

    @Test @DisplayName("TA-03 Vertes et bleues seulement")
    void ta03() throws Exception {
        Domaine d = Outils.charger("petitval");
        Contraintes ct = new Contraintes().niveaux(EnumSet.of(Niveau.VERTE, Niveau.BLEUE));
        Chemin c = new PlusCourtChemin(d).rechercher(d.trouverPoint("P3"), d.trouverPoint("P1"), Critere.DUREE, ct);
        assertEquals("S2, S4, S5", c.identifiants());
        assertEquals(17.0, c.duree(), 1e-9);
    }

    @Test @DisplayName("TA-04 Départage à nombre de remontées égal")
    void ta04() throws Exception {
        Chemin c = cherche(Outils.charger("petitval"), "P1", "B1", Critere.NB_REMONTEES);
        assertEquals("R3", c.identifiants());
        assertEquals(6.0, c.duree(), 1e-9);
    }

    @Test @DisplayName("TA-05 Trajet composé seulement de remontées")
    void ta05() throws Exception {
        Chemin c = cherche(Outils.charger("petitval"), "P1", "P3", Critere.DUREE);
        assertEquals("R1, R2", c.identifiants());
        assertEquals(18.0, c.duree(), 1e-9);
    }

    @Test @DisplayName("TA-06 Départ = arrivée")
    void ta06() throws Exception {
        Chemin c = cherche(Outils.charger("petitval"), "P2", "P2", Critere.DUREE);
        assertNotNull(c);
        assertTrue(c.estVide());
        assertEquals(0.0, c.duree(), 0);
    }

    @Test @DisplayName("TA-07 Dijkstra comparé à Floyd-Warshall sur grandecombe")
    void ta07() throws Exception {
        Domaine d = Outils.charger("grandecombe");
        List<Point> pts = new ArrayList<>(d.getPoints());
        int n = pts.size();
        PlusCourtChemin pcc = new PlusCourtChemin(d);
        for (Critere crit : Critere.values()) {
            double[][] fw = floydWarshall(d, pts, crit);
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++) {
                    Chemin c = pcc.rechercher(pts.get(i), pts.get(j), crit);
                    if (fw[i][j] == Double.POSITIVE_INFINITY) {
                        assertNull(c, "chemin inattendu " + pts.get(i).getId() + "->" + pts.get(j).getId());
                    } else {
                        assertNotNull(c, crit + " " + pts.get(i).getId() + "->" + pts.get(j).getId());
                        double total = 0;
                        for (Segment s : c.getSegments()) total += crit.poids(s, d.getVitesses());
                        assertEquals(fw[i][j], total, 1e-6, crit + " " + pts.get(i).getId() + "->" + pts.get(j).getId());
                    }
                }
        }
    }

    /** Oracle : Floyd-Warshall (Cormen, chap. 25.2), O(V^3), écrit seulement pour les tests. */
    private double[][] floydWarshall(Domaine d, List<Point> pts, Critere crit) {
        int n = pts.size();
        Map<Point, Integer> idx = new HashMap<>();
        for (int i = 0; i < n; i++) idx.put(pts.get(i), i);
        double[][] m = new double[n][n];
        for (double[] l : m) Arrays.fill(l, Double.POSITIVE_INFINITY);
        for (int i = 0; i < n; i++) m[i][i] = 0;
        for (Segment s : d.getSegments()) {
            if (!s.estOuvert()) continue;
            int u = idx.get(s.getOrigine()), v = idx.get(s.getExtremite());
            m[u][v] = Math.min(m[u][v], crit.poids(s, d.getVitesses()));
        }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (m[i][k] + m[k][j] < m[i][j]) m[i][j] = m[i][k] + m[k][j];
        return m;
    }

    @Test @DisplayName("TA-08 Accessibilité avec un secteur sans retour (valperdu)")
    void ta08() throws Exception {
        RapportAccessibilite r = new Accessibilite(Outils.charger("valperdu")).analyser();
        assertEquals("V1, V2", Outils.ids(r.getAccessibles()));
        assertEquals("V3", Outils.ids(r.getSansRetour()));
        assertEquals("V4", Outils.ids(r.getInatteignables()));
    }

    @Test @DisplayName("TA-09 Débit maximal de P1 à P3")
    void ta09() throws Exception {
        Domaine d = Outils.charger("petitval");
        AnalyseCapacite ac = new AnalyseCapacite(d);
        RapportCapacite r = ac.debitMax(d.trouverPoint("P1"), d.trouverPoint("P3"));
        assertEquals(1200, r.getDebit());
        assertEquals("R1", r.getCoupe().get(0).getId());
        RapportCapacite r2 = ac.debitMax(d.trouverPoint("P1"), d.trouverPoint("P3"), Map.of("R1", 2000));
        assertEquals(1800, r2.getDebit());
        assertEquals("R2", r2.getCoupe().get(0).getId());
        assertEquals(1200, ((Remontee) d.trouverSegment("R1")).getCapacite());   // domaine inchangé
    }

    @Test @DisplayName("TA-10 Parcours de glisse avec retour au départ")
    void ta10() throws Exception {
        Domaine d = Outils.charger("petitval");
        Point p1 = d.trouverPoint("P1");
        Chemin c = new RechercheParcours(d).rechercher(p1, 2, 30, new Contraintes());
        assertNotNull(c);
        assertSame(p1, c.getDepart());
        assertSame(p1, c.getArrivee());
        assertTrue(c.nbDescentes() >= 2);
        assertTrue(c.duree() <= 30 + 1e-9);
        for (Segment s : c.getSegments()) assertTrue(s.estOuvert());
    }
}
