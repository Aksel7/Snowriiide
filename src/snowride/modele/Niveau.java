package snowride.modele;

/** Niveau de difficulté d'une piste. */
public enum Niveau {
    VERTE, BLEUE, ROUGE, NOIRE;

    /**
     * Convertit un texte de fichier ou de saisie en niveau.
     * @param texte par exemple "BLEUE" (insensible à la casse, accepte aussi "BLEU")
     * @return le niveau, ou null si le texte ne correspond à aucun niveau
     */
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
