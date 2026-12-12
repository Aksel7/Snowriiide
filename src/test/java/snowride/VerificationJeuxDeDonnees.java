package snowride;

import snowride.algo.*;
import snowride.io.*;
import snowride.model.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/**
 * Vérifie les jeux de données du dossier data/domaines et les résultats attendus
 * annoncés dans le rendu 3. À lancer depuis la racine du projet.
 * (Sera remplacé par des tests JUnit dans le plan de tests du rendu 4.)
 */
public class VerificationJeuxDeDonnees {
    private static int ok = 0, ko = 0;
    private static final Path DATA = Paths.get("data", "domaines");

    public static void main(String[] args) throws Exception {
        verifierPetitVal();
        verifierValPerdu();
        verifierGrandeCombe();
        verifierInvalides();
        System.out.println("\n" + ok + " vérifications réussies, " + ko + " échouées");
        if (ko > 0) System.exit(1);
    }

    static void verifierPetitVal() throws Exception {
        System.out.println("== petitval");
        Domaine d = new ChargeurDomaine().charger(DATA.resolve("petitval"));
        egal("taille", "12 points, 19 segments", d.nbPoints() + " points, " + d.getSegments().size() + " segments");
        PlusCourtChemin pcc = new PlusCourtChemin();
        Itineraire it = pcc.calculer(d, p(d, "SOMA"), p(d, "BASE"), Critere.DUREE, new Filtre());
        egal("SOMA→BASE durée", "[P1, P2, P4] 540 s", it.ids() + " " + it.dureeTotale() + " s");
        it = pcc.calculer(d, p(d, "BASE"), p(d, "CUL"), Critere.DUREE, new Filtre());
        egal("BASE→CUL durée", "[L1, L2, P1, L3, P5] 1550 s 3 remontées",
                it.ids() + " " + it.dureeTotale() + " s " + it.nbRemontees() + " remontées");
        egal("SOMA→BASE niveau max bleue", "aucun",
                texte(pcc.calculer(d, p(d, "SOMA"), p(d, "BASE"), Critere.DUREE, new Filtre().niveauMax(Niveau.BLEUE))));
        egal("BASE→CUL sans téléski", "aucun",
                texte(pcc.calculer(d, p(d, "BASE"), p(d, "CUL"), Critere.DUREE, new Filtre().exclure(TypeRemontee.TELESKI))));
        Accessibilite acc = new Accessibilite();
        RapportImpact r = acc.impactFermeture(d, s(d, "L3"));
        egal("fermeture L3", "inaccessibles [COL, CUL, SOMB] inutilisables [L4, P5, P6]",
                "inaccessibles " + ids(r.getPointsInaccessibles()) + " inutilisables " + idsS(r.getSegmentsInutilisables()));
        r = acc.impactFermeture(d, s(d, "L4"));
        egal("fermeture L4", "inaccessibles [SOMB] sans retour [COL, CUL] inutilisables [L3, P5, P6]",
                "inaccessibles " + ids(r.getPointsInaccessibles()) + " sans retour " + ids(r.getPointsSansRetour())
                        + " inutilisables " + idsS(r.getSegmentsInutilisables()));
        r = acc.impactFermeture(d, s(d, "P2"));
        egal("fermeture P2", "aucun impact", r.getPointsInaccessibles().isEmpty() && r.getSegmentsInutilisables().isEmpty() ? "aucun impact" : "impact");
        egal("le domaine n'a pas été modifié", "OUVERT", s(d, "L3").getEtat().toString());
        RechercheParcours rp = new RechercheParcours();
        Criteres c = new Criteres();
        c.setNbDescentes(3);
        Parcours pa = rp.chercher(d, p(d, "BASE"), c, true);
        egal("parcours BASE 3 descentes retour", "[L1, P9, P10, P8] 1082 s 3 descentes",
                pa.ids() + " " + pa.dureeTotale() + " s " + pa.getNbDescentes() + " descentes");
        c.setNbDescentes(2);
        c.setNiveauMax(Niveau.VERTE);
        pa = rp.chercher(d, p(d, "BASE"), c, true);
        egal("parcours BASE 2 descentes vertes", "[L1, P3, L1, P3] 2330 s", pa.ids() + " " + pa.dureeTotale() + " s");
        c.setDureeMax(2000);
        egal("même parcours limité à 2000 s", "aucun", texte(rp.chercher(d, p(d, "BASE"), c, true)));
    }

