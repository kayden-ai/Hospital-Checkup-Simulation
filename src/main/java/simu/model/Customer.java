package simu.model;

import simu.framework.Clock;
import simu.framework.Trace;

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

	public Customer() {
		this.id = nextId++;
		this.arrivalTime = Clock.getInstance().getTime();
		arrivedCount++;
		Trace.out(Trace.Level.INFO, "Patient #" + id + " arrived at " + arrivalTime);
	}

	public static void reset() {
		nextId = 1;
		arrivedCount = 0;
		completedCount = 0;
		labVisitCount = 0;
		sumWaitingTime = 0;
		sumTotalTime = 0;
	}

	public int getId() {
		return id;
	}

	public double getArrivalTime() {
		return arrivalTime;
	}

	public double getRemovalTime() {
		return removalTime;
	}

	public double getQueueEnterTime() {
		return queueEnterTime;
	}

	public void setQueueEnterTime(double queueEnterTime) {
		this.queueEnterTime = queueEnterTime;
	}

	public void addWaitingTime(double waitTime) {
		this.totalWaitingTime += waitTime;
	}

	public double getTotalWaitingTime() {
		return totalWaitingTime;
	}

	public boolean hasUsedLab() {
		return usedLab;
	}

	public void markLabVisit() {
		if (!usedLab) {
			usedLab = true;
			labVisitCount++;
		}
	}

	public void complete() {
		this.removalTime = Clock.getInstance().getTime();
		completedCount++;
		sumWaitingTime += totalWaitingTime;
		sumTotalTime += (removalTime - arrivalTime);
		Trace.out(Trace.Level.INFO, "Patient #" + id + " finished at " + removalTime);
	}

	public static int getArrivedCount() {
		return arrivedCount;
	}

	public static int getCompletedCount() {
		return completedCount;
	}

	public static int getLabVisitCount() {
		return labVisitCount;
	}

	public static double getAverageWaitingTime() {
		return completedCount > 0 ? sumWaitingTime / completedCount : 0;
	}

	public static double getAverageTotalTime() {
		return completedCount > 0 ? sumTotalTime / completedCount : 0;
	}
}