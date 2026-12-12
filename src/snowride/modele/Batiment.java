package snowride.modele;

/**
 * Bâtiment du domaine (restaurant, salle hors-sac, sanitaires...).
 * C'est un point du graphe avec un type de bâtiment en plus.
 */
public class Batiment extends Point {

    /** Types de point considérés comme des bâtiments dans points.txt. */
    public static final String[] TYPES = {"RESTAURANT", "SALLE_HORS_SAC", "SANITAIRES", "SECOURS"};

    public Batiment(String id, String nom, String type, int altitude, boolean acces) {
        super(id, nom, type, altitude, acces);
    }

    /** @return vrai si le type lu dans points.txt correspond à un bâtiment */
    public static boolean estTypeBatiment(String type) {
        for (String t : TYPES) if (t.equalsIgnoreCase(type)) return true;
        return false;
    }
}
