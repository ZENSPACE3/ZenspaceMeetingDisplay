package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class DeviceLogRequest {
    @SerializedName("logs")
    private List<LogEntry> logs;

    public DeviceLogRequest(List<LogEntry> logs) {
        this.logs = logs;
    }

    public List<LogEntry> getLogs() {
        return logs;
    }

    public void setLogs(List<LogEntry> logs) {
        this.logs = logs;
    }
}

