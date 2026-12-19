package com.clinic.repository;

import com.clinic.model.Appointment;
import com.clinic.pattern.FileStorageAdapter;
import com.google.gson.reflect.TypeToken;
import java.nio.file.Path;
import java.util.List;

/**
 * JSON repository for Appointment entities.
 */
public class JsonAppointmentRepository extends JsonListRepository<Appointment, String> {

  public JsonAppointmentRepository(FileStorageAdapter storage, Path filePath) {
    super(storage, filePath, new TypeToken<List<Appointment>>() { }.getType());
  }

  @Override
  protected String extractId(Appointment entity) {
    return entity.getId();
  }
}
