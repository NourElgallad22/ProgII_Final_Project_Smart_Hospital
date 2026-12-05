package edu.alexu.smart_hospital.pattern;

import edu.alexu.smart_hospital.exception.UnauthorizedAccess;
import edu.alexu.smart_hospital.roles.Users;

public class BaseUserAccess implements UserAccess{

    protected final Users user;

    public BaseUserAccess(Users user) {
        this.user = user;
    }
    
    @Override
    public Users getUser() {
        return user;
    }

    @Override
    public void checkCanManageDoc() throws UnauthorizedAccess {
        throw new UnauthorizedAccess("Access Denied: Only Admins can manage doctors and departments.");
    }

    @Override
    public void checkCanManagePatients() throws UnauthorizedAccess {
        throw new UnauthorizedAccess("Access Denied: Only Admins and Receptionists can manage patients.");
    }
}
