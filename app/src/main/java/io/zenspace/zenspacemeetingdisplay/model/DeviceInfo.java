package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;

public class DeviceInfo {
    @SerializedName("platform")
    private String platform;

    @SerializedName("model")
    private String model;

    @SerializedName("os")
    private String os;

    @SerializedName("os_version")
    private String osVersion;

    @SerializedName("app_version")
    private String appVersion;

    @SerializedName("battery_level")
    private Integer batteryLevel;

    @SerializedName("screen_brightness")
    private Integer screenBrightness;

    @SerializedName("screen_resolution")
    private String screenResolution;

    @SerializedName("storage_available_mb")
    private Integer storageAvailableMb;

    // Getters and Setters
    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public Integer getBatteryLevel() {
        return batteryLevel;
    }

    public void setBatteryLevel(Integer batteryLevel) {
        this.batteryLevel = batteryLevel;
    }

    public Integer getScreenBrightness() {
        return screenBrightness;
    }

    public void setScreenBrightness(Integer screenBrightness) {
        this.screenBrightness = screenBrightness;
    }

    public String getScreenResolution() {
        return screenResolution;
    }

    public void setScreenResolution(String screenResolution) {
        this.screenResolution = screenResolution;
    }

    public Integer getStorageAvailableMb() {
        return storageAvailableMb;
    }

    public void setStorageAvailableMb(Integer storageAvailableMb) {
        this.storageAvailableMb = storageAvailableMb;
    }
}

