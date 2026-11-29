package snowride.io;

import java.util.*;

/** Données lisibles mais incohérentes. Contient toutes les erreurs trouvées, pas seulement la première. */
public class DonneesIncoherentesException extends Exception {
    private final List<String> erreurs;

    public DonneesIncoherentesException(List<String> erreurs) {
        super(String.join("\n", erreurs));
        this.erreurs = new ArrayList<>(erreurs);
    }

    public List<String> getErreurs() { return Collections.unmodifiableList(erreurs); }
}
