package controller;

import javafx.application.Platform;
import simu.framework.IEngine;
import simu.model.MyEngine;
import simu.model.SimulationConfig;
import simu.model.SimulationSnapshot;
import simu.model.StationSnapshot;
import view.ISimulatorUI;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Coordinates communication between the JavaFX view and the background simulation engine,
 * maintaining run history and handling CSV export.
 */
public class Controller implements IControllerVtoM, IControllerMtoV {
	private IEngine engine;
	private final ISimulatorUI ui;
	private final List<SimulationSnapshot> runHistory = new ArrayList<>();

	/**
	 * Creates a controller bound to the given simulator UI.
	 *
	 * @param ui simulator user interface
	 */
	public Controller(ISimulatorUI ui) {
		this.ui = ui;
	}

	@Override
	public void startSimulation() {
		SimulationConfig config;
		try {
			config = ui.getConfig();
		} catch (IllegalArgumentException e) {
			ui.showError(e.getMessage());
			return;
		}

		if (engine != null) {
			engine.stopSimulation();
		}

		engine = new MyEngine(this, config);
		engine.setSimulationTime(config.getSimulationTime());
		engine.setDelay(config.getDelay());
		ui.getVisualisation().clearDisplay();
		ui.setSimulationRunning(true);
		ui.setPausedState(false);
		ui.updateDelayDisplay(config.getDelay());
		((Thread) engine).start();
	}

	@Override
	public void stopSimulation() {
		if (engine != null) {
			engine.stopSimulation();
		}
	}

	@Override
	public void togglePause() {
		if (engine == null) {
			return;
		}
		boolean nextState = !engine.isPaused();
		engine.setPaused(nextState);
		ui.setPausedState(nextState);
	}

	@Override
	public void decreaseSpeed() {
		if (engine == null) {
			return;
		}
		long current = engine.getDelay();
		long updated = Math.min(1000, Math.max(current + 5, (long) (current * 1.25)));
		engine.setDelay(updated);
		ui.updateDelayDisplay(updated);
	}

	@Override
	public void increaseSpeed() {
		if (engine == null) {
			return;
		}
		long current = engine.getDelay();
		long updated = Math.max(1, (long) (current * 0.75));
		engine.setDelay(updated);
		ui.updateDelayDisplay(updated);
	}

	@Override
	public void updateSnapshot(SimulationSnapshot snapshot) {
		Platform.runLater(() -> ui.updateLiveView(snapshot));
	}

	@Override
	public void showResults(SimulationSnapshot snapshot) {
		synchronized (runHistory) {
			runHistory.add(snapshot);
		}
		Platform.runLater(() -> {
			ui.updateLiveView(snapshot);
			ui.showFinalResults(snapshot);
			ui.setSimulationRunning(false);
			ui.setPausedState(false);
		});
	}

	@Override
	public void exportResults(File file) {
		List<SimulationSnapshot> copy;
		synchronized (runHistory) {
			copy = new ArrayList<>(runHistory);
		}
		if (copy.isEmpty()) {
			ui.showError("Run at least one simulation before exporting results.");
			return;
		}

		try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
			out.println("Run,Scenario,EndTime_min,Arrived,Completed,LabVisits,AvgWait_min,AvgTotal_min,RegUtil_%,TriageUtil_%,LabUtil_%,DoctorUtil_%,DoctorMaxQueue");
			for (int i = 0; i < copy.size(); i++) {
				SimulationSnapshot s = copy.get(i);
				StationSnapshot[] st = s.getStations();
				out.printf(
						Locale.US,
						"%d,\"%s\",%.2f,%d,%d,%d,%.2f,%.2f,%.1f,%.1f,%.1f,%.1f,%d%n",
						i + 1,
						s.getScenarioName().replace("\"", ""),
						s.getCurrentTime(),
						s.getArrived(),
						s.getCompleted(),
						s.getLabVisits(),
						s.getAvgWait(),
						s.getAvgTotal(),
						st[0].getUtilization(),
						st[1].getUtilization(),
						st[2].getUtilization(),
						st[3].getUtilization(),
						st[3].getMaxQueue()
				);
			}
			ui.showInfo("Saved " + copy.size() + " run(s) to " + file.getName());
		} catch (IOException e) {
			ui.showError("Could not write file: " + e.getMessage());
		}
	}
}