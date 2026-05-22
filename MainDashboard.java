package com.mycompany.omnihomemanager;

import javax.swing.*;
import java.awt.*;
import java.util.UUID;
import java.util.List;


public class MainDashboard extends JFrame implements HomeUpdateListener {
    private SmartHomeManager manager;
    private DefaultListModel<String> deviceModel = new DefaultListModel<>();
    private DefaultListModel<String> roomModel = new DefaultListModel<>();
    private DefaultListModel<String> userModel = new DefaultListModel<>();
    private DefaultListModel<String> ruleModel = new DefaultListModel<>();
    private JList<String> userList, roomList, ruleList;
    private JPanel deviceGridPanel;
    private JLabel lblCurrentUser;

    public MainDashboard(SmartHomeManager manager) {
        this.manager = manager;
        this.manager.setUpdateListener(this);
        setTitle("OmniHomeManager - Smart Home Control Panel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 850);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        setupUI();
        refreshAllData();
        if (roomModel.getSize() > 0) roomList.setSelectedIndex(0);
    }

    @Override
    public void onDataChanged() { refreshAllData(); }

    private void setupUI() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(45, 52, 54));
        lblCurrentUser = new JLabel("Current User: Waiting...");
        lblCurrentUser.setForeground(Color.WHITE);
        lblCurrentUser.setFont(new Font("Segoe UI", Font.BOLD, 15));
        topPanel.add(lblCurrentUser);
        add(topPanel, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        mainPanel.add(createSectionPanel("Devices", deviceModel, new Color(227, 242, 253), "device"));
        mainPanel.add(createSectionPanel("Rooms", roomModel, new Color(241, 248, 233), "room"));
        mainPanel.add(createSectionPanel("Users", userModel, new Color(255, 243, 224), "user"));
        mainPanel.add(createSectionPanel("Automations", ruleModel, new Color(243, 229, 245), "rule"));
        add(mainPanel, BorderLayout.CENTER);

        roomList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) refreshDevicesBySelectedRoom(); });
    }

    private JPanel createSectionPanel(String title, DefaultListModel<String> model, Color bgColor, String type) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createTitledBorder(title));

        if (type.equals("device")) {
            deviceGridPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            deviceGridPanel.setBackground(bgColor);
            panel.add(new JScrollPane(deviceGridPanel), BorderLayout.CENTER);
        } else {
            JList<String> list = new JList<>(model);
            if (type.equals("user")) this.userList = list;
            else if (type.equals("room")) this.roomList = list;
            else if (type.equals("rule")) this.ruleList = list;
            panel.add(new JScrollPane(list), BorderLayout.CENTER);
        }

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        controls.setOpaque(false);
        JButton btnAdd = new JButton("Add"), btnEdit = new JButton("Edit"), btnRem = new JButton("Remove");
        btnAdd.addActionListener(e -> handleAddAction(type));
        btnEdit.addActionListener(e -> handleEditAction(type));
        btnRem.addActionListener(e -> handleRemoveAction(type));
        controls.add(btnAdd); controls.add(btnEdit); controls.add(btnRem);

        if (type.equals("user")) {
            JButton btnLogin = new JButton("Login");
            btnLogin.setBackground(new Color(255, 193, 7));
            btnLogin.addActionListener(e -> handleSwitchUser());
            controls.add(btnLogin);
        }
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    private void handleAddAction(String type) {
        if (type.equals("user")) showAddUserDialog();
        else if (type.equals("room")) showAddRoomDialog();
        else if (type.equals("device")) showAddDeviceDialog();
        else if (type.equals("rule")) showAddRuleDialog();
    }

    private void handleEditAction(String type) {
        try {
            if (type.equals("device")) {
                String id = JOptionPane.showInputDialog(this, "ID to Edit:");
                if (id == null) return;
                JTextField n = new JTextField(); JComboBox<String> t = new JComboBox<>(new String[]{"Light", "Camera", "Thermostat", "SmartSpeaker", "DoorLock"});
                Object[] msg = {"Name:", n, "Type:", t};
                if (JOptionPane.showConfirmDialog(this, msg, "Edit", 2) == 0) manager.updateDeviceDetails(id, n.getText(), (String)t.getSelectedItem());
            } else if (type.equals("user")) {
                String sel = userList.getSelectedValue(); if (sel == null) return;
                String old = sel.split(" \\(")[0];
                JTextField n = new JTextField(old); JComboBox<String> r = new JComboBox<>(new String[]{"HomeOwner", "FamilyMember", "Guest"});
                if (JOptionPane.showConfirmDialog(this, new Object[]{"New Name:", n, "Role:", r}, "Edit", 2) == 0) manager.updateUserDetails(old, n.getText(), (String)r.getSelectedItem());
            } else if (type.equals("room")) {
                String sel = roomList.getSelectedValue();
                if (sel != null) {
                    String cleanName = sel.split(" \\(")[0].trim();
                    String n = JOptionPane.showInputDialog(this, "New Name:", cleanName);
                    if (n != null) manager.updateRoomName(cleanName, n);
                }
            } else if (type.equals("rule")) {
                String sel = ruleList.getSelectedValue(); if (sel == null) return;
                AutomationRule cur = manager.getRules().stream().filter(r -> r.getRuleName().equals(sel)).findFirst().get();
                JTextField n = new JTextField(sel), tr = new JTextField(cur.getTriggerValue()), tid = new JTextField(cur.getTargetDeviceId()), act = new JTextField(cur.getTargetAction());
                JComboBox<String> ty = new JComboBox<>(new String[]{"TIME", "STATUS"}); ty.setSelectedItem(cur.getRuleType());
                if (JOptionPane.showConfirmDialog(this, new Object[]{"Name:", n, "Type:", ty, "Trigger:", tr, "Target ID:", tid, "Action:", act}, "Edit", 2) == 0)
                    manager.updateAutomationRule(sel, n.getText(), (String)ty.getSelectedItem(), tr.getText(), tid.getText(), act.getText());
            }
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void handleRemoveAction(String type) {
        try {
            if (type.equals("device")) { 
                String id = JOptionPane.showInputDialog("ID:"); 
                if (id != null) manager.removeDevice(id); 
            }
            else if (type.equals("user")) { 
                String s = userList.getSelectedValue(); 
                if (s != null) manager.removeUser(s.split(" \\(")[0]); 
            }
            else if (type.equals("room")) { 
                String s = roomList.getSelectedValue(); 
                if (s != null) { 
                    String cleanRoom = s.split(" \\(")[0].trim();
                    // Updated to use the manager method for authorization checks[cite: 13, 21]
                    manager.removeRoom(cleanRoom); 
                } 
            }
            else if (type.equals("rule")) { 
                String s = ruleList.getSelectedValue(); 
                if (s != null) manager.removeAutomationRule(s); 
            }
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void showAddUserDialog() {
        JTextField n = new JTextField(); JPasswordField p = new JPasswordField(); JComboBox<String> r = new JComboBox<>(new String[]{"HomeOwner", "FamilyMember", "Guest"});
        if (JOptionPane.showConfirmDialog(this, new Object[]{"Name:", n, "Password:", p, "Role:", r}, "New User", 2) == 0) {
            try { User u = r.getSelectedItem().equals("HomeOwner") ? new HomeOwner(n.getText(), new String(p.getPassword())) :
                    r.getSelectedItem().equals("FamilyMember") ? new FamilyMember(n.getText(), new String(p.getPassword())) : new Guest(n.getText(), new String(p.getPassword()));
                manager.registerUser(u); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        }
    }

    private void showAddDeviceDialog() {
        String sel = roomList.getSelectedValue(); if (sel == null) return;
        String rm = sel.split(" \\(")[0].trim();
        JTextField n = new JTextField(); JComboBox<String> t = new JComboBox<>(new String[]{"Light", "Camera", "Thermostat", "SmartSpeaker", "DoorLock"});
        if (JOptionPane.showConfirmDialog(this, new Object[]{"Name:", n, "Type:", t}, "Add Device", 2) == 0) {
            try { String id = UUID.randomUUID().toString().substring(0, 5);
                SmartDevice d = t.getSelectedItem().equals("Camera") ? new Camera(id, n.getText(), rm, "1080p") :
                        t.getSelectedItem().equals("Thermostat") ? new Thermostat(id, n.getText(), rm) :
                        t.getSelectedItem().equals("SmartSpeaker") ? new SmartSpeaker(id, n.getText(), rm) :
                        t.getSelectedItem().equals("DoorLock") ? new DoorLock(id, n.getText(), rm) : new Light(id, n.getText(), rm);
                manager.addDevice(d); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        }
    }

    private void showAddRoomDialog() {
        String n = JOptionPane.showInputDialog("Room Name:");
        if (n != null && !n.isEmpty()) { try { manager.addRoom(new Room(n.trim())); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); } }
    }

    private void showAddRuleDialog() {
        JTextField n = new JTextField(); JComboBox<String> ty = new JComboBox<>(new String[]{"TIME", "STATUS"});
        List<SmartDevice> devs = manager.getAllDevices(); if (devs.isEmpty()) return;
        String[] dList = devs.stream().map(d -> d.getId() + " - " + d.getName()).toArray(String[]::new);
        JTextField tf = new JTextField("22:30"); JComboBox<String> sdb = new JComboBox<>(dList), sab = new JComboBox<>(), tdb = new JComboBox<>(dList), tab = new JComboBox<>();
        sdb.addActionListener(e -> updateActionModel(sdb, sab)); tdb.addActionListener(e -> updateActionModel(tdb, tab));
        updateActionModel(sdb, sab); updateActionModel(tdb, tab);
        JPanel p = new JPanel(); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(new JLabel("Name:")); p.add(n); p.add(new JLabel("Type:")); p.add(ty);
        JPanel dp = new JPanel(new CardLayout()); dp.add(tf, "TIME"); JPanel sp = new JPanel(new GridLayout(2, 2)); sp.add(new JLabel("Device:")); sp.add(sdb); sp.add(new JLabel("Status:")); sp.add(sab); dp.add(sp, "STATUS");
        p.add(dp); p.add(new JLabel("Target:")); p.add(tdb); p.add(tab);
        ty.addActionListener(e -> ((CardLayout)dp.getLayout()).show(dp, (String)ty.getSelectedItem()));
        if (JOptionPane.showConfirmDialog(this, p, "Rule", 2) == 0) {
            try { String tr = ty.getSelectedItem().equals("TIME") ? tf.getText() : ((String)sdb.getSelectedItem()).split(" - ")[0] + ":" + sab.getSelectedItem();
                manager.addAutomationRule(new AutomationRule(n.getText(), (String)ty.getSelectedItem(), tr, ((String)tdb.getSelectedItem()).split(" - ")[0], (String)tab.getSelectedItem())); } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        }
    }

    private void updateActionModel(JComboBox<String> db, JComboBox<String> ab) {
        String id = ((String)db.getSelectedItem()).split(" - ")[0];
        manager.getAllDevices().stream().filter(d -> d.getId().equals(id)).findFirst().ifPresent(d -> ab.setModel(new DefaultComboBoxModel<>(d.getAvailableActions())));
    }

    public void refreshAllData() {
        String selectedRoom = roomList != null ? roomList.getSelectedValue() : null;
        String selectedUser = userList != null ? userList.getSelectedValue() : null;
        String selectedRule = ruleList != null ? ruleList.getSelectedValue() : null;

        userModel.clear();
        manager.getUsers().forEach(u -> userModel.addElement(u.getUsername() + " (" + u.getRole() + ")"));

        roomModel.clear();
        for (Room r : manager.getRooms()) {
            String roomName = r.getName().trim();
            long count = manager.getAllDevices().stream()
                                .filter(d -> d.getRoomName().trim().equalsIgnoreCase(roomName))
                                .count();
            roomModel.addElement(roomName + " (" + count + " Devices)");
        }

        ruleModel.clear();
        manager.getRules().forEach(r -> ruleModel.addElement(r.getRuleName()));

        if (selectedRoom != null && roomModel.contains(selectedRoom)) {
            roomList.setSelectedValue(selectedRoom, true);
        } else if (roomModel.getSize() > 0 && roomList.getSelectedIndex() == -1) {
            roomList.setSelectedIndex(0);
        }

        if (selectedUser != null && userModel.contains(selectedUser)) {
            userList.setSelectedValue(selectedUser, true);
        }

        if (selectedRule != null && ruleModel.contains(selectedRule)) {
            ruleList.setSelectedValue(selectedRule, true);
        }

        updateHeader();
        refreshDevicesBySelectedRoom();
    }

    public void refreshDevicesBySelectedRoom() {
        String selection = roomList.getSelectedValue(); 
        if (deviceGridPanel == null || selection == null) return;
        
        String rm = selection.split(" \\(")[0].trim();
        
        deviceGridPanel.removeAll();
        manager.getAllDevices().stream()
                .filter(d -> d.getRoomName().trim().equalsIgnoreCase(rm))
                .forEach(d -> {
            JButton b = new JButton(); 
            updateButtonStyle(b, d);
            b.addActionListener(e -> { 
                try { 
                    manager.controlDevice(d.getId(), d.isOn() ? 
                        (d instanceof Camera ? "STOP" : d instanceof DoorLock ? "LOCK" : d instanceof SmartSpeaker ? "STOP" : "OFF") : 
                        (d instanceof Camera ? "RECORD" : d instanceof DoorLock ? "UNLOCK" : d instanceof SmartSpeaker ? "PLAY" : "ON")); 
                } catch (Exception ex) {} 
            });
            deviceGridPanel.add(b);
        });
        deviceGridPanel.revalidate(); deviceGridPanel.repaint();
    }

    private void updateHeader() { if (manager.getCurrentUser() != null) lblCurrentUser.setText("Active: " + manager.getCurrentUser().getUsername()); }
    
    private void updateButtonStyle(JButton b, SmartDevice d) {
        String status = d.isOn() ? "ON" : "OFF";
        if (d instanceof DoorLock) status = d.isOn() ? "UNLOCKED" : "LOCKED";
        b.setText("<html><center><b>" + d.getName() + "</b><br><small>ID: " + d.getId() + "</small><br>" + status + "</center></html>");
        b.setBackground(d.isOn() ? new Color(144, 238, 144) : new Color(255, 182, 193));
        b.setPreferredSize(new Dimension(140, 95));
    }
    
    private void handleSwitchUser() {
        String s = userList.getSelectedValue(); if (s == null) return;
        JPasswordField pf = new JPasswordField();
        if (JOptionPane.showConfirmDialog(this, pf, "Password", 2) == 0) { 
            if (manager.login(s.split(" \\(")[0], new String(pf.getPassword()))) refreshAllData(); 
            else JOptionPane.showMessageDialog(this, "Error!"); 
        }
    }
}