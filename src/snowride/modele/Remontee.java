package snowride.modele;

import java.util.Map;

/** Remontée mécanique : segment montant avec une durée, une attente et une capacité. */
public class Remontee extends Segment {
    private final TypeRemontee type;
    private final double dureeTrajet;
    private final double attente;
    private int capacite;

    /**
     * @param dureeTrajet durée du trajet en minutes
     * @param attente     attente moyenne en minutes
     * @param capacite    capacité en skieurs par heure
     */
    public Remontee(String id, String nom, Point depart, Point arrivee, TypeRemontee type,
                    double dureeTrajet, double attente, Etat etat, int capacite) {
        super(id, nom, depart, arrivee, etat);
        this.type = type;
        this.dureeTrajet = dureeTrajet;
        this.attente = attente;
        this.capacite = capacite;
    }

    public TypeRemontee getType() { return type; }
    public double getDureeTrajet() { return dureeTrajet; }
    public double getAttente() { return attente; }
    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }

    /** Durée en minutes = trajet + attente. */
    @Override
    public double duree(Map<Niveau, Double> vitesses) {
        return dureeTrajet + attente;
    }

    @Override
    public double longueur() { return 0; }

    @Override
    public boolean estRemontee() { return true; }

    @Override
    public String description() {
        return type.name().toLowerCase() + ", capacité " + capacite + " skieurs/h";
    }
}
