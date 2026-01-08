package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;

public class HeartbeatRequest {
    @SerializedName("device_info")
    private DeviceInfo deviceInfo;

    public HeartbeatRequest() {
        // Empty constructor for minimal request
    }

    public HeartbeatRequest(DeviceInfo deviceInfo) {
        this.deviceInfo = deviceInfo;
    }

    public DeviceInfo getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(DeviceInfo deviceInfo) {
        this.deviceInfo = deviceInfo;
    }
}

