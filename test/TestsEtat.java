package test;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.algo.*;
import snowride.donnees.ChargeurDomaine;
import snowride.donnees.GestionEtat;
import snowride.exceptions.SaisieInvalideException;
import snowride.modele.*;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class TestsEtat {

    @Test @DisplayName("TE-01 Itinéraire après fermeture de S3")
    void te01() throws Exception {
        Domaine d = Outils.charger("petitval");
        d.trouverSegment("S3").fermer();
        Chemin c = new PlusCourtChemin(d).rechercher(d.trouverPoint("P3"), d.trouverPoint("P1"), Critere.DUREE);
        assertEquals("S1, S4, S5", c.identifiants());
        assertEquals(12.0, c.duree(), 1e-9);
    }

    @Test @DisplayName("TE-02 Fermeture de R1")
    void te02() throws Exception {
        Domaine d = Outils.charger("petitval");
        d.trouverSegment("R1").fermer();
        assertEquals("P1, B1", Outils.ids(new Accessibilite(d).analyser().getAccessibles()));
    }

    @Test @DisplayName("TE-03 Fermeture de S5 : B1 sans retour")
    void te03() throws Exception {
        Domaine d = Outils.charger("petitval");
        d.trouverSegment("S5").fermer();
        RapportAccessibilite r = new Accessibilite(d).analyser();
        assertEquals("B1", Outils.ids(r.getSansRetour()));
        assertEquals("P1, P2, P3", Outils.ids(r.getAccessibles()));
    }

    @Test @DisplayName("TE-04 Plus aucun chemin après fermeture de R2")
    void te04() throws Exception {
        Domaine d = Outils.charger("petitval");
        d.trouverSegment("R2").fermer();
        assertNull(new PlusCourtChemin(d).rechercher(d.trouverPoint("P1"), d.trouverPoint("P3"), Critere.DUREE));
        assertTrue(new Accessibilite(d).analyser().getInatteignables().contains(d.trouverPoint("P3")));
    }

    @Test @DisplayName("TE-05 Sauvegarde puis rechargement de l'état")
    void te05() throws Exception {
        Path dossier = Outils.copie("petitval");
        Domaine d = new ChargeurDomaine().charger(dossier);
        d.trouverSegment("S3").fermer();
        d.trouverSegment("R3").fermer();
        new GestionEtat().sauvegarder(d, dossier.resolve("etat.txt"));
        Domaine d2 = new ChargeurDomaine().charger(dossier);
        assertFalse(d2.trouverSegment("S3").estOuvert());
        assertFalse(d2.trouverSegment("R3").estOuvert());
        assertTrue(d2.trouverSegment("S1").estOuvert());
    }

    @Test @DisplayName("TE-06 Fermeture d'un segment qui n'existe pas")
    void te06() throws Exception {
        Domaine d = Outils.charger("petitval");
        assertThrows(SaisieInvalideException.class, () -> d.trouverSegment("S9"));
        for (Segment s : d.getSegments()) assertTrue(s.estOuvert());
    }
}
