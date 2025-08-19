package io.zenspace.zenspacemeetingdisplay.model;

public class MeetingSpaceStatusRequest {
    private String meeting_space_id;
    private Object state_msg;

    public MeetingSpaceStatusRequest(String meetingSpaceId, Object stateMsg) {
        this.meeting_space_id = meetingSpaceId;
        this.state_msg = stateMsg;
    }

    public String getMeetingSpaceId() {
        return meeting_space_id;
    }

    public Object getStateMsg() {
        return state_msg;
    }
} 