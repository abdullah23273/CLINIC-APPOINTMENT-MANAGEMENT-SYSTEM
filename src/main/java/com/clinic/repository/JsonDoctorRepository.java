package com.clinic.repository;

import com.clinic.model.Doctor;
import com.clinic.pattern.FileStorageAdapter;
import com.google.gson.reflect.TypeToken;
import java.nio.file.Path;
import java.util.List;

/**
 * JSON repository for Doctor entities.
 */
public class JsonDoctorRepository extends JsonListRepository<Doctor, String> {

  public JsonDoctorRepository(FileStorageAdapter storage, Path filePath) {
    super(storage, filePath, new TypeToken<List<Doctor>>() { }.getType());
  }

  @Override
  protected String extractId(Doctor entity) {
    return entity.getId();
  }
}