    static void verifierValPerdu() throws Exception {
        System.out.println("== valperdu");
        Domaine d = new ChargeurDomaine().charger(DATA.resolve("valperdu"));
        egal("etat.txt appliqué (L2 fermée)", "FERME", s(d, "L2").getEtat().toString());
        RapportImpact r = new Accessibilite().analyser(d, new Filtre());
        Set<Point> nonAcc = new TreeSet<>(Comparator.comparing(Point::getId));
        nonAcc.addAll(r.getPointsInaccessibles());
        nonAcc.addAll(r.getPointsSansRetour());
        egal("points non accessibles", "[C3, CAFE, IS1, IS2, R1, T1, X1, X2]", ids(nonAcc));
        egal("nombre de zones", "4", String.valueOf(r.getZones().size()));
        Criteres c = new Criteres();
        c.setNbDescentes(2);
        c.setNiveauMax(Niveau.VERTE);
        egal("parcours 2 descentes vertes", "aucun", texte(new RechercheParcours().chercher(d, p(d, "GARE"), c, true)));
    }

    static void verifierGrandeCombe() throws Exception {
        System.out.println("== grandecombe");
        Domaine d = new ChargeurDomaine().charger(DATA.resolve("grandecombe"));
        egal("taille", "56 points, 86 segments", d.nbPoints() + " points, " + d.getSegments().size() + " segments");
        Itineraire it = new PlusCourtChemin().calculer(d, p(d, "NORD_BAS"), p(d, "OUEST_BAS"), Critere.DUREE, new Filtre());
        egal("NORD_BAS→OUEST_BAS", "8 segments 3011 s 4 remontées",
                it.getEtapes().size() + " segments " + it.dureeTotale() + " s " + it.nbRemontees() + " remontées");
        Segment liaison = d.getSegments().stream()
                .filter(x -> x.getOrigine().getId().equals("EST_HAUT") && x.getExtremite().getId().equals("SUD_MI")).findFirst().get();
        egal("fermeture EST_HAUT→SUD_MI", "28 inaccessibles",
                new Accessibilite().impactFermeture(d, liaison).getPointsInaccessibles().size() + " inaccessibles");
        Segment retour = d.getSegments().stream()
                .filter(x -> x.getOrigine().getId().equals("SUD_MI") && x.getExtremite().getId().equals("EST_HAUT")).findFirst().get();
        egal("fermeture SUD_MI→EST_HAUT", "28 sans retour",
                new Accessibilite().impactFermeture(d, retour).getPointsSansRetour().size() + " sans retour");
    }

    static void verifierInvalides() throws Exception {
        System.out.println("== invalides");
        try (Stream<Path> dossiers = Files.list(DATA.resolve("invalides")).sorted()) {
            for (Path dossier : dossiers.collect(Collectors.toList())) {
                try {
                    new ChargeurDomaine().charger(dossier);
                    egal(dossier.getFileName().toString(), "refusé", "accepté");
                } catch (FormatFichierException | DonneesIncoherentesException e) {
                    egal(dossier.getFileName().toString(), "refusé", "refusé");
                    System.out.println("     " + e.getMessage().replace("\n", " | "));
                }
            }
        }
    }

    private static Point p(Domaine d, String id) { return d.trouverPoint(id); }
    private static Segment s(Domaine d, String id) { return d.trouverSegment(id); }
    private static String texte(Chemin c) { return c == null ? "aucun" : c.ids().toString(); }
    private static String ids(Collection<Point> ps) { return ps.stream().map(Point::getId).sorted().collect(Collectors.toList()).toString(); }
    private static String idsS(Collection<Segment> ss) { return ss.stream().map(Segment::getId).sorted().collect(Collectors.toList()).toString(); }

    private static void egal(String nom, String attendu, String obtenu) {
        boolean bon = attendu.equals(obtenu);
        if (bon) ok++; else ko++;
        System.out.println((bon ? "  OK  " : "  ÉCHEC ") + nom + (bon ? "" : " : attendu « " + attendu + " », obtenu « " + obtenu + " »"));
    }
}
