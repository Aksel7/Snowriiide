package snowride.controleur;

import snowride.exceptions.SaisieInvalideException;
import snowride.modele.*;
import snowride.vue.Vue;

import java.util.EnumSet;
import java.util.Set;

// saisies communes aux controleurs : on redemande tant que c'est pas bon, et vide = annuler (null)
class Saisies {
    private final Vue vue;
    private final Domaine domaine;

    Saisies(Vue vue, Domaine domaine) {
        this.vue = vue;
        this.domaine = domaine;
    }

    Point point(String question) {
        while (true) {
            String t = vue.lireTexte(question + " (identifiant, vide pour annuler)");
            if (t == null || t.isEmpty()) return null;
            try {
                return domaine.trouverPoint(t);
            } catch (SaisieInvalideException e) {
                // on lui donne la liste pour l'aider
                vue.afficherErreur(e.getMessage() + ". Points possibles : " + listePoints());
            }
        }
    }

    Segment segment(String question) {
        while (true) {
            String t = vue.lireTexte(question + " (identifiant, vide pour annuler)");
            if (t == null || t.isEmpty()) return null;
            try {
                return domaine.trouverSegment(t);
            } catch (SaisieInvalideException e) {
                vue.afficherErreur(e.getMessage());
            }
        }
    }

    // nombre >= min, on accepte 2,5 comme 2.5
    Double nombre(String question, double min) {
        while (true) {
            String t = vue.lireTexte(question);
            if (t == null || t.isEmpty()) return null;
            try {
                double v = Double.parseDouble(t.replace(',', '.'));
                if (v >= min) return v;
                vue.afficherErreur("la valeur doit être au moins " + (int) min);
            } catch (NumberFormatException e) {
                vue.afficherErreur("\"" + t + "\" n'est pas un nombre");
            }
        }
    }

    // "VERTE,BLEUE" -> ensemble de niveaux, separateur virgule, point-virgule ou espace
    static Set<Niveau> niveaux(String texte) throws SaisieInvalideException {
        Set<Niveau> res = EnumSet.noneOf(Niveau.class);
        for (String morceau : texte.split("[,; ]+")) {
            if (morceau.isBlank()) continue;
            Niveau n = Niveau.depuisTexte(morceau);
            if (n == null) throw new SaisieInvalideException("niveau inconnu : " + morceau);
            res.add(n);
        }
        if (res.isEmpty()) throw new SaisieInvalideException("aucun niveau de piste autorisé, recherche impossible");
        return res;
    }

    private String listePoints() {
        StringBuilder sb = new StringBuilder();
        for (Point p : domaine.getPoints()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(p.getId());
        }
        return sb.toString();
    }
}
