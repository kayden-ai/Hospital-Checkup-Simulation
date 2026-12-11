package controller;

import simu.model.SimulationSnapshot;

/**
 * Model-to-View controller interface forwarding live snapshots and final results to the UI.
 */
public interface IControllerMtoV {
	/**
	 * Pushes an updated live snapshot to the UI on the JavaFX thread.
	 *
	 * @param snapshot current simulation state
	 */
	void updateSnapshot(SimulationSnapshot snapshot);

	/**
	 * Records a finished run and updates the UI with final results.
	 *
	 * @param snapshot final simulation state
	 */
	void showResults(SimulationSnapshot snapshot);
}