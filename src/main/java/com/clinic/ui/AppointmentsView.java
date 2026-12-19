package com.clinic.ui;

import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import com.clinic.model.AppointmentType;
import com.clinic.model.Doctor;
import com.clinic.model.Patient;
import com.clinic.pattern.FeeCalculationStrategy;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Appointment booking, editing, status management, and search view.
 */
public class AppointmentsView {

  private final AppContext context;
  private final VBox root = new VBox(12);
  private final TableView<Appointment> table = new TableView<>();
  private final TextField searchField = new TextField();
  private final DatePicker filterDate = new DatePicker();
  private final ComboBox<AppointmentStatus> filterStatus = new ComboBox<>();
  private final ComboBox<Patient> patientBox = new ComboBox<>();
  private final ComboBox<Doctor> doctorBox = new ComboBox<>();
  private final DatePicker datePicker = new DatePicker(LocalDate.now());
  private final ComboBox<LocalTime> slotBox = new ComboBox<>();
  private final ComboBox<AppointmentType> typeBox = new ComboBox<>();
  private final TextField notesField = new TextField();
  private final Label feePreviewLabel = new Label("Fee Preview: -");
  private String selectedId;

  public AppointmentsView(AppContext context) {
    this.context = context;
    buildLayout();
    refreshLookups();
    refreshTable();
  }

  public Node getView() {
    refreshLookups();
    refreshTable();
    return root;
  }

  private void buildLayout() {
    root.setPadding(new Insets(20));
    Label title = new Label("Appointment Scheduling");
    title.getStyleClass().add("page-header");

    HBox filters = buildFilterBar();
    configureTable();
    VBox.setVgrow(table, Priority.ALWAYS);
    VBox formCard = buildFormCard();
    root.getChildren().addAll(title, filters, table, formCard);
  }

  private HBox buildFilterBar() {
    searchField.setPromptText("Search patient, doctor, or ID...");
    HBox.setHgrow(searchField, Priority.ALWAYS);
    searchField.textProperty().addListener((obs, oldVal, val) -> refreshTable());

    filterDate.setPromptText("Filter by date");
    filterDate.valueProperty().addListener((obs, oldVal, val) -> refreshTable());

    filterStatus.getItems().add(null);
    filterStatus.getItems().addAll(AppointmentStatus.values());
    filterStatus.setPromptText("All Statuses");
    filterStatus.valueProperty().addListener((obs, oldVal, val) -> refreshTable());

    Button clearFilterBtn = new Button("Clear Filters");
    clearFilterBtn.getStyleClass().add("secondary-button");
    clearFilterBtn.setOnAction(e -> clearFilters());
    return new HBox(8, searchField, filterDate, filterStatus, clearFilterBtn);
  }

