package edu.alexu.smart_hospital.pattern;

import edu.alexu.smart_hospital.exception.UnauthorizedAccess;
import edu.alexu.smart_hospital.roles.Users;

public interface UserAccess {
    Users getUser();
    void checkCanManageDoc() throws UnauthorizedAccess;
    void checkCanManagePatients() throws UnauthorizedAccess;
    void checkCanManageAppointments() throws UnauthorizedAccess; 
    void checkCanConsult() throws UnauthorizedAccess;
    void checkCanDispense() throws UnauthorizedAccess;
    void checkCanManageBilling() throws UnauthorizedAccess;
}
