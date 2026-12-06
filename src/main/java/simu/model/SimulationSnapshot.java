package simu.model;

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

    public String getScenarioName() {
        return scenarioName;
    }

    public double getCurrentTime() {
        return currentTime;
    }

    public double getSimulationTime() {
        return simulationTime;
    }

    public int getArrived() {
        return arrived;
    }

    public int getCompleted() {
        return completed;
    }

    public int getLabVisits() {
        return labVisits;
    }

    public double getAvgWait() {
        return avgWait;
    }

    public double getAvgTotal() {
        return avgTotal;
    }

    public StationSnapshot[] getStations() {
        return stations;
    }

    public String getLastEvent() {
        return lastEvent;
    }

    public int getActiveStage() {
        return activeStage;
    }
}