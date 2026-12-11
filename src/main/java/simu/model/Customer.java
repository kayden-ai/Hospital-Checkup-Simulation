package simu.model;

import simu.framework.Clock;
import simu.framework.Trace;

/**
 * Represents a patient moving through the hospital checkup simulation and tracks
 * aggregate patient statistics across a simulation run.
 */
public class Customer {
	private static int nextId = 1;
	private static int arrivedCount = 0;
	private static int completedCount = 0;
	private static int labVisitCount = 0;
	private static double sumWaitingTime = 0;
	private static double sumTotalTime = 0;

	private final int id;
	private final double arrivalTime;
	private double removalTime;
	private double queueEnterTime;
	private double totalWaitingTime;
	private boolean usedLab;

	/**
	 * Creates a new patient with a sequential identifier and records the arrival time.
	 */
	public Customer() {
		this.id = nextId++;
		this.arrivalTime = Clock.getInstance().getTime();
		arrivedCount++;
		Trace.out(Trace.Level.INFO, "Patient #" + id + " arrived at " + arrivalTime);
	}

	/**
	 * Resets all static patient counters and timing accumulators before a new run.
	 */
	public static void reset() {
		nextId = 1;
		arrivedCount = 0;
		completedCount = 0;
		labVisitCount = 0;
		sumWaitingTime = 0;
		sumTotalTime = 0;
	}

	/**
	 * Returns this patient's unique sequential ID.
	 *
	 * @return patient identifier
	 */
	public int getId() {
		return id;
	}

	/**
	 * Returns the simulation timestamp when the patient arrived.
	 *
	 * @return arrival time in simulated minutes
	 */
	public double getArrivalTime() {
		return arrivalTime;
	}

	/**
	 * Returns the simulation timestamp when the patient was discharged.
	 *
	 * @return discharge time in simulated minutes
	 */
	public double getRemovalTime() {
		return removalTime;
	}

	/**
	 * Returns the timestamp when the patient entered their current waiting queue.
	 *
	 * @return queue entry timestamp
	 */
	public double getQueueEnterTime() {
		return queueEnterTime;
	}

	/**
	 * Records the timestamp when the patient enters a service point's waiting queue.
	 *
	 * @param queueEnterTime current simulation clock time
	 */
	public void setQueueEnterTime(double queueEnterTime) {
		this.queueEnterTime = queueEnterTime;
	}

	/**
	 * Adds waiting time spent in a department queue to this patient's total wait.
	 *
	 * @param waitTime waiting duration in simulated minutes
	 */
	public void addWaitingTime(double waitTime) {
		this.totalWaitingTime += waitTime;
	}

	/**
	 * Returns the total time this patient has waited across all queues.
	 *
	 * @return cumulative waiting time in simulated minutes
	 */
	public double getTotalWaitingTime() {
		return totalWaitingTime;
	}

	/**
	 * Indicates whether this patient was routed through the Laboratory.
	 *
	 * @return {@code true} if the patient visited the Laboratory
	 */
	public boolean hasUsedLab() {
		return usedLab;
	}

	/**
	 * Marks this patient as taking Route B through the Laboratory and updates the lab visit counter.
	 */
	public void markLabVisit() {
		if (!usedLab) {
			usedLab = true;
			labVisitCount++;
		}
	}

	/**
	 * Marks this patient as discharged at the current clock time and updates global averages.
	 */
	public void complete() {
		this.removalTime = Clock.getInstance().getTime();
		completedCount++;
		sumWaitingTime += totalWaitingTime;
		sumTotalTime += (removalTime - arrivalTime);
		Trace.out(Trace.Level.INFO, "Patient #" + id + " finished at " + removalTime);
	}

	/**
	 * Returns the total number of patients who arrived during the current run.
	 *
	 * @return arrived patient count
	 */
	public static int getArrivedCount() {
		return arrivedCount;
	}

	/**
	 * Returns the total number of patients discharged during the current run.
	 *
	 * @return completed patient count
	 */
	public static int getCompletedCount() {
		return completedCount;
	}

	/**
	 * Returns the number of patients routed through the Laboratory.
	 *
	 * @return laboratory visit count
	 */
	public static int getLabVisitCount() {
		return labVisitCount;
	}

	/**
	 * Calculates the mean total waiting time across all completed patients.
	 *
	 * @return average waiting time in simulated minutes, or {@code 0} if none completed
	 */
	public static double getAverageWaitingTime() {
		return completedCount > 0 ? sumWaitingTime / completedCount : 0;
	}

	/**
	 * Calculates the mean total system stay time across all completed patients.
	 *
	 * @return average total stay duration in simulated minutes, or {@code 0} if none completed
	 */
	public static double getAverageTotalTime() {
		return completedCount > 0 ? sumTotalTime / completedCount : 0;
	}
}