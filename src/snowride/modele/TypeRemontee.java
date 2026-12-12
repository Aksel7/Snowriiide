package snowride.modele;

/** Type de remontée mécanique. */
public enum TypeRemontee {
    TELESKI, TELESIEGE, TELECABINE, TELEPHERIQUE, FUNICULAIRE;

    /** @return le type correspondant au texte, ou null s'il est inconnu */
    public static TypeRemontee depuisTexte(String texte) {
        String t = texte.trim().toUpperCase();
        for (TypeRemontee r : values()) if (r.name().equals(t)) return r;
        return null;
    }
}
