package view;

import controller.Controller;
import controller.IControllerVtoM;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import simu.framework.Trace;
import simu.framework.Trace.Level;
import simu.model.SimulationConfig;
import simu.model.SimulationSnapshot;
import simu.model.StationSnapshot;

import java.io.File;

public class SimulatorGUI extends Application implements ISimulatorUI {
	private IControllerVtoM controller;
	private Stage primaryStage;

	private TextField scenarioField;
	private TextField simTimeField;
	private TextField delayField;
	private TextField arrivalMeanField;
	private TextField labProbField;

	private TextField regMeanField;
	private TextField triageMeanField;
	private TextField labMeanField;
	private TextField doctorMeanField;

	private TextField regStaffField;
	private TextField nurseStaffField;
	private TextField labStaffField;
	private TextField doctorStaffField;

	private Button startButton;
	private Button pauseButton;
	private Button stopButton;
	private Button fasterButton;
	private Button slowerButton;
	private Button exportButton;

	private Label arrivedValue;
	private Label completedValue;
	private Label labValue;
	private Label avgWaitValue;
	private Label avgTotalValue;
	private Label delayValue;

	private IVisualisation display;
	private final ObservableList<StationSnapshot> stationRows = FXCollections.observableArrayList();
	private final ObservableList<SimulationSnapshot> historyRows = FXCollections.observableArrayList();

	@Override
	public void init() {
		Trace.setTraceLevel(Level.WAR);
		controller = new Controller(this);
	}

	@Override
	public void start(Stage stage) {
		this.primaryStage = stage;
		stage.setTitle("Hospital Checkup System Simulator");
		stage.setOnCloseRequest(e -> {
			controller.stopSimulation();
			Platform.exit();
			System.exit(0);
		});

		BorderPane root = new BorderPane();
		root.setPadding(new Insets(12));
		root.setStyle("-fx-background-color: #F1F5F9;");

		root.setLeft(buildControlPanel());
		root.setCenter(buildCenterPanel());
		root.setBottom(buildBottomPanel());

		applyPreset("Normal Day", 480, 15, 8.0, 35, 4.0, 6.0, 12.0, 14.0, 1, 1, 1, 2);

		Scene scene = new Scene(root, 1140, 730);
		stage.setScene(scene);
		stage.show();
	}

