package simu.model;

/**
 * Immutable point-in-time metrics for a single hospital service point.
 */
public class StationSnapshot {
    private final String name;
    private final int staffCount;
    private final int busyCount;
    private final int queueLength;
    private final int servedCount;
    private final double avgQueue;
    private final int maxQueue;
    private final double utilization;

    /**
     * Captures the current state and metrics of a service point.
     *
     * @param name department name
     * @param staffCount total staff count
     * @param busyCount currently busy staff count
     * @param queueLength current waiting queue size
     * @param servedCount total patients served so far
     * @param avgQueue time-weighted average queue length
     * @param maxQueue maximum queue length observed
     * @param utilization staff utilization percentage
     */
    public StationSnapshot(
            String name,
            int staffCount,
            int busyCount,
            int queueLength,
            int servedCount,
            double avgQueue,
            int maxQueue,
            double utilization
    ) {
        this.name = name;
        this.staffCount = staffCount;
        this.busyCount = busyCount;
        this.queueLength = queueLength;
        this.servedCount = servedCount;
        this.avgQueue = avgQueue;
        this.maxQueue = maxQueue;
        this.utilization = utilization;
    }

    /** @return department name */
    public String getName() {
        return name;
    }

    /** @return assigned staff count */
    public int getStaffCount() {
        return staffCount;
    }

    /** @return currently busy staff count */
    public int getBusyCount() {
        return busyCount;
    }

    /** @return current waiting queue length */
    public int getQueueLength() {
        return queueLength;
    }

    /** @return total served patients */
    public int getServedCount() {
        return servedCount;
    }

    /** @return average queue length */
    public double getAvgQueue() {
        return avgQueue;
    }

    /** @return peak queue length */
    public int getMaxQueue() {
        return maxQueue;
    }

    /** @return utilization percentage */
    public double getUtilization() {
        return utilization;
    }
}