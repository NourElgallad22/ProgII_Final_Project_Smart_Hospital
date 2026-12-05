package edu.alexu.smart_hospital.service;

import edu.alexu.smart_hospital.Departments.*;
import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.pattern.*;
import edu.alexu.smart_hospital.repository.Repository;
import java.util.List;

public class DepService {
    private final Repository<Department,String> deptRepo;

    public DepService(Repository<Department, String> deptRepo) throws ValidationException {
        this.deptRepo = deptRepo;
        seeDefaultDep();
    }
    
    private void seeDefaultDep() throws ValidationException {
        try {
            if(deptRepo.findAll().isEmpty()) {
                deptRepo.save(DepFactory.createDep("DEP-01","Cardiology"));
            } 
        } catch (StorageException e) {
            throw new IllegalStateException("Failed to initialize default departments.",e);
        }
    }
    
    public Department addDep(UserAccess user,String name) throws HospitalException {
        user.checkCanManageDoc();
        if(name == null || name.isBlank()) throw new ValidationException("Department name cannot be empty.");
        boolean exists = deptRepo.findAll().stream().anyMatch(d -> d.getName().equalsIgnoreCase(name.trim()));
        if(exists) throw new ValidationException("Department '"+name+"' already exists.");
        String newId = "DEP-"+String.format("%02d",deptRepo.findAll().size()+1);
        Department newDept = DepFactory.createDep(newId,name);
        deptRepo.save(newDept);
        return newDept;
    }
    
    public List<Department> getAllDep() throws StorageException {
        return deptRepo.findAll();
    }
    
    public Department getDepByID(String id) throws HospitalException {
        return deptRepo.findByID(id).orElseThrow(() -> new EntityNotFound("Department not found: "+id));
    }
}
