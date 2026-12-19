package com.clinic.pattern;

import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Adapter interface decoupling repositories from the underlying file serialization mechanism.
 */
public interface FileStorageAdapter {

  <T> List<T> readList(Path path, Type listType);

  <T> void writeList(Path path, List<T> items);

  <T> Optional<T> readObject(Path path, Class<T> clazz);

  <T> void writeObject(Path path, T object);
}
