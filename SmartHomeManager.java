package com.mycompany.omnihomemanager;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.SwingUtilities;

/**

 * @author Arda KILIC
 */
public class SmartHomeManager {
    private List<Room> rooms;
    private List<SmartDevice> allDevices;
    private List<User> users;
    private List<AutomationRule> rules;
    private User currentUser;
    private Timer automationTimer;
    private HomeUpdateListener updateListener;

    public SmartHomeManager() {
        this.rooms = new ArrayList<>();
        this.allDevices = new ArrayList<>();
        this.users = new ArrayList<>();
        this.rules = new ArrayList<>();
        this.currentUser = null;
        startTimeBasedAutomationEngine();
    }

    public void setUpdateListener(HomeUpdateListener listener) {
        this.updateListener = listener;
    }

    private void notifyUI() {
        if (updateListener != null) {
            SwingUtilities.invokeLater(() -> updateListener.onDataChanged());
        }
    }

    public void saveData() {
        FileHandler.saveAll(users, rooms, allDevices, rules);
        notifyUI();
    }

    
    private void startTimeBasedAutomationEngine() {
        automationTimer = new Timer(true);
        automationTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                String currentTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
                for (AutomationRule rule : rules) {
                    if (rule.getRuleType().equals("TIME") && rule.getTriggerValue().equals(currentTime)) {
                        try { executeRuleAction(rule); } catch (Exception e) {}
                    }
                }
            }
        }, 0, 60000);
    }

    private void checkStatusBasedRules(String sourceDeviceId, String sourceAction) {
        String triggerCondition = sourceDeviceId + ":" + sourceAction;
        for (AutomationRule rule : rules) {
            if (rule.getRuleType().equals("STATUS") && rule.getTriggerValue().equalsIgnoreCase(triggerCondition)) {
                try { executeRuleAction(rule); } catch (Exception e) {}
            }
        }
    }

    private void executeRuleAction(AutomationRule rule) throws Exception {
        SmartDevice target = findDeviceById(rule.getTargetDeviceId());
        target.performAction(rule.getTargetAction());
        saveData();
    }

   
    public boolean login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                currentUser = u;
                System.out.println(">>> [LOG]: " + u.getUsername() + " (" + u.getRole() + ") logged into the system.");
                return true;
            }
        }
        System.out.println(">>> [LOG]: Failed login attempt for: " + username);
        return false;
    }

    public void registerUser(User user) throws UnauthorizedAccessException {
        checkHomeOwnerStatus("User Registration");
        users.add(user);
        saveData();
    }

    public void removeUser(String username) throws UnauthorizedAccessException {
        checkHomeOwnerStatus("User Deletion");
        users.removeIf(u -> u.getUsername().equals(username));
        saveData();
    }

    public void updateUserDetails(String oldUsername, String newUsername, String newRole) throws UnauthorizedAccessException {
        checkHomeOwnerStatus("User Modification");
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getUsername().equals(oldUsername)) {
                String pw = users.get(i).getPassword();
                User newUser = newRole.equals("HomeOwner") ? new HomeOwner(newUsername, pw) :
                        newRole.equals("FamilyMember") ? new FamilyMember(newUsername, pw) : new Guest(newUsername, pw);
                users.set(i, newUser);
                saveData();
                return;
            }
        }
    }

    
    public void addDevice(SmartDevice device) throws UnauthorizedAccessException {
        checkAuthorizedStatus("Device Addition");
        
        allDevices.add(device);
        rooms.stream()
             .filter(r -> r.getName().equalsIgnoreCase(device.getRoomName()))
             .findFirst()
             .ifPresent(r -> r.addDevice(device));
             
        saveData(); 
    }

    public void removeDevice(String deviceId) throws UnauthorizedAccessException, DeviceNotFoundException {
        checkAuthorizedStatus("Device Removal");
        
        SmartDevice device = findDeviceById(deviceId);
        rooms.stream()
             .filter(r -> r.getName().equalsIgnoreCase(device.getRoomName()))
             .findFirst()
             .ifPresent(r -> r.removeDevice(device));
             
        allDevices.remove(device);
        saveData();
    }

    public void controlDevice(String deviceId, String action) throws UnauthorizedAccessException, DeviceNotFoundException {
        if (currentUser == null || !currentUser.canControlDevice()) {
            throw new UnauthorizedAccessException("You do not have permission to control devices!");
        }
        findDeviceById(deviceId).performAction(action);
        saveData();
        checkStatusBasedRules(deviceId, action);
    }

    public void updateDeviceDetails(String deviceId, String newName, String newType) throws UnauthorizedAccessException, DeviceNotFoundException {
        checkAuthorizedStatus("Device Modification");
        SmartDevice old = findDeviceById(deviceId);
        
        rooms.stream().filter(r -> r.getName().equalsIgnoreCase(old.getRoomName())).findFirst().ifPresent(r -> r.removeDevice(old));
        
        int idx = allDevices.indexOf(old);
        String rm = old.getRoomName();
        SmartDevice d;
        switch(newType) {
            case "Camera": d = new Camera(deviceId, newName, rm, "1080p"); break;
            case "Thermostat": d = new Thermostat(deviceId, newName, rm); break;
            case "SmartSpeaker": d = new SmartSpeaker(deviceId, newName, rm); break;
            case "DoorLock": d = new DoorLock(deviceId, newName, rm); break;
            default: d = new Light(deviceId, newName, rm); break;
        }
        
        allDevices.set(idx, d);
        rooms.stream().filter(r -> r.getName().equalsIgnoreCase(rm)).findFirst().ifPresent(r -> r.addDevice(d));
        
        saveData();
    }

    
    public void addRoom(Room room) throws UnauthorizedAccessException {
        checkAuthorizedStatus("Room Addition");
        rooms.add(room);
        saveData();
    }

   
    public void removeRoom(String roomName) throws UnauthorizedAccessException {
        checkAuthorizedStatus("Room Removal");
        
       
        rooms.removeIf(r -> r.getName().equalsIgnoreCase(roomName));
        allDevices.removeIf(d -> d.getRoomName().equalsIgnoreCase(roomName));
        
        saveData();
    }

    public void updateRoomName(String oldName, String newName) throws UnauthorizedAccessException {
        checkAuthorizedStatus("Room Modification");
        for (Room r : rooms) {
            if (r.getName().equalsIgnoreCase(oldName)) {
                r.setName(newName);
                allDevices.stream().filter(d -> d.getRoomName().equalsIgnoreCase(oldName)).forEach(d -> d.setRoomName(newName));
                saveData();
                return;
            }
        }
    }

    
    public void addAutomationRule(AutomationRule rule) throws UnauthorizedAccessException {
        checkHomeOwnerStatus("Rule Addition");
        rules.add(rule);
        saveData();
    }

    public void removeAutomationRule(String ruleName) throws UnauthorizedAccessException {
        checkHomeOwnerStatus("Rule Deletion");
        rules.removeIf(r -> r.getRuleName().equalsIgnoreCase(ruleName));
        saveData();
    }

    public void updateAutomationRule(String old, String n, String type, String trig, String tarId, String act) throws UnauthorizedAccessException {
        checkHomeOwnerStatus("Rule Modification");
        for (AutomationRule r : rules) {
            if (r.getRuleName().equalsIgnoreCase(old)) {
                r.setRuleName(n); r.setRuleType(type); r.setTriggerValue(trig);
                r.setTargetDeviceId(tarId); r.setTargetAction(act);
                saveData();
                return;
            }
        }
    }

 
    private void checkAuthorizedStatus(String act) throws UnauthorizedAccessException {
        if (currentUser == null) throw new UnauthorizedAccessException("No user is currently logged in!");
        
        String role = currentUser.getRole();
        if (!(role.equalsIgnoreCase("HomeOwner") || role.equalsIgnoreCase("FamilyMember"))) {
            throw new UnauthorizedAccessException("You do not have permission for " + act + "! Only family members can perform this action.");
        }
    }

    private void checkHomeOwnerStatus(String act) throws UnauthorizedAccessException {
        if (currentUser == null || !currentUser.getRole().equalsIgnoreCase("HomeOwner")) {
            throw new UnauthorizedAccessException("Only the HomeOwner can perform " + act + "!");
        }
    }

    private SmartDevice findDeviceById(String id) throws DeviceNotFoundException {
        return allDevices.stream().filter(d -> d.getId().equals(id)).findFirst().orElseThrow(() -> new DeviceNotFoundException("Device not found!"));
    }

    public List<User> getUsers() { return users; }
    public List<Room> getRooms() { return rooms; }
    public List<SmartDevice> getAllDevices() { return allDevices; }
    public List<AutomationRule> getRules() { return rules; }
    public User getCurrentUser() { return currentUser; }
}