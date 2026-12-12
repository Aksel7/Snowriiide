package snowride.model;

/** Session simulée d'un utilisateur : son profil, ses critères, et le domaine partagé. */
public class Session {
    private final String nom;
    private Profil profil;
    private final Criteres criteres = new Criteres();
    private final Domaine domaine;

    public Session(String nom, Profil profil, Domaine domaine) {
        this.nom = nom;
        this.profil = profil;
        this.domaine = domaine;
    }

    public String getNom() { return nom; }
    public Profil getProfil() { return profil; }
    public void setProfil(Profil p) { profil = p; }
    public Criteres getCriteres() { return criteres; }

    /** @return le domaine, le même objet pour toutes les sessions */
    public Domaine getDomaine() { return domaine; }
}
