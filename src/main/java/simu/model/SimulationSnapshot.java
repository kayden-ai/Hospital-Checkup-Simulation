package simu.model;

/**
 * Immutable snapshot of overall hospital metrics and all department states
 * safely passed from the simulation thread to the JavaFX UI thread.
 */
public class SimulationSnapshot {
    private final String scenarioName;
    private final double currentTime;
    private final double simulationTime;
    private final int arrived;
    private final int completed;
    private final int labVisits;
    private final double avgWait;
    private final double avgTotal;
    private final StationSnapshot[] stations;
    private final String lastEvent;
    private final int activeStage;

    /**
     * Creates a complete simulation state snapshot.
     *
     * @param scenarioName active scenario name
     * @param currentTime current simulation clock time in minutes
     * @param simulationTime target simulation duration in minutes
     * @param arrived total arrived patients
     * @param completed total discharged patients
     * @param labVisits total patients routed through the Laboratory
     * @param avgWait average waiting time across completed patients
     * @param avgTotal average total stay across completed patients
     * @param stations array of snapshots for all four departments
     * @param lastEvent description of the most recent event
     * @param activeStage index of the active stage (0–3 for departments, 4 for discharge)
     */
    public SimulationSnapshot(
            String scenarioName,
            double currentTime,
            double simulationTime,
            int arrived,
            int completed,
            int labVisits,
            double avgWait,
            double avgTotal,
            StationSnapshot[] stations,
            String lastEvent,
            int activeStage
    ) {
        this.scenarioName = scenarioName;
        this.currentTime = currentTime;
        this.simulationTime = simulationTime;
        this.arrived = arrived;
        this.completed = completed;
        this.labVisits = labVisits;
        this.avgWait = avgWait;
        this.avgTotal = avgTotal;
        this.stations = stations;
        this.lastEvent = lastEvent;
        this.activeStage = activeStage;
    }

    /** @return scenario name */
    public String getScenarioName() {
        return scenarioName;
    }

    /** @return current simulation clock time */
    public double getCurrentTime() {
        return currentTime;
    }

    /** @return target simulation duration */
    public double getSimulationTime() {
        return simulationTime;
    }

    /** @return total arrived patients */
    public int getArrived() {
        return arrived;
    }

    /** @return total discharged patients */
    public int getCompleted() {
        return completed;
    }

    /** @return total laboratory visits */
    public int getLabVisits() {
        return labVisits;
    }

    /** @return average patient waiting time in minutes */
    public double getAvgWait() {
        return avgWait;
    }

    /** @return average total patient stay time in minutes */
    public double getAvgTotal() {
        return avgTotal;
    }

    /** @return department metric snapshots */
    public StationSnapshot[] getStations() {
        return stations;
    }

    /** @return summary of the latest processed event */
    public String getLastEvent() {
        return lastEvent;
    }

    /** @return index of the active workflow stage */
    public int getActiveStage() {
        return activeStage;
    }
}