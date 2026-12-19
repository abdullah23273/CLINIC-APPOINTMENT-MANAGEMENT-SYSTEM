package com.clinic.repository;

import com.clinic.model.Patient;
import com.clinic.pattern.FileStorageAdapter;
import com.google.gson.reflect.TypeToken;
import java.nio.file.Path;
import java.util.List;

/**
 * JSON repository for Patient entities.
 */
public class JsonPatientRepository extends JsonListRepository<Patient, String> {

  public JsonPatientRepository(FileStorageAdapter storage, Path filePath) {
    super(storage, filePath, new TypeToken<List<Patient>>() { }.getType());
  }

  @Override
  protected String extractId(Patient entity) {
    return entity.getId();
  }
}
