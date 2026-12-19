package com.clinic.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

/**
 * Main application shell providing sidebar navigation across clinic modules.
 */
public class MainShellView {

  private final BorderPane root = new BorderPane();
  private final VBox sidebar = new VBox();
  private final Map<String, Button> navButtons = new LinkedHashMap<>();

  public MainShellView(AppContext context) {
    DashboardView dashboard = new DashboardView(context);
    PatientsView patients = new PatientsView(context);
    DoctorsView doctors = new DoctorsView(context);
    AppointmentsView appointments = new AppointmentsView(context);
    ReportsView reports = new ReportsView(context);
    SettingsView settings = new SettingsView(context);

    sidebar.getStyleClass().add("sidebar");
    Label title = new Label("CarePlus Clinic");
    title.getStyleClass().add("sidebar-title");
    sidebar.getChildren().add(title);

    addNav("Dashboard", dashboard::getView);
    addNav("Patients", patients::getView);
    addNav("Doctors", doctors::getView);
    addNav("Appointments", appointments::getView);
    addNav("Reports", reports::getView);
    addNav("Settings & About", settings::getView);

    root.setLeft(sidebar);
    select("Dashboard", dashboard::getView);
  }

  public BorderPane getRoot() {
    return root;
  }

  private void addNav(String label, Supplier<Node> viewSupplier) {
    Button btn = new Button(label);
    btn.getStyleClass().add("nav-button");
    btn.setOnAction(e -> select(label, viewSupplier));
    navButtons.put(label, btn);
    sidebar.getChildren().add(btn);
  }

  private void select(String activeLabel, Supplier<Node> viewSupplier) {
    navButtons.forEach((label, btn) -> {
      btn.getStyleClass().remove("nav-button-active");
      if (label.equals(activeLabel)) {
        btn.getStyleClass().add("nav-button-active");
      }
    });
    root.setCenter(viewSupplier.get());
  }
}
