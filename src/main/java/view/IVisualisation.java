package view;

import simu.model.SimulationSnapshot;

public interface IVisualisation {
	void clearDisplay();
	void render(SimulationSnapshot snapshot);
}