package snowride.modele;

public enum TypeRemontee {
    TELESKI, TELESIEGE, TELECABINE, TELEPHERIQUE, FUNICULAIRE;

    // null si le texte correspond a aucun type
    public static TypeRemontee depuisTexte(String texte) {
        String t = texte.trim().toUpperCase();
        for (TypeRemontee r : values()) if (r.name().equals(t)) return r;
        return null;
    }
}
