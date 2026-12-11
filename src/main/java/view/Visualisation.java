package view;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import simu.model.SimulationSnapshot;
import simu.model.StationSnapshot;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Real-time 2D JavaFX canvas visualizing patient movement, staff occupancy,
 * waiting queues, bottleneck alerts, and department utilization bars.
 */

public class Visualisation extends Canvas implements IVisualisation {
	private static class MovingPatient {
		final double startX;
		final double startY;
		final double endX;
		final double endY;
		final Color color;
		double progress;

		MovingPatient(double startX, double startY, double endX, double endY, Color color) {
			this.startX = startX;
			this.startY = startY;
			this.endX = endX;
			this.endY = endY;
			this.color = color;
			this.progress = 0.0;
		}
	}

	private final GraphicsContext gc;
	private final List<MovingPatient> movingPatients = new ArrayList<>();
	private SimulationSnapshot latestSnapshot;

	private int prevArrived = 0;
	private int prevRegServed = 0;
	private int prevTriageServed = 0;
	private int prevLabVisits = 0;
	private int prevLabServed = 0;
	private int prevCompleted = 0;

	/**
	 * Creates the hospital visualization canvas and starts the 60 FPS animation timer.
	 *
	 * @param w canvas width in pixels
	 * @param h canvas height in pixels
	 */

	public Visualisation(int w, int h) {
		super(w, h);
		this.gc = getGraphicsContext2D();
		startAnimationLoop();
		clearDisplay();
	}

	private void startAnimationLoop() {
		AnimationTimer timer = new AnimationTimer() {
			@Override
			public void handle(long now) {
				updateTokens();
				redraw();
			}
		};
		timer.start();
	}

	private void updateTokens() {
		Iterator<MovingPatient> it = movingPatients.iterator();
		while (it.hasNext()) {
			MovingPatient token = it.next();
			token.progress += 0.045;
			if (token.progress >= 1.0) {
				it.remove();
			}
		}
	}

	@Override
	public void clearDisplay() {
		latestSnapshot = null;
		movingPatients.clear();
		prevArrived = 0;
		prevRegServed = 0;
		prevTriageServed = 0;
		prevLabVisits = 0;
		prevLabServed = 0;
		prevCompleted = 0;
		redraw();
	}

	@Override
	public void render(SimulationSnapshot snapshot) {
		spawnTransitions(snapshot);
		latestSnapshot = snapshot;
	}

	private void spawnTransitions(SimulationSnapshot s) {
		StationSnapshot[] st = s.getStations();
		int regServed = st[0].getServedCount();
		int triageServed = st[1].getServedCount();
		int labServed = st[2].getServedCount();

		if (movingPatients.size() < 36) {
			if (s.getArrived() > prevArrived) {
				movingPatients.add(new MovingPatient(10, 136, 36, 136, Color.web("#0284C7")));
			}
			if (regServed > prevRegServed) {
				movingPatients.add(new MovingPatient(182, 136, 214, 136, Color.web("#0284C7")));
			}
			if (triageServed > prevTriageServed) {
				if (s.getLabVisits() > prevLabVisits) {
					movingPatients.add(new MovingPatient(360, 120, 414, 102, Color.web("#D97706")));
				} else {
					movingPatients.add(new MovingPatient(360, 155, 414, 218, Color.web("#0284C7")));
				}
			}
			if (labServed > prevLabServed) {
				movingPatients.add(new MovingPatient(490, 152, 490, 174, Color.web("#D97706")));
			}
			if (s.getCompleted() > prevCompleted) {
				movingPatients.add(new MovingPatient(566, 228, 602, 228, Color.web("#059669")));
			}
		}

		prevArrived = s.getArrived();
		prevRegServed = regServed;
		prevTriageServed = triageServed;
		prevLabVisits = s.getLabVisits();
		prevLabServed = labServed;
		prevCompleted = s.getCompleted();
	}

	private void redraw() {
		double w = getWidth();
		double h = getHeight();

		gc.setFill(Color.web("#F8FAFC"));
		gc.fillRect(0, 0, w, h);
		gc.setStroke(Color.web("#CBD5E1"));
		gc.setLineWidth(1.5);
		gc.strokeRect(1, 1, w - 2, h - 2);

		if (latestSnapshot == null) {
			drawIdleScreen(w, h);
			return;
		}

		drawHeader(latestSnapshot, w);
		drawCorridors(latestSnapshot.getActiveStage());

		StationSnapshot[] st = latestSnapshot.getStations();
		drawStation(st[0], 36, 82, 146, 108, latestSnapshot.getActiveStage() == 0);
		drawStation(st[1], 214, 82, 146, 108, latestSnapshot.getActiveStage() == 1);
		drawStation(st[2], 414, 52, 152, 100, latestSnapshot.getActiveStage() == 2);
		drawStation(st[3], 414, 174, 152, 108, latestSnapshot.getActiveStage() == 3);
		drawExitCard(latestSnapshot.getCompleted(), 602, 192, 116, 72, latestSnapshot.getActiveStage() == 4);

		drawMovingPatients();
		drawUtilizationStrip(st, w);
		drawLegend(h);
	}

