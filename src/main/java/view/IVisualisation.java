package view;

import simu.model.SimulationSnapshot;

/**
 * Interface for the 2D simulation visualization canvas.
 */
public interface IVisualisation {
	/** Clears the canvas and resets animation state before a new run. */
	void clearDisplay();

	/**
	 * Renders the latest simulation state and triggers patient transition animations.
	 *
	 * @param snapshot latest simulation metrics and department states
	 */
	void render(SimulationSnapshot snapshot);
}