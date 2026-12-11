package controller;

import java.io.File;

/**
 * View-to-Model controller interface exposing simulation controls and result export actions.
 */
public interface IControllerVtoM {
	/** Starts a new simulation run using the current UI configuration. */
	void startSimulation();

	/** Stops the active simulation run early. */
	void stopSimulation();

	/** Toggles between paused and running states. */
	void togglePause();

	/** Reduces the step delay to speed up simulation playback. */
	void increaseSpeed();

	/** Increases the step delay to slow down simulation playback. */
	void decreaseSpeed();

	/**
	 * Exports all recorded simulation runs to a CSV file.
	 *
	 * @param file destination CSV file
	 */
	void exportResults(File file);
}