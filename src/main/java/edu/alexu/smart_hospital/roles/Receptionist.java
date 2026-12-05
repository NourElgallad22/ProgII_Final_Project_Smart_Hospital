package edu.alexu.smart_hospital.roles;

public class Receptionist extends Users {

    public Receptionist(String id, String name, String phone, String username, String password, Roles role) {
        super(id, name, phone, username, password, Roles.RECEPTIONIST);
    }

    @Override
    public boolean canLogin() {
        return true;
    }
    
}
