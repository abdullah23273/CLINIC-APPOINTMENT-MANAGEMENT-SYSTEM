package com.clinic.ui;

import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.DashboardStats;
import com.clinic.model.Doctor;
import com.clinic.model.Patient;
import com.clinic.pattern.DashboardObserver;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Dashboard view observing clinic data changes and displaying live statistics and charts.
 */
public class DashboardView implements DashboardObserver {

  private final AppContext context;
  private final VBox root = new VBox(16);
  private final Label patientsVal = new Label("0");
  private final Label doctorsVal = new Label("0");
  private final Label todayVal = new Label("0");
  private final Label pendingVal = new Label("0");
  private final Label completedVal = new Label("0");
  private final Label revenueVal = new Label("PKR 0.00");
  private final PieChart statusChart = new PieChart();
  private final BarChart<String, Number> specChart = createBarChart();
  private final TableView<Appointment> todayTable = new TableView<>();

  public DashboardView(AppContext context) {
    this.context = context;
    context.getNotifier().addObserver(this);
    buildLayout();
    refresh();
  }

  public Node getView() {
    return root;
  }

  @Override
  public void onDashboardDataChanged() {
    refresh();
  }

  /**
   * Reloads dashboard statistics, charts, and today's appointments table.
   */
  public void refresh() {
    LocalDate today = LocalDate.now();
    DashboardStats stats = context.getReportService().getDashboardStats(today);
    String currency = context.getSettingsService().getSettings().getCurrencySymbol();
    patientsVal.setText(String.valueOf(stats.totalPatients()));
    doctorsVal.setText(String.valueOf(stats.totalDoctors()));
    todayVal.setText(String.valueOf(stats.todayAppointments()));
    pendingVal.setText(String.valueOf(stats.pendingAppointments()));
    completedVal.setText(String.valueOf(stats.completedAppointments()));
    revenueVal.setText(String.format("%s%.2f", currency, stats.monthlyRevenue()));

    List<Appointment> allAppointments = context.getAppointmentService().getAllAppointments();
    refreshCharts(allAppointments);
    List<Appointment> todayList = context.getAppointmentService()
        .searchAppointments("", today, null);
    UiTableHelper.setSortableItems(todayTable, todayList);
  }

  private void buildLayout() {
    root.setPadding(new Insets(20));
    Label title = new Label("Clinic Dashboard");
    title.getStyleClass().add("page-header");
    Label subtitle = new Label("Live clinic overview, appointment analytics, and today's queue");
    subtitle.getStyleClass().add("page-subtitle");

    GridPane grid = buildStatsGrid();
    HBox chartsRow = buildChartsRow();
    Label scheduleTitle = new Label("Today's Appointments (" + LocalDate.now() + ")");
    scheduleTitle.getStyleClass().add("section-title");

    configureTable();
    VBox.setVgrow(todayTable, Priority.ALWAYS);
    root.getChildren().addAll(title, subtitle, grid, chartsRow, scheduleTitle, todayTable);
  }

  private GridPane buildStatsGrid() {
    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(12);
    grid.add(createStatCard("Total Patients", patientsVal, "stat-value"), 0, 0);
    grid.add(createStatCard("Total Doctors", doctorsVal, "stat-value-blue"), 1, 0);
    grid.add(createStatCard("Today's Appointments", todayVal, "stat-value"), 2, 0);
    grid.add(createStatCard("Pending", pendingVal, "stat-value-amber"), 0, 1);
    grid.add(createStatCard("Completed", completedVal, "stat-value-green"), 1, 1);
    grid.add(createStatCard("Monthly Realized Revenue", revenueVal, "stat-value-green"), 2, 1);
    return grid;
  }

  private VBox createStatCard(String labelText, Label valueLabel, String styleClass) {
    VBox card = new VBox(4);
    card.getStyleClass().add("card");
    card.setPrefWidth(275);
    Label label = new Label(labelText);
    label.getStyleClass().add("stat-label");
    valueLabel.getStyleClass().addAll("stat-value", styleClass);
    card.getChildren().addAll(label, valueLabel);
    return card;
  }

