package simu.model;

/**
 * Immutable configuration holding all user-defined parameters for a single hospital simulation run.
 */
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

    /**
     * Creates a validated configuration for a simulation run.
     *
     * @param scenarioName label identifying the scenario
     * @param simulationTime total simulated shift duration in minutes
     * @param delay thread delay between steps in milliseconds
     * @param arrivalMean mean inter-arrival interval in minutes
     * @param regMean mean Registration service time in minutes
     * @param triageMean mean Triage service time in minutes
     * @param labMean mean Laboratory service time in minutes
     * @param doctorMean mean Doctor consultation time in minutes
     * @param regStaff number of Registration staff
     * @param nurseStaff number of Triage nurses
     * @param labStaff number of Laboratory staff
     * @param doctorStaff number of Doctors
     * @param labProbability probability (0.0 to 1.0) that a patient is routed to the Laboratory
     */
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

    /** @return scenario display name */
    public String getScenarioName() {
        return scenarioName;
    }

    /** @return total simulated time in minutes */
    public double getSimulationTime() {
        return simulationTime;
    }

    /** @return step delay in milliseconds */
    public long getDelay() {
        return delay;
    }

    /** @return mean inter-arrival interval in minutes */
    public double getArrivalMean() {
        return arrivalMean;
    }

    /** @return mean Registration duration in minutes */
    public double getRegMean() {
        return regMean;
    }

    /** @return mean Triage duration in minutes */
    public double getTriageMean() {
        return triageMean;
    }

    /** @return mean Laboratory duration in minutes */
    public double getLabMean() {
        return labMean;
    }

    /** @return mean Doctor consultation duration in minutes */
    public double getDoctorMean() {
        return doctorMean;
    }

    /** @return number of Registration staff */
    public int getRegStaff() {
        return regStaff;
    }

    /** @return number of Triage nurses */
    public int getNurseStaff() {
        return nurseStaff;
    }

    /** @return number of Laboratory staff */
    public int getLabStaff() {
        return labStaff;
    }

    /** @return number of Doctors */
    public int getDoctorStaff() {
        return doctorStaff;
    }

    /** @return probability (0.0 to 1.0) of visiting the Laboratory */
    public double getLabProbability() {
        return labProbability;
    }
}