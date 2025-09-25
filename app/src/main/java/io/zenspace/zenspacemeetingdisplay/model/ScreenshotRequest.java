package io.zenspace.zenspacemeetingdisplay.model;

public class ScreenshotRequest {
    private String device_id;
    private String image_base64;

    public ScreenshotRequest(String meetingSpaceId, String imageBase64) {
        this.device_id = meetingSpaceId;
        this.image_base64 = imageBase64;
    }
}

