package snowride.model;

import java.util.*;

/** Groupe de points reliés entre eux (sans tenir compte du sens des segments). */
public class Zone {
    private final Set<Point> points;

    public Zone(Set<Point> points) { this.points = points; }

    public Set<Point> getPoints() { return Collections.unmodifiableSet(points); }
}
