package io.zenspace.zenspacemeetingdisplay.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MeetingSpaceAvailabilityResponse {
    @SerializedName("space_id")
    private String spaceId;

    @SerializedName("date")
    private String date;

    @SerializedName("day_of_week")
    private Integer dayOfWeek;

    @SerializedName("business_hours")
    private BusinessHours businessHours;

    @SerializedName("time_slots")
    private List<TimeSlot> timeSlots;

    @SerializedName("bookings")
    private List<Object> bookings;

    @SerializedName("unavailability")
    private List<Object> unavailability;

    @SerializedName("next_available_time")
    private String nextAvailableTime;

    @SerializedName("booked_until_end_time")
    private String bookedUntilEndTime;

    @SerializedName("available_until_end_time")
    private String availableUntilEndTime;

    // Getters and Setters
    public String getSpaceId() {
        return spaceId;
    }

    public void setSpaceId(String spaceId) {
        this.spaceId = spaceId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Integer getDayOfWeek() {
        return dayOfWeek;
    }

    public void setDayOfWeek(Integer dayOfWeek) {
        this.dayOfWeek = dayOfWeek;
    }

    public BusinessHours getBusinessHours() {
        return businessHours;
    }

    public void setBusinessHours(BusinessHours businessHours) {
        this.businessHours = businessHours;
    }

    public List<TimeSlot> getTimeSlots() {
        return timeSlots;
    }

    public void setTimeSlots(List<TimeSlot> timeSlots) {
        this.timeSlots = timeSlots;
    }

    public List<Object> getBookings() {
        return bookings;
    }

    public void setBookings(List<Object> bookings) {
        this.bookings = bookings;
    }

    public List<Object> getUnavailability() {
        return unavailability;
    }

    public void setUnavailability(List<Object> unavailability) {
        this.unavailability = unavailability;
    }

    public String getNextAvailableTime() {
        return nextAvailableTime;
    }

    public void setNextAvailableTime(String nextAvailableTime) {
        this.nextAvailableTime = nextAvailableTime;
    }

    public String getBookedUntilEndTime() {
        return bookedUntilEndTime;
    }

    public void setBookedUntilEndTime(String bookedUntilEndTime) {
        this.bookedUntilEndTime = bookedUntilEndTime;
    }

    public String getAvailableUntilEndTime() {
        return availableUntilEndTime;
    }

    public void setAvailableUntilEndTime(String availableUntilEndTime) {
        this.availableUntilEndTime = availableUntilEndTime;
    }

    public static class BusinessHours {
        @SerializedName("open_time")
        private String openTime;

        @SerializedName("close_time")
        private String closeTime;

        @SerializedName("is_closed")
        private Boolean isClosed;

        public String getOpenTime() {
            return openTime;
        }

        public void setOpenTime(String openTime) {
            this.openTime = openTime;
        }

        public String getCloseTime() {
            return closeTime;
        }

        public void setCloseTime(String closeTime) {
            this.closeTime = closeTime;
        }

        public Boolean getIsClosed() {
            return isClosed;
        }

        public void setIsClosed(Boolean isClosed) {
            this.isClosed = isClosed;
        }
    }

    public static class TimeSlot {
        @SerializedName("start_time")
        private String startTime;

        @SerializedName("end_time")
        private String endTime;

        @SerializedName("status")
        private String status;

        public String getStartTime() {
            return startTime;
        }

        public void setStartTime(String startTime) {
            this.startTime = startTime;
        }

        public String getEndTime() {
            return endTime;
        }

        public void setEndTime(String endTime) {
            this.endTime = endTime;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }
}

