package view;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import simu.model.SimulationSnapshot;
import simu.model.StationSnapshot;

public class Visualisation extends Canvas implements IVisualisation {
	private final GraphicsContext gc;

	public Visualisation(int w, int h) {
		super(w, h);
		this.gc = getGraphicsContext2D();
		clearDisplay();
	}

	@Override
	public void clearDisplay() {
		double w = getWidth();
		double h = getHeight();
		gc.setFill(Color.web("#F8FAFC"));
		gc.fillRect(0, 0, w, h);
		gc.setStroke(Color.web("#CBD5E1"));
		gc.setLineWidth(1.5);
		gc.strokeRect(1, 1, w - 2, h - 2);

		gc.setFill(Color.web("#334155"));
		gc.setFont(Font.font("System", FontWeight.BOLD, 16));
		gc.fillText("Hospital Checkup Flow — Click Start to run simulation", 160, h / 2);
	}

	@Override
	public void render(SimulationSnapshot snapshot) {
		double w = getWidth();
		double h = getHeight();

		gc.setFill(Color.web("#F8FAFC"));
		gc.fillRect(0, 0, w, h);
		gc.setStroke(Color.web("#CBD5E1"));
		gc.setLineWidth(1.5);
		gc.strokeRect(1, 1, w - 2, h - 2);

		drawHeader(snapshot, w);
		drawConnections(snapshot.getActiveStage());

		StationSnapshot[] st = snapshot.getStations();
		drawStation(st[0], 30, 128, 152, 118, snapshot.getActiveStage() == 0);
		drawStation(st[1], 212, 128, 152, 118, snapshot.getActiveStage() == 1);
		drawStation(st[2], 418, 64, 156, 114, snapshot.getActiveStage() == 2);
		drawStation(st[3], 418, 212, 156, 118, snapshot.getActiveStage() == 3);
		drawExitCard(snapshot.getCompleted(), 612, 238, 102, 66, snapshot.getActiveStage() == 4);
		drawLegend(h);
	}

	private void drawHeader(SimulationSnapshot s, double w) {
		gc.setFill(Color.web("#0F172A"));
		gc.fillRect(0, 0, w, 44);

		gc.setFill(Color.WHITE);
		gc.setFont(Font.font("System", FontWeight.BOLD, 13));
		gc.fillText(s.getScenarioName(), 16, 20);

		gc.setFill(Color.web("#94A3B8"));
		gc.setFont(Font.font("System", FontWeight.NORMAL, 11));
		gc.fillText(s.getLastEvent(), 16, 36);

		double progress = s.getSimulationTime() > 0
				? Math.min(1.0, s.getCurrentTime() / s.getSimulationTime())
				: 0;
		double barX = w - 220;
		double barY = 15;
		double barW = 200;
		double barH = 14;

		gc.setFill(Color.web("#334155"));
		gc.fillRoundRect(barX, barY, barW, barH, 7, 7);
		gc.setFill(Color.web("#38BDF8"));
		gc.fillRoundRect(barX, barY, barW * progress, barH, 7, 7);

		gc.setFill(Color.WHITE);
		gc.setFont(Font.font("System", FontWeight.BOLD, 10));
		String clockText = String.format("%.1f / %.0f min", s.getCurrentTime(), s.getSimulationTime());
		gc.fillText(clockText, barX + 54, barY + 11);
	}

	private void drawConnections(int activeStage) {
		drawArrow(182, 187, 212, 187, activeStage == 1);
		drawArrow(364, 165, 418, 120, activeStage == 2);
		drawArrow(364, 212, 418, 262, activeStage == 3);
		drawArrow(496, 178, 496, 212, activeStage == 3);
		drawArrow(574, 271, 612, 271, activeStage == 4);

		gc.setFill(Color.web("#475569"));
		gc.setFont(Font.font("System", FontWeight.BOLD, 10));
		gc.fillText("Route B", 368, 128);
		gc.fillText("Route A", 368, 254);
	}

	private void drawArrow(double x1, double y1, double x2, double y2, boolean active) {
		gc.setStroke(active ? Color.web("#0284C7") : Color.web("#94A3B8"));
		gc.setLineWidth(active ? 2.6 : 1.8);
		gc.strokeLine(x1, y1, x2, y2);

		double angle = Math.atan2(y2 - y1, x2 - x1);
		double len = 7;
		double ax1 = x2 - len * Math.cos(angle - Math.PI / 6);
		double ay1 = y2 - len * Math.sin(angle - Math.PI / 6);
		double ax2 = x2 - len * Math.cos(angle + Math.PI / 6);
		double ay2 = y2 - len * Math.sin(angle + Math.PI / 6);

		gc.setFill(active ? Color.web("#0284C7") : Color.web("#94A3B8"));
		gc.fillPolygon(new double[]{x2, ax1, ax2}, new double[]{y2, ay1, ay2}, 3);
	}

