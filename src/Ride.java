/**
 * Ride is an inspectable attraction. A ride only runs when there is at least
 * one visitor waiting; it does nothing (and reports why) when the line is
 * empty.
 *
 * @author Yuzhu Jia (25258800)
 */
public class Ride extends Attraction implements Inspectable {

    /**
     * @param rideId           ride identifier
     * @param name             ride name
     * @param capacityPerCycle visitors admitted per dispatch
     */
    public Ride(String rideId, String name, int capacityPerCycle) {
        super(rideId, name, capacityPerCycle);
    }

    /** A ride runs only when its waiting line is not empty. */
    @Override
    protected boolean canRunCycle() {
        return !getWaitingLine().isEmpty();
    }

    @Override
    protected String refusalReason() {
        return "queue is empty";
    }

    // ----- Inspectable interface (ride-specific) -----

    @Override
    public String getInspectableName() {
        return getName() + " (" + getAttractionId() + ")";
    }
}
