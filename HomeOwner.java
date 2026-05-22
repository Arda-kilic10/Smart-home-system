
package com.mycompany.omnihomemanager;

public class HomeOwner extends User {

   
    public HomeOwner(String username, String password) {
        super(username, password, "HomeOwner");
    }

    @Override
    public boolean canControlDevice() { return true; }

    @Override
    public boolean canAddDevice() { return true; }

    @Override
    public boolean canViewLogs() { return true; }

    @Override
    public boolean canManageUsers() { return true; }
}