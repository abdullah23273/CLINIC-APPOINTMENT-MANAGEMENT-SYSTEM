package com.clinic.repository;

import com.clinic.pattern.FileStorageAdapter;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * Shared JSON-backed list repository eliminating CRUD duplication across entity repositories.
 */
public abstract class JsonListRepository<T, ID> implements Repository<T, ID> {

  private final FileStorageAdapter storage;
  private final Path filePath;
  private final Type listType;

  protected JsonListRepository(FileStorageAdapter storage, Path filePath, Type listType) {
    this.storage = storage;
    this.filePath = filePath;
    this.listType = listType;
  }

  protected abstract ID extractId(T entity);

  @Override
  public T save(T entity) {
    List<T> items = storage.readList(filePath, listType);
    ID targetId = extractId(entity);
    items.removeIf(existing -> extractId(existing).equals(targetId));
    items.add(entity);
    storage.writeList(filePath, items);
    return entity;
  }

  @Override
  public Optional<T> findById(ID id) {
    return findAll().stream()
        .filter(item -> extractId(item).equals(id))
        .findFirst();
  }

  @Override
  public List<T> findAll() {
    return storage.readList(filePath, listType);
  }

  @Override
  public boolean deleteById(ID id) {
    List<T> items = storage.readList(filePath, listType);
    boolean removed = items.removeIf(item -> extractId(item).equals(id));
    if (removed) {
      storage.writeList(filePath, items);
    }
    return removed;
  }

  @Override
  public boolean existsById(ID id) {
    return findById(id).isPresent();
  }
}
