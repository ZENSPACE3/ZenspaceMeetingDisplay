package io.zenspace.zenspacemeetingdisplay.model;


public class CreateDeviceRequest {
    private String device_id;
    private String customer_id;
    private String gcm_token;
    private String device_type;

    public CreateDeviceRequest(String deviceId, String customerId, String device_type, String gcmToken) {
        this.device_id = deviceId;
        this.customer_id = customerId;
        this.device_type = device_type;
        this.gcm_token = gcmToken;
    }

    public String getDeviceId() {
        return device_id;
    }

    public String getCustomerId() {
        return customer_id;
    }

    public String getGcmToken() {
        return gcm_token;
    }

    public String getDevice_type() {
        return device_type;
    }
}