	private VBox buildControlPanel() {
		VBox panel = new VBox(10);
		panel.setPadding(new Insets(12));
		panel.setPrefWidth(330);
		panel.setStyle("-fx-background-color: white; -fx-border-color: #CBD5E1; -fx-border-radius: 8; -fx-background-radius: 8;");

		Label heading = new Label("Simulation Parameters");
		heading.setFont(Font.font("System", FontWeight.BOLD, 15));

		Button normalPreset = new Button("Normal Day");
		Button busyPreset = new Button("Busy Day");
		Button extraStaffPreset = new Button("Extra Staff");

		normalPreset.setOnAction(e -> applyPreset("Normal Day", 480, 15, 8.0, 35, 4.0, 6.0, 12.0, 14.0, 1, 1, 1, 2));
		busyPreset.setOnAction(e -> applyPreset("Busy Day", 480, 15, 4.5, 40, 4.0, 6.0, 12.0, 14.0, 1, 1, 1, 2));
		extraStaffPreset.setOnAction(e -> applyPreset("Extra Staff", 480, 15, 4.5, 40, 4.0, 6.0, 12.0, 14.0, 2, 2, 2, 4));

		HBox presets = new HBox(6, normalPreset, busyPreset, extraStaffPreset);
		presets.setAlignment(Pos.CENTER_LEFT);

		scenarioField = new TextField();
		simTimeField = new TextField();
		delayField = new TextField();
		arrivalMeanField = new TextField();
		labProbField = new TextField();

		GridPane generalGrid = new GridPane();
		generalGrid.setHgap(8);
		generalGrid.setVgap(6);
		addRow(generalGrid, 0, "Scenario Name:", scenarioField);
		addRow(generalGrid, 1, "Sim Length (min):", simTimeField);
		addRow(generalGrid, 2, "Step Delay (ms):", delayField);
		addRow(generalGrid, 3, "Arrival Mean (min):", arrivalMeanField);
		addRow(generalGrid, 4, "Lab Chance (%):", labProbField);

		Label stationsHeading = new Label("Stations (Mean min / Staff)");
		stationsHeading.setFont(Font.font("System", FontWeight.BOLD, 13));

		regMeanField = compactField();
		triageMeanField = compactField();
		labMeanField = compactField();
		doctorMeanField = compactField();

		regStaffField = compactField();
		nurseStaffField = compactField();
		labStaffField = compactField();
		doctorStaffField = compactField();

		GridPane stationGrid = new GridPane();
		stationGrid.setHgap(8);
		stationGrid.setVgap(6);
		stationGrid.add(new Label("Department"), 0, 0);
		stationGrid.add(new Label("Time"), 1, 0);
		stationGrid.add(new Label("Staff"), 2, 0);

		addStationRow(stationGrid, 1, "Registration", regMeanField, regStaffField);
		addStationRow(stationGrid, 2, "Triage Nurse", triageMeanField, nurseStaffField);
		addStationRow(stationGrid, 3, "Laboratory", labMeanField, labStaffField);
		addStationRow(stationGrid, 4, "Doctor", doctorMeanField, doctorStaffField);

		startButton = new Button("Start");
		startButton.setStyle("-fx-background-color: #0284C7; -fx-text-fill: white; -fx-font-weight: bold;");
		startButton.setMaxWidth(Double.MAX_VALUE);
		startButton.setOnAction(e -> controller.startSimulation());

		pauseButton = new Button("Pause");
		pauseButton.setDisable(true);
		pauseButton.setMaxWidth(Double.MAX_VALUE);
		pauseButton.setOnAction(e -> controller.togglePause());

		stopButton = new Button("Stop");
		stopButton.setDisable(true);
		stopButton.setMaxWidth(Double.MAX_VALUE);
		stopButton.setOnAction(e -> controller.stopSimulation());

		HBox runRow = new HBox(6, startButton, pauseButton, stopButton);
		HBox.setHgrow(startButton, Priority.ALWAYS);
		HBox.setHgrow(pauseButton, Priority.ALWAYS);
		HBox.setHgrow(stopButton, Priority.ALWAYS);

		fasterButton = new Button("Speed Up");
		fasterButton.setDisable(true);
		fasterButton.setMaxWidth(Double.MAX_VALUE);
		fasterButton.setOnAction(e -> controller.increaseSpeed());

		slowerButton = new Button("Slow Down");
		slowerButton.setDisable(true);
		slowerButton.setMaxWidth(Double.MAX_VALUE);
		slowerButton.setOnAction(e -> controller.decreaseSpeed());

		HBox speedRow = new HBox(6, fasterButton, slowerButton);
		HBox.setHgrow(fasterButton, Priority.ALWAYS);
		HBox.setHgrow(slowerButton, Priority.ALWAYS);

		exportButton = new Button("Export Run History (CSV)");
		exportButton.setMaxWidth(Double.MAX_VALUE);
		exportButton.setOnAction(e -> handleExport());

		panel.getChildren().addAll(
				heading,
				presets,
				new Separator(),
				generalGrid,
				new Separator(),
				stationsHeading,
				stationGrid,
				new Separator(),
				runRow,
				speedRow,
				exportButton
		);
		return panel;
	}

	private VBox buildCenterPanel() {
		VBox center = new VBox(10);
		center.setPadding(new Insets(0, 0, 0, 12));

		arrivedValue = new Label("0");
		completedValue = new Label("0");
		labValue = new Label("0");
		avgWaitValue = new Label("0.0 min");
		avgTotalValue = new Label("0.0 min");
		delayValue = new Label("15 ms");

		HBox kpiBar = new HBox(8,
				createKpiCard("Arrived", arrivedValue),
				createKpiCard("Completed", completedValue),
				createKpiCard("Lab Visits", labValue),
				createKpiCard("Avg Wait", avgWaitValue),
				createKpiCard("Avg Total", avgTotalValue),
				createKpiCard("Delay", delayValue)
		);
		for (var node : kpiBar.getChildren()) {
			HBox.setHgrow(node, Priority.ALWAYS);
		}

		display = new Visualisation(740, 385);
		VBox canvasBox = new VBox((Canvas) display);
		canvasBox.setAlignment(Pos.CENTER);

		center.getChildren().addAll(kpiBar, canvasBox);
		return center;
	}

