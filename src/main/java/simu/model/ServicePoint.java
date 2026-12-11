package simu.model;

import eduni.distributions.ContinuousGenerator;
import simu.framework.Clock;
import simu.framework.Event;
import simu.framework.EventList;

import java.util.LinkedList;
import java.util.PriorityQueue;

/**
 * Models a multi-staff hospital department with a shared FIFO waiting queue,
 * parallel active service tracking, and time-weighted queue and utilization statistics.
 */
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

	/**
	 * Constructs a hospital service point.
	 *
	 * @param name department display name
	 * @param generator probability distribution for service duration
	 * @param eventList shared simulation event list
	 * @param eventType departure event type scheduled when service completes
	 * @param staffCount number of parallel staff members (minimum 1)
	 */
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

	/**
	 * Adds a patient to the end of this department's FIFO waiting queue.
	 *
	 * @param customer patient entering the queue
	 */
	public void addQueue(Customer customer) {
		double now = Clock.getInstance().getTime();
		updateQueueStats(now);
		customer.setQueueEnterTime(now);
		waitingQueue.add(customer);
		if (waitingQueue.size() > maxQueueLength) {
			maxQueueLength = waitingQueue.size();
		}
	}

	/**
	 * Removes and returns the patient whose active service finished earliest.
	 *
	 * @return completed patient, or {@code null} if no patient is currently in service
	 */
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

	/**
	 * Assigns waiting patients to all currently free staff members and schedules
	 * their departure events.
	 */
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

	/**
	 * Checks whether all staff members at this department are currently busy.
	 *
	 * @return {@code true} if no staff member is free
	 */
	public boolean isReserved() {
		return inService.size() >= staffCount;
	}

	/**
	 * Checks whether at least one patient is waiting in the queue.
	 *
	 * @return {@code true} if the waiting queue is non-empty
	 */
	public boolean isOnQueue() {
		return !waitingQueue.isEmpty();
	}

	/**
	 * Returns the department name.
	 *
	 * @return service point name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Returns the total number of staff assigned to this department.
	 *
	 * @return staff count
	 */
	public int getStaffCount() {
		return staffCount;
	}

	/**
	 * Returns the number of staff members currently serving patients.
	 *
	 * @return busy staff count
	 */
	public int getBusyCount() {
		return inService.size();
	}

	/**
	 * Returns the current number of patients waiting in the queue.
	 *
	 * @return current queue length
	 */
	public int getQueueLength() {
		return waitingQueue.size();
	}

	/**
	 * Returns the total number of patients who have completed service at this department.
	 *
	 * @return served patient count
	 */
	public int getServedCount() {
		return servedCount;
	}

	/**
	 * Returns the peak waiting queue length recorded during the run.
	 *
	 * @return maximum queue length
	 */
	public int getMaxQueueLength() {
		return maxQueueLength;
	}

	/**
	 * Computes the time-weighted average waiting queue length up to {@code totalTime}.
	 *
	 * @param totalTime current or final simulation time
	 * @return average queue length
	 */
	public double getAverageQueueLength(double totalTime) {
		updateQueueStats(totalTime);
		return totalTime > 0 ? queueArea / totalTime : 0;
	}

	/**
	 * Computes staff utilization as a percentage up to {@code totalTime}.
	 *
	 * @param totalTime current or final simulation time
	 * @return utilization percentage in the range 0 to 100
	 */
	public double getUtilization(double totalTime) {
		updateBusyStats(totalTime);
		return totalTime > 0 ? (busyArea / (staffCount * totalTime)) * 100.0 : 0;
	}
}