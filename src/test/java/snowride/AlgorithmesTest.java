package snowride;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import snowride.algo.*;
import snowride.model.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.Donnees.*;

/** Tests des algorithmes (TA, plan de tests du rendu 4) et de l'extension multicritère. */
class AlgorithmesTest {
    private final PlusCourtChemin pcc = new PlusCourtChemin();
    private final RechercheParcours rp = new RechercheParcours();
    private Domaine d;

    @BeforeEach
    void charger() { d = Donnees.charger("petitval"); }

    @Test @DisplayName("TA-01 ★ Dijkstra, critère durée")
    void ta01() {
        Itineraire it = pcc.calculer(d, p(d, "SOMA"), p(d, "BASE"), Critere.DUREE, new Filtre());
        assertEquals(List.of("P1", "P2", "P4"), it.ids());
        assertEquals(540, it.dureeTotale());
    }

    @Test @DisplayName("TA-02 ★ Le critère change le chemin")
    void ta02() {
        Itineraire it = pcc.calculer(d, p(d, "LAC"), p(d, "BASE"), Critere.DUREE, new Filtre());
        assertEquals(List.of("P7", "P13", "P14"), it.ids());
        assertEquals(320, it.dureeTotale());
        it = pcc.calculer(d, p(d, "LAC"), p(d, "BASE"), Critere.LONGUEUR, new Filtre());
        assertEquals(List.of("L5", "P4"), it.ids());
        assertEquals(1400, it.longueurTotale());
    }

    @Test @DisplayName("TA-03 ★ Niveau maximum des pistes")
    void ta03() {
        Itineraire it = pcc.calculer(d, p(d, "MI"), p(d, "BASE"), Critere.DUREE, new Filtre().niveauMax(Niveau.VERTE));
        assertEquals(List.of("P3"), it.ids());
        assertEquals(625, it.dureeTotale());
    }

    @Test @DisplayName("TA-04 Départ égal à l'arrivée")
    void ta04() {
        Itineraire it = pcc.calculer(d, p(d, "BASE"), p(d, "BASE"), Critere.DUREE, new Filtre());
        assertTrue(it.getEtapes().isEmpty());
        assertEquals(0, it.dureeTotale());
    }

    @ParameterizedTest(name = "TA-05 ★ Dijkstra = Floyd-Warshall sur {0}")
    @ValueSource(strings = {"petitval", "valperdu", "grandecombe"})
    void ta05(String nom) {
        Domaine dom = Donnees.charger(nom);
        int n = dom.nbPoints();
        for (Critere c : Critere.values()) {
            long[][] fw = floydWarshall(dom, c);
            for (Point a : dom.getPoints())
                for (Point b : dom.getPoints()) {
                    Itineraire it = pcc.calculer(dom, a, b, c, new Filtre());
                    long attendu = fw[a.getIndex()][b.getIndex()];
                    if (attendu == Long.MAX_VALUE) assertNull(it, a.getId() + "→" + b.getId());
                    else {
                        assertNotNull(it, a.getId() + "→" + b.getId());
                        long obtenu = it.getEtapes().stream().mapToLong(e -> cle(c, e.getSegment())).sum();
                        assertEquals(attendu, obtenu, c + " " + a.getId() + "→" + b.getId());
                    }
                }
        }
        assertTrue(n > 0);
    }

    private static long cle(Critere c, Segment s) { return c.poids(s) * 1_000_000L + s.duree(); }

    /** Deuxième algorithme, indépendant de Dijkstra, pour vérifier ses résultats. O(n³). */
    private static long[][] floydWarshall(Domaine d, Critere c) {
        int n = d.nbPoints();
        long[][] m = new long[n][n];
        for (long[] l : m) Arrays.fill(l, Long.MAX_VALUE);
        for (int i = 0; i < n; i++) m[i][i] = 0;
        for (Segment s : d.getSegments()) {
            if (!s.estOuvert()) continue;
            int u = s.getOrigine().getIndex(), v = s.getExtremite().getIndex();
            m[u][v] = Math.min(m[u][v], cle(c, s));
        }
        for (int k = 0; k < n; k++)
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    if (m[i][k] != Long.MAX_VALUE && m[k][j] != Long.MAX_VALUE && m[i][k] + m[k][j] < m[i][j])
                        m[i][j] = m[i][k] + m[k][j];
        return m;
    }

