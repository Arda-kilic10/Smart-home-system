package com.mycompany.omnihomemanager;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 
 * @author Arda KILIC
 */
public class OmniHomeManager {

    public static void main(String[] args) {
      
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.out.println("Look and feel could not be set.");
        }

       
        SmartHomeManager manager = new SmartHomeManager();

        
        System.out.println("Reading files...");
        manager.getUsers().addAll(FileHandler.loadUsers());
        manager.getRooms().addAll(FileHandler.loadRooms());
        manager.getAllDevices().addAll(FileHandler.loadDevices());
        manager.getRules().addAll(FileHandler.loadRules());

       
        User arda = null;
        for (User u : manager.getUsers()) {
            if (u.getUsername().equalsIgnoreCase("Arda")) {
                arda = u;
                break;
            }
        }

       
        if (arda == null) {
            System.out.println("Arda not found, creating a new HomeOwner...");
            arda = new HomeOwner("Arda", "123");
            manager.getUsers().add(arda);
            manager.saveData(); // Save permanently to the file
        }

       
        boolean loginSuccess = manager.login("Arda", "123");
        
        if (loginSuccess) {
            System.out.println("Log: Arda (HomeOwner) logged in automatically.");
        } else {
            System.err.println("ERROR: Automatic login failed!");
        }

        
        SwingUtilities.invokeLater(() -> {
            MainDashboard dashboard = new MainDashboard(manager);
            dashboard.setVisible(true);
            
            
            dashboard.refreshAllData();
        });
    }
}