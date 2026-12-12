package test;

import snowride.algo.*;
import snowride.modele.*;
import snowride.vue.Vue;

import java.util.*;

public class VueTest implements Vue {
    private final Deque<String> saisies = new ArrayDeque<>();
    public final List<String> messages = new ArrayList<>();
    public final List<String> erreurs = new ArrayList<>();
    public final List<Chemin> chemins = new ArrayList<>();
    public final List<List<String>> menus = new ArrayList<>();
    public final List<RapportImpact> impacts = new ArrayList<>();
    public final List<RapportAccessibilite> accessibilites = new ArrayList<>();
    public final List<RapportCapacite> capacites = new ArrayList<>();
    public final List<List<? extends Segment>> listes = new ArrayList<>();

    /** @param entrees saisies successives (numéros de menu à partir de 1, ou textes) */
    public VueTest(String... entrees) {
        saisies.addAll(Arrays.asList(entrees));
    }

    private String suivante() { return saisies.isEmpty() ? null : saisies.poll(); }

    public String tout() {
        return String.join("\n", messages) + "\n" + String.join("\n", erreurs);
    }

    @Override public void afficherTitre(String titre) { }
    @Override public void afficherMessage(String message) { messages.add(message); }
    @Override public void afficherErreur(String message) { erreurs.add(message); }

    @Override
    public int choisir(String titre, List<String> options) {
        menus.add(options);
        String s = suivante();
        if (s == null) return -1;
        return Integer.parseInt(s) - 1;
    }

    @Override public String lireTexte(String question) { return suivante(); }
    @Override public void afficherPoints(Collection<Point> points) { }
    @Override public void afficherSegments(String titre, List<? extends Segment> segments, Map<Niveau, Double> v) { listes.add(segments); }
    @Override public void afficherChemin(String titre, Chemin chemin) { chemins.add(chemin); }
    @Override public void afficherAccessibilite(RapportAccessibilite r) { accessibilites.add(r); }
    @Override public void afficherImpact(RapportImpact r) { impacts.add(r); }
    @Override public void afficherCapacite(RapportCapacite r) { capacites.add(r); }
    @Override public void afficherAvertissements(List<String> a) { messages.addAll(a); }
}
