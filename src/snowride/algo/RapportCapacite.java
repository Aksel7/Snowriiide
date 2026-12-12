package snowride.algo;

import snowride.modele.Point;
import snowride.modele.Remontee;

import java.util.List;

// resultat du calcul de debit max (AnalyseCapacite)
public class RapportCapacite {
    private final Point source;
    private final Point puits;
    private final long debit;            // skieurs par heure
    private final List<Remontee> coupe;  // les remontees qui limitent le debit

    public RapportCapacite(Point source, Point puits, long debit, List<Remontee> coupe) {
        this.source = source;
        this.puits = puits;
        this.debit = debit;
        this.coupe = coupe;
    }

    public Point getSource() { return source; }

    public Point getPuits() { return puits; }

    public long getDebit() { return debit; }

    public List<Remontee> getCoupe() { return coupe; }
}
