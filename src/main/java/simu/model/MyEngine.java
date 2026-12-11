package simu.model;

import controller.IControllerMtoV;
import eduni.distributions.Negexp;
import eduni.distributions.Normal;
import simu.framework.ArrivalProcess;
import simu.framework.Clock;
import simu.framework.Engine;
import simu.framework.Event;

import java.util.Random;

/**
 * Concrete three-phase simulation engine implementing the four-station hospital
 * checkup workflow with Route A (direct to Doctor) and Route B (via Laboratory) branching.
 */
public class MyEngine extends Engine {
	private final SimulationConfig config;
	private final ArrivalProcess arrivalProcess;
	private final Random random = new Random();
	private String lastEvent = "Ready";
	private int activeStage = -1;

	/**
	 * Initializes all four hospital service points and the patient arrival process.
	 *
	 * @param controller model-to-view controller receiving live snapshots and final results
	 * @param config user-configured scenario parameters
	 */
	public MyEngine(IControllerMtoV controller, SimulationConfig config) {
		super(controller);
		this.config = config;

		servicePoints = new ServicePoint[4];
		servicePoints[0] = new ServicePoint(
				"Registration",
				new Normal(config.getRegMean(), Math.max(0.5, config.getRegMean() * 0.25)),
				eventList,
				EventType.DEP_REGISTRATION,
				config.getRegStaff()
		);
		servicePoints[1] = new ServicePoint(
				"Triage",
				new Normal(config.getTriageMean(), Math.max(0.5, config.getTriageMean() * 0.25)),
				eventList,
				EventType.DEP_TRIAGE,
				config.getNurseStaff()
		);
		servicePoints[2] = new ServicePoint(
				"Laboratory",
				new Normal(config.getLabMean(), Math.max(0.5, config.getLabMean() * 0.25)),
				eventList,
				EventType.DEP_LAB,
				config.getLabStaff()
		);
		servicePoints[3] = new ServicePoint(
				"Doctor",
				new Normal(config.getDoctorMean(), Math.max(0.5, config.getDoctorMean() * 0.25)),
				eventList,
				EventType.DEP_DOCTOR,
				config.getDoctorStaff()
		);

		arrivalProcess = new ArrivalProcess(
				new Negexp(Math.max(0.1, config.getArrivalMean())),
				eventList,
				EventType.ARRIVAL
		);
	}

	/**
	 * Resets the clock and patient counters, then schedules the first arrival event.
	 */
	@Override
	protected void initialization() {
		Clock.getInstance().setTime(0);
		Customer.reset();
		arrivalProcess.generateNext();
	}

	/**
	 * Executes a B-phase bound event and routes patients between hospital departments.
	 *
	 * @param t scheduled event to execute
	 */
	@Override
	protected void runEvent(Event t) {
		Customer patient;

		switch ((EventType) t.getType()) {
			case ARRIVAL:
				patient = new Customer();
				servicePoints[0].addQueue(patient);
				arrivalProcess.generateNext();
				lastEvent = "Patient #" + patient.getId() + " arrived at Registration";
				activeStage = 0;
				break;

			case DEP_REGISTRATION:
				patient = servicePoints[0].removeQueue();
				if (patient != null) {
					servicePoints[1].addQueue(patient);
					lastEvent = "Patient #" + patient.getId() + " moved to Triage";
					activeStage = 1;
				}
				break;

			case DEP_TRIAGE:
				patient = servicePoints[1].removeQueue();
				if (patient != null) {
					if (random.nextDouble() < config.getLabProbability()) {
						patient.markLabVisit();
						servicePoints[2].addQueue(patient);
						lastEvent = "Patient #" + patient.getId() + " routed to Laboratory (Route B)";
						activeStage = 2;
					} else {
						servicePoints[3].addQueue(patient);
						lastEvent = "Patient #" + patient.getId() + " routed to Doctor (Route A)";
						activeStage = 3;
					}
				}
				break;

			case DEP_LAB:
				patient = servicePoints[2].removeQueue();
				if (patient != null) {
					servicePoints[3].addQueue(patient);
					lastEvent = "Patient #" + patient.getId() + " moved from Lab to Doctor";
					activeStage = 3;
				}
				break;

			case DEP_DOCTOR:
				patient = servicePoints[3].removeQueue();
				if (patient != null) {
					patient.complete();
					lastEvent = "Patient #" + patient.getId() + " discharged";
					activeStage = 4;
				}
				break;
		}
	}

	/**
	 * Executes C-phase conditional events and sends an updated snapshot to the controller.
	 */
	@Override
	protected void tryCEvents() {
		super.tryCEvents();
		controller.updateSnapshot(createSnapshot());
	}

	private SimulationSnapshot createSnapshot() {
		double now = Clock.getInstance().getTime();
		StationSnapshot[] snapshots = new StationSnapshot[servicePoints.length];
		for (int i = 0; i < servicePoints.length; i++) {
			ServicePoint sp = servicePoints[i];
			snapshots[i] = new StationSnapshot(
					sp.getName(),
					sp.getStaffCount(),
					sp.getBusyCount(),
					sp.getQueueLength(),
					sp.getServedCount(),
					sp.getAverageQueueLength(now),
					sp.getMaxQueueLength(),
					sp.getUtilization(now)
			);
		}
		return new SimulationSnapshot(
				config.getScenarioName(),
				now,
				config.getSimulationTime(),
				Customer.getArrivedCount(),
				Customer.getCompletedCount(),
				Customer.getLabVisitCount(),
				Customer.getAverageWaitingTime(),
				Customer.getAverageTotalTime(),
				snapshots,
				lastEvent,
				activeStage
		);
	}

	/**
	 * Sends the final simulation snapshot to the controller after the run completes.
	 */
	@Override
	protected void results() {
		controller.showResults(createSnapshot());
	}
}