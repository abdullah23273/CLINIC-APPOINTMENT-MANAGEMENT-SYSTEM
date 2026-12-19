package com.clinic.ui;

import com.clinic.model.ReportSummary;
import java.io.File;
import java.time.LocalDate;
import java.time.YearMonth;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

/**
 * Daily and monthly clinic reports view with CSV export.
 */
public class ReportsView {

  private final AppContext context;
  private final VBox root = new VBox(16);
  private final DatePicker dailyPicker = new DatePicker(LocalDate.now());
  private final TextField monthField = new TextField(YearMonth.now().toString());
  private final Label summaryLabel = new Label("Select a period to generate a report.");
  private ReportSummary currentSummary;

  public ReportsView(AppContext context) {
    this.context = context;
    buildLayout();
    generateDaily();
  }

  public Node getView() {
    return root;
  }

  private void buildLayout() {
    root.setPadding(new Insets(20));
    Label title = new Label("Daily & Monthly Reports");
    title.getStyleClass().add("page-header");

    VBox controlsCard = buildControlsCard();
    VBox outputCard = new VBox(10, summaryLabel);
    outputCard.getStyleClass().add("card");
    root.getChildren().addAll(title, controlsCard, outputCard);
  }

  private VBox buildControlsCard() {
    Button dailyBtn = new Button("Generate Daily");
    dailyBtn.getStyleClass().add("primary-button");
    dailyBtn.setOnAction(e -> generateDaily());

    Button monthlyBtn = new Button("Generate Monthly");
    monthlyBtn.getStyleClass().add("primary-button");
    monthlyBtn.setOnAction(e -> generateMonthly());

    Button exportBtn = new Button("Export CSV");
    exportBtn.getStyleClass().add("secondary-button");
    exportBtn.setOnAction(e -> exportCsv());

    GridPane grid = new GridPane();
    grid.setHgap(12);
    grid.setVgap(10);
    grid.addRow(0, new Label("Daily Date:"), dailyPicker, dailyBtn);
    grid.addRow(1, new Label("Month (YYYY-MM):"), monthField, monthlyBtn);

    VBox card = new VBox(12, grid, new HBox(exportBtn));
    card.getStyleClass().add("card");
    return card;
  }

  private void generateDaily() {
    DialogHelper.runSafely(() -> {
      LocalDate date = dailyPicker.getValue();
      if (date == null) {
        DialogHelper.showError("Invalid Date", "Please select a valid date.");
        return;
      }
      currentSummary = context.getReportService().generateDailyReport(date);
      displaySummary();
    });
  }

  private void generateMonthly() {
    DialogHelper.runSafely(() -> {
      YearMonth ym = YearMonth.parse(monthField.getText().trim());
      currentSummary = context.getReportService().generateMonthlyReport(ym);
      displaySummary();
    });
  }

  private void displaySummary() {
    String currency = context.getSettingsService().getSettings().getCurrencySymbol();
    summaryLabel.setText(String.format(
        "Period: %s%n"
            + "Total Appointments: %d%n"
            + "Completed: %d  |  Pending: %d  |  Cancelled: %d  |  Missed: %d%n"
            + "Realized Revenue (Completed): %s%.2f%n"
            + "Projected Revenue (Pending): %s%.2f",
        currentSummary.periodLabel(), currentSummary.totalAppointments(),
        currentSummary.completedCount(), currentSummary.pendingCount(),
        currentSummary.cancelledCount(), currentSummary.missedCount(),
        currency, currentSummary.realizedRevenue(),
        currency, currentSummary.pendingRevenue()));
  }

  private void exportCsv() {
    if (currentSummary == null) {
      return;
    }
    FileChooser chooser = new FileChooser();
    chooser.setTitle("Export Report CSV");
    chooser.setInitialFileName("clinic-report.csv");
    File file = chooser.showSaveDialog(root.getScene().getWindow());
    if (file == null) {
      return;
    }
    DialogHelper.runSafely(() -> {
      context.getReportService().exportReportCsv(currentSummary, file.toPath());
      DialogHelper.showInfo("Export Successful", "Report saved to " + file.getName());
    });
  }
}
