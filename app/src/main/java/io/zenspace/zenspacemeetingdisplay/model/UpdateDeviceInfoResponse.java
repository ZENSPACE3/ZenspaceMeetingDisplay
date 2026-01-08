package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;

public class UpdateDeviceInfoResponse {
    @SerializedName("success")
    private Boolean success;

    @SerializedName("last_seen_at")
    private String lastSeenAt;

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getLastSeenAt() {
        return lastSeenAt;
    }

    public void setLastSeenAt(String lastSeenAt) {
        this.lastSeenAt = lastSeenAt;
    }
}

