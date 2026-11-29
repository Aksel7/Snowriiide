package snowride.model;

import java.util.*;

/** Crée et mémorise les sessions simulées ; une seule est active à la fois. */
public class GestionSessions {
    private final List<Session> sessions = new ArrayList<>();
    private Session active;

    public Session nouvelleSession(String nom, Profil profil, Domaine domaine) {
        Session s = new Session(nom, profil, domaine);
        sessions.add(s);
        active = s;
        return s;
    }

    public void changerSession(Session s) {
        if (!sessions.contains(s)) throw new IllegalArgumentException("Session inconnue");
        active = s;
    }

    public Session getActive() { return active; }
    public List<Session> getSessions() { return Collections.unmodifiableList(sessions); }
}
