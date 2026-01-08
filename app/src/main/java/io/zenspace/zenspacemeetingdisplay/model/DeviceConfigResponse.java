package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;

public class DeviceConfigResponse {
    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("image_url")
    private String imageUrl;

    @SerializedName("logo_url")
    private String logoUrl;

    @SerializedName("image_config")
    private String imageConfig;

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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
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

    public ZenSpaceMeetingSpace getZenspaceMeetingSpace() {
        return zenspaceMeetingSpace;
    }

    public void setZenspaceMeetingSpace(ZenSpaceMeetingSpace zenspaceMeetingSpace) {
        this.zenspaceMeetingSpace = zenspaceMeetingSpace;
    }
}

