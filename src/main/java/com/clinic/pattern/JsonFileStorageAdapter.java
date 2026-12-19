package com.clinic.pattern;

import com.clinic.exception.StorageException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JSON file storage adapter backed by Gson and Java NIO with atomic writes and safe recovery.
 */
public class JsonFileStorageAdapter implements FileStorageAdapter {

  private static final Logger LOG = LoggerFactory.getLogger(JsonFileStorageAdapter.class);

  private final Gson gson;

  public JsonFileStorageAdapter() {
    this.gson = createGson();
  }

  private Gson createGson() {
    JsonSerializer<LocalDate> dateSer = (src, t, ctx) -> new JsonPrimitive(src.toString());
    JsonDeserializer<LocalDate> dateDes = (json, t, ctx) -> LocalDate.parse(json.getAsString());
    JsonSerializer<LocalTime> timeSer = (src, t, ctx) -> new JsonPrimitive(src.toString());
    JsonDeserializer<LocalTime> timeDes = (json, t, ctx) -> LocalTime.parse(json.getAsString());
    return new GsonBuilder()
        .registerTypeAdapter(LocalDate.class, dateSer)
        .registerTypeAdapter(LocalDate.class, dateDes)
        .registerTypeAdapter(LocalTime.class, timeSer)
        .registerTypeAdapter(LocalTime.class, timeDes)
        .setPrettyPrinting()
        .create();
  }

  @Override
  public <T> List<T> readList(Path path, Type listType) {
    if (!Files.exists(path)) {
      return new ArrayList<>();
    }
    try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
      List<T> loaded = gson.fromJson(reader, listType);
      return loaded == null ? new ArrayList<>() : new ArrayList<>(loaded);
    } catch (JsonParseException ex) {
      LOG.error("Corrupted JSON list in {} — backing up and recovering empty list", path, ex);
      backupCorruptedFile(path);
      return new ArrayList<>();
    } catch (IOException | RuntimeException ex) {
      LOG.error("Failed to read JSON list from {}", path, ex);
      throw new StorageException("Could not read data file: " + path.getFileName(), ex);
    }
  }

  @Override
  public <T> void writeList(Path path, List<T> items) {
    writeJson(path, items);
  }

  @Override
  public <T> Optional<T> readObject(Path path, Class<T> clazz) {
    if (!Files.exists(path)) {
      return Optional.empty();
    }
    try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
      return Optional.ofNullable(gson.fromJson(reader, clazz));
    } catch (JsonParseException ex) {
      LOG.error("Corrupted JSON object in {} — backing up and using defaults", path, ex);
      backupCorruptedFile(path);
      return Optional.empty();
    } catch (IOException | RuntimeException ex) {
      LOG.error("Failed to read JSON object from {}", path, ex);
      throw new StorageException("Could not read settings file: " + path.getFileName(), ex);
    }
  }

  @Override
  public <T> void writeObject(Path path, T object) {
    writeJson(path, object);
  }

  private void writeJson(Path path, Object data) {
    try {
      Path parent = path.getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }
      Path tempFile = path.resolveSibling(path.getFileName() + ".tmp");
      try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
        gson.toJson(data, writer);
      }
      Files.move(tempFile, path, StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException ex) {
      LOG.error("Failed to write JSON to {}", path, ex);
      throw new StorageException("Could not save data file: " + path.getFileName(), ex);
    }
  }

  private void backupCorruptedFile(Path path) {
    try {
      Path backup = path.resolveSibling(path.getFileName() + ".corrupt.bak");
      Files.move(path, backup, StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException ex) {
      LOG.warn("Could not move corrupted file {} to backup", path, ex);
    }
  }
}
