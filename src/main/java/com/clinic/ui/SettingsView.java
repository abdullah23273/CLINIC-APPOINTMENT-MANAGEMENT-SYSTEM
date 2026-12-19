package com.clinic.ui;

import com.clinic.model.ClinicSettings;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

/**
 * Application settings and project about view.
 */
public class SettingsView {

  private final AppContext context;
  private final VBox root = new VBox(16);
  private final TextField clinicNameField = new TextField();
  private final TextField slotMinutesField = new TextField();
  private final TextField currencyField = new TextField();

  public SettingsView(AppContext context) {
    this.context = context;
    buildLayout();
    loadSettings();
  }

  public Node getView() {
    loadSettings();
    return root;
  }

  private void buildLayout() {
    root.setPadding(new Insets(20));
    Label title = new Label("Settings & About");
    title.getStyleClass().add("page-header");
    root.getChildren().addAll(title, buildSettingsCard(), buildAboutCard());
  }

  private VBox buildSettingsCard() {
    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(10);
    grid.addRow(0, new Label("Clinic Name:"), clinicNameField);
    grid.addRow(1, new Label("Default Slot (minutes):"), slotMinutesField);
    grid.addRow(2, new Label("Currency Prefix:"), currencyField);

    Button saveBtn = new Button("Save Settings");
    saveBtn.getStyleClass().add("primary-button");
    saveBtn.setOnAction(e -> handleSave());

    VBox card = new VBox(12, new Label("Clinic Configuration"), grid, saveBtn);
    card.getStyleClass().add("card");
    return card;
  }

  private VBox buildAboutCard() {
    Label about = new Label(
        "Clinic Appointment Management System v1.0.0\n"
            + "Team: Muhammad Abdullah Rashid (71509) & Narmeen Ubaid (71508)\n"
            + "Architecture: 3-Layer (Presentation / Service / Repository) with JSON Storage\n"
            + "Patterns: Strategy (Fees), Observer (Dashboard), Adapter (Storage)\n"
            + "Discount Precedence: Follow-up (30%) > Senior Citizen 60+ (20%) > Regular (0%)");
    VBox card = new VBox(8, new Label("About This Project"), about);
    card.getStyleClass().add("card");
    return card;
  }

  private void loadSettings() {
    ClinicSettings settings = context.getSettingsService().getSettings();
    clinicNameField.setText(settings.getClinicName());
    slotMinutesField.setText(String.valueOf(settings.getDefaultSlotMinutes()));
    currencyField.setText(settings.getCurrencySymbol());
  }

  private void handleSave() {
    DialogHelper.runSafely(() -> {
      int minutes = Integer.parseInt(slotMinutesField.getText().trim());
      context.getSettingsService().updateSettings(
          clinicNameField.getText(), minutes, currencyField.getText());
      DialogHelper.showInfo("Settings Saved", "Clinic settings updated successfully.");
    });
  }
}
