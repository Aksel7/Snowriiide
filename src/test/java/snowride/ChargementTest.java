package snowride;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import snowride.io.*;
import snowride.model.*;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static snowride.Donnees.*;

/** Chargement et validation des données (TC, plan de tests du rendu 4). */
class ChargementTest {

    private static Exception erreur(String dossier) {
        return assertThrows(Exception.class, () -> new ChargeurDomaine().charger(DATA.resolve(dossier)));
    }

    @Test @DisplayName("TC-01 ★ Charger un domaine valide")
    void tc01() {
        Domaine d = Donnees.charger("petitval");
        assertEquals(12, d.nbPoints());
        assertEquals(19, d.getSegments().size());
        assertEquals(List.of("BASE"), ids(d.pointsAcces()));
    }

    @Test @DisplayName("TC-02 ★ Appliquer etat.txt au chargement")
    void tc02() {
        Domaine d = Donnees.charger("valperdu");
        assertFalse(s(d, "L2").estOuvert());
        // les autres gardent leur état initial : seule P5 est déjà FERME dans pistes.txt
        List<Segment> fermes = new ArrayList<Segment>();
        for (Segment x : d.getSegments()) {
            if (!x.estOuvert()) fermes.add(x);
        }
        assertEquals(List.of("L2", "P5"), idsS(fermes));
    }

    @Test @DisplayName("TC-03 ★ Fichier absent")
    void tc03() {
        Exception e = erreur("invalides/01_fichier_absent");
        assertInstanceOf(FormatFichierException.class, e);
        assertEquals("pistes.txt : fichier absent", e.getMessage());
    }

    @Test @DisplayName("TC-04 Colonne manquante")
    void tc04() {
        Exception e = erreur("invalides/02_colonne_manquante");
        assertInstanceOf(FormatFichierException.class, e);
        assertEquals("pistes.txt ligne 6 : 7 colonnes attendues, 6 lues", e.getMessage());
    }

    @Test @DisplayName("TC-05 Valeur non numérique")
    void tc05() {
        Exception e = erreur("invalides/03_valeur_non_numerique");
        assertInstanceOf(FormatFichierException.class, e);
        assertEquals("pistes.txt ligne 9 : longueur_m « neuf cents » n'est pas un entier", e.getMessage());
    }

    @Test @DisplayName("TC-06 ★ Identifiant en double")
    void tc06() {
        Exception e = erreur("invalides/05_identifiant_double");
        assertInstanceOf(DonneesIncoherentesException.class, e);
        assertTrue(e.getMessage().contains("pistes.txt ligne 11 : identifiant P8 en double"), e.getMessage());
    }

    @Test @DisplayName("TC-07 ★ Point inconnu")
    void tc07() {
        Exception e = erreur("invalides/06_point_inconnu");
        assertInstanceOf(DonneesIncoherentesException.class, e);
        assertTrue(e.getMessage().contains("pistes.txt ligne 15 : point SANI inconnu"), e.getMessage());
    }

    @Test @DisplayName("TC-08 Piste qui ne descend pas")
    void tc08() {
        Exception e = erreur("invalides/07_piste_plate_ou_montante");
        assertInstanceOf(DonneesIncoherentesException.class, e);
        assertTrue(e.getMessage().contains("la piste P9 ne descend pas (1900 m → 1900 m)"), e.getMessage());
    }

    @Test @DisplayName("TC-09 ★ Aucun point d'accès")
    void tc09() {
        Exception e = erreur("invalides/10_aucun_point_acces");
        assertInstanceOf(DonneesIncoherentesException.class, e);
        assertTrue(e.getMessage().contains("points.txt : aucun point d'accès"));
    }

    @Test @DisplayName("TC-10 ★ Toutes les erreurs sont rapportées ensemble")
    void tc10(@TempDir Path tmp) throws Exception {
        Path dir = copier("petitval", tmp);
        remplacer(dir.resolve("pistes.txt"), "P5;Couloir du Col;COL;CUL;NOIRE", "P5;Couloir du Col;COL;CUL;JAUNE");
        remplacer(dir.resolve("pistes.txt"), "P7;Bord du Lac;LAC;BOIS", "P7;Bord du Lac;LAC;XX");
        remplacer(dir.resolve("remontees.txt"), "TELECABINE;420;120", "TELECABINE;420;-5");
        DonneesIncoherentesException e = assertThrows(DonneesIncoherentesException.class,
                () -> new ChargeurDomaine().charger(dir));
        assertEquals(3, e.getErreurs().size(), e.getMessage());
        assertTrue(e.getMessage().contains("niveau JAUNE inconnu"));
        assertTrue(e.getMessage().contains("point XX inconnu"));
        assertTrue(e.getMessage().contains("attente_s ne peut pas être négative"));
    }

    @Test @DisplayName("Tous les dossiers invalides sont refusés")
    void invalides() throws Exception {
        File[] dossiers = DATA.resolve("invalides").toFile().listFiles();
        assertNotNull(dossiers);
        assertEquals(12, dossiers.length);
        for (File f : dossiers) {
            Path p = f.toPath();
            assertThrows(Exception.class, () -> new ChargeurDomaine().charger(p), p.toString());
        }
    }

    // ---- corrections des anomalies relevées dans la section 10 du rendu 4

    @Test @DisplayName("Anomalie R4 : une vitesse nulle est refusée")
    void vitesseNulle(@TempDir Path tmp) throws Exception {
        Path dir = copier("petitval", tmp);
        remplacer(dir.resolve("domaine.txt"), "vitesse_VERTE=4", "vitesse_VERTE=0");
        DonneesIncoherentesException e = assertThrows(DonneesIncoherentesException.class,
                () -> new ChargeurDomaine().charger(dir));
        assertTrue(e.getMessage().contains("vitesse_VERTE doit être > 0"), e.getMessage());
    }

    @Test @DisplayName("Anomalie R4 : BOM et espaces autour des « ; » acceptés")
    void bomEtEspaces(@TempDir Path tmp) throws Exception {
        Path dir = copier("petitval", tmp);
        Path f = dir.resolve("pistes.txt");
        String txt = Files.readString(f, StandardCharsets.UTF_8).replace(";", " ; ");
        Files.writeString(f, "﻿" + txt, StandardCharsets.UTF_8);
        Path pts = dir.resolve("points.txt");
        Files.writeString(pts, "﻿" + Files.readString(pts, StandardCharsets.UTF_8), StandardCharsets.UTF_8);
        Domaine d = new ChargeurDomaine().charger(dir);
        assertEquals(19, d.getSegments().size());
        assertEquals(625, s(d, "P3").duree());
    }

    @Test @DisplayName("Capacité nulle refusée")
    void capaciteNulle(@TempDir Path tmp) throws Exception {
        Path dir = copier("petitval", tmp);
        remplacer(dir.resolve("remontees.txt"), "OUVERT;600", "OUVERT;0");
        DonneesIncoherentesException e = assertThrows(DonneesIncoherentesException.class,
                () -> new ChargeurDomaine().charger(dir));
        assertTrue(e.getMessage().contains("capacite_h doit être > 0"), e.getMessage());
    }

    static void remplacer(Path f, String avant, String apres) throws Exception {
        String t = Files.readString(f, StandardCharsets.UTF_8);
        assertTrue(t.contains(avant), "texte introuvable dans " + f + " : " + avant);
        Files.writeString(f, t.replace(avant, apres), StandardCharsets.UTF_8);
    }
}
