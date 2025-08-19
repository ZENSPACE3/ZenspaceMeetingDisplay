package io.zenspace.zenspacemeetingdisplay.model;


import com.google.gson.annotations.SerializedName;

public class VerifyCustomerResponse {
    @SerializedName("message")
    private String message;

    @SerializedName("exists")
    private boolean exists;

    @SerializedName("customer_identifier")
    private String customerIdentifier;

    @SerializedName("id")
    private String id; // Nullable in case "exists" is false

    // Getters
    public String getMessage() {
        return message;
    }

    public boolean isExists() {
        return exists;
    }

    public String getCustomerIdentifier() {
        return customerIdentifier;
    }

    public String getId() {
        return id;
    }
}

