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

    /** Applique etat.txt au domaine ; les éléments inconnus sont signalés au validateur. */
    public void appliquer(Path f, Domaine d, ValidateurDomaine v) throws FormatFichierException {
        for (ChargeurDomaine.Ligne l : ChargeurDomaine.lire(f, 3)) {
            String ou = "etat.txt ligne " + l.numero;
            Segment s = v.elementExistant(d, l.champs[1], ou);
            Etat e = v.valeurConnue(Etat.class, l.champs[2], ou, "état");
            if (s == null || e == null) continue;
            if (e == Etat.OUVERT) s.ouvrir(); else s.fermer();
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