    @Test @DisplayName("TA-06 ★ Accessibilité sur un domaine mal conçu")
    void ta06() {
        Domaine v = Donnees.charger("valperdu");
        RapportImpact r = new Accessibilite().analyser(v, new Filtre());
        assertEquals(List.of("C3", "CAFE", "IS1", "IS2", "R1", "X1", "X2"), ids(r.getPointsInaccessibles()));
        assertEquals(List.of("T1"), ids(r.getPointsSansRetour()));
        assertEquals(4, r.getZones().size());
    }

    @Test @DisplayName("TA-07 ★ Parcours avec retour au départ")
    void ta07() {
        Criteres c = new Criteres();
        c.setNbDescentes(3);
        Parcours pa = rp.chercher(d, p(d, "BASE"), c, true);
        assertEquals(List.of("L1", "P9", "P10", "P8"), pa.ids());
        assertEquals(1082, pa.dureeTotale());
        assertSame(p(d, "BASE"), pa.getArrivee());
    }

    @Test @DisplayName("TA-08 Parcours avec une durée maximale (corrigé : échouait au rendu 4)")
    void ta08() {
        Criteres c = new Criteres();
        c.setNbDescentes(1);
        c.setCritere(Critere.LONGUEUR);
        c.setDureeMax(150);
        Parcours pa = rp.chercher(d, p(d, "LAC"), c, false);
        assertNotNull(pa, "le rendu 4 répondait « aucun » ici");
        assertEquals(List.of("P7"), pa.ids());
        assertEquals(150, pa.dureeTotale());
        assertEquals(900, pa.longueurTotale());
    }

    @Test @DisplayName("TA-09 Débit maximal des remontées (Edmonds-Karp)")
    void ta09() {
        RapportCapacite r = new AnalyseCapacite().debitMax(d, p(d, "BASE"), p(d, "SOMB"), new Filtre());
        assertEquals(600, r.getDebit());
        assertEquals(List.of("L3"), idsS(r.getGoulots()));
    }

    @Test @DisplayName("Capacité : simulation d'une amélioration sans modifier le domaine")
    void capaciteAmelioree() {
        Remontee l3 = (Remontee) s(d, "L3");
        RapportCapacite r = new AnalyseCapacite().debitMax(d, p(d, "BASE"), p(d, "SOMB"), new Filtre(), Map.of(l3, 1500));
        assertEquals(900, r.getDebit());          // le goulot devient L4 (900/h)
        assertEquals(List.of("L4"), idsS(r.getGoulots()));
        assertEquals(600, l3.getCapacite());
    }

    @Test @DisplayName("Capacité : pistes seules = illimité, aucun chemin = 0")
    void capaciteCasLimites() {
        AnalyseCapacite a = new AnalyseCapacite();
        assertTrue(a.debitMax(d, p(d, "SOMA"), p(d, "BASE"), new Filtre()).estIllimite());
        Domaine v = Donnees.charger("valperdu");
        assertEquals(0, a.debitMax(v, p(v, "GARE"), p(v, "IS2"), new Filtre()).getDebit());
        assertThrows(IllegalArgumentException.class, () -> a.debitMax(d, p(d, "BASE"), p(d, "BASE"), new Filtre()));
    }