  private HBox buildChartsRow() {
    statusChart.setTitle("Appointments by Status");
    statusChart.setLegendVisible(true);
    statusChart.setLabelsVisible(false);
    statusChart.setPrefHeight(220);

    specChart.setTitle("Top Specializations");
    specChart.setLegendVisible(false);
    specChart.setPrefHeight(220);

    VBox leftCard = new VBox(statusChart);
    leftCard.getStyleClass().add("card");
    VBox rightCard = new VBox(specChart);
    rightCard.getStyleClass().add("card");
    HBox.setHgrow(leftCard, Priority.ALWAYS);
    HBox.setHgrow(rightCard, Priority.ALWAYS);
    return new HBox(12, leftCard, rightCard);
  }

  private BarChart<String, Number> createBarChart() {
    CategoryAxis categoryAxis = new CategoryAxis();
    NumberAxis countAxis = new NumberAxis();
    BarChart<String, Number> chart = new BarChart<>(categoryAxis, countAxis);
    chart.setAnimated(false);
    return chart;
  }

  private void refreshCharts(List<Appointment> all) {
    Map<AppointmentStatus, Long> counts = all.stream()
        .collect(Collectors.groupingBy(Appointment::getStatus, Collectors.counting()));
    statusChart.setData(FXCollections.observableArrayList(
        new PieChart.Data("Completed", counts.getOrDefault(AppointmentStatus.COMPLETED, 0L)),
        new PieChart.Data("Pending", counts.getOrDefault(AppointmentStatus.PENDING, 0L)),
        new PieChart.Data("Cancelled", counts.getOrDefault(AppointmentStatus.CANCELLED, 0L)),
        new PieChart.Data("Missed", counts.getOrDefault(AppointmentStatus.MISSED, 0L))));

    Map<String, String> doctorSpecs = context.getDoctorService().getAllDoctors().stream()
        .collect(Collectors.toMap(Doctor::getId, Doctor::getSpecialization, (a, b) -> a));
    Map<String, Long> specCounts = new LinkedHashMap<>();
    all.stream()
        .collect(Collectors.groupingBy(
            a -> doctorSpecs.getOrDefault(a.getDoctorId(), "Other"), Collectors.counting()))
        .entrySet().stream()
        .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
        .limit(6)
        .forEach(e -> specCounts.put(e.getKey(), e.getValue()));

    XYChart.Series<String, Number> series = new XYChart.Series<>();
    specCounts.forEach((spec, count) -> series.getData().add(new XYChart.Data<>(spec, count)));
    specChart.getData().setAll(series);
  }

  private void configureTable() {
    TableColumn<Appointment, String> idCol = new TableColumn<>("ID");
    idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
    TableColumn<Appointment, String> timeCol = new TableColumn<>("Time");
    timeCol.setCellValueFactory(c -> new SimpleStringProperty(
        c.getValue().getStartTime() + " - " + c.getValue().getEndTime()));
    TableColumn<Appointment, String> patientCol = new TableColumn<>("Patient");
    patientCol.setCellValueFactory(c -> new SimpleStringProperty(
        resolvePatientName(c.getValue().getPatientId())));
    TableColumn<Appointment, String> doctorCol = new TableColumn<>("Doctor");
    doctorCol.setCellValueFactory(c -> new SimpleStringProperty(
        resolveDoctorName(c.getValue().getDoctorId())));
    TableColumn<Appointment, String> statusCol = new TableColumn<>("Status");
    statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
    UiTableHelper.applyStatusBadgeFactory(statusCol);

    todayTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    todayTable.getColumns().addAll(idCol, timeCol, patientCol, doctorCol, statusCol);
  }

  private String resolvePatientName(String patientId) {
    return context.getPatientService().getAllPatients().stream()
        .filter(p -> p.getId().equals(patientId))
        .map(Patient::getFullName)
        .findFirst().orElse(patientId);
  }

  private String resolveDoctorName(String doctorId) {
    return context.getDoctorService().getAllDoctors().stream()
        .filter(d -> d.getId().equals(doctorId))
        .map(Doctor::getFullName)
        .findFirst().orElse(doctorId);
  }
}
