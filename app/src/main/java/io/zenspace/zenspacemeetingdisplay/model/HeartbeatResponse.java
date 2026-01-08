package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;

public class HeartbeatResponse {
    @SerializedName("status")
    private String status;

    @SerializedName("display_id")
    private String displayId;

    @SerializedName("last_seen_at")
    private String lastSeenAt;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDisplayId() {
        return displayId;
    }

    public void setDisplayId(String displayId) {
        this.displayId = displayId;
    }

    public String getLastSeenAt() {
        return lastSeenAt;
    }

    public void setLastSeenAt(String lastSeenAt) {
        this.lastSeenAt = lastSeenAt;
    }
}

