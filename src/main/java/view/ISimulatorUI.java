package view;

import simu.model.SimulationConfig;
import simu.model.SimulationSnapshot;

/**
 * Interface defining operations the Controller can invoke on the simulator user interface.
 */
public interface ISimulatorUI {
	/**
	 * Reads and validates user parameters from the input controls.
	 *
	 * @return validated simulation configuration
	 */
	SimulationConfig getConfig();

	/**
	 * Refreshes KPI cards, department table, and 2D canvas with live metrics.
	 *
	 * @param snapshot current simulation state
	 */
	void updateLiveView(SimulationSnapshot snapshot);

	/**
	 * Adds a completed run's snapshot to the scenario comparison history table.
	 *
	 * @param snapshot final simulation state
	 */
	void showFinalResults(SimulationSnapshot snapshot);

	/**
	 * Updates button enabled states depending on whether a simulation is running.
	 *
	 * @param running {@code true} if a simulation is currently active
	 */
	void setSimulationRunning(boolean running);

	/**
	 * Updates the Pause/Resume button label.
	 *
	 * @param paused {@code true} if the simulation is paused
	 */
	void setPausedState(boolean paused);

	/**
	 * Updates the displayed step delay value in milliseconds.
	 *
	 * @param delay current step delay
	 */
	void updateDelayDisplay(long delay);

	/**
	 * Displays an error alert dialog to the user.
	 *
	 * @param message error description
	 */
	void showError(String message);

	/**
	 * Displays an informational alert dialog to the user.
	 *
	 * @param message informational text
	 */
	void showInfo(String message);

	/**
	 * Returns the live 2D visualization component.
	 *
	 * @return visualization display
	 */
	IVisualisation getVisualisation();
}