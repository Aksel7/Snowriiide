package test;

import snowride.donnees.ChargeurDomaine;
import snowride.modele.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Fonctions communes aux tests. */
public class Outils {
    public static final Path DONNEES = Path.of("donnees");

    public static Domaine charger(String nom) throws Exception {
        return new ChargeurDomaine().charger(DONNEES.resolve(nom));
    }

    /** Copie un domaine dans un dossier temporaire */
    public static Path copie(String nom) throws IOException {
        Path dest = Files.createTempDirectory("snowride_" + nom);
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(DONNEES.resolve(nom))) {
            for (Path f : ds) Files.copy(f, dest.resolve(f.getFileName()), StandardCopyOption.REPLACE_EXISTING);
        }
        return dest;
    }

    /** @return */
    public static String ids(Collection<Point> pts) {
        StringJoiner j = new StringJoiner(", ");
        for (Point p : pts) j.add(p.getId());
        return j.toString();
    }
}
