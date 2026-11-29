package snowride.model;

/** Point du domaine qui est aussi un bâtiment (restaurant, salle hors-sac, sanitaires). */
public class Batiment extends Point {
    private final TypeBatiment typeBatiment;

    public Batiment(String id, String nom, int altitude, boolean acces, TypeBatiment typeBatiment) {
        super(id, nom, altitude, acces);
        this.typeBatiment = typeBatiment;
    }

    public TypeBatiment getTypeBatiment() { return typeBatiment; }
}
