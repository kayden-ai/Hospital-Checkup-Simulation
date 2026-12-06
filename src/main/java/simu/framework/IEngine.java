package simu.framework;

public interface IEngine {
	void setSimulationTime(double time);
	void setDelay(long time);
	long getDelay();
	void stopSimulation();
	void setPaused(boolean paused);
	boolean isPaused();
}