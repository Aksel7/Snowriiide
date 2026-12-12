package snowride.vue;

import snowride.algo.*;
import snowride.modele.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

// affichage console, c'est la seule classe qui lit le clavier et ecrit a l'ecran
public class VueConsole implements Vue {
    private final BufferedReader entree;
    private final PrintStream sortie;

    // en UTF-8 pour que les accents passent bien
    public VueConsole() {
        this(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)),
                new PrintStream(System.out, true, StandardCharsets.UTF_8));
    }

    // pratique pour les tests
    public VueConsole(BufferedReader entree, PrintStream sortie) {
        this.entree = entree;
        this.sortie = sortie;
    }

    private String lireLigne() {
        try {
            return entree.readLine();
        } catch (IOException e) {
            return null;
        }
    }

    // "12 min" si c'est presque entier, sinon "3,5 min"
    private static String min(double minutes) {
        long arrondi = Math.round(minutes);
        if (Math.abs(minutes - arrondi) < 0.05) return arrondi + " min";
        return String.format(Locale.FRANCE, "%.1f min", minutes);
    }

    @Override
    public void afficherTitre(String titre) {
        sortie.println();
        sortie.println("=== " + titre + " ===");
    }

    @Override
    public void afficherMessage(String message) { sortie.println(message); }

    @Override
    public void afficherErreur(String message) { sortie.println("Erreur : " + message); }

    @Override
    public int choisir(String titre, List<String> options) {
        // on repose la question tant que c'est pas un numero valable
        while (true) {
            afficherTitre(titre);
            for (int i = 0; i < options.size(); i++) sortie.println("  " + (i + 1) + ". " + options.get(i));
            sortie.print("Votre choix : ");
            sortie.flush();
            String l = lireLigne();
            if (l == null) return -1;
            l = l.trim();
            try {
                int n = Integer.parseInt(l);
                if (n >= 1 && n <= options.size()) return n - 1;   // l'utilisateur compte a partir de 1
            } catch (NumberFormatException ignored) {
                // pas un nombre, on affiche l'erreur en dessous
            }
            afficherErreur("choix invalide (\"" + l + "\"), entrez un numéro entre 1 et " + options.size());
        }
    }

    @Override
    public String lireTexte(String question) {
        sortie.print(question + " : ");
        sortie.flush();
        String l = lireLigne();
        return l == null ? null : l.trim();
    }

    @Override
    public void afficherPoints(Collection<Point> points) {
        sortie.println("Points :");
        // les %-4s, %-24s... servent a aligner les colonnes
        for (Point p : points)
            sortie.printf("  %-4s %-24s %-12s %5d m%s%n", p.getId(), p.getNom(), p.getType(), p.getAltitude(),
                    p.estAcces() ? "  [accès]" : "");
    }

    @Override
    public void afficherSegments(String titre, List<? extends Segment> segments, Map<Niveau, Double> vitesses) {
        sortie.println(titre + " (" + segments.size() + ") :");
        for (Segment s : segments)
            sortie.printf("  %-4s %-24s %s -> %s  %-38s %6s  %s%n", s.getId(), s.getNom(), s.getOrigine().getId(),
                    s.getExtremite().getId(), s.description(), min(s.duree(vitesses)),
                    s.estOuvert() ? "ouvert" : "FERMÉ");
    }

    @Override
    public void afficherChemin(String titre, Chemin c) {
        afficherTitre(titre);
        if (c.estVide()) {
            sortie.println("Départ et arrivée identiques : aucun déplacement.");
            return;
        }
        // une ligne par etape puis le total
        int i = 1;
        for (Segment s : c.getSegments()) {
            sortie.printf("  %d. %-4s %-24s %s -> %s  (%s, %s)%n", i++, s.getId(), s.getNom(), s.getOrigine().getId(),
                    s.getExtremite().getId(), s.description(), min(c.dureeSegment(s)));
        }
        sortie.printf("Total : %s, %d m à ski, %d descente(s), %d remontée(s)%n", min(c.duree()),
                Math.round(c.longueur()), c.nbDescentes(), c.nbRemontees());
    }

    private static String ids(Collection<Point> pts) {
        if (pts.isEmpty()) return "aucun";
        StringJoiner j = new StringJoiner(", ");
        for (Point p : pts) j.add(p.getId());
        return j.toString();
    }

    @Override
    public void afficherAccessibilite(RapportAccessibilite r) {
        afficherTitre("Accessibilité du domaine");
        sortie.println("Accessibles (aller et retour possibles) : " + ids(r.getAccessibles()));
        sortie.println("Atteignables mais sans retour          : " + ids(r.getSansRetour()));
        sortie.println("Inatteignables                         : " + ids(r.getInatteignables()));
    }

    @Override
    public void afficherImpact(RapportImpact r) {
        afficherTitre("Impact de la fermeture de " + r.getSegment().getId());
        sortie.println("Accessibles avant : " + ids(r.getAvant().getAccessibles()));
        sortie.println("Accessibles après : " + ids(r.getApres().getAccessibles()));
        sortie.println("Points perdus     : " + ids(r.getPointsPerdus()));
        sortie.println("(simulation : l'état du domaine n'a pas été modifié)");
    }

    @Override
    public void afficherCapacite(RapportCapacite r) {
        afficherTitre("Débit maximal de " + r.getSource().getId() + " à " + r.getPuits().getId());
        // 1 milliard = l'infini des pistes dans AnalyseCapacite, donc aucune remontee ne limite
        if (r.getDebit() >= 1_000_000_000L) {
            sortie.println("Aucune remontée ne limite ce trajet (débit non limité).");
            return;
        }
        sortie.println("Débit maximal : " + r.getDebit() + " skieurs/h");
        StringJoiner j = new StringJoiner(", ");
        for (Remontee rm : r.getCoupe()) j.add(rm.getId() + " (" + rm.getCapacite() + "/h)");
        sortie.println("Remontées limitantes : " + (r.getCoupe().isEmpty() ? "aucune" : j.toString()));
    }

    @Override
    public void afficherAvertissements(List<String> avertissements) {
        for (String a : avertissements) sortie.println("Attention : " + a);
    }
}
