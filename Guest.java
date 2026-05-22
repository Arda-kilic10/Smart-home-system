package com.mycompany.omnihomemanager;

public class Guest extends User {

    public Guest(String username, String password) {
        super(username, password, "Guest");
    }

    @Override
    public boolean canControlDevice() {
        
        return true; 
    }

    @Override
    public boolean canAddDevice() {
        return false;
    }

    @Override
    public boolean canViewLogs() {
        return false;
    }

    @Override
    public boolean canManageUsers() {
        return false;
    }

    @Override
    public String toString() {
        return getUsername() + "," + getPassword() + "," + getRole();
    }
}