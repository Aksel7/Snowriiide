package snowride.algo;

import snowride.modele.Point;
import snowride.modele.Remontee;

import java.util.List;

/** Résultat d'un calcul de débit maximal entre deux points. */
public class RapportCapacite {
    private final Point source;
    private final Point puits;
    private final long debit;
    private final List<Remontee> coupe;

    public RapportCapacite(Point source, Point puits, long debit, List<Remontee> coupe) {
        this.source = source;
        this.puits = puits;
        this.debit = debit;
        this.coupe = coupe;
    }

    public Point getSource() { return source; }
    public Point getPuits() { return puits; }

    /** @return débit maximal en skieurs par heure */
    public long getDebit() { return debit; }

    /** @return remontées de la coupe minimale : ce sont elles qui limitent le débit */
    public List<Remontee> getCoupe() { return coupe; }
}
