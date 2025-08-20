package io.zenspace.zenspacemeetingdisplay.model;

public class TimeSlot {
    private String status; // "Busy" or "Available"
    private String timeFrom;
    private String timeTo;
    
    public TimeSlot(String status, String timeFrom, String timeTo) {
        this.status = status;
        this.timeFrom = timeFrom;
        this.timeTo = timeTo;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getTimeFrom() {
        return timeFrom;
    }
    
    public void setTimeFrom(String timeFrom) {
        this.timeFrom = timeFrom;
    }
    
    public String getTimeTo() {
        return timeTo;
    }
    
    public void setTimeTo(String timeTo) {
        this.timeTo = timeTo;
    }
    
    public boolean isBusy() {
        return "Busy".equalsIgnoreCase(status);
    }
    
    public boolean isAvailable() {
        return "Available".equalsIgnoreCase(status);
    }
}
