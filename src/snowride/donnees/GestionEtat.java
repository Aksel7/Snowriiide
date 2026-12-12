package snowride.donnees;

import snowride.exceptions.DonneesIncoherentesException;
import snowride.exceptions.FormatFichierException;
import snowride.modele.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// etat.txt garde les ouvertures/fermetures du gestionnaire entre deux lancements (type;id;etat)
public class GestionEtat {

    // si le fichier existe pas on garde juste les etats de pistes.txt et remontees.txt
    public void appliquer(Domaine d, Path fichier) throws FormatFichierException, DonneesIncoherentesException {
        for (LecteurCsv.Ligne l : LecteurCsv.lire(fichier, 3, false)) {
            String[] c = l.champs;   // type, id, etat
            Segment s = null;
            for (Segment x : d.getSegments()) if (x.getId().equals(c[1])) s = x;
            if (s == null)
                throw new DonneesIncoherentesException("etat.txt, ligne " + l.numero + " : segment inconnu " + c[1]);
            // on verifie que le type ecrit correspond bien au segment
            boolean typeOk = c[0].equalsIgnoreCase("PISTE") ? s instanceof Piste
                    : c[0].equalsIgnoreCase("REMONTEE") && s instanceof Remontee;
            if (!typeOk)
                throw new DonneesIncoherentesException("etat.txt, ligne " + l.numero + " : " + c[1] + " n'est pas de type " + c[0]);
            Etat e = Etat.depuisTexte(c[2]);
            if (e == null)
                throw new DonneesIncoherentesException("etat.txt, ligne " + l.numero + " : état inconnu " + c[2]);
            s.setEtat(e);
        }
    }

    // on reecrit tout le fichier a chaque fois
    public void sauvegarder(Domaine d, Path fichier) throws IOException {
        List<String> lignes = new ArrayList<>();
        lignes.add("type;id;etat");
        for (Segment s : d.getSegments())
            lignes.add((s instanceof Piste ? "PISTE" : "REMONTEE") + ";" + s.getId() + ";" + s.getEtat().name());
        Files.write(fichier, lignes, StandardCharsets.UTF_8);
    }
}
