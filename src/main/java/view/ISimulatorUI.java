package view;

import simu.model.SimulationConfig;
import simu.model.SimulationSnapshot;

public interface ISimulatorUI {
	SimulationConfig getConfig();
	void updateLiveView(SimulationSnapshot snapshot);
	void showFinalResults(SimulationSnapshot snapshot);
	void setSimulationRunning(boolean running);
	void setPausedState(boolean paused);
	void updateDelayDisplay(long delay);
	void showError(String message);
	void showInfo(String message);
	IVisualisation getVisualisation();
}