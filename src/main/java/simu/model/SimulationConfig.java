package simu.model;

public class SimulationConfig {
    private final String scenarioName;
    private final double simulationTime;
    private final long delay;
    private final double arrivalMean;
    private final double regMean;
    private final double triageMean;
    private final double labMean;
    private final double doctorMean;
    private final int regStaff;
    private final int nurseStaff;
    private final int labStaff;
    private final int doctorStaff;
    private final double labProbability;

    public SimulationConfig(
            String scenarioName,
            double simulationTime,
            long delay,
            double arrivalMean,
            double regMean,
            double triageMean,
            double labMean,
            double doctorMean,
            int regStaff,
            int nurseStaff,
            int labStaff,
            int doctorStaff,
            double labProbability
    ) {
        this.scenarioName = scenarioName;
        this.simulationTime = simulationTime;
        this.delay = delay;
        this.arrivalMean = arrivalMean;
        this.regMean = regMean;
        this.triageMean = triageMean;
        this.labMean = labMean;
        this.doctorMean = doctorMean;
        this.regStaff = regStaff;
        this.nurseStaff = nurseStaff;
        this.labStaff = labStaff;
        this.doctorStaff = doctorStaff;
        this.labProbability = labProbability;
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public double getSimulationTime() {
        return simulationTime;
    }

    public long getDelay() {
        return delay;
    }

    public double getArrivalMean() {
        return arrivalMean;
    }

    public double getRegMean() {
        return regMean;
    }

    public double getTriageMean() {
        return triageMean;
    }

    public double getLabMean() {
        return labMean;
    }

    public double getDoctorMean() {
        return doctorMean;
    }

    public int getRegStaff() {
        return regStaff;
    }

    public int getNurseStaff() {
        return nurseStaff;
    }

    public int getLabStaff() {
        return labStaff;
    }

    public int getDoctorStaff() {
        return doctorStaff;
    }

    public double getLabProbability() {
        return labProbability;
    }
}