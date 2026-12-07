package controller;

import simu.model.SimulationSnapshot;

public interface IControllerMtoV {
	void updateSnapshot(SimulationSnapshot snapshot);
	void showResults(SimulationSnapshot snapshot);
}