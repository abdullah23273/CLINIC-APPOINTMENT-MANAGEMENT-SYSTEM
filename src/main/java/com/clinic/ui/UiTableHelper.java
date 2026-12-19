package com.clinic.ui;

import com.clinic.model.Appointment;
import com.clinic.model.AppointmentStatus;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * Shared UI helpers for sortable tables and status badge rendering.
 */
public final class UiTableHelper {

  private UiTableHelper() {
  }

  /**
   * Binds a list of items to a TableView using a SortedList so column sorting works seamlessly.
   */
  public static <T> void setSortableItems(TableView<T> table, List<T> items) {
    SortedList<T> sorted = new SortedList<>(FXCollections.observableArrayList(items));
    sorted.comparatorProperty().bind(table.comparatorProperty());
    table.setItems(sorted);
  }

  /**
   * Applies color-coded status styling to an Appointment status column.
   */
  public static void applyStatusBadgeFactory(TableColumn<Appointment, String> statusCol) {
    statusCol.setCellFactory(col -> new TableCell<>() {
      @Override
      protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        getStyleClass().removeAll(
            "badge-completed", "badge-pending", "badge-cancelled", "badge-missed");
        if (empty || item == null) {
          setText(null);
          return;
        }
        setText(item);
        getStyleClass().add(styleClassFor(item));
      }
    });
  }

  private static String styleClassFor(String statusName) {
    if (AppointmentStatus.COMPLETED.name().equals(statusName)) {
      return "badge-completed";
    }
    if (AppointmentStatus.PENDING.name().equals(statusName)) {
      return "badge-pending";
    }
    if (AppointmentStatus.CANCELLED.name().equals(statusName)) {
      return "badge-cancelled";
    }
    return "badge-missed";
  }
}
