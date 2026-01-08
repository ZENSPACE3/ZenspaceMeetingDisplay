package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class LogEntry {
    @SerializedName("level")
    private String level; // DEBUG, INFO, WARN, ERROR

    @SerializedName("message")
    private String message;

    @SerializedName("metadata")
    private Map<String, Object> metadata;

    @SerializedName("device_timestamp")
    private String deviceTimestamp;

    public LogEntry(String level, String message) {
        this.level = level;
        this.message = message;
    }

    public LogEntry(String level, String message, Map<String, Object> metadata) {
        this.level = level;
        this.message = message;
        this.metadata = metadata;
    }

    public LogEntry(String level, String message, Map<String, Object> metadata, String deviceTimestamp) {
        this.level = level;
        this.message = message;
        this.metadata = metadata;
        this.deviceTimestamp = deviceTimestamp;
    }

    // Getters and Setters
    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public String getDeviceTimestamp() {
        return deviceTimestamp;
    }

    public void setDeviceTimestamp(String deviceTimestamp) {
        this.deviceTimestamp = deviceTimestamp;
    }
}

