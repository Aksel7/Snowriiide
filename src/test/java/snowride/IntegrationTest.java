package snowride;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import snowride.controller.*;
import snowride.model.*;
import snowride.view.FinDeSaisieException;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.Donnees.*;

/** Tests d'intégration (TI, plan de tests du rendu 4) : modèle + algorithmes + contrôleurs + vue. */
class IntegrationTest {

    @Test @DisplayName("TI-02 ★ Plusieurs sessions sur le même domaine")
    void ti02() {
        Domaine d = Donnees.charger("petitval");
        GestionSessions g = new GestionSessions();
        Session gest = g.nouvelleSession("g1", Profil.GESTIONNAIRE, d);
        Session usager = g.nouvelleSession("u1", Profil.USAGER, d);
        // le gestionnaire ferme P2 (choix 2, P2, confirmation), puis retour (7)
        VueEnregistreuse vg = new VueEnregistreuse("2", "P2", "o", "7");
        new ControleurGestionnaire(vg, gest, DATA.resolve("petitval")).lancer();
        // l'usager cherche SOMA → BASE (choix 2), puis retour (6)
        VueEnregistreuse vu = new VueEnregistreuse("2", "SOMA", "BASE", "6");
        new ControleurUsager(vu, usager).lancer();
        assertEquals(1, vu.chemins.size());
        assertEquals(1595, vu.chemins.get(0).dureeTotale());
    }

    @Test @DisplayName("TI-03 Critères propres à chaque session")
    void ti03() {
        Domaine d = Donnees.charger("petitval");
        Session u1 = new Session("u1", Profil.USAGER, d), u2 = new Session("u2", Profil.USAGER, d);
        u1.getCriteres().setNiveauMax(Niveau.VERTE);
        VueEnregistreuse v1 = new VueEnregistreuse("2", "MI", "BASE", "6");
        new ControleurUsager(v1, u1).lancer();
        VueEnregistreuse v2 = new VueEnregistreuse("2", "MI", "BASE", "6");
        new ControleurUsager(v2, u2).lancer();
        assertEquals(List.of("P3"), v1.chemins.get(0).ids());
        assertEquals(625, v1.chemins.get(0).dureeTotale());
        assertEquals(List.of("P4"), v2.chemins.get(0).ids());
        assertEquals(140, v2.chemins.get(0).dureeTotale());
    }

    @Test @DisplayName("TI-04 ★ La vue est remplaçable (MVC)")
    void ti04(@TempDir Path tmp) {
        copier("petitval", tmp);
        // domaine 1 (petitval), profil usager, nom auto, recherche SOMA → BASE, retour, quitter
        VueEnregistreuse v = new VueEnregistreuse("1", "1", "", "2", "SOMA", "BASE", "6", "5");
        new ControleurPrincipal(v, tmp).lancer();
        assertEquals(1, v.chemins.size());
        assertEquals(List.of("P1", "P2", "P4"), v.chemins.get(0).ids());
        assertTrue(v.erreurs.isEmpty(), v.erreurs.toString());
    }

    @Test @DisplayName("Capacité depuis le menu gestionnaire, avec simulation d'amélioration")
    void capaciteMenu() {
        Domaine d = Donnees.charger("petitval");
        Session g = new Session("g", Profil.GESTIONNAIRE, d);
        VueEnregistreuse v = new VueEnregistreuse("5", "BASE", "SOMB", "o", "L3", "1500", "n", "7");
        new ControleurGestionnaire(v, g, DATA.resolve("petitval")).lancer();
        assertEquals(600, v.capacites.get(0).getDebit());
        assertEquals(900, v.capacites.get(1).getDebit());
        assertEquals(600, ((Remontee) s(d, "L3")).getCapacite());
    }

    @Test @DisplayName("Fin de saisie : arrêt propre")
    void finDeSaisie(@TempDir Path tmp) {
        copier("petitval", tmp);
        VueEnregistreuse v = new VueEnregistreuse("1", "1", "");
        assertThrows(FinDeSaisieException.class, () -> new ControleurPrincipal(v, tmp).lancer());
    }
}