	private void drawIdleScreen(double w, double h) {
		double cx = w / 2;
		double cy = h / 2 - 24;

		gc.setFill(Color.web("#E0F2FE"));
		gc.fillOval(cx - 32, cy - 32, 64, 64);
		drawMedicalCross(cx - 12, cy - 12, 24, Color.web("#0284C7"));

		gc.setFill(Color.web("#0F172A"));
		gc.setFont(Font.font("System", FontWeight.BOLD, 16));
		gc.fillText("Outpatient Clinic Simulation Ready", cx - 132, cy + 54);

		gc.setFill(Color.web("#64748B"));
		gc.setFont(Font.font("System", FontWeight.NORMAL, 12));
		gc.fillText("Select a scenario preset on the left and press Start to animate patient flow", cx - 205, cy + 76);
	}

	private void drawHeader(SimulationSnapshot s, double w) {
		gc.setFill(Color.web("#0F172A"));
		gc.fillRect(0, 0, w, 42);

		drawMedicalCross(14, 11, 18, Color.web("#38BDF8"));

		gc.setFill(Color.WHITE);
		gc.setFont(Font.font("System", FontWeight.BOLD, 13));
		gc.fillText(s.getScenarioName(), 40, 19);

		gc.setFill(Color.web("#94A3B8"));
		gc.setFont(Font.font("System", FontWeight.NORMAL, 11));
		gc.fillText(s.getLastEvent(), 40, 35);

		double progress = s.getSimulationTime() > 0
				? Math.min(1.0, s.getCurrentTime() / s.getSimulationTime())
				: 0;
		double barX = w - 216;
		double barY = 14;
		double barW = 196;
		double barH = 14;

		gc.setFill(Color.web("#334155"));
		gc.fillRoundRect(barX, barY, barW, barH, 7, 7);
		gc.setFill(Color.web("#38BDF8"));
		gc.fillRoundRect(barX, barY, barW * progress, barH, 7, 7);

		gc.setFill(Color.WHITE);
		gc.setFont(Font.font("System", FontWeight.BOLD, 10));
		String clockText = String.format("%.1f / %.0f min", s.getCurrentTime(), s.getSimulationTime());
		gc.fillText(clockText, barX + 52, barY + 11);
	}

	private void drawCorridors(int activeStage) {
		drawHallwayLine(8, 136, 36, 136);
		drawHallwayLine(182, 136, 214, 136);
		drawHallwayLine(360, 120, 414, 102);
		drawHallwayLine(360, 155, 414, 218);
		drawHallwayLine(490, 152, 490, 174);
		drawHallwayLine(566, 228, 602, 228);

		drawArrow(8, 136, 36, 136, activeStage == 0);
		drawArrow(182, 136, 214, 136, activeStage == 1);
		drawArrow(360, 120, 414, 102, activeStage == 2);
		drawArrow(360, 155, 414, 218, activeStage == 3);
		drawArrow(490, 152, 490, 174, activeStage == 3);
		drawArrow(566, 228, 602, 228, activeStage == 4);

		gc.setFill(Color.web("#B45309"));
		gc.setFont(Font.font("System", FontWeight.BOLD, 10));
		gc.fillText("Route B", 364, 98);
		gc.setFill(Color.web("#0369A1"));
		gc.fillText("Route A", 362, 206);
	}

	private void drawHallwayLine(double x1, double y1, double x2, double y2) {
		gc.setStroke(Color.web("#E2E8F0"));
		gc.setLineWidth(10);
		gc.strokeLine(x1, y1, x2, y2);
	}

