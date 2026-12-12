package test;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import snowride.donnees.ChargeurDomaine;
import snowride.exceptions.DonneesIncoherentesException;
import snowride.exceptions.FormatFichierException;
import snowride.modele.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;

import static org.junit.jupiter.api.Assertions.*;

public class TestsChargement {
    private static final Path INV = Outils.DONNEES.resolve("invalides");

    private Exception erreur(String dossier) {
        try {
            new ChargeurDomaine().charger(INV.resolve(dossier));
            return null;
        } catch (Exception e) {
            return e;
        }
    }

    @Test @DisplayName("TC-01 Charger un domaine correct")
    void tc01() throws Exception {
        Domaine d = Outils.charger("petitval");
        assertEquals(4, d.nbPoints());
        assertEquals(6, d.getPistes().size());
        assertEquals(3, d.getRemontees().size());
        assertEquals("P1", Outils.ids(d.getPointsAcces()));
        assertEquals(500.0, d.getVitesses().get(Niveau.NOIRE), 0);
    }

    @Test @DisplayName("TC-02 Prise en compte de etat.txt")
    void tc02() throws Exception {
        Path dossier = Outils.copie("petitval");
        Files.writeString(dossier.resolve("etat.txt"), "type;id;etat\nPISTE;S3;FERME\n");
        Domaine d = new ChargeurDomaine().charger(dossier);
        for (Segment s : d.getSegments()) assertEquals(!s.getId().equals("S3"), s.estOuvert(), s.getId());
    }

    @Test @DisplayName("TC-03 Fichier manquant")
    void tc03() {
        Exception e = erreur("01_sans_pistes");
        assertTrue(e instanceof FormatFichierException);
        assertTrue(e.getMessage().contains("pistes.txt"), e.getMessage());
    }

    @Test @DisplayName("TC-04 Ligne incomplète")
    void tc04() {
        Exception e = erreur("02_colonne_manquante");
        assertTrue(e instanceof FormatFichierException);
        assertEquals(2, ((FormatFichierException) e).getLigne());
        assertEquals("pistes.txt", ((FormatFichierException) e).getFichier());
    }

    @Test @DisplayName("TC-05 Texte à la place d'un nombre")
    void tc05() {
        Exception e = erreur("03_longueur_texte");
        assertTrue(e instanceof FormatFichierException);
        assertEquals(2, ((FormatFichierException) e).getLigne());
    }

    @Test @DisplayName("TC-06 Identifiant en double")
    void tc06() {
        Exception e = erreur("04_doublon");
        assertTrue(e instanceof DonneesIncoherentesException);
        assertTrue(e.getMessage().contains("S1"), e.getMessage());
    }

    @Test @DisplayName("TC-07 Point qui n'existe pas")
    void tc07() {
        Exception e = erreur("05_reference_inexistante");
        assertTrue(e instanceof DonneesIncoherentesException);
        assertTrue(e.getMessage().contains("S3") && e.getMessage().contains("P9"), e.getMessage());
    }

    @Test @DisplayName("TC-08 Valeurs impossibles")
    void tc08() {
        assertTrue(erreur("06_longueur_negative") instanceof DonneesIncoherentesException);
        assertTrue(erreur("07_niveau_inconnu") instanceof DonneesIncoherentesException);
        assertTrue(erreur("08_capacite_nulle") instanceof DonneesIncoherentesException);
    }

    @Test @DisplayName("TC-09 Segments incohérents")
    void tc09() throws Exception {
        assertTrue(erreur("09_boucle") instanceof DonneesIncoherentesException);
        Domaine d = new ChargeurDomaine().charger(INV.resolve("10_piste_montante"));
        assertTrue(d.getAvertissements().stream().anyMatch(a -> a.contains("S7") && a.contains("monte")),
                d.getAvertissements().toString());
    }

    @Test @DisplayName("TC-10 Aucun point d'accès")
    void tc10() {
        Exception e = erreur("11_sans_acces");
        assertTrue(e instanceof DonneesIncoherentesException);
    }

    @Test @DisplayName("TC-11 Fichier mal présenté mais correct")
    void tc11() throws Exception {
        Path dossier = Outils.copie("petitval");
        Path f = dossier.resolve("points.txt");
        String contenu = Files.readString(f, StandardCharsets.UTF_8)
                .replace(";", " ; ")
                .replace("Village", "Village des Écrins")
                + "\n\n   \n";
        Files.writeString(f, "﻿" + contenu.replace("\n", "\n\n"), StandardCharsets.UTF_8);
        Domaine d = new ChargeurDomaine().charger(dossier);
        assertEquals(4, d.nbPoints());
        assertEquals(6, d.getPistes().size());
        assertEquals(3, d.getRemontees().size());
        assertEquals("Village des Écrins", d.getPoint("P1").getNom());
    }
}
