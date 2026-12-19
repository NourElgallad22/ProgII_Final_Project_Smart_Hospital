package edu.alexu.smart_hospital.service;

import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.pattern.*;
import edu.alexu.smart_hospital.repository.Repository;
import edu.alexu.smart_hospital.roles.*;
import java.util.List;

public class Authorization {

    private final Repository<Users, String> userRepo;

    public Authorization(Repository<Users, String> userRepo) {
        this.userRepo = userRepo;
        setDefaultAdmin();
    }

    private void setDefaultAdmin() {
        try {
            if (userRepo.findAll().isEmpty()) {
                Users admin = UserFactory.createStaffUser(Roles.ADMIN, "A-123", "Nour", "01222736735", "admin", "admin123");
                userRepo.save(admin);
            }
        } catch (HospitalException e) {
            e.printStackTrace();
        }
    }

    public UserAccess login(String username, String password) throws HospitalException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new ValidationException("Username & Password cannot be empty.");
        }
        for (Users user : userRepo.findAll()) {
            if (user.canLogin() && username.equals(user.getUsername()) && password.equals(user.getPassword())) {
                return wrapWithRoleDecorator(new BaseUserAccess(user));
            }
        }
        throw new ValidationException("Invalid Username or password, or account is inactive.");
    }
    
    private UserAccess wrapWithRoleDecorator(UserAccess base) {
        switch(base.getUser().getRole()) {
            case ADMIN: return new AdminAccessDeco(base);
            case RECEPTIONIST: return new RecepAccessDeco(base);
            case DOCTOR: return new DocAccessDeco(base);
            case PHARMACIST: return new PharmAccessDeco(base);
            case ACCOUNTANT: return new AccAccessDeco(base);
            default: return base;
        }
    }

    public Users registerStaff(UserAccess user, Roles role, String name, String phone, String username, String password) throws HospitalException {
        user.checkCanManageDoc();
        if (role == null || role == Roles.DOCTOR || role == Roles.PATIENT) {
            throw new ValidationException("Invalid Staff Role Selected.");
        }
        if (name == null || name.isBlank()) {
            throw new ValidationException("Staff name is required.");
        }
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new ValidationException("Username and password are required.");
        }
        boolean exists = userRepo.findAll().stream().anyMatch(u -> username.equalsIgnoreCase(u.getUsername()));
        if (exists) {
            throw new ValidationException("Username '" + username + "' is already taken");
        }
        String newId = "U-" + (101 + userRepo.findAll().size());
        Users newStaff = UserFactory.createStaffUser(role, newId, name, phone, username, password);
        userRepo.save(newStaff);
        return newStaff;
    }

    public List<Users> getAllUsers() throws StorageException {
        return userRepo.findAll();
    }
}
