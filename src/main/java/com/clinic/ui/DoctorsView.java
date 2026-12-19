package com.clinic.ui;

import com.clinic.model.Doctor;
import com.clinic.model.DoctorAvailability;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Doctor management and availability scheduling view.
 */
public class DoctorsView {

  private final AppContext context;
  private final VBox root = new VBox(14);
  private final TableView<Doctor> table = new TableView<>();
  private final TextField searchField = new TextField();
  private final TextField nameField = new TextField();
  private final TextField phoneField = new TextField();
  private final TextField emailField = new TextField();
  private final TextField specField = new TextField();
  private final TextField feeField = new TextField("2000");
  private final TextField startField = new TextField("09:00");
  private final TextField endField = new TextField("17:00");
  private final TextField slotField = new TextField("30");
  private final Map<DayOfWeek, CheckBox> dayChecks = new EnumMap<>(DayOfWeek.class);
  private String selectedId;

  public DoctorsView(AppContext context) {
    this.context = context;
    buildLayout();
    refreshTable("");
  }

  public Node getView() {
    return root;
  }

  private void buildLayout() {
    root.setPadding(new Insets(20));
    Label title = new Label("Doctor Management & Availability");
    title.getStyleClass().add("page-header");

    searchField.setPromptText("Search by ID, name, or specialization...");
    searchField.textProperty().addListener((obs, oldVal, val) -> refreshTable(val));

    configureTable();
    VBox.setVgrow(table, Priority.ALWAYS);
    VBox formCard = buildFormCard();
    root.getChildren().addAll(title, searchField, table, formCard);
  }

  private void configureTable() {
    TableColumn<Doctor, String> idCol = new TableColumn<>("ID");
    idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
    TableColumn<Doctor, String> nameCol = new TableColumn<>("Doctor Name");
    nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
    TableColumn<Doctor, String> specCol = new TableColumn<>("Specialization");
    specCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSpecialization()));
    TableColumn<Doctor, String> feeCol = new TableColumn<>("Fee");
    feeCol.setCellValueFactory(c -> new SimpleStringProperty(
        String.format("%.2f", c.getValue().getConsultationFee())));
    TableColumn<Doctor, String> hoursCol = new TableColumn<>("Hours");
    hoursCol.setCellValueFactory(c -> new SimpleStringProperty(
        c.getValue().getAvailability().getStartTime() + " - "
            + c.getValue().getAvailability().getEndTime()));

    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    table.getColumns().addAll(idCol, nameCol, specCol, feeCol, hoursCol);
    table.getSelectionModel().selectedItemProperty().addListener(
        (obs, oldVal, selected) -> populateForm(selected));
  }

  private VBox buildFormCard() {
    VBox card = new VBox(10);
    card.getStyleClass().add("card");
    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(8);
    grid.addRow(0, new Label("Full Name:"), nameField, new Label("Specialization:"), specField);
    grid.addRow(1, new Label("Phone:"), phoneField, new Label("Email:"), emailField);
    grid.addRow(2, new Label("Fee:"), feeField, new Label("Slot (min):"), slotField);
    grid.addRow(3, new Label("Start (HH:mm):"), startField, new Label("End (HH:mm):"), endField);

    HBox daysRow = buildDaysRow();
    HBox actions = buildActions();
    card.getChildren().addAll(new Label("Doctor & Schedule Details"), grid, daysRow, actions);
    return card;
  }

  private HBox buildDaysRow() {
    HBox box = new HBox(10);
    for (DayOfWeek day : DayOfWeek.values()) {
      CheckBox cb = new CheckBox(day.name().substring(0, 3));
      cb.setSelected(day != DayOfWeek.SUNDAY);
      dayChecks.put(day, cb);
      box.getChildren().add(cb);
    }
    return box;
  }

  private HBox buildActions() {
    Button saveBtn = new Button("Save Doctor");
    saveBtn.getStyleClass().add("primary-button");
    saveBtn.setOnAction(e -> handleSave());

    Button clearBtn = new Button("New / Clear");
    clearBtn.getStyleClass().add("secondary-button");
    clearBtn.setOnAction(e -> clearForm());

    Button deleteBtn = new Button("Delete");
    deleteBtn.getStyleClass().add("danger-button");
    deleteBtn.setOnAction(e -> handleDelete());
    return new HBox(10, saveBtn, clearBtn, deleteBtn);
  }

  private void handleSave() {
    DialogHelper.runSafely(() -> {
      double fee = Double.parseDouble(feeField.getText().trim());
      int slotMinutes = Integer.parseInt(slotField.getText().trim());
      LocalTime start = LocalTime.parse(startField.getText().trim());
      LocalTime end = LocalTime.parse(endField.getText().trim());
      Set<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
      dayChecks.forEach((day, cb) -> {
        if (cb.isSelected()) {
          days.add(day);
        }
      });
      DoctorAvailability availability = new DoctorAvailability(days, start, end, slotMinutes);
      context.getDoctorService().saveDoctor(
          selectedId, nameField.getText(), phoneField.getText(),
          emailField.getText(), specField.getText(), fee, availability);
      clearForm();
      refreshTable(searchField.getText());
    });
  }

  private void handleDelete() {
    if (selectedId == null) {
      DialogHelper.showError("No Selection", "Please select a doctor to delete.");
      return;
    }
    if (!DialogHelper.confirm("Delete Doctor", "Delete doctor " + selectedId + "?")) {
      return;
    }
    DialogHelper.runSafely(() -> {
      context.getDoctorService().deleteDoctor(selectedId);
      clearForm();
      refreshTable(searchField.getText());
    });
  }

  private void populateForm(Doctor doctor) {
    if (doctor == null) {
      return;
    }
    selectedId = doctor.getId();
    nameField.setText(doctor.getFullName());
    phoneField.setText(doctor.getPhone());
    emailField.setText(doctor.getEmail());
    specField.setText(doctor.getSpecialization());
    feeField.setText(String.valueOf(doctor.getConsultationFee()));
    DoctorAvailability avail = doctor.getAvailability();
    startField.setText(avail.getStartTime().toString());
    endField.setText(avail.getEndTime().toString());
    slotField.setText(String.valueOf(avail.getSlotDurationMinutes()));
    dayChecks.forEach((day, cb) -> cb.setSelected(avail.getWorkingDays().contains(day)));
  }

  private void clearForm() {
    selectedId = null;
    nameField.clear();
    phoneField.clear();
    emailField.clear();
    specField.clear();
    feeField.setText("2000");
    startField.setText("09:00");
    endField.setText("17:00");
    slotField.setText("30");
    table.getSelectionModel().clearSelection();
  }

  private void refreshTable(String query) {
    table.setItems(FXCollections.observableArrayList(
        context.getDoctorService().searchDoctors(query)));
  }
}
