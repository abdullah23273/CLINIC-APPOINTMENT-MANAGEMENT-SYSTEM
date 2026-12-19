package com.clinic.ui;

import com.clinic.model.Appointment;
import com.clinic.model.DashboardStats;
import com.clinic.pattern.DashboardObserver;
import java.time.LocalDate;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Dashboard view observing clinic data changes and displaying live statistics.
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
   * Reloads dashboard statistics and today's appointments table.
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

    List<Appointment> todayList = context.getAppointmentService()
        .searchAppointments("", today, null);
    todayTable.setItems(FXCollections.observableArrayList(todayList));
  }

  private void buildLayout() {
    root.setPadding(new Insets(20));
    Label title = new Label("Clinic Dashboard");
    title.getStyleClass().add("page-header");

    GridPane grid = buildStatsGrid();
    Label scheduleTitle = new Label("Today's Appointments (" + LocalDate.now() + ")");
    scheduleTitle.getStyleClass().add("section-title");

    configureTable();
    VBox.setVgrow(todayTable, Priority.ALWAYS);
    root.getChildren().addAll(title, grid, scheduleTitle, todayTable);
  }

  private GridPane buildStatsGrid() {
    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(12);
    grid.add(createStatCard("Total Patients", patientsVal), 0, 0);
    grid.add(createStatCard("Total Doctors", doctorsVal), 1, 0);
    grid.add(createStatCard("Today's Appointments", todayVal), 2, 0);
    grid.add(createStatCard("Pending", pendingVal), 0, 1);
    grid.add(createStatCard("Completed", completedVal), 1, 1);
    grid.add(createStatCard("Monthly Realized Revenue", revenueVal), 2, 1);
    return grid;
  }

  private VBox createStatCard(String labelText, Label valueLabel) {
    VBox card = new VBox(4);
    card.getStyleClass().add("card");
    card.setPrefWidth(250);
    Label label = new Label(labelText);
    label.getStyleClass().add("stat-label");
    valueLabel.getStyleClass().add("stat-value");
    card.getChildren().addAll(label, valueLabel);
    return card;
  }

  private void configureTable() {
    TableColumn<Appointment, String> idCol = new TableColumn<>("ID");
    idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
    TableColumn<Appointment, String> timeCol = new TableColumn<>("Time");
    timeCol.setCellValueFactory(c -> new SimpleStringProperty(
        c.getValue().getStartTime() + " - " + c.getValue().getEndTime()));
    TableColumn<Appointment, String> patientCol = new TableColumn<>("Patient ID");
    patientCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatientId()));
    TableColumn<Appointment, String> doctorCol = new TableColumn<>("Doctor ID");
    doctorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDoctorId()));
    TableColumn<Appointment, String> statusCol = new TableColumn<>("Status");
    statusCol.setCellValueFactory(c -> new SimpleStringProperty(
        c.getValue().getStatus().name()));

    todayTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    todayTable.getColumns().addAll(idCol, timeCol, patientCol, doctorCol, statusCol);
  }
}
