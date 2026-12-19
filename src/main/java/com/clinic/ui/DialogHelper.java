package com.clinic.ui;

import com.clinic.exception.ClinicException;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Central helper for displaying friendly dialogs and handling service exceptions in the UI.
 */
public final class DialogHelper {

  private static final Logger LOG = LoggerFactory.getLogger(DialogHelper.class);

  private DialogHelper() {
  }

  /**
   * Executes a UI action and shows a friendly alert if a domain or unexpected error occurs.
   */
  public static void runSafely(Runnable action) {
    try {
      action.run();
    } catch (ClinicException ex) {
      LOG.warn("Handled application error: {}", ex.getMessage());
      showError("Validation / Scheduling Notice", ex.getMessage());
    } catch (NumberFormatException ex) {
      LOG.warn("Invalid numeric input: {}", ex.getMessage());
      showError("Invalid Number", "Please enter a valid numeric value.");
    } catch (RuntimeException ex) {
      LOG.error("Unexpected UI error", ex);
      showError("Unexpected Error", "An unexpected error occurred: " + ex.getMessage());
    }
  }

  /**
   * Displays an informational alert dialog.
   */
  public static void showInfo(String title, String message) {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle(title);
    alert.setHeaderText(title);
    alert.setContentText(message);
    alert.showAndWait();
  }

  /**
   * Displays a friendly error alert dialog.
   */
  public static void showError(String title, String message) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle(title);
    alert.setHeaderText(title);
    alert.setContentText(message);
    alert.showAndWait();
  }

  /**
   * Prompts the user for confirmation before a destructive action.
   */
  public static boolean confirm(String title, String message) {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle(title);
    alert.setHeaderText(title);
    alert.setContentText(message);
    Optional<ButtonType> choice = alert.showAndWait();
    return choice.isPresent() && choice.get() == ButtonType.OK;
  }
}
