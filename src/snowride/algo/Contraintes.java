package snowride.algo;

import snowride.exceptions.SaisieInvalideException;
import snowride.modele.*;

import java.util.EnumSet;
import java.util.Set;

// ce que l'usager accepte de prendre, tout est autorise au depart
public class Contraintes {
    private final Set<Niveau> niveaux = EnumSet.allOf(Niveau.class);
    private final Set<TypeRemontee> types = EnumSet.allOf(TypeRemontee.class);

    // renvoie this pour pouvoir enchainer, et refuse une liste vide
    public Contraintes niveaux(Set<Niveau> autorises) throws SaisieInvalideException {
        if (autorises == null || autorises.isEmpty())
            throw new SaisieInvalideException("Il faut autoriser au moins un niveau de piste");
        niveaux.clear();
        niveaux.addAll(autorises);
        return this;
    }

    public Contraintes typesRemontees(Set<TypeRemontee> autorises) throws SaisieInvalideException {
        if (autorises == null || autorises.isEmpty())
            throw new SaisieInvalideException("Il faut autoriser au moins un type de remontée");
        types.clear();
        types.addAll(autorises);
        return this;
    }

    public Set<Niveau> getNiveaux() { return niveaux; }

    // le segment doit etre ouvert et correspondre aux choix de l'usager
    public boolean autorise(Segment s) {
        if (!s.estOuvert()) return false;
        if (s instanceof Piste) return niveaux.contains(((Piste) s).getNiveau());
        if (s instanceof Remontee) return types.contains(((Remontee) s).getType());
        return true;
    }
}
