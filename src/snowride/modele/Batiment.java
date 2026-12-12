package snowride.modele;

// un batiment (resto, secours...) c'est juste un point qu'on veut pouvoir reconnaitre
public class Batiment extends Point {

    // les types de points.txt qui correspondent a un batiment
    public static final String[] TYPES = {"RESTAURANT", "SALLE_HORS_SAC", "SANITAIRES", "SECOURS"};

    public Batiment(String id, String nom, String type, int altitude, boolean acces) {
        super(id, nom, type, altitude, acces);
    }

    public static boolean estTypeBatiment(String type) {
        for (String t : TYPES) if (t.equalsIgnoreCase(type)) return true;
        return false;
    }
}
