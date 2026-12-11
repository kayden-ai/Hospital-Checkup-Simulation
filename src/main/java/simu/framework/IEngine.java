package simu.framework;

/**
 * Control interface used by the Controller to configure and manage the simulation engine thread.
 */
public interface IEngine {
	/**
	 * Sets the target simulation duration in simulated minutes.
	 *
	 * @param time simulation stop time
	 */
	void setSimulationTime(double time);

	/**
	 * Sets the thread pause between simulation steps in milliseconds.
	 *
	 * @param time step delay in milliseconds
	 */
	void setDelay(long time);

	/**
	 * Returns the current step delay in milliseconds.
	 *
	 * @return step delay in milliseconds
	 */
	long getDelay();

	/**
	 * Signals the simulation loop to terminate cleanly.
	 */
	void stopSimulation();

	/**
	 * Pauses or resumes the simulation loop.
	 *
	 * @param paused {@code true} to pause, {@code false} to resume
	 */
	void setPaused(boolean paused);

	/**
	 * Indicates whether the simulation is currently paused.
	 *
	 * @return {@code true} if paused
	 */
	boolean isPaused();
}