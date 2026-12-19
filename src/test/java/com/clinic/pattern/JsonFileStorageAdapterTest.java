package com.clinic.pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.clinic.model.Appointment;
import com.clinic.model.ClinicSettings;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Tests atomic JSON writes and graceful recovery from malformed JSON files.
 */
class JsonFileStorageAdapterTest {

  @TempDir
  Path tempDir;

  @Test
  void recoversGracefullyFromCorruptedJsonListAndCreatesBackup() throws IOException {
    Path file = tempDir.resolve("appointments.json");
    Files.writeString(file, "[{\"id\":\"APT-1\",\"endTime\":\"10", StandardCharsets.UTF_8);

    JsonFileStorageAdapter adapter = new JsonFileStorageAdapter();
    List<Appointment> result = adapter.readList(
        file, new TypeToken<List<Appointment>>() { }.getType());

    assertTrue(result.isEmpty());
    assertFalse(Files.exists(file));
    assertTrue(Files.exists(tempDir.resolve("appointments.json.corrupt.bak")));
  }

  @Test
  void recoversGracefullyFromCorruptedJsonObjectAndWritesAtomically() throws IOException {
    Path file = tempDir.resolve("settings.json");
    Files.writeString(file, "{\"clinicName\":", StandardCharsets.UTF_8);

    JsonFileStorageAdapter adapter = new JsonFileStorageAdapter();
    Optional<ClinicSettings> loaded = adapter.readObject(file, ClinicSettings.class);
    assertTrue(loaded.isEmpty());
    assertTrue(Files.exists(tempDir.resolve("settings.json.corrupt.bak")));

    adapter.writeObject(file, new ClinicSettings("Safe Clinic", 30, "PKR "));
    Optional<ClinicSettings> reloaded = adapter.readObject(file, ClinicSettings.class);
    assertTrue(reloaded.isPresent());
    assertEquals("Safe Clinic", reloaded.get().getClinicName());
    assertFalse(Files.exists(tempDir.resolve("settings.json.tmp")));
  }
}
