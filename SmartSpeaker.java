package com.mycompany.omnihomemanager;

/**
 
 * @author Arda KILIC
 */
public class SmartSpeaker extends SmartDevice {
    private int volume;
    private String currentMedia;

    public SmartSpeaker(String id, String name, String roomName) {
        super(id, name, roomName);
        this.volume = 50; 
        this.currentMedia = "None";
    }

    @Override
    public String[] getAvailableActions() {
        return new String[]{"PLAY", "STOP"};
    }

    @Override
    public void performAction(String action) {
        if (action.equalsIgnoreCase("PLAY")) {
            setOn(true);
            this.currentMedia = "Radio/Music Active";
            System.out.println(">>> [OUTPUT]: " + getName() + " has started playing. Volume Level: " + volume);
            updateStatus(true, getName() + " is playing music.");
        } else if (action.equalsIgnoreCase("STOP")) {
            setOn(false);
            this.currentMedia = "None";
            System.out.println(">>> [OUTPUT]: " + getName() + " has stopped.");
            updateStatus(false, getName() + " has been muted.");
        }
    }

    public void setVolume(int level) {
        if (level >= 0 && level <= 100) {
            this.volume = level;
            System.out.println(">>> [OUTPUT]: " + getName() + " volume level set to " + level + ".");
        }
    }

    public int getVolume() { return volume; }
    public String getCurrentMedia() { return currentMedia; }

    @Override
    public String toString() {
        return super.toString() + ", Volume: " + volume + ", Media: " + currentMedia;
    }
}