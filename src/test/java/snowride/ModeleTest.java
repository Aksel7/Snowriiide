package snowride;

import org.junit.jupiter.api.*;
import snowride.algo.*;
import snowride.model.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.Donnees.*;

/** Tests unitaires des classes du modèle (TU, plan de tests du rendu 4). */
class ModeleTest {
    private Domaine d;

    @BeforeEach
    void charger() { d = Donnees.charger("petitval"); }

    @Test @DisplayName("TU-01 ★ Durée d'une piste et d'une remontée")
    void tu01() {
        assertEquals(625, s(d, "P3").duree());
        assertEquals(540, s(d, "L1").duree());
        assertEquals(0, s(d, "L1").longueur());
    }

    @Test @DisplayName("TU-02 Ouvrir et fermer un segment")
    void tu02() {
        Segment p3 = s(d, "P3");
        assertTrue(p3.estOuvert());
        p3.fermer();
        assertFalse(p3.estOuvert());
        p3.ouvrir();
        assertTrue(p3.estOuvert());
    }

    @Test @DisplayName("TU-03 ★ Listes sortants et entrants du Domaine")
    void tu03() {
        assertEquals(List.of("L2", "P11", "P3", "P4", "P9"), idsS(d.sortants(p(d, "MI"))));
        assertEquals(List.of("L1", "L5", "P2"), idsS(d.entrants(p(d, "MI"))));
    }

    @Test @DisplayName("TU-04 ★ Totaux d'un Chemin")
    void tu04() {
        Itineraire it = new Itineraire(p(d, "SOMA"), p(d, "BASE"), List.of(s(d, "P1"), s(d, "P2"), s(d, "P4")));
        assertEquals(540, it.dureeTotale());
        assertEquals(4100, it.longueurTotale());
        assertEquals(0, it.nbRemontees());
        List<Integer> cumuls = new ArrayList<Integer>();
        for (Etape e : it.getEtapes()) cumuls.add(e.getDureeCumulee());
        assertEquals(List.of(150, 400, 540), cumuls);
    }

    @Test @DisplayName("TU-05 Nombre de descentes d'un Parcours")
    void tu05() {
        Parcours pa = new Parcours(p(d, "BASE"), p(d, "BASE"),
                List.of(s(d, "L1"), s(d, "P9"), s(d, "P10"), s(d, "P8")), true);
        assertEquals(3, pa.getNbDescentes());
        assertEquals(1, pa.nbRemontees());
    }

    @Test @DisplayName("TU-06 ★ Filtre.accepte()")
    void tu06() {
        s(d, "P3").fermer();
        assertFalse(new Filtre().accepte(s(d, "P3")));
        assertFalse(new Filtre().niveauMax(Niveau.BLEUE).accepte(s(d, "P1")));
        assertFalse(new Filtre().exclure(TypeRemontee.TELESKI).accepte(s(d, "L3")));
        assertFalse(new Filtre().simulerFermeture(s(d, "L3")).accepte(s(d, "L3")));
        assertEquals(Etat.OUVERT, s(d, "L3").getEtat());
    }

    @Test @DisplayName("TU-07 ★ Criteres.valider() refuse les valeurs absurdes")
    void tu07() {
        Criteres c = new Criteres();
        c.setNbDescentes(0);
        assertThrows(IllegalStateException.class, c::valider);
        Criteres c2 = new Criteres();
        c2.setDureeMax(-1);
        assertThrows(IllegalStateException.class, c2::valider);
        Criteres c3 = new Criteres();
        c3.getTypesExclus().addAll(EnumSet.allOf(TypeRemontee.class));
        IllegalStateException e = assertThrows(IllegalStateException.class, c3::valider);
        assertTrue(e.getMessage().contains("exclus"));
    }

    @Test @DisplayName("TU-08 Sessions")
    void tu08() {
        GestionSessions g = new GestionSessions();
        g.nouvelleSession("u1", Profil.USAGER, d);
        Session g1 = g.nouvelleSession("g1", Profil.GESTIONNAIRE, d);
        assertSame(g1, g.getActive());
        assertThrows(IllegalArgumentException.class, () -> g.changerSession(new Session("x", Profil.USAGER, d)));
    }

    @Test @DisplayName("Capacité lue dans remontees.txt")
    void capacite() {
        assertEquals(600, ((Remontee) s(d, "L3")).getCapacite());
    }
}
