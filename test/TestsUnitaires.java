package test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.algo.Chemin;
import snowride.algo.Critere;
import snowride.exceptions.DonneesIncoherentesException;
import snowride.modele.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestsUnitaires {
    private Domaine d;
    private Point p1, p2, p3, b1;
    private Piste s1, s2, s3, s4, s5, s6;
    private Remontee r1, r2, r3;

    @BeforeEach
    void construire() throws Exception {
        d = new Domaine("test");
        p1 = new Point("P1", "Village", "STATION", 1200, true);
        p2 = new Point("P2", "Plateau", "JONCTION", 1600, false);
        p3 = new Point("P3", "Sommet", "SOMMET", 2100, false);
        b1 = new Batiment("B1", "Restaurant", "RESTAURANT", 1450, false);
        for (Point p : List.of(p1, p2, p3, b1)) d.ajouterPoint(p);
        s1 = new Piste("S1", "Chamois", p3, p2, Niveau.NOIRE, 1500, Etat.OUVERT);
        s2 = new Piste("S2", "Edelweiss", p3, p2, Niveau.BLEUE, 2400, Etat.OUVERT);
        s3 = new Piste("S3", "Retour", p2, p1, Niveau.ROUGE, 2000, Etat.OUVERT);
        s4 = new Piste("S4", "Ecureuils", p2, b1, Niveau.VERTE, 600, Etat.OUVERT);
        s5 = new Piste("S5", "Chalet", b1, p1, Niveau.VERTE, 1200, Etat.OUVERT);
        s6 = new Piste("S6", "Combe", p3, b1, Niveau.ROUGE, 2800, Etat.OUVERT);
        r1 = new Remontee("R1", "Telecabine", p1, p2, TypeRemontee.TELECABINE, 6, 2, Etat.OUVERT, 1200);
        r2 = new Remontee("R2", "Telesiege", p2, p3, TypeRemontee.TELESIEGE, 7, 3, Etat.OUVERT, 1800);
        r3 = new Remontee("R3", "Teleski", p1, b1, TypeRemontee.TELESKI, 5, 1, Etat.OUVERT, 600);
        for (Segment s : List.of(s1, s2, s3, s4, s5, s6, r1, r2, r3)) d.ajouterSegment(s);
    }

    @Test @DisplayName("TU-01 Durée d'une piste")
    void tu01() { assertEquals(8.0, s2.duree(d.getVitesses()), 1e-9); }

    @Test @DisplayName("TU-02 Durée d'une remontée avec attente")
    void tu02() { assertEquals(10.0, r2.duree(d.getVitesses()), 1e-9); }

    @Test @DisplayName("TU-03 Fermer puis rouvrir un segment")
    void tu03() {
        assertTrue(s3.estOuvert());
        s3.fermer();
        assertFalse(s3.estOuvert());
        s3.ouvrir();
        assertTrue(s3.estOuvert());
    }

    @Test @DisplayName("TU-04 Segments sortants et entrants")
    void tu04() {
        assertEquals(List.of(s3, s4, r2), d.getSortants(p2));
        assertEquals(List.of(s1, s2, r1), d.getEntrants(p2));
    }

    @Test @DisplayName("TU-05 Point ajouté deux fois")
    void tu05() {
        assertThrows(DonneesIncoherentesException.class,
                () -> d.ajouterPoint(new Point("P1", "Autre", "JONCTION", 1000, false)));
        assertEquals(4, d.nbPoints());
    }

    @Test @DisplayName("TU-06 Totaux d'un chemin")
    void tu06() {
        Chemin c = new Chemin(p3, d.getVitesses());
        c.ajouter(s1);
        c.ajouter(s3);
        assertEquals(8.0, c.duree(), 1e-9);
        assertEquals(3500.0, c.longueur(), 1e-9);
        assertEquals(2, c.nbDescentes());
        assertEquals(0, c.nbRemontees());
    }

    @Test @DisplayName("TU-07 Chemin qui ne se suit pas")
    void tu07() {
        Chemin c = new Chemin(p3, d.getVitesses());
        c.ajouter(s1);
        assertThrows(IllegalArgumentException.class, () -> c.ajouter(s5));
        assertEquals(List.of(s1), c.getSegments());
    }

    @Test @DisplayName("TU-08 Poids du critère nombre de remontées")
    void tu08() {
        assertEquals(0.0, Critere.NB_REMONTEES.poids(s1, d.getVitesses()), 0);
        assertEquals(1.0, Critere.NB_REMONTEES.poids(r1, d.getVitesses()), 0);
    }
}
