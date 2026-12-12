package snowride.algo;

import snowride.exceptions.SaisieInvalideException;
import snowride.modele.*;

import java.util.EnumSet;
import java.util.Set;

/**
 * Préférences de l'usager : niveaux de pistes et types de remontées autorisés.
 * Par défaut tout est autorisé.
 */
public class Contraintes {
    private final Set<Niveau> niveaux = EnumSet.allOf(Niveau.class);
    private final Set<TypeRemontee> types = EnumSet.allOf(TypeRemontee.class);

    /**
     * Limite les niveaux de pistes autorisés.
     * @throws SaisieInvalideException si aucun niveau n'est autorisé
     */
    public Contraintes niveaux(Set<Niveau> autorises) throws SaisieInvalideException {
        if (autorises == null || autorises.isEmpty())
            throw new SaisieInvalideException("Il faut autoriser au moins un niveau de piste");
        niveaux.clear();
        niveaux.addAll(autorises);
        return this;
    }

    /**
     * Limite les types de remontées autorisés.
     * @throws SaisieInvalideException si aucun type n'est autorisé
     */
    public Contraintes typesRemontees(Set<TypeRemontee> autorises) throws SaisieInvalideException {
        if (autorises == null || autorises.isEmpty())
            throw new SaisieInvalideException("Il faut autoriser au moins un type de remontée");
        types.clear();
        types.addAll(autorises);
        return this;
    }

    public Set<Niveau> getNiveaux() { return niveaux; }

    /** @return vrai si le segment est ouvert et respecte les préférences */
    public boolean autorise(Segment s) {
        if (!s.estOuvert()) return false;
        if (s instanceof Piste) return niveaux.contains(((Piste) s).getNiveau());
        if (s instanceof Remontee) return types.contains(((Remontee) s).getType());
        return true;
    }
}
