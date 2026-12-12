package snowride.algo;

import snowride.modele.Niveau;
import snowride.modele.Segment;

import java.util.Map;

/**
 * Critère à minimiser dans une recherche d'itinéraire.
 * Chaque critère donne un poids positif ou nul à un segment.
 */
public enum Critere {
    DUREE("la durée"), LONGUEUR("la distance parcourue à ski"), NB_REMONTEES("le nombre de remontées");

    private final String libelle;

    Critere(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }

    /** @return le poids du segment pour ce critère (toujours positif ou nul) */
    public double poids(Segment s, Map<Niveau, Double> vitesses) {
        switch (this) {
            case DUREE: return s.duree(vitesses);
            case LONGUEUR: return s.longueur();
            default: return s.estRemontee() ? 1 : 0;
        }
    }
}
