package snowride.model;

/** Un segment emprunté dans un chemin, avec les totaux cumulés depuis le départ. */
public class Etape {
    private final Segment segment;
    private final int dureeCumulee;
    private final int longueurCumulee;

    public Etape(Segment segment, int dureeCumulee, int longueurCumulee) {
        this.segment = segment;
        this.dureeCumulee = dureeCumulee;
        this.longueurCumulee = longueurCumulee;
    }

    public Segment getSegment() { return segment; }
    public int getDureeCumulee() { return dureeCumulee; }
    public int getLongueurCumulee() { return longueurCumulee; }
}
