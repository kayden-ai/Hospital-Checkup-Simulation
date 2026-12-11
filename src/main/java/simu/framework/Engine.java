package simu.framework;

import controller.IControllerMtoV;
import simu.model.ServicePoint;

/**
 * Abstract base class executing the three-phase discrete-event simulation loop
 * (Phase A time advance, Phase B bound events, Phase C conditional events) on a background thread.
 */
public abstract class Engine extends Thread implements IEngine {
	private double simulationTime = 0;
	private volatile long delay = 0;
	private volatile boolean running = true;
	private volatile boolean paused = false;
	private Clock clock;

	/** Shared priority queue of upcoming scheduled events. */
	protected EventList eventList;
	/** Array of service points managed by the concrete simulation model. */
	protected ServicePoint[] servicePoints;
	/** Controller notified of live progress and final results. */
	protected IControllerMtoV controller;

	/**
	 * Constructs the simulation engine with a controller reference.
	 *
	 * @param controller model-to-view controller
	 */
	public Engine(IControllerMtoV controller) {
		this.controller = controller;
		clock = Clock.getInstance();
		eventList = new EventList();
	}

	@Override
	public void setSimulationTime(double time) {
		simulationTime = time;
	}

	@Override
	public void setDelay(long time) {
		this.delay = Math.max(0, time);
	}

	@Override
	public long getDelay() {
		return delay;
	}

	@Override
	public void stopSimulation() {
		running = false;
		paused = false;
		interrupt();
	}

	@Override
	public void setPaused(boolean paused) {
		this.paused = paused;
	}

	@Override
	public boolean isPaused() {
		return paused;
	}

	/**
	 * Runs the three-phase simulation loop until the target simulation time is reached or stopped.
	 */
	@Override
	public void run() {
		initialization();

		while (running && simulate()) {
			waitWhilePaused();
			if (!running) {
				break;
			}
			delay();
			if (!running) {
				break;
			}
			clock.setTime(currentTime());
			runBEvents();
			tryCEvents();
		}

		results();
	}

	private void waitWhilePaused() {
		while (paused && running) {
			try {
				sleep(40);
			} catch (InterruptedException e) {
				if (!running) {
					return;
				}
			}
		}
	}

	private void runBEvents() {
		while (eventList.getNextTime() == clock.getTime()) {
			runEvent(eventList.remove());
		}
	}

	/**
	 * Executes C-phase conditional events by starting service on any station with free staff and waiting patients.
	 */
	protected void tryCEvents() {
		for (ServicePoint p : servicePoints) {
			if (!p.isReserved() && p.isOnQueue()) {
				p.beginService();
			}
		}
	}

	private double currentTime() {
		return eventList.getNextTime();
	}

	private boolean simulate() {
		Trace.out(Trace.Level.INFO, "Time is: " + clock.getTime());
		return clock.getTime() < simulationTime;
	}

	private void delay() {
		if (delay <= 0) {
			return;
		}
		Trace.out(Trace.Level.INFO, "Delay " + delay);
		try {
			sleep(delay);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	/** Initializes model state and schedules initial events before the loop starts. */
	protected abstract void initialization();

	/**
	 * Handles a single B-phase event removed from the event list.
	 *
	 * @param t event to execute
	 */
	protected abstract void runEvent(Event t);

	/** Reports final simulation results after the loop finishes. */
	protected abstract void results();
}