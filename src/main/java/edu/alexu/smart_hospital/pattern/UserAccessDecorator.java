package edu.alexu.smart_hospital.pattern;

import edu.alexu.smart_hospital.exception.UnauthorizedAccess;
import edu.alexu.smart_hospital.roles.Users;

public abstract class UserAccessDecorator implements UserAccess {
    protected final UserAccess wrapped;

    public UserAccessDecorator(UserAccess wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public void checkCanManageBilling() throws UnauthorizedAccess {
        wrapped.checkCanManageBilling();
    }

    @Override
    public void checkCanDispense() throws UnauthorizedAccess {
        wrapped.checkCanDispense();
    }

    @Override
    public void checkCanConsult() throws UnauthorizedAccess {
        wrapped.checkCanConsult();
    }

    @Override
    public void checkCanManageAppointments() throws UnauthorizedAccess {
        wrapped.checkCanManageAppointments();
    }

    @Override
    public void checkCanManagePatients() throws UnauthorizedAccess {
        wrapped.checkCanManagePatients();
    }

    @Override
    public void checkCanManageDoc() throws UnauthorizedAccess {
        wrapped.checkCanManageDoc();
    }

    @Override
    public Users getUser() {
        return wrapped.getUser();
    }
    
    
}