	private void drawStation(StationSnapshot st, double x, double y, double w, double h, boolean active) {
		Color accent = pickAccent(st.getUtilization(), st.getQueueLength());

		gc.setFill(Color.WHITE);
		gc.fillRoundRect(x, y, w, h, 10, 10);

		gc.setStroke(active ? Color.web("#0284C7") : accent);
		gc.setLineWidth(active ? 2.5 : 1.6);
		gc.strokeRoundRect(x, y, w, h, 10, 10);

		gc.setFill(accent);
		gc.fillRoundRect(x, y, w, 24, 10, 10);
		gc.fillRect(x, y + 14, w, 10);

		gc.setFill(Color.WHITE);
		gc.setFont(Font.font("System", FontWeight.BOLD, 12));
		gc.fillText(st.getName(), x + 8, y + 16);
		gc.setFont(Font.font("System", FontWeight.BOLD, 11));
		gc.fillText(String.format("%.0f%%", st.getUtilization()), x + w - 36, y + 16);

		gc.setFill(Color.web("#334155"));
		gc.setFont(Font.font("System", FontWeight.NORMAL, 11));
		gc.fillText("Staff " + st.getBusyCount() + "/" + st.getStaffCount(), x + 8, y + 40);

		int maxIcons = Math.min(st.getStaffCount(), 6);
		for (int i = 0; i < maxIcons; i++) {
			double cx = x + 76 + i * 12;
			double cy = y + 36;
			if (i < st.getBusyCount()) {
				gc.setFill(Color.web("#EA580C"));
				gc.fillOval(cx - 4, cy - 4, 8, 8);
			} else {
				gc.setFill(Color.web("#E2E8F0"));
				gc.fillOval(cx - 4, cy - 4, 8, 8);
				gc.setStroke(Color.web("#64748B"));
				gc.setLineWidth(1);
				gc.strokeOval(cx - 4, cy - 4, 8, 8);
			}
		}

		gc.setFill(Color.web("#334155"));
		gc.setFont(Font.font("System", FontWeight.NORMAL, 11));
		gc.fillText("Queue: " + st.getQueueLength() + "  (Max " + st.getMaxQueue() + ")", x + 8, y + 58);

		int visibleDots = Math.min(st.getQueueLength(), 16);
		for (int i = 0; i < visibleDots; i++) {
			int col = i % 8;
			int row = i / 8;
			double dx = x + 12 + col * 14;
			double dy = y + 72 + row * 14;
			gc.setFill(Color.web("#0284C7"));
			gc.fillOval(dx - 4, dy - 4, 8, 8);
		}
		if (st.getQueueLength() > 16) {
			gc.setFill(Color.web("#0369A1"));
			gc.setFont(Font.font("System", FontWeight.BOLD, 10));
			gc.fillText("+" + (st.getQueueLength() - 16), x + w - 26, y + 90);
		}

		gc.setFill(Color.web("#64748B"));
		gc.setFont(Font.font("System", FontWeight.NORMAL, 10));
		gc.fillText("Served: " + st.getServedCount(), x + 8, y + h - 8);
	}

	private void drawExitCard(int completed, double x, double y, double w, double h, boolean active) {
		gc.setFill(Color.web("#ECFDF5"));
		gc.fillRoundRect(x, y, w, h, 10, 10);
		gc.setStroke(active ? Color.web("#059669") : Color.web("#10B981"));
		gc.setLineWidth(active ? 2.5 : 1.6);
		gc.strokeRoundRect(x, y, w, h, 10, 10);

		gc.setFill(Color.web("#065F46"));
		gc.setFont(Font.font("System", FontWeight.BOLD, 12));
		gc.fillText("Discharged", x + 16, y + 24);
		gc.setFont(Font.font("System", FontWeight.BOLD, 20));
		gc.fillText(String.valueOf(completed), x + 36, y + 50);
	}

	private void drawLegend(double h) {
		double y = h - 18;
		gc.setFont(Font.font("System", FontWeight.NORMAL, 11));

		gc.setFill(Color.web("#EA580C"));
		gc.fillOval(20, y - 8, 8, 8);
		gc.setFill(Color.web("#334155"));
		gc.fillText("Busy Staff", 34, y);

		gc.setFill(Color.web("#E2E8F0"));
		gc.fillOval(110, y - 8, 8, 8);
		gc.setStroke(Color.web("#64748B"));
		gc.setLineWidth(1);
		gc.strokeOval(110, y - 8, 8, 8);
		gc.setFill(Color.web("#334155"));
		gc.fillText("Free Staff", 124, y);

		gc.setFill(Color.web("#0284C7"));
		gc.fillOval(198, y - 8, 8, 8);
		gc.setFill(Color.web("#334155"));
		gc.fillText("Waiting Patient", 212, y);

		gc.setFill(Color.web("#0D9488"));
		gc.fillRect(325, y - 8, 10, 8);
		gc.setFill(Color.web("#334155"));
		gc.fillText("Normal Load", 340, y);

		gc.setFill(Color.web("#D97706"));
		gc.fillRect(435, y - 8, 10, 8);
		gc.setFill(Color.web("#334155"));
		gc.fillText("High Load", 450, y);

		gc.setFill(Color.web("#DC2626"));
		gc.fillRect(530, y - 8, 10, 8);
		gc.setFill(Color.web("#334155"));
		gc.fillText("Bottleneck", 545, y);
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