  private void configureTable() {
    TableColumn<Appointment, String> idCol = new TableColumn<>("ID");
    idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
    TableColumn<Appointment, String> patientCol = new TableColumn<>("Patient");
    patientCol.setCellValueFactory(c -> new SimpleStringProperty(
        resolvePatientName(c.getValue().getPatientId())));
    TableColumn<Appointment, String> doctorCol = new TableColumn<>("Doctor");
    doctorCol.setCellValueFactory(c -> new SimpleStringProperty(
        resolveDoctorName(c.getValue().getDoctorId())));
    TableColumn<Appointment, String> dateCol = new TableColumn<>("Date");
    dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDate().toString()));
    TableColumn<Appointment, String> timeCol = new TableColumn<>("Time");
    timeCol.setCellValueFactory(c -> new SimpleStringProperty(
        c.getValue().getStartTime() + "-" + c.getValue().getEndTime()));
    TableColumn<Appointment, String> statusCol = new TableColumn<>("Status");
    statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
    UiTableHelper.applyStatusBadgeFactory(statusCol);
    TableColumn<Appointment, String> feeCol = new TableColumn<>("Fee");
    feeCol.setCellValueFactory(c -> new SimpleStringProperty(
        String.format("%.2f (%s)", c.getValue().getFeeCharged(),
            c.getValue().getDiscountApplied())));

    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    table.getColumns().addAll(idCol, patientCol, doctorCol, dateCol, timeCol, statusCol, feeCol);
    table.getSelectionModel().selectedItemProperty().addListener(
        (obs, oldVal, selected) -> populateForm(selected));
  }

  private VBox buildFormCard() {
    VBox card = new VBox(10);
    card.getStyleClass().add("card");
    configureConverters();
    typeBox.getItems().setAll(AppointmentType.values());
    typeBox.setValue(AppointmentType.REGULAR);

    doctorBox.valueProperty().addListener((obs, o, n) -> updateSlotsAndPreview());
    patientBox.valueProperty().addListener((obs, o, n) -> updateFeePreview());
    datePicker.valueProperty().addListener((obs, o, n) -> updateSlotsAndPreview());
    typeBox.valueProperty().addListener((obs, o, n) -> updateFeePreview());

    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(8);
    grid.addRow(0, new Label("Patient:"), patientBox, new Label("Doctor:"), doctorBox);
    grid.addRow(1, new Label("Date:"), datePicker, new Label("Available Slot:"), slotBox);
    grid.addRow(2, new Label("Type:"), typeBox, new Label("Notes:"), notesField);

    HBox actions = buildActions();
    card.getChildren().addAll(feePreviewLabel, grid, actions);
    return card;
  }

  private HBox buildActions() {
    Button bookBtn = new Button("Book Appointment");
    bookBtn.getStyleClass().add("primary-button");
    bookBtn.setOnAction(e -> handleBook());

    Button updateBtn = new Button("Update Pending");
    updateBtn.getStyleClass().add("secondary-button");
    updateBtn.setOnAction(e -> handleUpdate());

    Button completeBtn = new Button("Complete");
    completeBtn.getStyleClass().add("secondary-button");
    completeBtn.setOnAction(e -> handleStatus(AppointmentStatus.COMPLETED));

    Button missedBtn = new Button("Missed");
    missedBtn.getStyleClass().add("secondary-button");
    missedBtn.setOnAction(e -> handleStatus(AppointmentStatus.MISSED));

    Button cancelBtn = new Button("Cancel");
    cancelBtn.getStyleClass().add("danger-button");
    cancelBtn.setOnAction(e -> handleStatus(AppointmentStatus.CANCELLED));

    return new HBox(8, bookBtn, updateBtn, completeBtn, missedBtn, cancelBtn);
  }

  private void handleBook() {
    DialogHelper.runSafely(() -> {
      Patient patient = patientBox.getValue();
      Doctor doctor = doctorBox.getValue();
      LocalTime start = slotBox.getValue();
      if (patient == null || doctor == null || start == null) {
        DialogHelper.showError("Missing Fields", "Select patient, doctor, and available slot.");
        return;
      }
      int duration = doctor.getAvailability().getSlotDurationMinutes();
      context.getAppointmentService().bookAppointment(
          patient.getId(), doctor.getId(), datePicker.getValue(),
          start, start.plusMinutes(duration), typeBox.getValue(), notesField.getText());
      selectedId = null;
      notesField.clear();
      updateSlotsAndPreview();
      refreshTable();
    });
  }

  private void handleUpdate() {
    if (selectedId == null) {
      DialogHelper.showError("No Selection", "Select an appointment to update.");
      return;
    }
    DialogHelper.runSafely(() -> {
      Doctor doctor = doctorBox.getValue();
      LocalTime start = slotBox.getValue();
      if (doctor == null || start == null) {
        DialogHelper.showError("Missing Slot", "Choose an available time slot.");
        return;
      }
      int duration = doctor.getAvailability().getSlotDurationMinutes();
      context.getAppointmentService().updateAppointment(
          selectedId, datePicker.getValue(), start, start.plusMinutes(duration),
          typeBox.getValue(), notesField.getText());
      refreshTable();
    });
  }

  private void handleStatus(AppointmentStatus status) {
    if (selectedId == null) {
      DialogHelper.showError("No Selection", "Select an appointment first.");
      return;
    }
    DialogHelper.runSafely(() -> {
      context.getAppointmentService().updateStatus(selectedId, status);
      updateSlotsAndPreview();
      refreshTable();
    });
  }

  private void populateForm(Appointment appointment) {
    if (appointment == null) {
      return;
    }
    selectedId = appointment.getId();
    patientBox.getItems().stream()
        .filter(p -> p.getId().equals(appointment.getPatientId()))
        .findFirst().ifPresent(patientBox::setValue);
    doctorBox.getItems().stream()
        .filter(d -> d.getId().equals(appointment.getDoctorId()))
        .findFirst().ifPresent(doctorBox::setValue);
    datePicker.setValue(appointment.getDate());
    typeBox.setValue(appointment.getType());
    notesField.setText(appointment.getNotes());
    if (!slotBox.getItems().contains(appointment.getStartTime())) {
      slotBox.getItems().add(0, appointment.getStartTime());
    }
    slotBox.setValue(appointment.getStartTime());
  }

  private void updateSlotsAndPreview() {
    Doctor doctor = doctorBox.getValue();
    LocalDate date = datePicker.getValue();
    if (doctor != null && date != null) {
      List<LocalTime> slots = context.getDoctorService().getAvailableSlots(doctor.getId(), date);
      slotBox.setItems(FXCollections.observableArrayList(slots));
      if (!slots.isEmpty()) {
        slotBox.setValue(slots.get(0));
      }
    }
    updateFeePreview();
  }

  private void updateFeePreview() {
    Patient patient = patientBox.getValue();
    Doctor doctor = doctorBox.getValue();
    if (patient == null || doctor == null) {
      feePreviewLabel.setText("Fee Preview: -");
      return;
    }
    FeeCalculationStrategy strategy = context.getAppointmentService()
        .previewFeeStrategy(patient.getId(), typeBox.getValue(), datePicker.getValue());
    double fee = strategy.calculateFee(doctor.getConsultationFee());
    String currency = context.getSettingsService().getSettings().getCurrencySymbol();
    feePreviewLabel.setText(String.format("Fee Preview: %s%.2f (%s)",
        currency, fee, strategy.getDescription()));
  }

  private void configureConverters() {
    patientBox.setConverter(new StringConverter<>() {
      @Override
      public String toString(Patient p) {
        return p == null ? "" : p.getFullName() + " (" + p.getId() + ")";
      }

      @Override
      public Patient fromString(String s) {
        return null;
      }
    });
    doctorBox.setConverter(new StringConverter<>() {
      @Override
      public String toString(Doctor d) {
        return d == null ? "" : d.getFullName() + " - " + d.getSpecialization();
      }

      @Override
      public Doctor fromString(String s) {
        return null;
      }
    });
  }

  private void refreshLookups() {
    patientBox.setItems(FXCollections.observableArrayList(
        context.getPatientService().getAllPatients()));
    doctorBox.setItems(FXCollections.observableArrayList(
        context.getDoctorService().getAllDoctors()));
  }

  private void clearFilters() {
    searchField.clear();
    filterDate.setValue(null);
    filterStatus.setValue(null);
    refreshTable();
  }

  private void refreshTable() {
    UiTableHelper.setSortableItems(
        table,
        context.getAppointmentService().searchAppointments(
            searchField.getText(), filterDate.getValue(), filterStatus.getValue()));
  }

  private String resolvePatientName(String patientId) {
    return patientBox.getItems().stream()
        .filter(p -> p.getId().equals(patientId))
        .map(Patient::getFullName)
        .findFirst().orElse(patientId);
  }

  private String resolveDoctorName(String doctorId) {
    return doctorBox.getItems().stream()
        .filter(d -> d.getId().equals(doctorId))
        .map(Doctor::getFullName)
        .findFirst().orElse(doctorId);
  }
}
