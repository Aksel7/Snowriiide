package snowride.io;

import snowride.model.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Lit et écrit etat.txt : les ouvertures et fermetures décidées par le gestionnaire.
 * Les fichiers du domaine ne sont jamais modifiés.
 */
public class GestionEtat {

    /** Applique etat.txt au domaine ; les erreurs sont ajoutées à la liste fournie. */
    public void appliquer(Path f, Domaine d, List<String> erreurs) throws FormatFichierException {
        List<Integer> numeros = new ArrayList<>();
        List<String[]> lignes = ChargeurDomaine.lireChamps(f, 3, numeros);
        for (int i = 0; i < lignes.size(); i++) {
            String[] c = lignes.get(i);
            Segment s = d.trouverSegment(c[1]);
            if (s == null) { erreurs.add("etat.txt ligne " + numeros.get(i) + " : élément " + c[1] + " inconnu"); continue; }
            if (c[2].equals("OUVERT")) s.ouvrir();
            else if (c[2].equals("FERME")) s.fermer();
            else erreurs.add("etat.txt ligne " + numeros.get(i) + " : état " + c[2] + " inconnu");
        }
    }

    /** Écrit l'état de tous les segments dans etat.txt. */
    public void sauvegarder(Path f, Domaine d) throws IOException {
        List<String> l = new ArrayList<>();
        l.add("# Etat sauvegardé par le gestionnaire");
        l.add("type;id;etat");
        for (Segment s : d.getSegments())
            l.add((s.estPiste() ? "PISTE" : "REMONTEE") + ";" + s.getId() + ";" + s.getEtat());
        Files.write(f, l, StandardCharsets.UTF_8);
    }
}
