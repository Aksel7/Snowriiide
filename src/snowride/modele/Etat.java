package snowride.modele;

public enum Etat {
    OUVERT, FERME;

    // on accepte aussi fermé, fermee, ouverte... renvoie null si on comprend pas
    public static Etat depuisTexte(String texte) {
        String t = texte.trim().toUpperCase();
        if (t.equals("FERMEE") || t.equals("FERMÉ") || t.equals("FERMÉE")) return FERME;
        if (t.equals("OUVERTE")) return OUVERT;
        for (Etat e : values()) if (e.name().equals(t)) return e;
        return null;
    }
}
