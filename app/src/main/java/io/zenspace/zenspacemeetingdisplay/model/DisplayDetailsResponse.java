package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;

public class DisplayDetailsResponse {
    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("is_verified")
    private Boolean isVerified;

    @SerializedName("webhook_url")
    private String webhookUrl;

    @SerializedName("webhook_api_key")
    private String webhookApiKey;

    @SerializedName("image_config")
    private String imageConfig;

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("booking_url")
    private String bookingUrl;

    @SerializedName("show_meeting_space_name")
    private Boolean showMeetingSpaceName;

    @SerializedName("show_booking_user_name")
    private Boolean showBookingUserName;

    @SerializedName("show_day_availability_scroller")
    private Boolean showDayAvailabilityScroller;

    @SerializedName("show_next_available_time")
    private Boolean showNextAvailableTime;

    @SerializedName("show_booked_until_end_time")
    private Boolean showBookedUntilEndTime;

    @SerializedName("show_available_until_end_time")
    private Boolean showAvailableUntilEndTime;

    @SerializedName("zenspace_meeting_space_id")
    private String zenspaceMeetingSpaceId;

    @SerializedName("zenspace_org_id")
    private String zenspaceOrgId;

    @SerializedName("last_seen_at")
    private String lastSeenAt;

    @SerializedName("is_online")
    private Boolean isOnline;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    @SerializedName("zenspace_meeting_space")
    private ZenSpaceMeetingSpace zenspaceMeetingSpace;

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getIsVerified() {
        return isVerified;
    }

    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }

    public String getWebhookUrl() {
        return webhookUrl;
    }

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    public String getWebhookApiKey() {
        return webhookApiKey;
    }

    public void setWebhookApiKey(String webhookApiKey) {
        this.webhookApiKey = webhookApiKey;
    }

    public String getImageConfig() {
        return imageConfig;
    }

    public void setImageConfig(String imageConfig) {
        this.imageConfig = imageConfig;
    }

    public String getBookingUrl() {
        return bookingUrl;
    }

    public void setBookingUrl(String bookingUrl) {
        this.bookingUrl = bookingUrl;
    }

    public Boolean getShowMeetingSpaceName() {
        return showMeetingSpaceName;
    }

    public void setShowMeetingSpaceName(Boolean showMeetingSpaceName) {
        this.showMeetingSpaceName = showMeetingSpaceName;
    }

    public Boolean getShowBookingUserName() {
        return showBookingUserName;
    }

    public void setShowBookingUserName(Boolean showBookingUserName) {
        this.showBookingUserName = showBookingUserName;
    }

    public Boolean getShowDayAvailabilityScroller() {
        return showDayAvailabilityScroller;
    }

    public void setShowDayAvailabilityScroller(Boolean showDayAvailabilityScroller) {
        this.showDayAvailabilityScroller = showDayAvailabilityScroller;
    }

    public Boolean getShowNextAvailableTime() {
        return showNextAvailableTime;
    }

    public void setShowNextAvailableTime(Boolean showNextAvailableTime) {
        this.showNextAvailableTime = showNextAvailableTime;
    }

    public Boolean getShowBookedUntilEndTime() {
        return showBookedUntilEndTime;
    }

    public void setShowBookedUntilEndTime(Boolean showBookedUntilEndTime) {
        this.showBookedUntilEndTime = showBookedUntilEndTime;
    }

    public Boolean getShowAvailableUntilEndTime() {
        return showAvailableUntilEndTime;
    }

    public void setShowAvailableUntilEndTime(Boolean showAvailableUntilEndTime) {
        this.showAvailableUntilEndTime = showAvailableUntilEndTime;
    }

    public String getZenspaceMeetingSpaceId() {
        return zenspaceMeetingSpaceId;
    }

    public void setZenspaceMeetingSpaceId(String zenspaceMeetingSpaceId) {
        this.zenspaceMeetingSpaceId = zenspaceMeetingSpaceId;
    }

    public String getZenspaceOrgId() {
        return zenspaceOrgId;
    }

    public void setZenspaceOrgId(String zenspaceOrgId) {
        this.zenspaceOrgId = zenspaceOrgId;
    }

    public String getLastSeenAt() {
        return lastSeenAt;
    }

    public void setLastSeenAt(String lastSeenAt) {
        this.lastSeenAt = lastSeenAt;
    }

    public Boolean getIsOnline() {
        return isOnline;
    }

    public void setIsOnline(Boolean isOnline) {
        this.isOnline = isOnline;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public ZenSpaceMeetingSpace getZenspaceMeetingSpace() {
        return zenspaceMeetingSpace;
    }

    public void setZenspaceMeetingSpace(ZenSpaceMeetingSpace zenspaceMeetingSpace) {
        this.zenspaceMeetingSpace = zenspaceMeetingSpace;
    }

    // Helper methods for backward compatibility with DeviceConfigResponse
    // These methods return null as image_url and logo_url are not in the new API response
    // They can be derived from nested objects if needed in the future
    public String getImageUrl() {
        // Image URL is not in the new API response
        // Can be derived from space_group.banner_image_id if needed
        return imageUrl;
    }



    public String getLogoUrl() {
        // Logo URL is not in the new API response
        // Can be derived from organization.logo_url or space_group.header_logo_id if needed
        if (zenspaceMeetingSpace != null && zenspaceMeetingSpace.getOrganization() != null) {
            // Check if Organization has logo_url field - would need to add it to Organization class
            return null;
        }
        return null;
    }
}
