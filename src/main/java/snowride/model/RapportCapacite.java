package snowride.model;

import java.util.*;

/**
 * Résultat d'une analyse de débit entre deux points (évolution du besoin : capacité des remontées).
 * Ne modifie pas le domaine.
 */
public class RapportCapacite {
    /** Valeur de débit utilisée quand aucune remontée ne limite le passage (seulement des pistes). */
    public static final long ILLIMITE = Long.MAX_VALUE;

    private final Point source;
    private final Point puits;
    private final long debit;
    private final List<Remontee> goulots;
    private final Map<Remontee, Long> fluxParRemontee;

    /**
     * @param debit           débit maximal en skieurs par heure, ou {@link #ILLIMITE}
     * @param goulots         remontées de la coupe minimale : ce sont elles qui limitent le débit
     * @param fluxParRemontee flux qui passe par chaque remontée utilisée dans la solution
     */
    public RapportCapacite(Point source, Point puits, long debit, List<Remontee> goulots,
                           Map<Remontee, Long> fluxParRemontee) {
        this.source = source;
        this.puits = puits;
        this.debit = debit;
        this.goulots = goulots;
        this.fluxParRemontee = fluxParRemontee;
    }

    public Point getSource() { return source; }
    public Point getPuits() { return puits; }
    public long getDebit() { return debit; }
    public boolean estIllimite() { return debit == ILLIMITE; }
    public List<Remontee> getGoulots() { return Collections.unmodifiableList(goulots); }
    public Map<Remontee, Long> getFluxParRemontee() { return Collections.unmodifiableMap(fluxParRemontee); }
}
