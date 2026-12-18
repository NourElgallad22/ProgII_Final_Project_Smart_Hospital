/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.repository.Repository;
import java.util.List;
/**
 *
 * @author layla-bahey
 */
public class PriceCatalog {
    private final Repository<PriceCatalogEntry, String> repo;

    public PriceCatalog(Repository<PriceCatalogEntry, String> repo) {
        this.repo = repo;
    }

    public PriceCatalogEntry addService(UserAccess user, String name, String category, double price) throws HospitalException {
        user.checkCanManageDoc();
        if (name == null || name.isBlank()) {
            throw new ValidationException("Service name is required.");
        }
        if (category == null || category.isBlank()) {
            throw new ValidationException("Category must be selected.");
        }
        if (price < 0) {
            throw new ValidationException("Price cannot be negative.");
        }
        boolean nameExists = repo.findAll().stream().anyMatch(e -> name.equalsIgnoreCase(e.getName()));
        if (nameExists) {
            throw new ValidationException("Service '" + name + "' already exists.");
        }
        
        String newId = "SV-" + (101 + repo.findAll().size());
        PriceCatalogEntry entry = new PriceCatalogEntry(newId, name, category, price);
        repo.save(entry);
        return entry;
    }
    
    public PriceCatalogEntry updateService(UserAccess user, String id, String name, String category, double price) 
            throws HospitalException {
        user.checkCanManageBilling();
        PriceCatalogEntry entry = repo.findByID(id).orElseThrow(() -> new EntityNotFound("Service " + id + " not found."));
        if (name == null || name.isBlank()) {
            throw new ValidationException("Service name is required.");
        }
        if (price < 0) {
            throw new ValidationException("Price cannot be negative.");
        }
        entry.setName(name);
        entry.setCategory(category);
        entry.setPrice(price);
        repo.save(entry);
        return entry;
    }
    public void setServiceStatus(UserAccess user, String id, boolean active) throws HospitalException {
        user.checkCanManageBilling();
        PriceCatalogEntry entry = repo.findByID(id).orElseThrow(() -> new EntityNotFound("Service " + id + " not found."));
        entry.setActive(active);
        repo.save(entry);
    }

    public PriceCatalogEntry getActiveService(String id) throws HospitalException {
        PriceCatalogEntry entry = repo.findByID(id).orElseThrow(() -> new EntityNotFound("Service " + id + " not found."));
        if (!entry.isActive()) {
            throw new ValidationException("Service " + entry.getName() + " is currently unavailable.");
        }
        return entry;
    }

    public List<PriceCatalogEntry> getAllServices() throws StorageException {
        return repo.findAll();
    }
}

