package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;

public class CreateDeviceResponse {
    @SerializedName("message")
    private String message;

    @SerializedName("registration_code")
    private int registrationCode;
    // Getters
    public String getMessage() {
        return message;
    }
    public int getRegistrationCode() {
        return registrationCode;
    }
}
