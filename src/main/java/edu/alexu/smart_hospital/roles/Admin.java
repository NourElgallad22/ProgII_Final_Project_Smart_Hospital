package edu.alexu.smart_hospital.roles;

public class Admin extends Users {

    public Admin(String id, String name, String phone, String username, String password, Roles role) {
        super(id, name, phone, username, password, Roles.ADMIN);
    }

    @Override
    public boolean canLogin() {
        return true;
    }
    
}
