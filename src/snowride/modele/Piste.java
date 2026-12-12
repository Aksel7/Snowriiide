package snowride.modele;

import java.util.Map;

/** Piste de ski : segment descendant avec un niveau et une longueur. */
public class Piste extends Segment {
    private final Niveau niveau;
    private final double longueur;

    /**
     * @param longueur longueur en mètres
     */
    public Piste(String id, String nom, Point depart, Point arrivee, Niveau niveau, double longueur, Etat etat) {
        super(id, nom, depart, arrivee, etat);
        this.niveau = niveau;
        this.longueur = longueur;
    }

    public Niveau getNiveau() { return niveau; }

    /** Durée en minutes = longueur / vitesse du niveau. */
    @Override
    public double duree(Map<Niveau, Double> vitesses) {
        return longueur / vitesses.get(niveau);
    }

    @Override
    public double longueur() { return longueur; }

    @Override
    public boolean estRemontee() { return false; }

    @Override
    public String description() {
        return "piste " + niveau.name().toLowerCase() + ", " + (int) longueur + " m";
    }
}
