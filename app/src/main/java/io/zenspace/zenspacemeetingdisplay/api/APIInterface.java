package io.zenspace.zenspacemeetingdisplay.api;

import io.zenspace.zenspacemeetingdisplay.model.BaseResponse;
import io.zenspace.zenspacemeetingdisplay.model.DeviceConfigResponse;
import io.zenspace.zenspacemeetingdisplay.model.DeviceLogRequest;
import io.zenspace.zenspacemeetingdisplay.model.DeviceLogResponse;
import io.zenspace.zenspacemeetingdisplay.model.DisplayDetailsResponse;
import io.zenspace.zenspacemeetingdisplay.model.HeartbeatRequest;
import io.zenspace.zenspacemeetingdisplay.model.HeartbeatResponse;
import io.zenspace.zenspacemeetingdisplay.model.MeetingSpaceAvailabilityResponse;
import io.zenspace.zenspacemeetingdisplay.model.ScreenshotUploadResponse;
import io.zenspace.zenspacemeetingdisplay.model.UpdateDeviceInfoRequest;
import io.zenspace.zenspacemeetingdisplay.model.UpdateDeviceInfoResponse;
import io.zenspace.zenspacemeetingdisplay.model.VerifyDisplayRequest;
import io.zenspace.zenspacemeetingdisplay.model.VerifyDisplayResponse;
import okhttp3.MultipartBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface APIInterface {
    
    // ========== Device API Endpoints ==========
    
    /**
     * Verify Display (Get Device Token)
     * POST /api/displays/verify
     * Authentication: Public (no auth required)
     */
    @Headers("Content-Type: application/json")
    @POST("displays/verify")
    Call<BaseResponse<VerifyDisplayResponse>> verifyDisplay(@Body VerifyDisplayRequest request);

    /**
     * Device Heartbeat
     * POST /api/device/heartbeat
     * Authentication: Device JWT Token (required) - Added automatically by AuthInterceptor
     */
    @Headers("Content-Type: application/json")
    @POST("device/heartbeat")
    Call<BaseResponse<HeartbeatResponse>> sendHeartbeat(
            @Body HeartbeatRequest request
    );

    /**
     * Get Device Configuration
     * GET /api/device/config
     * Authentication: Device JWT Token (required) - Added automatically by AuthInterceptor
     */
    @GET("device/config")
    Call<BaseResponse<DeviceConfigResponse>> getDeviceConfig();

    /**
     * Update Device Information
     * PUT /api/device/info
     * Authentication: Device JWT Token (required) - Added automatically by AuthInterceptor
     */
    @Headers("Content-Type: application/json")
    @PUT("device/info")
    Call<BaseResponse<UpdateDeviceInfoResponse>> updateDeviceInfo(
            @Body UpdateDeviceInfoRequest request
    );

    /**
     * Upload Device Logs
     * POST /api/device/logs
     * Authentication: Device JWT Token (required) - Added automatically by AuthInterceptor
     */
    @Headers("Content-Type: application/json")
    @POST("device/logs")
    Call<BaseResponse<DeviceLogResponse>> uploadDeviceLogs(
            @Body DeviceLogRequest request
    );

    /**
     * Upload Device Screenshot
     * POST /api/device/screenshot
     * Authentication: Device JWT Token (required) - Added automatically by AuthInterceptor
     * Content-Type: multipart/form-data
     * Note: capturedAt is optional - pass null to use server time
     */
    @Multipart
    @POST("device/screenshot")
    Call<BaseResponse<ScreenshotUploadResponse>> uploadScreenshot(
            @Part MultipartBody.Part file,
            @Part(value = "captured_at") String capturedAt
    );

    /**
     * Get Display Details (Device Access)
     * GET /api/displays/:id
     * Authentication: Device JWT Token OR Admin JWT Token (both accepted) - Added automatically by AuthInterceptor
     */
    @GET("displays/{id}")
    Call<BaseResponse<DisplayDetailsResponse>> getDisplayDetails(
            @Path("id") String displayId
    );

    /**
     * Get Display Availability
     * GET /api/displays/:displayId/availability
     * Authentication: Device JWT Token OR Admin JWT Token (both accepted) - Added automatically by AuthInterceptor
     */
    @GET("displays/{displayId}/availability")
    Call<BaseResponse<MeetingSpaceAvailabilityResponse>> getDisplayAvailability(
            @Path("displayId") String displayId
    );
}
