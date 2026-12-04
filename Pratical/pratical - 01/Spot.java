package waypoint.model;

import java.util.Objects;

/** A parking-space entity: identity is its SpotId; occupancy is mutable state. */
public final class Spot {
    private final SpotId id;
    private VehicleId occupant;

    public Spot(SpotId id) { this.id = Objects.requireNonNull(id, "id"); }

    /** @return true only when this call successfully occupies the free spot. */
    public boolean tryAssign(VehicleId vehicle) {
        Objects.requireNonNull(vehicle, "vehicle");
        if (occupant != null) return false;
        occupant = vehicle;
        return true;
    }

    /** Releases this vehicle; releasing a free spot is deliberately harmless. */
    public void release(VehicleId vehicle) {
        Objects.requireNonNull(vehicle, "vehicle");
        if (occupant == null) return;
        if (!occupant.equals(vehicle)) throw new IllegalArgumentException("Vehicle does not occupy this spot");
        occupant = null;
    }

    public boolean isFree() { return occupant == null; }
    public SpotId id() { return id; }
    public VehicleId occupant() { return occupant; }

    @Override public boolean equals(Object obj) { return this == obj || obj instanceof Spot other && id.equals(other.id); }
    @Override public int hashCode() { return id.hashCode(); }
    @Override public String toString() { return "Spot[" + id.value() + ", " + (isFree() ? "free" : "occupied") + "]"; }
}
