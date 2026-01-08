package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;

public class VerifyDisplayRequest {
    @SerializedName("verification_code")
    private String verificationCode;

    @SerializedName("device_info")
    private DeviceInfo deviceInfo;

    public VerifyDisplayRequest(String verificationCode, DeviceInfo deviceInfo) {
        this.verificationCode = verificationCode;
        this.deviceInfo = deviceInfo;
    }

    public String getVerificationCode() {
        return verificationCode;
    }

    public void setVerificationCode(String verificationCode) {
        this.verificationCode = verificationCode;
    }

    public DeviceInfo getDeviceInfo() {
        return deviceInfo;
    }

    public void setDeviceInfo(DeviceInfo deviceInfo) {
        this.deviceInfo = deviceInfo;
    }
}

