package snowride.modele;

import java.util.Map;

// une remontee va de la gare du bas a celle du haut, durees en minutes et capacite en skieurs/h
public class Remontee extends Segment {
    private final TypeRemontee type;
    private final double dureeTrajet;
    private final double attente;
    private int capacite;   // pas final car le gestionnaire peut la changer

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

    // attente + trajet, les vitesses servent pas pour une remontee
    @Override
    public double duree(Map<Niveau, Double> vitesses) {
        return dureeTrajet + attente;
    }

    // on compte pas la remontee dans la distance skiee
    @Override
    public double longueur() { return 0; }

    @Override
    public boolean estRemontee() { return true; }

    @Override
    public String description() {
        return type.name().toLowerCase() + ", capacité " + capacite + " skieurs/h";
    }
}
