package com.clinic.repository;

import com.clinic.model.ClinicSettings;
import com.clinic.pattern.FileStorageAdapter;
import java.nio.file.Path;

/**
 * JSON repository for ClinicSettings.
 */
public class JsonSettingsRepository {

  private final FileStorageAdapter storage;
  private final Path filePath;

  public JsonSettingsRepository(FileStorageAdapter storage, Path filePath) {
    this.storage = storage;
    this.filePath = filePath;
  }

  public ClinicSettings load() {
    return storage.readObject(filePath, ClinicSettings.class).orElseGet(ClinicSettings::new);
  }

  public void save(ClinicSettings settings) {
    storage.writeObject(filePath, settings);
  }
}
