package com.clinic;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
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
    Label label = new Label("Clinic Appointment Management System");
    StackPane root = new StackPane(label);
    Scene scene = new Scene(root, 1024, 680);
    primaryStage.setTitle("Clinic Appointment Management System");
    primaryStage.setScene(scene);
    primaryStage.show();
  }
}
