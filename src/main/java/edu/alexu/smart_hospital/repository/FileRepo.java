package edu.alexu.smart_hospital.repository;

import edu.alexu.smart_hospital.exception.StorageException;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Function;

public class FileRepo<T extends Serializable,ID> implements Repository<T,ID> {

    private final Path filePath;
    private final Function<T,ID> idExtractor;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public FileRepo(String fileName, Function<T, ID> idExtractor) {
        this.filePath = Paths.get("data",fileName);
        this.idExtractor = idExtractor;
        initStorage();
    }
    
    private void initStorage() {
        try {
            if(filePath.getParent() != null) {
                Files.createDirectories(filePath.getParent());
            }
        } catch(IOException e) {
            throw new RuntimeException("Failed to initialize data directory.",e);
        }
    }
    
    @Override
    public void save(T entity) throws StorageException {
        lock.writeLock().lock();
        try {
            List<T> items = readFromFile();
            ID newID = idExtractor.apply(entity);
            items.removeIf(item -> Objects.equals(idExtractor.apply(item),newID));
            items.add(entity);
            writeToFile(items);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public Optional<T> findByID(ID id) throws StorageException {
        lock.readLock().lock();
        try {
            return readFromFile().stream().filter(item -> Objects.equals(idExtractor.apply(item),id)).findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public List<T> findAll() throws StorageException {
        lock.readLock().lock();
        try {
            return readFromFile();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public void delete(ID id) throws StorageException {
        lock.writeLock().lock();
        try {
            List<T> items = readFromFile();
            boolean removed = items.removeIf(item -> Objects.equals(idExtractor.apply(item),id));
            if(removed) {
                writeToFile(items);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    @SuppressWarnings("unchecked")
    private List<T> readFromFile() throws StorageException {
        if(!Files.exists(filePath)) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (List<T>) ois.readObject();
        } catch (EOFException e) {
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            throw new StorageException("FDailed to read data fromn "+filePath.getFileName(),e);
        }
    }
    
    private void writeToFile(List<T> items) throws StorageException {
        Path temp = Paths.get(filePath.toString() + ".tmp");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(temp.toFile()))) {
            oos.writeObject(items);
            oos.flush();
        } catch (IOException e) {
            throw new StorageException("Failed to write temporary data file",e);
        }
        try {
            Files.move(temp,filePath,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new StorageException("Failed to finalize atomic save for "+filePath.getFileName(),e);
        }
    }
}