	private void drawArrow(double x1, double y1, double x2, double y2, boolean active) {
		gc.setStroke(active ? Color.web("#0284C7") : Color.web("#94A3B8"));
		gc.setLineWidth(active ? 2.4 : 1.6);
		gc.strokeLine(x1, y1, x2, y2);

		double angle = Math.atan2(y2 - y1, x2 - x1);
		double len = 6;
		double ax1 = x2 - len * Math.cos(angle - Math.PI / 6);
		double ay1 = y2 - len * Math.sin(angle - Math.PI / 6);
		double ax2 = x2 - len * Math.cos(angle + Math.PI / 6);
		double ay2 = y2 - len * Math.sin(angle + Math.PI / 6);

		gc.setFill(active ? Color.web("#0284C7") : Color.web("#94A3B8"));
		gc.fillPolygon(new double[]{x2, ax1, ax2}, new double[]{y2, ay1, ay2}, 3);
	}

	private void drawStation(StationSnapshot st, double x, double y, double w, double h, boolean active) {
		Color accent = pickAccent(st.getUtilization(), st.getQueueLength());

		gc.setFill(Color.web("#E2E8F0"));
		gc.fillRoundRect(x + 2, y + 3, w, h, 10, 10);

		gc.setFill(Color.WHITE);
		gc.fillRoundRect(x, y, w, h, 10, 10);

		gc.setStroke(active ? Color.web("#0284C7") : accent);
		gc.setLineWidth(active ? 2.4 : 1.5);
		gc.strokeRoundRect(x, y, w, h, 10, 10);

		gc.setFill(accent);
		gc.fillRoundRect(x, y, w, 22, 10, 10);
		gc.fillRect(x, y + 12, w, 10);

		gc.setFill(Color.WHITE);
		gc.setFont(Font.font("System", FontWeight.BOLD, 11));
		gc.fillText(st.getName(), x + 8, y + 15);
		gc.fillText(String.format("%.0f%%", st.getUtilization()), x + w - 34, y + 15);

		gc.setFill(Color.web("#334155"));
		gc.setFont(Font.font("System", FontWeight.NORMAL, 10));
		gc.fillText("Staff " + st.getBusyCount() + "/" + st.getStaffCount(), x + 8, y + 36);

		int maxIcons = Math.min(st.getStaffCount(), 6);
		for (int i = 0; i < maxIcons; i++) {
			double cx = x + 70 + i * 12;
			double cy = y + 33;
			boolean busy = i < st.getBusyCount();
			drawPersonIcon(cx, cy, busy ? Color.web("#EA580C") : Color.web("#94A3B8"), busy);
		}

		gc.setFill(Color.web("#334155"));
		gc.setFont(Font.font("System", FontWeight.NORMAL, 10));
		gc.fillText("Queue: " + st.getQueueLength() + " (Max " + st.getMaxQueue() + ")", x + 8, y + 52);

		int visiblePatients = Math.min(st.getQueueLength(), 14);
		for (int i = 0; i < visiblePatients; i++) {
			int col = i % 7;
			int row = i / 7;
			double px = x + 14 + col * 16;
			double py = y + 66 + row * 14;
			drawPersonIcon(px, py, Color.web("#0284C7"), true);
		}
		if (st.getQueueLength() > 14) {
			gc.setFill(Color.web("#0369A1"));
			gc.setFont(Font.font("System", FontWeight.BOLD, 10));
			gc.fillText("+" + (st.getQueueLength() - 14), x + w - 26, y + 82);
		}

		gc.setFill(Color.web("#64748B"));
		gc.setFont(Font.font("System", FontWeight.NORMAL, 10));
		gc.fillText("Served: " + st.getServedCount(), x + 8, y + h - 7);
	}

	private void drawExitCard(int completed, double x, double y, double w, double h, boolean active) {
		gc.setFill(Color.web("#D1FAE5"));
		gc.fillRoundRect(x + 2, y + 3, w, h, 10, 10);

		gc.setFill(Color.web("#ECFDF5"));
		gc.fillRoundRect(x, y, w, h, 10, 10);
		gc.setStroke(active ? Color.web("#059669") : Color.web("#10B981"));
		gc.setLineWidth(active ? 2.4 : 1.5);
		gc.strokeRoundRect(x, y, w, h, 10, 10);

		gc.setFill(Color.web("#065F46"));
		gc.setFont(Font.font("System", FontWeight.BOLD, 11));
		gc.fillText("Discharged", x + 24, y + 22);
		gc.setFont(Font.font("System", FontWeight.BOLD, 20));
		gc.fillText(String.valueOf(completed), x + 44, y + 50);
	}

	private void drawMovingPatients() {
		for (MovingPatient token : movingPatients) {
			double x = token.startX + (token.endX - token.startX) * token.progress;
			double y = token.startY + (token.endY - token.startY) * token.progress;

			gc.setFill(token.color.deriveColor(0, 1, 1, 0.25));
			gc.fillOval(x - 10, y - 10, 20, 20);

			gc.setFill(token.color);
			gc.fillOval(x - 7, y - 7, 14, 14);

			gc.setFill(Color.WHITE);
			gc.fillOval(x - 2.2, y - 4.2, 4.4, 4.4);
			gc.fillRoundRect(x - 3.6, y + 0.6, 7.2, 4.2, 3, 3);
		}
	}

