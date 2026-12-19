package com.clinic;

/**
 * Entry point wrapper that launches the JavaFX application without extending Application.
 */
public final class Launcher {

  private Launcher() {
  }

  public static void main(String[] args) {
    ClinicApp.main(args);
  }
}
