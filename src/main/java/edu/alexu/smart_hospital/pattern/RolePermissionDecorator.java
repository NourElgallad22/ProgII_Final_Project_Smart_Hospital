package edu.alexu.smart_hospital.pattern;

import edu.alexu.smart_hospital.exception.UnauthorizedAccess;
import edu.alexu.smart_hospital.roles.*;

public class RolePermissionDecorator implements UserAccess{

    private final UserAccess access;

    public RolePermissionDecorator(UserAccess access) {
        this.access = access;
    }
    
    @Override
    public Users getUser() {
        return access.getUser();
    }

    @Override
    public void checkCanManageDoc() throws UnauthorizedAccess {
        if(getUser().getRole() == Roles.ADMIN) {
            return;
        } 
        access.checkCanManageDoc();
    }

    @Override
    public void checkCanManagePatients() throws UnauthorizedAccess {
        Roles role = getUser().getRole();
        if(role == Roles.ADMIN || role == Roles.RECEPTIONIST) {
            return;
        }
        access.checkCanManagePatients();
    }
    
    @Override
    public void checkCanConsult() throws UnauthorizedAccess {
        if(getUser().getRole() == Roles.DOCTOR) {
            return;
        }
        access.checkCanConsult();
    }
    
    @Override
    public void checkCanDispense() throws UnauthorizedAccess {
        if(getUser().getRole() == Roles.PHARMACIST) {
            return;
        }
        access.checkCanDispense();
    }
    
    @Override
    public void checkCanManageBilling() throws UnauthorizedAccess {
        if(getUser().getRole() == Roles.ACCOUNTANT) {
            return;
        }
        access.checkCanManageBilling();
    }
    
    @Override
    public void checkCanManageAppointments() throws UnauthorizedAccess {
        Roles role = getUser().getRole();
        if(role == Roles.ADMIN || role == Roles.RECEPTIONIST) {
            return;
        }
        access.checkCanManageAppointments();
    }
    
}
