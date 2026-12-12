package snowride.modele;

/** État d'une piste ou d'une remontée. */
public enum Etat {
    OUVERT, FERME;

    /** @return l'état correspondant au texte, ou null s'il est inconnu */
    public static Etat depuisTexte(String texte) {
        String t = texte.trim().toUpperCase();
        if (t.equals("FERMEE") || t.equals("FERMÉ") || t.equals("FERMÉE")) return FERME;
        if (t.equals("OUVERTE")) return OUVERT;
        for (Etat e : values()) if (e.name().equals(t)) return e;
        return null;
    }
}
