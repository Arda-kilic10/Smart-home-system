package com.mycompany.omnihomemanager;

import java.io.*;
import java.util.*;


public class FileHandler {
    private static final String USER_FILE = "users.txt";
    private static final String ROOM_FILE = "rooms.txt";
    private static final String DEVICE_FILE = "devices.txt";
    private static final String RULE_FILE = "rules.txt";

    public static void saveAll(List<User> users, List<Room> rooms, List<SmartDevice> devices, List<AutomationRule> rules) {
       
        try (PrintWriter writer = new PrintWriter(new FileWriter(USER_FILE))) {
            for (User u : users) {
                writer.println(u.getUsername() + ";" + u.getPassword() + ";" + u.getRole());
            }
        } catch (IOException e) { e.printStackTrace(); }

        
        try (PrintWriter writer = new PrintWriter(new FileWriter(ROOM_FILE))) {
            for (Room r : rooms) {
                writer.println(r.getName());
            }
        } catch (IOException e) { e.printStackTrace(); }

        
        try (PrintWriter writer = new PrintWriter(new FileWriter(DEVICE_FILE))) {
            for (SmartDevice d : devices) {
                String type = d.getClass().getSimpleName();
                writer.println(type + ";" + d.getId() + ";" + d.getName() + ";" + d.getRoomName() + ";" + d.isOn());
            }
        } catch (IOException e) { e.printStackTrace(); }

        
        try (PrintWriter writer = new PrintWriter(new FileWriter(RULE_FILE))) {
            for (AutomationRule r : rules) {
                writer.println(r.getRuleName() + ";" + r.getRuleType() + ";" + r.getTriggerValue() + ";" + r.getTargetDeviceId() + ";" + r.getTargetAction());
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public static List<User> loadUsers() {
        List<User> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(USER_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split(";");
                if (p.length >= 3) {
                    String role = p[2].trim();
                    if (role.equalsIgnoreCase("HomeOwner")) list.add(new HomeOwner(p[0].trim(), p[1].trim()));
                    else if (role.equalsIgnoreCase("FamilyMember")) list.add(new FamilyMember(p[0].trim(), p[1].trim()));
                    else list.add(new Guest(p[0].trim(), p[1].trim()));
                }
            }
        } catch (Exception e) { System.err.println("Error while loading users: " + e.getMessage()); }
        return list;
    }

    public static List<Room> loadRooms() {
        List<Room> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(ROOM_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                list.add(new Room(line.trim()));
            }
        } catch (Exception e) { System.err.println("Error while loading rooms: " + e.getMessage()); }
        return list;
    }

    public static List<SmartDevice> loadDevices() {
        List<SmartDevice> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(DEVICE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split(";");
                if (p.length >= 5) {
                    String type = p[0].trim();
                    String id = p[1].trim();
                    String name = p[2].trim();
                    String room = p[3].trim();
                    boolean isOn = Boolean.parseBoolean(p[4].trim());

                    SmartDevice d;
                    switch (type) {
                        case "Camera": d = new Camera(id, name, room, "1080p"); break;
                        case "Thermostat": d = new Thermostat(id, name, room); break;
                        case "SmartSpeaker": d = new SmartSpeaker(id, name, room); break;
                        case "DoorLock": d = new DoorLock(id, name, room); break;
                        default: d = new Light(id, name, room); break;
                    }
                    d.setOn(isOn);
                    list.add(d);
                }
            }
        } catch (Exception e) { System.err.println("Error while loading devices: " + e.getMessage()); }
        return list;
    }

    public static List<AutomationRule> loadRules() {
        List<AutomationRule> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(RULE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.split(";");
                if (p.length >= 5) {
                    list.add(new AutomationRule(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(), p[4].trim()));
                }
            }
        } catch (Exception e) { System.err.println("Error while loading rules: " + e.getMessage()); }
        return list;
    }
}