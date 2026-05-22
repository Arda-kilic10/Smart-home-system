package com.mycompany.omnihomemanager;

/**

 * @author Arda KILIC
 */
public class Thermostat extends SmartDevice {
    private double temperature;

    public Thermostat(String id, String name, String roomName) {
        super(id, name, roomName);
        this.temperature = 22.0;
    }

    @Override
    public String[] getAvailableActions() {
        return new String[]{"ON", "OFF"};
    }

    @Override
    public void performAction(String action) {
        if (action.equalsIgnoreCase("ON")) {
            setOn(true);
            System.out.println(">>> [OUTPUT]: " + getName() + " activated. Target Temperature: " + temperature + "°C");
            updateStatus(true, getName() + " switched to heating/cooling mode.");
        } else if (action.equalsIgnoreCase("OFF")) {
            setOn(false);
            System.out.println(">>> [OUTPUT]: " + getName() + " turned off. System on standby.");
            updateStatus(false, getName() + " system has been stopped.");
        }
    }

    public double getTemperature() { 
        return temperature; 
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
        System.out.println(">>> [OUTPUT]: " + getName() + " temperature updated to " + temperature + "°C.");
    }

    @Override
    public String toString() {
        return super.toString() + "," + temperature;
    }
}