package com.clinic;

import com.clinic.ui.AppContext;
import com.clinic.ui.MainShellView;
import java.nio.file.Path;
import java.util.Objects;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main JavaFX application class for the Clinic Appointment Management System.
 */
public class ClinicApp extends Application {

  private static final Logger LOG = LoggerFactory.getLogger(ClinicApp.class);

  public static void main(String[] args) {
    launch(args);
  }

  @Override
  public void start(Stage primaryStage) {
    LOG.info("Starting Clinic Appointment Management System");
    AppContext context = new AppContext(Path.of("data"));
    MainShellView shell = new MainShellView(context);
    Scene scene = new Scene(shell.getRoot(), 1160, 740);
    scene.getStylesheets().add(
        Objects.requireNonNull(getClass().getResource("/styles/clinic.css")).toExternalForm());

    String clinicName = context.getSettingsService().getSettings().getClinicName();
    primaryStage.setTitle(clinicName + " — Appointment Management");
    primaryStage.setMinWidth(960);
    primaryStage.setMinHeight(640);
    primaryStage.setScene(scene);
    primaryStage.show();
  }
}
