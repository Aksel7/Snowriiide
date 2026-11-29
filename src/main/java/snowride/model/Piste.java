package snowride.model;

/** Arc de descente. */
public class Piste extends Segment {
    private final Niveau niveau;
    private final int longueurM;
    private final int duree;

    /**
     * @param vitesseMoyenne vitesse moyenne du niveau en m/s, lue dans les paramètres du domaine
     */
    public Piste(String id, String nom, Point origine, Point extremite, Etat etat,
                 Niveau niveau, int longueurM, int vitesseMoyenne) {
        super(id, nom, origine, extremite, etat);
        this.niveau = niveau;
        this.longueurM = longueurM;
        this.duree = (int) Math.round((double) longueurM / vitesseMoyenne);
    }

    public Niveau getNiveau() { return niveau; }

    /** @return dénivelé en mètres, déduit des altitudes des deux points */
    public int denivele() { return getOrigine().getAltitude() - getExtremite().getAltitude(); }

    @Override public int duree() { return duree; }
    @Override public int longueur() { return longueurM; }
    @Override public int nbRemontees() { return 0; }
    @Override public boolean estPiste() { return true; }
}
