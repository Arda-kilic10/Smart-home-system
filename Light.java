package com.mycompany.omnihomemanager;

/**
 * @author Arda KILIC
 */
public class Light extends SmartDevice {
    private int brightness;

    public Light(String id, String name, String roomName) {
        super(id, name, roomName);
        this.brightness = 100; 
    }

    @Override
    public String[] getAvailableActions() {
        return new String[]{"ON", "OFF"};
    }

    @Override
    public void performAction(String action) {
        if (action.equalsIgnoreCase("ON")) {
            setOn(true);
            System.out.println(">>> [OUTPUT]: " + getName() + " The light was turned on. [Brightness: %" + brightness + "]");
        } else if (action.equalsIgnoreCase("OFF")) {
            setOn(false);
            System.out.println(">>> [OUTPUT]: " + getName() + " The light was turned off.");
        }
    }

    public int getBrightness() { return brightness; }
    public void setBrightness(int brightness) {
        if (brightness >= 0 && brightness <= 100) {
            this.brightness = brightness;
        }
    }
}