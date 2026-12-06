package simu.model;

public class StationSnapshot {
    private final String name;
    private final int staffCount;
    private final int busyCount;
    private final int queueLength;
    private final int servedCount;
    private final double avgQueue;
    private final int maxQueue;
    private final double utilization;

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

    public String getName() {
        return name;
    }

    public int getStaffCount() {
        return staffCount;
    }

    public int getBusyCount() {
        return busyCount;
    }

    public int getQueueLength() {
        return queueLength;
    }

    public int getServedCount() {
        return servedCount;
    }

    public double getAvgQueue() {
        return avgQueue;
    }

    public int getMaxQueue() {
        return maxQueue;
    }

    public double getUtilization() {
        return utilization;
    }
}