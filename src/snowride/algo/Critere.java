package snowride.algo;

import snowride.modele.Niveau;
import snowride.modele.Segment;

import java.util.Map;

// ce qu'on veut minimiser, chaque critere donne un poids (jamais negatif) a un segment pour Dijkstra
public enum Critere {
    DUREE("la durée"), LONGUEUR("la distance parcourue à ski"), NB_REMONTEES("le nombre de remontées");

    private final String libelle;   // texte du menu

    Critere(String libelle) { this.libelle = libelle; }

    public String getLibelle() { return libelle; }

    public double poids(Segment s, Map<Niveau, Double> vitesses) {
        switch (this) {
            case DUREE: return s.duree(vitesses);
            case LONGUEUR: return s.longueur();
            default: return s.estRemontee() ? 1 : 0;   // NB_REMONTEES : 1 par remontee
        }
    }
}
