package snowride;

import snowride.io.ChargeurDomaine;
import snowride.model.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

/** Outils communs aux tests : chargement des jeux de données et copies temporaires. */
final class Donnees {
    static final Path DATA = Paths.get("data", "domaines");

    private Donnees() { }

    /** Charge un domaine du dossier data/domaines (nouvel objet à chaque appel : les tests peuvent le modifier). */
    static Domaine charger(String nom) {
        try {
            return new ChargeurDomaine().charger(DATA.resolve(nom));
        } catch (Exception e) {
            throw new AssertionError("Chargement de " + nom + " impossible : " + e.getMessage(), e);
        }
    }

    /** Copie un dossier de domaine dans cible/nom. */
    static Path copier(String nom, Path cible) {
        Path src = DATA.resolve(nom), dst = cible.resolve(Paths.get(nom).getFileName());
        try (Stream<Path> s = Files.walk(src)) {
            for (Path p : s.collect(Collectors.toList())) {
                Path q = dst.resolve(src.relativize(p).toString());
                if (Files.isDirectory(p)) Files.createDirectories(q);
                else Files.copy(p, q, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return dst;
    }

    static Point p(Domaine d, String id) { return Objects.requireNonNull(d.trouverPoint(id), id); }
    static Segment s(Domaine d, String id) { return Objects.requireNonNull(d.trouverSegment(id), id); }

    static List<String> ids(Collection<? extends Point> ps) {
        return ps.stream().map(Point::getId).sorted().collect(Collectors.toList());
    }

    static List<String> idsS(Collection<? extends Segment> ss) {
        return ss.stream().map(Segment::getId).sorted().collect(Collectors.toList());
    }
}