    @Test @DisplayName("Parcours varié : jamais deux fois la même piste")
    void parcoursVarie() {
        Criteres c = new Criteres();
        c.setNbDescentes(2);
        c.setNiveauMax(Niveau.VERTE);
        assertEquals(List.of("L1", "P3", "L1", "P3"), rp.chercher(d, p(d, "BASE"), c, true).ids());
        c.setParcoursVarie(true);
        assertNull(rp.chercher(d, p(d, "BASE"), c, true), "seule P3 est verte pour rentrer à BASE");
        Criteres c2 = new Criteres();
        c2.setNbDescentes(5);
        c2.setParcoursVarie(true);
        Parcours pa = rp.chercher(d, p(d, "BASE"), c2, true);
        assertNotNull(pa);
        List<String> pistes = new ArrayList<String>();
        for (Etape e : pa.getEtapes()) {
            if (e.getSegment().estPiste()) pistes.add(e.getSegment().getId());
        }
        assertEquals(5, pistes.size());
        assertEquals(5, new HashSet<>(pistes).size());
    }

    @Test @DisplayName("Point null : message clair au lieu d'une NullPointerException (anomalie R4)")
    void pointNull() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> pcc.calculer(d, null, p(d, "BASE"), Critere.DUREE, new Filtre()));
        assertTrue(e.getMessage().contains("départ"));
    }

    // ---- extension multicritère

    @ParameterizedTest(name = "Front de Pareto cohérent sur {0}")
    @ValueSource(strings = {"petitval", "grandecombe"})
    void frontPareto(String nom) {
        Domaine dom = Donnees.charger(nom);
        RechercheMulticritere m = new RechercheMulticritere();
        Point a = dom.pointsAcces().get(0);
        for (Point b : dom.getPoints()) {
            List<Itineraire> front = m.frontPareto(dom, a, b, new Filtre());
            Itineraire best = pcc.calculer(dom, a, b, Critere.DUREE, new Filtre());
            if (best == null) { assertTrue(front.isEmpty()); continue; }
            // aucun itinéraire du front n'en domine un autre
            for (Itineraire x : front)
                for (Itineraire y : front)
                    if (x != y) assertFalse(x.dureeTotale() <= y.dureeTotale() && x.longueurTotale() <= y.longueurTotale()
                            && x.nbRemontees() <= y.nbRemontees(), "domination dans le front " + b.getId());
            // les optimums de chaque critère sont dans le front
            for (Critere c : Critere.values()) {
                Itineraire opt = pcc.calculer(dom, a, b, c, new Filtre());
                int v = valeur(c, opt);
                assertEquals(v, front.stream().mapToInt(x -> valeur(c, x)).min().getAsInt(), c + " → " + b.getId());
            }
        }
    }

    private static int valeur(Critere c, Chemin x) {
        return c == Critere.DUREE ? x.dureeTotale() : c == Critere.LONGUEUR ? x.longueurTotale() : x.nbRemontees();
    }

    @Test @DisplayName("Compromis : les poids choisissent l'itinéraire")
    void compromis() {
        RechercheMulticritere m = new RechercheMulticritere();
        List<Itineraire> front = m.frontPareto(d, p(d, "LAC"), p(d, "BASE"), new Filtre());
        assertTrue(front.size() >= 2);
        assertEquals(List.of("P7", "P13", "P14"), m.compromis(front, 10, 0, 0).ids());
        assertEquals(List.of("L5", "P4"), m.compromis(front, 0, 10, 0).ids());
        assertThrows(IllegalArgumentException.class, () -> m.compromis(front, 0, 0, 0));
    }

    @Test @DisplayName("Itinéraire sous bornes : critère longueur avec une durée maximale")
    void itineraireSousBornes() {
        RechercheMulticritere m = new RechercheMulticritere();
        List<Itineraire> front = m.frontPareto(d, p(d, "LAC"), p(d, "BASE"), new Filtre());
        assertEquals(List.of("L5", "P4"), m.meilleurSousBornes(front, Critere.LONGUEUR, 0, 0).ids());
        Itineraire it = m.meilleurSousBornes(front, Critere.LONGUEUR, 400, 0);
        assertNotNull(it);
        assertTrue(it.dureeTotale() <= 400);
        assertNull(m.meilleurSousBornes(front, Critere.LONGUEUR, 100, 0));
    }
}
