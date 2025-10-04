package io.zenspace.zenspacemeetingdisplay.api;
import com.google.gson.JsonObject;

import io.zenspace.zenspacemeetingdisplay.model.CreateDeviceRequest;
import io.zenspace.zenspacemeetingdisplay.model.CreateDeviceResponse;
import io.zenspace.zenspacemeetingdisplay.model.MeetingSpaceStatusRequest;
import io.zenspace.zenspacemeetingdisplay.model.ScreenshotRequest;
import io.zenspace.zenspacemeetingdisplay.model.VerifyCustomerRequest;
import io.zenspace.zenspacemeetingdisplay.model.VerifyCustomerResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;


public interface APIInterface {
    @Headers("Content-Type: application/json")
    @POST("meetingspace/verify_customer")
    Call<VerifyCustomerResponse> verifyCustomer(@Body VerifyCustomerRequest request);

    @Headers("Content-Type: application/json")
    @POST("meetingspace/create_device")
    Call<CreateDeviceResponse> createDevice(@Body CreateDeviceRequest request);


    @GET("meetingspace/meeting_space_state")
    Call<JsonObject> getMeetingSpaceState(@Header("device_id") String deviceId);

    @Headers("Content-Type: application/json")
    @POST("meetingspace/meeting_space_status")
    Call<Void> updateMeetingSpaceStatus(@Body MeetingSpaceStatusRequest request);

    @POST("meetingspace/meeting_space_screenshot_upload")
    Call<Void> uploadScreenshot(@Header("token") String token,@Body ScreenshotRequest request);

    @GET("meetingspace/get_meeting_space_details")
    Call<JsonObject> getMeetingSpaceDetails(@Header("token") String token, @retrofit2.http.Query("meeting_space_id") String meetingSpaceId);

}
