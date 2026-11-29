package snowride.model;

import snowride.algo.Critere;
import java.util.*;

/**
 * Critères de recherche d'un usager. Ils sont rangés dans sa session,
 * pas dans le domaine : deux usagers peuvent chercher avec des critères différents.
 */
public class Criteres {
    private Critere critere = Critere.DUREE;
    private Niveau niveauMax = Niveau.NOIRE;
    private final Set<TypeRemontee> typesExclus = EnumSet.noneOf(TypeRemontee.class);
    private int dureeMax = 0;       // en secondes, 0 = pas de limite
    private int longueurMax = 0;    // en mètres, 0 = pas de limite
    private int nbDescentes = 1;
    private boolean parcoursVarie = false;

    /**
     * Vérifie que les critères ne se contredisent pas.
     * @throws IllegalStateException si une valeur est impossible
     */
    public void valider() {
        if (nbDescentes < 1) throw new IllegalStateException("Il faut au moins une descente.");
        if (dureeMax < 0 || longueurMax < 0) throw new IllegalStateException("Les bornes doivent être positives.");
        if (typesExclus.size() == TypeRemontee.values().length)
            throw new IllegalStateException("Tous les types de remontées sont exclus.");
    }

    /**
     * Vérifie les bornes de durée et de longueur sur un résultat.
     * Si la borne porte sur le critère optimisé, un résultat qui la dépasse
     * signifie qu'aucune solution ne la respecte.
     */
    public boolean respecteBornes(Chemin c) {
        return (dureeMax == 0 || c.dureeTotale() <= dureeMax)
                && (longueurMax == 0 || c.longueurTotale() <= longueurMax);
    }

    public Critere getCritere() { return critere; }
    public void setCritere(Critere c) { critere = c; }
    public Niveau getNiveauMax() { return niveauMax; }
    public void setNiveauMax(Niveau n) { niveauMax = n; }
    public Set<TypeRemontee> getTypesExclus() { return typesExclus; }
    public int getDureeMax() { return dureeMax; }
    public void setDureeMax(int s) { dureeMax = s; }
    public int getLongueurMax() { return longueurMax; }
    public void setLongueurMax(int m) { longueurMax = m; }
    public int getNbDescentes() { return nbDescentes; }
    public void setNbDescentes(int n) { nbDescentes = n; }
    public boolean isParcoursVarie() { return parcoursVarie; }
    public void setParcoursVarie(boolean b) { parcoursVarie = b; }
}