	private void drawUtilizationStrip(StationSnapshot[] stations, double w) {
		double stripY = 294;
		double stripH = 60;
		gc.setFill(Color.WHITE);
		gc.fillRoundRect(16, stripY, w - 32, stripH, 8, 8);
		gc.setStroke(Color.web("#CBD5E1"));
		gc.setLineWidth(1);
		gc.strokeRoundRect(16, stripY, w - 32, stripH, 8, 8);

		double cardW = (w - 56) / 4.0;
		for (int i = 0; i < stations.length; i++) {
			StationSnapshot st = stations[i];
			double cx = 24 + i * (cardW + 4);
			double util = Math.min(100.0, st.getUtilization());
			Color barColor = pickAccent(util, st.getQueueLength());

			gc.setFill(Color.web("#1E293B"));
			gc.setFont(Font.font("System", FontWeight.BOLD, 10));
			gc.fillText(st.getName(), cx, stripY + 16);

			gc.setFill(Color.web("#64748B"));
			gc.fillText(String.format("%.1f%%", st.getUtilization()), cx + cardW - 42, stripY + 16);

			gc.setFill(Color.web("#E2E8F0"));
			gc.fillRoundRect(cx, stripY + 23, cardW - 10, 10, 5, 5);
			gc.setFill(barColor);
			gc.fillRoundRect(cx, stripY + 23, (cardW - 10) * (util / 100.0), 10, 5, 5);

			gc.setFill(Color.web("#64748B"));
			gc.setFont(Font.font("System", FontWeight.NORMAL, 9));
			gc.fillText("Avg Q: " + String.format("%.2f", st.getAvgQueue()) + "  |  Max Q: " + st.getMaxQueue(), cx, stripY + 48);
		}
	}

	private void drawPersonIcon(double cx, double cy, Color color, boolean filled) {
		if (filled) {
			gc.setFill(color);
			gc.fillOval(cx - 2.5, cy - 5, 5, 5);
			gc.fillRoundRect(cx - 4, cy + 0.5, 8, 4.5, 3, 3);
		} else {
			gc.setStroke(color);
			gc.setLineWidth(1.1);
			gc.strokeOval(cx - 2.5, cy - 5, 5, 5);
			gc.strokeRoundRect(cx - 4, cy + 0.5, 8, 4.5, 3, 3);
		}
	}

	private void drawMedicalCross(double x, double y, double size, Color color) {
		double arm = size / 3.0;
		gc.setFill(color);
		gc.fillRoundRect(x + arm, y, arm, size, 3, 3);
		gc.fillRoundRect(x, y + arm, size, arm, 3, 3);
	}

	private void drawLegend(double h) {
		double y = h - 12;
		gc.setFont(Font.font("System", FontWeight.NORMAL, 10));

		drawPersonIcon(24, y - 3, Color.web("#EA580C"), true);
		gc.setFill(Color.web("#334155"));
		gc.fillText("Busy Staff", 34, y);

		drawPersonIcon(102, y - 3, Color.web("#64748B"), false);
		gc.setFill(Color.web("#334155"));
		gc.fillText("Free Staff", 112, y);

		drawPersonIcon(178, y - 3, Color.web("#0284C7"), true);
		gc.setFill(Color.web("#334155"));
		gc.fillText("Waiting / Moving Patient", 188, y);

		gc.setFill(Color.web("#0D9488"));
		gc.fillRect(334, y - 8, 10, 8);
		gc.setFill(Color.web("#334155"));
		gc.fillText("Normal Load", 348, y);

		gc.setFill(Color.web("#D97706"));
		gc.fillRect(428, y - 8, 10, 8);
		gc.setFill(Color.web("#334155"));
		gc.fillText("High Load", 442, y);

		gc.setFill(Color.web("#DC2626"));
		gc.fillRect(508, y - 8, 10, 8);
		gc.setFill(Color.web("#334155"));
		gc.fillText("Bottleneck", 522, y);
	}

	private Color pickAccent(double utilization, int queueLength) {
		if (utilization >= 85 || queueLength >= 8) {
			return Color.web("#DC2626");
		}
		if (utilization >= 65 || queueLength >= 4) {
			return Color.web("#D97706");
		}
		return Color.web("#0D9488");
	}
}