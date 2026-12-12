package snowride.view;

import snowride.model.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Vue en mode console. C'est la seule classe du programme qui lit le clavier et écrit à l'écran.
 * Les flux sont passés au constructeur : les tests peuvent rejouer un fichier de saisies
 * et récupérer l'affichage.
 */
public class VueConsole implements Vue {
    private final BufferedReader entree;
    private final PrintStream sortie;
    private final boolean echo;

    /** Vue branchée sur le clavier et l'écran. */
    public VueConsole() {
        this(System.in, System.out);
    }

    /**
     * @param in  flux de saisie (lu en UTF-8)
     * @param out flux d'affichage
     */
    public VueConsole(InputStream in, PrintStream out) {
        this(in, out, false);
    }

    /**
     * @param echo vrai pour réafficher chaque saisie (utile quand les saisies viennent d'un fichier :
     *             la trace obtenue ressemble alors à une vraie session, pour les captures du rendu)
     */
    public VueConsole(InputStream in, PrintStream out, boolean echo) {
        this.entree = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        this.sortie = out;
        this.echo = echo;
    }

    // ------------------------------------------------------------------ messages

    @Override
    public void afficherTitre(String titre) {
        sortie.println();
        sortie.println("=== " + titre + " ===");
    }

    @Override
    public void afficherMessage(String message) { sortie.println(message); }

    @Override
    public void afficherErreur(String message) { sortie.println("[ERREUR] " + message); }

    // ------------------------------------------------------------------ saisies

    private String lireLigne() {
        try {
            String l = entree.readLine();
            if (l == null) throw new FinDeSaisieException();
            if (echo) sortie.println(l);
            return l.trim();
        } catch (IOException e) {
            throw new FinDeSaisieException();
        }
    }

    @Override
    public int choisir(String titre, List<String> options) {
        while (true) {
            sortie.println();
            sortie.println("--- " + titre + " ---");
            for (int i = 0; i < options.size(); i++) sortie.println("  " + (i + 1) + ". " + options.get(i));
            sortie.print("Votre choix : ");
            sortie.flush();
            String l = lireLigne();
            try {
                int c = Integer.parseInt(l);
                if (c >= 1 && c <= options.size()) return c - 1;
            } catch (NumberFormatException ignored) {
                // traité ci-dessous
            }
            afficherErreur("Choix « " + l + " » invalide : tapez un nombre entre 1 et " + options.size() + ".");
        }
    }

    @Override
    public String saisirTexte(String invite) {
        sortie.print(invite + " : ");
        sortie.flush();
        return lireLigne();
    }

    @Override
    public int saisirEntier(String invite, int min, int max) {
        while (true) {
            String l = saisirTexte(invite + " [" + min + " à " + max + "]");
            try {
                int v = Integer.parseInt(l);
                if (v >= min && v <= max) return v;
                afficherErreur(v + " est hors limites : la valeur doit être entre " + min + " et " + max + ".");
            } catch (NumberFormatException e) {
                afficherErreur("« " + l + " » n'est pas un nombre entier.");
            }
        }
    }

    @Override
    public boolean confirmer(String question) {
        while (true) {
            String l = saisirTexte(question + " (o/n)").toLowerCase(Locale.ROOT);
            if (l.equals("o") || l.equals("oui")) return true;
            if (l.equals("n") || l.equals("non")) return false;
            afficherErreur("Répondez par o ou n.");
        }
    }

    // ------------------------------------------------------------------ affichage des données

    @Override
    public void afficherDomaine(Domaine d) {
        afficherTitre("Domaine " + d.getNom());
        sortie.println("Points (" + d.nbPoints() + ") :");
        for (Point p : d.getPoints()) {
            String type = "POINT";
            if (p instanceof Batiment) type = ((Batiment) p).getTypeBatiment().toString();
            sortie.printf("  %-8s %-28s %5d m  %-14s%s%n", p.getId(), p.getNom(), p.getAltitude(), type,
                    p.estAcces() ? "  [point d'accès]" : "");
        }
        List<Segment> pistes = new ArrayList<Segment>();
        List<Segment> remontees = new ArrayList<Segment>();
        for (Segment s : d.getSegments()) {
            if (s.estPiste()) pistes.add(s);
            else remontees.add(s);
        }
        afficherSegments("Pistes", pistes);
        afficherSegments("Remontées", remontees);
    }

    @Override
    public void afficherSegments(String titre, List<Segment> segments) {
        sortie.println(titre + " (" + segments.size() + ") :");
        if (segments.isEmpty()) sortie.println("  (aucune)");
        for (Segment s : segments) sortie.println("  " + decrire(s));
    }

    /** Une ligne lisible pour un segment. */
    static String decrire(Segment s) {
        String base = String.format("%-5s %-26s %s → %s", s.getId(), s.getNom(),
                s.getOrigine().getId(), s.getExtremite().getId());
        String details;
        if (s instanceof Piste) {
            Piste p = (Piste) s;
            details = String.format("piste %-6s %5d m  %s", p.getNiveau(), p.longueur(), duree(p.duree()));
        } else {
            Remontee r = (Remontee) s;
            details = String.format("%-12s %s (attente comprise)  %d skieurs/h", r.getType(), duree(r.duree()),
                    r.getCapacite());
        }
        return base + "  " + details + "  " + (s.estOuvert() ? "OUVERT" : "FERMÉ");
    }

