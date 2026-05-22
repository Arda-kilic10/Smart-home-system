package com.mycompany.omnihomemanager;

/**
 
 * @author Arda KILIC
 */
public abstract class SmartDevice {
    private String id;
    private String name;
    private boolean isOn;
    private String roomName;

    public SmartDevice(String id, String name, String roomName) {
        this.id = id;
        this.name = name;
        this.roomName = roomName;
        this.isOn = false; 
    }

    public abstract String[] getAvailableActions();

    public abstract void performAction(String action);

    public void updateStatus(boolean status) {
        this.isOn = status;
    }

    public void updateStatus(boolean status, String logMessage) {
        this.isOn = status;
        System.out.println("Log: " + logMessage);
    }

   
    public String getId() { return id; }
    public String getName() { return name; }
    public boolean isOn() { return isOn; }
    public String getRoomName() { return roomName; }

    public void setName(String name) { this.name = name; }
    public void setOn(boolean on) { this.isOn = on; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    @Override
    public String toString() {
        return name + " [" + (isOn ? "ON" : "OFF") + "]";
    }
}