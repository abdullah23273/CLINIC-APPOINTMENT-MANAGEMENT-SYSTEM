package com.clinic.ui;

import com.clinic.model.Patient;
import com.clinic.service.CsvImportOptions;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

/**
 * Patient management view supporting CRUD, search, and CSV import.
 */
public class PatientsView {

  private final AppContext context;
  private final VBox root = new VBox(14);
  private final TableView<Patient> table = new TableView<>();
  private final TextField searchField = new TextField();
  private final TextField nameField = new TextField();
  private final TextField phoneField = new TextField();
  private final TextField emailField = new TextField();
  private final DatePicker dobPicker = new DatePicker(LocalDate.of(1990, 1, 1));
  private final TextField notesField = new TextField();
  private String selectedId;

  public PatientsView(AppContext context) {
    this.context = context;
    buildLayout();
    refreshTable("");
  }

  public Node getView() {
    return root;
  }

  private void buildLayout() {
    root.setPadding(new Insets(20));
    Label title = new Label("Patient Management");
    title.getStyleClass().add("page-header");

    HBox searchBar = buildSearchBar();
    configureTable();
    VBox.setVgrow(table, Priority.ALWAYS);
    VBox formCard = buildFormCard();
    root.getChildren().addAll(title, searchBar, table, formCard);
  }

  private HBox buildSearchBar() {
    searchField.setPromptText("Search by ID, name, phone, or email...");
    HBox.setHgrow(searchField, Priority.ALWAYS);
    searchField.textProperty().addListener((obs, oldVal, val) -> refreshTable(val));

    Button importBtn = new Button("Import CSV");
    importBtn.getStyleClass().add("secondary-button");
    importBtn.setOnAction(e -> handleImportCsv());
    return new HBox(10, searchField, importBtn);
  }

  private void configureTable() {
    TableColumn<Patient, String> idCol = new TableColumn<>("ID");
    idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getId()));
    TableColumn<Patient, String> nameCol = new TableColumn<>("Full Name");
    nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
    TableColumn<Patient, String> phoneCol = new TableColumn<>("Phone");
    phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
    TableColumn<Patient, String> emailCol = new TableColumn<>("Email");
    emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
    TableColumn<Patient, String> ageCol = new TableColumn<>("Age");
    ageCol.setCellValueFactory(c -> new SimpleStringProperty(
        String.valueOf(c.getValue().getAge(LocalDate.now()))));
    TableColumn<Patient, String> seniorCol = new TableColumn<>("Category");
    seniorCol.setCellValueFactory(c -> new SimpleStringProperty(
        c.getValue().isSeniorCitizen(LocalDate.now()) ? "Senior (20%)" : "Regular"));

    table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    table.getColumns().addAll(idCol, nameCol, phoneCol, emailCol, ageCol, seniorCol);
    table.getSelectionModel().selectedItemProperty().addListener(
        (obs, oldVal, selected) -> populateForm(selected));
  }

  private VBox buildFormCard() {
    VBox card = new VBox(10);
    card.getStyleClass().add("card");
    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(8);
    grid.addRow(0, new Label("Full Name:"), nameField, new Label("Phone:"), phoneField);
    grid.addRow(1, new Label("Email:"), emailField, new Label("Date of Birth:"), dobPicker);
    grid.addRow(2, new Label("Notes:"), notesField);

    HBox actions = buildFormActions();
    card.getChildren().addAll(new Label("Patient Details"), grid, actions);
    return card;
  }

  private HBox buildFormActions() {
    Button saveBtn = new Button("Save Patient");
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
      context.getPatientService().savePatient(
          selectedId, nameField.getText(), phoneField.getText(),
          emailField.getText(), dobPicker.getValue(), notesField.getText());
      clearForm();
      refreshTable(searchField.getText());
    });
  }

  private void handleDelete() {
    if (selectedId == null) {
      DialogHelper.showError("No Selection", "Please select a patient to delete.");
      return;
    }
    if (!DialogHelper.confirm("Delete Patient", "Delete patient " + selectedId + "?")) {
      return;
    }
    DialogHelper.runSafely(() -> {
      context.getPatientService().deletePatient(selectedId);
      clearForm();
      refreshTable(searchField.getText());
    });
  }

  private void handleImportCsv() {
    FileChooser chooser = new FileChooser();
    chooser.setTitle("Import Patients CSV");
    chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
    File file = chooser.showOpenDialog(root.getScene().getWindow());
    if (file == null) {
      return;
    }
    DialogHelper.runSafely(() -> {
      List<Patient> imported = context.getCsvImporter()
          .importPatients(file.toPath(), CsvImportOptions.defaults());
      for (Patient p : imported) {
        context.getPatientService().savePatient(
            p.getId(), p.getFullName(), p.getPhone(), p.getEmail(),
            p.getDateOfBirth(), p.getNotes());
      }
      refreshTable(searchField.getText());
      DialogHelper.showInfo("Import Complete", "Imported " + imported.size() + " patients.");
    });
  }

  private void populateForm(Patient patient) {
    if (patient == null) {
      return;
    }
    selectedId = patient.getId();
    nameField.setText(patient.getFullName());
    phoneField.setText(patient.getPhone());
    emailField.setText(patient.getEmail());
    dobPicker.setValue(patient.getDateOfBirth());
    notesField.setText(patient.getNotes());
  }

  private void clearForm() {
    selectedId = null;
    nameField.clear();
    phoneField.clear();
    emailField.clear();
    dobPicker.setValue(LocalDate.of(1990, 1, 1));
    notesField.clear();
    table.getSelectionModel().clearSelection();
  }

  private void refreshTable(String query) {
    UiTableHelper.setSortableItems(table, context.getPatientService().searchPatients(query));
  }
}
