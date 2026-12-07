package controller;

import java.io.File;

public interface IControllerVtoM {
	void startSimulation();
	void stopSimulation();
	void togglePause();
	void increaseSpeed();
	void decreaseSpeed();
	void exportResults(File file);
}