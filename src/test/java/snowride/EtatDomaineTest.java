package snowride;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import snowride.algo.*;
import snowride.io.*;
import snowride.model.*;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.Donnees.*;

/** Résultats après une modification de l'état du domaine (TE, plan de tests du rendu 4). */
class EtatDomaineTest {
    private final PlusCourtChemin pcc = new PlusCourtChemin();
    private final Accessibilite acc = new Accessibilite();
    private Domaine d;

    @BeforeEach
    void charger() { d = Donnees.charger("petitval"); }

    @Test @DisplayName("TE-01 ★ Itinéraire recalculé après la fermeture d'une piste")
    void te01() {
        s(d, "P2").fermer();
        Itineraire it = pcc.calculer(d, p(d, "SOMA"), p(d, "BASE"), Critere.DUREE, new Filtre());
        assertEquals(List.of("P1", "L3", "P5", "L4", "P6", "P7", "P13", "P14"), it.ids());
        assertEquals(1595, it.dureeTotale());
    }

    @Test @DisplayName("TE-02 ★ Impact de la fermeture d'une remontée")
    void te02() {
        RapportImpact r = acc.impactFermeture(d, s(d, "L3"));
        assertEquals(List.of("COL", "CUL", "SOMB"), ids(r.getPointsInaccessibles()));
        assertEquals(List.of("L4", "P5", "P6"), idsS(r.getSegmentsInutilisables()));
    }

    @Test @DisplayName("TE-03 ★ Point atteignable mais sans retour")
    void te03() {
        RapportImpact r = acc.impactFermeture(d, s(d, "L4"));
        assertEquals(List.of("SOMB"), ids(r.getPointsInaccessibles()));
        assertEquals(List.of("COL", "CUL"), ids(r.getPointsSansRetour()));
        assertEquals(List.of("L3", "P5", "P6"), idsS(r.getSegmentsInutilisables()));
    }

    @Test @DisplayName("TE-04 ★ La simulation ne modifie pas le domaine")
    void te04() {
        acc.impactFermeture(d, s(d, "L3"));
        acc.impactFermeture(d, s(d, "L4"));
        acc.impactFermeture(d, s(d, "P2"));
        for (String id : List.of("L3", "L4", "P2")) assertEquals(Etat.OUVERT, s(d, id).getEtat(), id);
    }

    @Test @DisplayName("TE-05 Réouverture")
    void te05() {
        s(d, "P2").fermer();
        s(d, "P2").ouvrir();
        Itineraire it = pcc.calculer(d, p(d, "SOMA"), p(d, "BASE"), Critere.DUREE, new Filtre());
        assertEquals(List.of("P1", "P2", "P4"), it.ids());
        assertEquals(540, it.dureeTotale());
    }

    @Test @DisplayName("TE-06 ★ Sauvegarde et rechargement de l'état")
    void te06(@TempDir Path tmp) throws Exception {
        Path dir = copier("petitval", tmp);
        Domaine d1 = new ChargeurDomaine().charger(dir);
        s(d1, "L3").fermer();
        s(d1, "P5").fermer();
        new GestionEtat().sauvegarder(dir.resolve("etat.txt"), d1);
        Domaine d2 = new ChargeurDomaine().charger(dir);
        assertFalse(s(d2, "L3").estOuvert());
        assertFalse(s(d2, "P5").estOuvert());
        assertTrue(s(d2, "L1").estOuvert());
    }
}
