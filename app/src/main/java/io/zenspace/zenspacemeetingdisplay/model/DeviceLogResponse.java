package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;

public class DeviceLogResponse {
    @SerializedName("success")
    private Boolean success;

    @SerializedName("uploaded")
    private Integer uploaded;

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public Integer getUploaded() {
        return uploaded;
    }

    public void setUploaded(Integer uploaded) {
        this.uploaded = uploaded;
    }
}

