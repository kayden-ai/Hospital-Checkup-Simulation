package simu.model;

import eduni.distributions.ContinuousGenerator;
import simu.framework.Clock;
import simu.framework.Event;
import simu.framework.EventList;

import java.util.LinkedList;
import java.util.PriorityQueue;

public class ServicePoint {
	private static class ActiveService implements Comparable<ActiveService> {
		final Customer customer;
		final double endTime;

		ActiveService(Customer customer, double endTime) {
			this.customer = customer;
			this.endTime = endTime;
		}

		@Override
		public int compareTo(ActiveService other) {
			return Double.compare(this.endTime, other.endTime);
		}
	}

	private final String name;
	private final LinkedList<Customer> waitingQueue = new LinkedList<>();
	private final PriorityQueue<ActiveService> inService = new PriorityQueue<>();
	private final ContinuousGenerator generator;
	private final EventList eventList;
	private final EventType eventTypeScheduled;
	private final int staffCount;

	private int servedCount = 0;
	private int maxQueueLength = 0;
	private double queueArea = 0;
	private double lastQueueUpdate = 0;
	private double busyArea = 0;
	private double lastBusyUpdate = 0;

	public ServicePoint(String name, ContinuousGenerator generator, EventList eventList, EventType eventType, int staffCount) {
		this.name = name;
		this.generator = generator;
		this.eventList = eventList;
		this.eventTypeScheduled = eventType;
		this.staffCount = Math.max(1, staffCount);
	}

	private void updateQueueStats(double now) {
		if (now > lastQueueUpdate) {
			queueArea += waitingQueue.size() * (now - lastQueueUpdate);
			lastQueueUpdate = now;
		}
	}

	private void updateBusyStats(double now) {
		if (now > lastBusyUpdate) {
			busyArea += inService.size() * (now - lastBusyUpdate);
			lastBusyUpdate = now;
		}
	}

	public void addQueue(Customer customer) {
		double now = Clock.getInstance().getTime();
		updateQueueStats(now);
		customer.setQueueEnterTime(now);
		waitingQueue.add(customer);
		if (waitingQueue.size() > maxQueueLength) {
			maxQueueLength = waitingQueue.size();
		}
	}

	public Customer removeQueue() {
		double now = Clock.getInstance().getTime();
		updateBusyStats(now);
		ActiveService finished = inService.poll();
		if (finished == null) {
			return null;
		}
		servedCount++;
		return finished.customer;
	}

	public void beginService() {
		double now = Clock.getInstance().getTime();
		while (inService.size() < staffCount && !waitingQueue.isEmpty()) {
			updateQueueStats(now);
			updateBusyStats(now);
			Customer customer = waitingQueue.poll();
			customer.addWaitingTime(now - customer.getQueueEnterTime());
			double serviceTime = Math.max(0.1, generator.sample());
			double endTime = now + serviceTime;
			inService.add(new ActiveService(customer, endTime));
			eventList.add(new Event(eventTypeScheduled, endTime));
		}
	}

	public boolean isReserved() {
		return inService.size() >= staffCount;
	}

	public boolean isOnQueue() {
		return !waitingQueue.isEmpty();
	}

	public String getName() {
		return name;
	}

	public int getStaffCount() {
		return staffCount;
	}

	public int getBusyCount() {
		return inService.size();
	}

	public int getQueueLength() {
		return waitingQueue.size();
	}

	public int getServedCount() {
		return servedCount;
	}

	public int getMaxQueueLength() {
		return maxQueueLength;
	}

	public double getAverageQueueLength(double totalTime) {
		updateQueueStats(totalTime);
		return totalTime > 0 ? queueArea / totalTime : 0;
	}

	public double getUtilization(double totalTime) {
		updateBusyStats(totalTime);
		return totalTime > 0 ? (busyArea / (staffCount * totalTime)) * 100.0 : 0;
	}
}