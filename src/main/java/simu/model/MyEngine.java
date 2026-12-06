package simu.model;

import controller.IControllerMtoV;
import eduni.distributions.Negexp;
import eduni.distributions.Normal;
import simu.framework.ArrivalProcess;
import simu.framework.Clock;
import simu.framework.Engine;
import simu.framework.Event;

import java.util.Random;

public class MyEngine extends Engine {
	private final ArrivalProcess arrivalProcess;
	private final Random random = new Random();
	private final double labProbability;

	public MyEngine(IControllerMtoV controller) {
		this(controller, 8.0, 4.0, 6.0, 12.0, 15.0, 1, 1, 1, 2, 0.35);
	}

	public MyEngine(
			IControllerMtoV controller,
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
		super(controller);
		this.labProbability = Math.max(0.0, Math.min(1.0, labProbability));

		servicePoints = new ServicePoint[4];
		servicePoints[0] = new ServicePoint("Registration", new Normal(regMean, Math.max(0.5, regMean * 0.25)), eventList, EventType.DEP_REGISTRATION, regStaff);
		servicePoints[1] = new ServicePoint("Triage", new Normal(triageMean, Math.max(0.5, triageMean * 0.25)), eventList, EventType.DEP_TRIAGE, nurseStaff);
		servicePoints[2] = new ServicePoint("Laboratory", new Normal(labMean, Math.max(0.5, labMean * 0.25)), eventList, EventType.DEP_LAB, labStaff);
		servicePoints[3] = new ServicePoint("Doctor", new Normal(doctorMean, Math.max(0.5, doctorMean * 0.25)), eventList, EventType.DEP_DOCTOR, doctorStaff);

		arrivalProcess = new ArrivalProcess(new Negexp(Math.max(0.1, arrivalMean)), eventList, EventType.ARRIVAL);
	}

	@Override
	protected void initialization() {
		Clock.getInstance().setTime(0);
		Customer.reset();
		arrivalProcess.generateNext();
	}

	@Override
	protected void runEvent(Event t) {
		Customer patient;

		switch ((EventType) t.getType()) {
			case ARRIVAL:
				servicePoints[0].addQueue(new Customer());
				arrivalProcess.generateNext();
				controller.visualiseCustomer();
				break;

			case DEP_REGISTRATION:
				patient = servicePoints[0].removeQueue();
				if (patient != null) {
					servicePoints[1].addQueue(patient);
				}
				break;

			case DEP_TRIAGE:
				patient = servicePoints[1].removeQueue();
				if (patient != null) {
					if (random.nextDouble() < labProbability) {
						patient.markLabVisit();
						servicePoints[2].addQueue(patient);
					} else {
						servicePoints[3].addQueue(patient);
					}
				}
				break;

			case DEP_LAB:
				patient = servicePoints[2].removeQueue();
				if (patient != null) {
					servicePoints[3].addQueue(patient);
				}
				break;

			case DEP_DOCTOR:
				patient = servicePoints[3].removeQueue();
				if (patient != null) {
					patient.complete();
				}
				break;
		}
	}

	public String buildSummaryReport() {
		double endTime = Clock.getInstance().getTime();
		StringBuilder sb = new StringBuilder();
		sb.append(String.format("Simulation ended at: %.2f min%n", endTime));
		sb.append(String.format("Patients arrived: %d%n", Customer.getArrivedCount()));
		sb.append(String.format("Patients completed: %d%n", Customer.getCompletedCount()));
		sb.append(String.format("Laboratory visits: %d%n", Customer.getLabVisitCount()));
		sb.append(String.format("Average waiting time: %.2f min%n", Customer.getAverageWaitingTime()));
		sb.append(String.format("Average total time: %.2f min%n%n", Customer.getAverageTotalTime()));

		for (ServicePoint sp : servicePoints) {
			sb.append(String.format(
					"%-13s | Staff: %d | Served: %3d | Avg Queue: %5.2f | Max Queue: %2d | Util: %5.1f%%%n",
					sp.getName(),
					sp.getStaffCount(),
					sp.getServedCount(),
					sp.getAverageQueueLength(endTime),
					sp.getMaxQueueLength(),
					sp.getUtilization(endTime)
			));
		}
		return sb.toString();
	}

	@Override
	protected void results() {
		System.out.println(buildSummaryReport());
		controller.showEndTime(Clock.getInstance().getTime());
	}
}