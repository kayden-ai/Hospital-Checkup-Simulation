package simu.framework;

import controller.IControllerMtoV;
import simu.model.ServicePoint;

public abstract class Engine extends Thread implements IEngine {
	private double simulationTime = 0;
	private volatile long delay = 0;
	private volatile boolean running = true;
	private volatile boolean paused = false;
	private Clock clock;

	protected EventList eventList;
	protected ServicePoint[] servicePoints;
	protected IControllerMtoV controller;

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

	protected abstract void initialization();
	protected abstract void runEvent(Event t);
	protected abstract void results();
}