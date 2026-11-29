package snowride.algo;

import snowride.model.*;
import java.util.*;

/**
 * Dit quels segments une recherche a le droit d'emprunter.
 * Aucun graphe n'est copié : les algorithmes ignorent simplement les segments refusés.
 */
public class Filtre {
    private Niveau niveauMax = Niveau.NOIRE;
    private final Set<TypeRemontee> typesExclus = EnumSet.noneOf(TypeRemontee.class);
    private Segment simuleFerme;

    /** Filtre de base : seuls les segments ouverts sont acceptés. */
    public Filtre() { }

    /** Filtre correspondant aux critères d'un usager (niveau maximum, types de remontées exclus). */
    public static Filtre depuis(Criteres c) {
        Filtre f = new Filtre().niveauMax(c.getNiveauMax());
        for (TypeRemontee t : c.getTypesExclus()) f.exclure(t);
        return f;
    }

    public Filtre niveauMax(Niveau n) { this.niveauMax = n; return this; }
    public Filtre exclure(TypeRemontee t) { typesExclus.add(t); return this; }

    /** Traite ce segment comme fermé, sans toucher au domaine (analyse « et si on fermait »). */
    public Filtre simulerFermeture(Segment s) { this.simuleFerme = s; return this; }

    public boolean accepte(Segment s) {
        if (!s.estOuvert() || s == simuleFerme) return false;
        if (s instanceof Piste && ((Piste) s).getNiveau().compareTo(niveauMax) > 0) return false;
        if (s instanceof Remontee && typesExclus.contains(((Remontee) s).getType())) return false;
        return true;
    }
}
