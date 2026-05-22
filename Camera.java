package com.mycompany.omnihomemanager;

/**
 
 * @author Arda KILIC
 */
public class Camera extends SmartDevice {
    private boolean isRecording;
    private String resolution;

    public Camera(String id, String name, String roomName, String resolution) {
        super(id, name, roomName);
        this.resolution = resolution;
        this.isRecording = false;
    }

    @Override
    public String[] getAvailableActions() {
        return new String[]{"RECORD", "STOP"};
    }

    @Override
    public void performAction(String action) {
        if (action.equalsIgnoreCase("RECORD")) {
            this.isRecording = true;
            setOn(true);
            System.out.println(">>> [OUTPUT]: " + getName() + " started recording. Resolution: " + resolution);
            updateStatus(true, getName() + " Started recording.");
        } else if (action.equalsIgnoreCase("STOP")) {
            this.isRecording = false;
            setOn(false);
            System.out.println(">>> [OUTPUT]: " + getName() + " Stopped recording.");
            updateStatus(false, getName() + " Stopped recording.");
        }
    }

    public boolean isRecording() { return isRecording; }
    public String getResolution() { return resolution; }

    @Override
    public String toString() {
        return super.toString() + "," + resolution + "," + isRecording;
    }
}
