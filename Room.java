package com.mycompany.omnihomemanager;


import java.util.ArrayList;
import java.util.List;

public class Room {
    private String name;
    private List<SmartDevice> devices;

    public Room(String name) {
        this.name = name;
        this.devices = new ArrayList<>();
    }

    public String getName() {
        return name;
    }
    public void setName(String name) { this.name = name; }

    public List<SmartDevice> getDevices() {
        return devices;
    }

    public void addDevice(SmartDevice device) {
        devices.add(device);
    }

    public void removeDevice(SmartDevice device) {
        devices.remove(device);
    }

    @Override
    public String toString() {
        return "Room: " + name + " (Devices: " + devices.size() + ")";
    }
}

