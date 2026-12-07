/**
 * Toilet is a park facility. It is NOT an attraction, but it must be
 * inspectable, which demonstrates that the {@link Inspectable} contract can be
 * reused across types that share no common ancestor.
 *
 * @author Yuzhu Jia (25258800)
 */
public class Toilet implements Inspectable {

    private final String facilityId;
    private final String name;
    private boolean closedForInspection;
    private String lastInspectionOutcome;
    private String lastInspector;

    /**
     * @param facilityId facility identifier
     * @param name       facility name
     */
    public Toilet(String facilityId, String name) {
        this.facilityId = facilityId;
        this.name = name;
        this.closedForInspection = false;
    }

    @Override
    public String getInspectableName() {
        return name + " (" + facilityId + ")";
    }

    @Override
    public void recordInspection(Staff inspector, String outcome) {
        this.lastInspector = inspector.getName();
        this.lastInspectionOutcome = outcome;
        System.out.println("[Inspect] Recorded outcome for toilet " + name + ": "
                + outcome + " by " + lastInspector + ".");
    }

    @Override
    public void closeForInspection() {
        this.closedForInspection = true;
        System.out.println("[Inspect] Toilet " + name + " is now CLOSED during inspection.");
    }

    @Override
    public void reopenAfterInspection() {
        this.closedForInspection = false;
        System.out.println("[Inspect] Toilet " + name + " is now OPEN again.");
    }

    @Override
    public boolean isClosedForInspection() {
        return closedForInspection;
    }

    public String getFacilityId() {
        return facilityId;
    }

    public String getLastInspectionOutcome() {
        return lastInspectionOutcome;
    }

    @Override
    public String toString() {
        return "Toilet{id=" + facilityId + ", name='" + name + "', closed="
                + closedForInspection + ", lastOutcome='" + lastInspectionOutcome + "'}";
    }
}