	private TabPane buildBottomPanel() {
		TableView<StationSnapshot> stationTable = new TableView<>(stationRows);
		stationTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		stationTable.setPrefHeight(175);

		TableColumn<StationSnapshot, String> nameCol = new TableColumn<>("Service Point");
		nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

		TableColumn<StationSnapshot, String> staffCol = new TableColumn<>("Staff");
		staffCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getStaffCount())));

		TableColumn<StationSnapshot, String> servedCol = new TableColumn<>("Served");
		servedCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getServedCount())));

		TableColumn<StationSnapshot, String> avgQCol = new TableColumn<>("Avg Queue");
		avgQCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f", d.getValue().getAvgQueue())));

		TableColumn<StationSnapshot, String> maxQCol = new TableColumn<>("Max Queue");
		maxQCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getMaxQueue())));

		TableColumn<StationSnapshot, String> utilCol = new TableColumn<>("Utilization");
		utilCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f%%", d.getValue().getUtilization())));

		stationTable.getColumns().addAll(nameCol, staffCol, servedCol, avgQCol, maxQCol, utilCol);

		TableView<SimulationSnapshot> historyTable = new TableView<>(historyRows);
		historyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
		historyTable.setPrefHeight(175);

		TableColumn<SimulationSnapshot, String> scenCol = new TableColumn<>("Scenario");
		scenCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getScenarioName()));

		TableColumn<SimulationSnapshot, String> arrCol = new TableColumn<>("Arrived");
		arrCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getArrived())));

		TableColumn<SimulationSnapshot, String> compCol = new TableColumn<>("Completed");
		compCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getCompleted())));

		TableColumn<SimulationSnapshot, String> labCol = new TableColumn<>("Lab Visits");
		labCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getLabVisits())));

		TableColumn<SimulationSnapshot, String> waitCol = new TableColumn<>("Avg Wait");
		waitCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f min", d.getValue().getAvgWait())));

		TableColumn<SimulationSnapshot, String> totCol = new TableColumn<>("Avg Total");
		totCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f min", d.getValue().getAvgTotal())));

		TableColumn<SimulationSnapshot, String> docUtilCol = new TableColumn<>("Doctor Util");
		docUtilCol.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f%%", d.getValue().getStations()[3].getUtilization())));

		TableColumn<SimulationSnapshot, String> docQCol = new TableColumn<>("Doctor Max Q");
		docQCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getStations()[3].getMaxQueue())));

		historyTable.getColumns().addAll(scenCol, arrCol, compCol, labCol, waitCol, totCol, docUtilCol, docQCol);

		Tab currentTab = new Tab("Department Metrics", stationTable);
		currentTab.setClosable(false);

		Tab historyTab = new Tab("Scenario Comparison History", historyTable);
		historyTab.setClosable(false);

		TabPane tabs = new TabPane(currentTab, historyTab);
		BorderPane.setMargin(tabs, new Insets(10, 0, 0, 0));
		return tabs;
	}

	private VBox createKpiCard(String title, Label valueLabel) {
		Label titleLabel = new Label(title);
		titleLabel.setStyle("-fx-text-fill: #64748B; -fx-font-size: 11px;");
		valueLabel.setFont(Font.font("System", FontWeight.BOLD, 15));
		valueLabel.setStyle("-fx-text-fill: #0F172A;");

		VBox card = new VBox(2, titleLabel, valueLabel);
		card.setPadding(new Insets(8, 10, 8, 10));
		card.setStyle("-fx-background-color: white; -fx-border-color: #CBD5E1; -fx-border-radius: 6; -fx-background-radius: 6;");
		return card;
	}

	private TextField compactField() {
		TextField field = new TextField();
		field.setPrefWidth(68);
		return field;
	}

	private void addRow(GridPane grid, int row, String label, TextField field) {
		field.setPrefWidth(135);
		grid.add(new Label(label), 0, row);
		grid.add(field, 1, row);
	}

	private void addStationRow(GridPane grid, int row, String label, TextField meanField, TextField staffField) {
		grid.add(new Label(label), 0, row);
		grid.add(meanField, 1, row);
		grid.add(staffField, 2, row);
	}

	private void applyPreset(
			String name,
			double simTime,
			long delay,
			double arrivalMean,
			double labPercent,
			double regMean,
			double triageMean,
			double labMean,
			double doctorMean,
			int regStaff,
			int nurseStaff,
			int labStaff,
			int doctorStaff
	) {
		scenarioField.setText(name);
		simTimeField.setText(String.valueOf((int) simTime));
		delayField.setText(String.valueOf(delay));
		arrivalMeanField.setText(String.valueOf(arrivalMean));
		labProbField.setText(String.valueOf((int) labPercent));

		regMeanField.setText(String.valueOf(regMean));
		triageMeanField.setText(String.valueOf(triageMean));
		labMeanField.setText(String.valueOf(labMean));
		doctorMeanField.setText(String.valueOf(doctorMean));

		regStaffField.setText(String.valueOf(regStaff));
		nurseStaffField.setText(String.valueOf(nurseStaff));
		labStaffField.setText(String.valueOf(labStaff));
		doctorStaffField.setText(String.valueOf(doctorStaff));
	}

	private void handleExport() {
		FileChooser chooser = new FileChooser();
		chooser.setTitle("Export Simulation Results");
		chooser.setInitialFileName("hospital_simulation_results.csv");
		chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
		File file = chooser.showSaveDialog(primaryStage);
		if (file != null) {
			controller.exportResults(file);
		}
	}

	private double parsePositiveDouble(TextField field, String name) {
		try {
			double val = Double.parseDouble(field.getText().trim());
			if (val <= 0) {
				throw new IllegalArgumentException(name + " must be greater than 0.");
			}
			return val;
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Invalid number for " + name + ".");
		}
	}

	private int parsePositiveInt(TextField field, String name) {
		try {
			int val = Integer.parseInt(field.getText().trim());
			if (val <= 0) {
				throw new IllegalArgumentException(name + " must be at least 1.");
			}
			return val;
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Invalid whole number for " + name + ".");
		}
	}

	@Override
	public SimulationConfig getConfig() {
		String name = scenarioField.getText().trim();
		if (name.isEmpty()) {
			name = "Custom Run";
		}
		double simTime = parsePositiveDouble(simTimeField, "Simulation Length");
		long delay;
		try {
			delay = Long.parseLong(delayField.getText().trim());
			if (delay < 0) {
				throw new IllegalArgumentException("Step Delay cannot be negative.");
			}
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Invalid number for Step Delay.");
		}

		double arrivalMean = parsePositiveDouble(arrivalMeanField, "Arrival Mean");
		double labPercent;
		try {
			labPercent = Double.parseDouble(labProbField.getText().trim());
			if (labPercent < 0 || labPercent > 100) {
				throw new IllegalArgumentException("Lab Chance must be between 0 and 100.");
			}
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Invalid number for Lab Chance.");
		}

		return new SimulationConfig(
				name,
				simTime,
				delay,
				arrivalMean,
				parsePositiveDouble(regMeanField, "Registration Time"),
				parsePositiveDouble(triageMeanField, "Triage Time"),
				parsePositiveDouble(labMeanField, "Laboratory Time"),
				parsePositiveDouble(doctorMeanField, "Doctor Time"),
				parsePositiveInt(regStaffField, "Registration Staff"),
				parsePositiveInt(nurseStaffField, "Triage Staff"),
				parsePositiveInt(labStaffField, "Laboratory Staff"),
				parsePositiveInt(doctorStaffField, "Doctor Staff"),
				labPercent / 100.0
		);
	}

	@Override
	public void updateLiveView(SimulationSnapshot snapshot) {
		display.render(snapshot);
		arrivedValue.setText(String.valueOf(snapshot.getArrived()));
		completedValue.setText(String.valueOf(snapshot.getCompleted()));
		labValue.setText(String.valueOf(snapshot.getLabVisits()));
		avgWaitValue.setText(String.format("%.1f min", snapshot.getAvgWait()));
		avgTotalValue.setText(String.format("%.1f min", snapshot.getAvgTotal()));
		stationRows.setAll(snapshot.getStations());
	}

	@Override
	public void showFinalResults(SimulationSnapshot snapshot) {
		historyRows.add(snapshot);
	}

	@Override
	public void setSimulationRunning(boolean running) {
		startButton.setDisable(running);
		pauseButton.setDisable(!running);
		stopButton.setDisable(!running);
		fasterButton.setDisable(!running);
		slowerButton.setDisable(!running);
	}

	@Override
	public void setPausedState(boolean paused) {
		pauseButton.setText(paused ? "Resume" : "Pause");
	}

	@Override
	public void updateDelayDisplay(long delay) {
		delayValue.setText(delay + " ms");
	}

	@Override
	public void showError(String message) {
		Alert alert = new Alert(Alert.AlertType.ERROR, message);
		alert.setHeaderText(null);
		alert.showAndWait();
	}

	@Override
	public void showInfo(String message) {
		Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
		alert.setHeaderText(null);
		alert.showAndWait();
	}

	@Override
	public IVisualisation getVisualisation() {
		return display;
	}

	public static void main(String[] args) {
		launch(args);
	}
}