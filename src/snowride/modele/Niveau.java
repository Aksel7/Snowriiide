package snowride.modele;

// de la plus facile a la plus dure
public enum Niveau {
    VERTE, BLEUE, ROUGE, NOIRE;

    // on tolere les petites fautes (BLEU, VERT...), null si inconnu
    public static Niveau depuisTexte(String texte) {
        String t = texte.trim().toUpperCase();
        if (t.equals("BLEU")) return BLEUE;
        if (t.equals("VERT")) return VERTE;
        if (t.equals("NOIR")) return NOIRE;
        if (t.equals("ROUGES")) return ROUGE;
        for (Niveau n : values()) if (n.name().equals(t)) return n;
        return null;
    }
}
