package edu.alexu.smart_hospital.pattern;

import edu.alexu.smart_hospital.exception.UnauthorizedAccess;

public class AdminAccessDeco extends UserAccessDecorator{

    public AdminAccessDeco(UserAccess wrapped) {
        super(wrapped);
    }

    @Override
    public void checkCanManageDoc() throws UnauthorizedAccess {
        // Permitted for Admin
    }

    @Override
    public void checkCanManagePatients() throws UnauthorizedAccess {
        // Permitted for Admin
    }

    @Override
    public void checkCanManageAppointments() throws UnauthorizedAccess {
        // Permitted for Admin
    }
    
    
}
