package snowride.algo;

import snowride.model.Segment;

/** Critère à optimiser : choisit la fonction de poids utilisée par les algorithmes. */
public enum Critere {
    DUREE, LONGUEUR, NB_REMONTEES;

    /** @return le poids du segment pour ce critère (toujours positif ou nul) */
    public int poids(Segment s) {
        switch (this) {
            case DUREE: return s.duree();
            case LONGUEUR: return s.longueur();
            default: return s.nbRemontees();
        }
    }
}
