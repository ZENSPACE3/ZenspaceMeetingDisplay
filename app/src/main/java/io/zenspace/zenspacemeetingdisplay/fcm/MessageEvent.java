package io.zenspace.zenspacemeetingdisplay.fcm;

public class MessageEvent {
    public final String type;
    public final String message;

    public MessageEvent(String type, String message) {
        this.type = type;
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }
}

