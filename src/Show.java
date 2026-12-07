/**
 * Show is a non-inspectable attraction. A show runs its performance whether
 * or not anyone is waiting: an empty house still counts as one cycle.
 *
 * @author Yuzhu Jia (25258800)
 */
public class Show extends Attraction {

    /**
     * @param showId           show identifier
     * @param name             show name
     * @param capacityPerCycle audience admitted per performance
     */
    public Show(String showId, String name, int capacityPerCycle) {
        super(showId, name, capacityPerCycle);
    }

    /** A show runs regardless of whether the queue is empty. */
    @Override
    protected boolean canRunCycle() {
        return true;
    }

    @Override
    protected String refusalReason() {
        return "shows always run, even to an empty house";
    }
}
