package edu.alexu.smart_hospital.repository;

import edu.alexu.smart_hospital.exception.StorageException;
import java.util.*;

public interface Repository<T,ID> {
    void save(T entity) throws StorageException;
    Optional<T> findByID(ID id) throws StorageException;
    List<T> findAll() throws StorageException;
    void delete(ID id) throws StorageException;
}
