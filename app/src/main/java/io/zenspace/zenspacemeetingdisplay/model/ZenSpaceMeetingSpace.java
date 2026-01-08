package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;

public class ZenSpaceMeetingSpace {
    @SerializedName("id")
    private String id;

    @SerializedName("code")
    private String code;

    @SerializedName("name")
    private String name;

    @SerializedName("organization")
    private Organization organization;

    @SerializedName("space_group")
    private SpaceGroup spaceGroup;

    @SerializedName("state")
    private SpaceState state;

    @SerializedName("booking_url")
    private String bookingUrl;

    @SerializedName("timezone")
    private String timezone;

    @SerializedName("status")
    private String status;

    @SerializedName("capacity")
    private Integer capacity;

    // Additional fields may exist - using Object for flexibility
    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Organization getOrganization() {
        return organization;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public SpaceGroup getSpaceGroup() {
        return spaceGroup;
    }

    public void setSpaceGroup(SpaceGroup spaceGroup) {
        this.spaceGroup = spaceGroup;
    }

    public SpaceState getState() {
        return state;
    }

    public void setState(SpaceState state) {
        this.state = state;
    }

    public String getBookingUrl() {
        return bookingUrl;
    }

    public void setBookingUrl(String bookingUrl) {
        this.bookingUrl = bookingUrl;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public static class Organization {
        // Add fields as needed based on actual API response
        @SerializedName("id")
        private String id;

        @SerializedName("name")
        private String name;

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
    }

    public static class SpaceGroup {
        // Add fields as needed based on actual API response
        @SerializedName("id")
        private String id;

        @SerializedName("name")
        private String name;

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
    }

    public static class SpaceState {
        @SerializedName("current_state")
        private String currentState;

        @SerializedName("previous_state")
        private String previousState;

        @SerializedName("booking")
        private Object booking; // Can be a Booking object or empty object

        public String getCurrentState() {
            return currentState;
        }

        public void setCurrentState(String currentState) {
            this.currentState = currentState;
        }

        public String getPreviousState() {
            return previousState;
        }

        public void setPreviousState(String previousState) {
            this.previousState = previousState;
        }

        public Object getBooking() {
            return booking;
        }

        public void setBooking(Object booking) {
            this.booking = booking;
        }
    }
}

