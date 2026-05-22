package com.mycompany.omnihomemanager;

public class DoorLock extends SmartDevice {
    private boolean isLocked;

    public DoorLock(String id, String name, String roomName) {
        super(id, name, roomName);
        this.isLocked = true; 
        setOn(false);         
    }

    @Override
    public String[] getAvailableActions() {
        return new String[]{"UNLOCK", "LOCK"};
    }

    @Override
    public void performAction(String action) {
        if (action.equalsIgnoreCase("UNLOCK")) {
            this.isLocked = false;
            setOn(true); 
            System.out.println(">>> [OUTPUT]: " + getName() + " is unlocked. Entry is allowed.");
            updateStatus(true, getName() + " has been unlocked.");
        } else if (action.equalsIgnoreCase("LOCK")) {
            this.isLocked = true;
            setOn(false); // Button turns red (Locked)[cite: 7]
            System.out.println(">>> [OUTPUT]: " + getName() + " has been successfully locked.");
            updateStatus(false, getName() + " has been locked.");
        }
    }

    public boolean isLocked() { return isLocked; }

    @Override
    public String toString() {
        return super.toString() + "," + isLocked;
    }
}