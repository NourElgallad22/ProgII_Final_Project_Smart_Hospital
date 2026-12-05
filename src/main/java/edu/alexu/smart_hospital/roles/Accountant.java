package edu.alexu.smart_hospital.roles;

public class Accountant extends Users {

    public Accountant(String id, String name, String phone, String username, String password, Roles role) {
        super(id, name, phone, username, password, Roles.ACCOUNTANT);
    }

    @Override
    public boolean canLogin() {
        return true;
    }
    
}