    @Override
    public void afficherChemin(Chemin c) {
        String titre;
        if (c instanceof Parcours) {
            Parcours p = (Parcours) c;
            titre = "Parcours de " + p.getNbDescentes() + " descente(s) depuis " + c.getDepart()
                    + (p.isRetourDepart() ? ", retour au départ" : ", arrivée " + c.getArrivee());
        } else {
            titre = "Itinéraire " + c.getDepart() + " → " + c.getArrivee();
        }
        afficherTitre(titre);
        if (c.getEtapes().isEmpty()) sortie.println("  Vous êtes déjà arrivé : aucun déplacement nécessaire.");
        int i = 1;
        for (Etape e : c.getEtapes()) {
            Segment s = e.getSegment();
            String quoi;
            if (s instanceof Piste) quoi = "Piste " + ((Piste) s).getNiveau();
            else quoi = "Remontée " + ((Remontee) s).getType();
            sortie.printf("  %2d. %-18s %-5s %-26s %s → %s   +%s   (cumul %s, %d m)%n", i++, quoi, s.getId(),
                    s.getNom(), s.getOrigine().getId(), s.getExtremite().getId(), duree(s.duree()),
                    duree(e.getDureeCumulee()), e.getLongueurCumulee());
        }
        sortie.println("  Total : " + duree(c.dureeTotale()) + ", " + c.longueurTotale() + " m de descente, "
                + c.nbRemontees() + " remontée(s)");
    }

    @Override
    public void afficherAucunResultat(String raison) { sortie.println("Aucun résultat : " + raison); }

    @Override
    public void afficherRapportImpact(String titre, RapportImpact r) {
        afficherTitre(titre);
        sortie.println("  Points inaccessibles depuis un point d'accès : " + ids(r.getPointsInaccessibles()));
        sortie.println("  Points atteignables mais sans retour possible : " + ids(r.getPointsSansRetour()));
        sortie.println("  Segments inutilisables : " + idsSegments(r.getSegmentsInutilisables()));
        sortie.println("  Zones (groupes de points reliés) : " + r.getZones().size());
        if (r.getPointsInaccessibles().isEmpty() && r.getPointsSansRetour().isEmpty()
                && r.getSegmentsInutilisables().isEmpty())
            sortie.println("  → Aucun impact sur l'accessibilité.");
    }

    @Override
    public void afficherRapportCapacite(RapportCapacite r) {
        afficherTitre("Débit maximal " + r.getSource() + " → " + r.getPuits());
        if (r.estIllimite()) {
            sortie.println("  Illimité : on peut relier ces points par les pistes seules, aucune remontée ne limite le débit.");
            return;
        }
        if (r.getDebit() == 0) {
            sortie.println("  0 skieur/h : aucun chemin ouvert entre ces deux points.");
            return;
        }
        sortie.println("  Débit maximal : " + r.getDebit() + " skieurs/h");
        List<String> goulots = new ArrayList<String>();
        for (Remontee g : r.getGoulots()) goulots.add(g.getId() + " (" + g.getCapacite() + "/h)");
        sortie.println("  Goulots d'étranglement (coupe minimale) : " + goulots);
        sortie.println("  Flux par remontée :");
        for (Map.Entry<Remontee, Long> e : r.getFluxParRemontee().entrySet())
            sortie.printf("    %-5s %-26s %6d / %d skieurs/h%n", e.getKey().getId(), e.getKey().getNom(),
                    e.getValue(), e.getKey().getCapacite());
    }

    @Override
    public void afficherFrontPareto(List<Itineraire> front) {
        afficherTitre("Itinéraires de compromis (front de Pareto) : " + front.size());
        sortie.println("  Aucun de ces itinéraires n'est battu par un autre sur les trois critères à la fois.");
        int i = 1;
        for (Itineraire it : front)
            sortie.printf("  %2d. %-10s %6d m de descente  %d remontée(s)   %s%n", i++, duree(it.dureeTotale()),
                    it.longueurTotale(), it.nbRemontees(), it.ids());
    }

    @Override
    public void afficherCriteres(Criteres c) {
        afficherTitre("Vos critères");
        sortie.println("  Critère optimisé : " + c.getCritere());
        sortie.println("  Niveau maximum : " + c.getNiveauMax());
        sortie.println("  Remontées exclues : " + (c.getTypesExclus().isEmpty() ? "aucune" : c.getTypesExclus()));
        sortie.println("  Durée maximale : " + (c.getDureeMax() == 0 ? "aucune" : c.getDureeMax() + " s"));
        sortie.println("  Longueur maximale : " + (c.getLongueurMax() == 0 ? "aucune" : c.getLongueurMax() + " m"));
        sortie.println("  Parcours varié (pas deux fois la même piste) : " + (c.isParcoursVarie() ? "oui" : "non"));
    }

    // ------------------------------------------------------------------ utilitaires

    /** Durée lisible : « 540 s (9 min 00) ». */
    static String duree(int s) {
        if (s < 60) return s + " s";
        return String.format("%d s (%d min %02d)", s, s / 60, s % 60);
    }

    /** Identifiants des points, triés par ordre alphabétique. */
    private static List<String> ids(Collection<Point> points) {
        List<String> ids = new ArrayList<String>();
        for (Point p : points) ids.add(p.getId());
        Collections.sort(ids);
        return ids;
    }

    /** Identifiants des segments, triés par ordre alphabétique. */
    private static List<String> idsSegments(Collection<Segment> segments) {
        List<String> ids = new ArrayList<String>();
        for (Segment s : segments) ids.add(s.getId());
        Collections.sort(ids);
        return ids;
    }
}
