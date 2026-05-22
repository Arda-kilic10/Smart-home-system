package com.mycompany.omnihomemanager;

public class FamilyMember extends User {

    public FamilyMember(String username, String password) {
        super(username, password, "FamilyMember");
    }

    @Override
    public boolean canControlDevice() {
        return true; 
    }

    @Override
    public boolean canAddDevice() {
        // ARTIK CİHAZ VE ODA EKLEYEBİLİR
        return true; 
    }

    @Override
    public boolean canViewLogs() {
        return true;
    }

    @Override
    public boolean canManageUsers() {
        // Kullanıcı yönetimi hala sadece HomeOwner'da kalsın
        return false;
    }

    @Override
    public String toString() {
        return getUsername() + "," + getPassword() + "," + getRole();
    }
}