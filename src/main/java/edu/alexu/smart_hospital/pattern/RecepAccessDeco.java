package edu.alexu.smart_hospital.pattern;

import edu.alexu.smart_hospital.exception.UnauthorizedAccess;

public class RecepAccessDeco extends UserAccessDecorator {

    public RecepAccessDeco(UserAccess wrapped) {
        super(wrapped);
    }

    @Override
    public void checkCanManagePatients() throws UnauthorizedAccess {
        // Permitted for Receptionist
    }

    @Override
    public void checkCanManageAppointments() throws UnauthorizedAccess {
        // Permitted for Receptionist
    }
    
    
}
