package io.zenspace.zenspacemeetingdisplay.model;

public class VerifyCustomerRequest {
    private String customer_identifier;

    public VerifyCustomerRequest(String customerIdentifier) {
        this.customer_identifier = customerIdentifier;
    }

    public String getCustomerIdentifier() {
        return customer_identifier;
    }


}
