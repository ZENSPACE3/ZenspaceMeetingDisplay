package io.zenspace.zenspacemeetingdisplay.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import io.zenspace.zenspacemeetingdisplay.model.DisplayDetailsResponse;
import io.zenspace.zenspacemeetingdisplay.model.VerifyDisplayResponse;

public class Preferences {

    public static final String SCREENSHOT = "SCREENSHOT";
    private static final String APP_PREF = "iMobilityPreference";
    private static SharedPreferences sp;
    public static String KEY_ADMIN_CODES = "KEY_ADMIN_CODES";
    public static String INTERNET_CONNECTED = "INTERNET_CONNECTED";
    public static String KEY_FCM_TOKEN = "KEY_FCM_TOKEN";
    public static String PRIVATE_KEY = "PRIVATE_KEY";
    public static String CERTIFICATE_KEY = "CERTIFICATE_KEY";
    public static String CUSTOMER_ID = "CUSTOMER_ID";
    public static String REGISTRATION_CODE = "REGISTRATION_CODE";
    public static String DISPLAY_DATA = "DISPLAY_DATA";

    // Device Token and Verification
    public static String DEVICE_TOKEN = "DEVICE_TOKEN";
    public static String DISPLAY_ID = "DISPLAY_ID";
    public static String DISPLAY_NAME = "DISPLAY_NAME";
    public static String IS_VERIFIED = "IS_VERIFIED";

    // Device Configuration
    public static String DEVICE_CONFIG = "DEVICE_CONFIG";
    public static String IMAGE_URL = "IMAGE_URL";
    public static String LOGO_URL = "LOGO_URL";
    public static String IMAGE_CONFIG = "IMAGE_CONFIG";
    public static String BOOKING_URL = "BOOKING_URL";
    public static String ZENSPACE_MEETING_SPACE_ID = "ZENSPACE_MEETING_SPACE_ID";

    // Display Settings (Boolean flags)
    public static String SHOW_MEETING_SPACE_NAME = "SHOW_MEETING_SPACE_NAME";
    public static String SHOW_BOOKING_USER_NAME = "SHOW_BOOKING_USER_NAME";
    public static String SHOW_DAY_AVAILABILITY_SCROLLER = "SHOW_DAY_AVAILABILITY_SCROLLER";
    public static String SHOW_NEXT_AVAILABLE_TIME = "SHOW_NEXT_AVAILABLE_TIME";
    public static String SHOW_BOOKED_UNTIL_END_TIME = "SHOW_BOOKED_UNTIL_END_TIME";
    public static String SHOW_AVAILABLE_UNTIL_END_TIME = "SHOW_AVAILABLE_UNTIL_END_TIME";

    private static final Gson gson = new GsonBuilder().create();


    public static void save(Context context, String key, String value) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        SharedPreferences.Editor edit = sp.edit();
        edit.putString(key, value);
        edit.commit();
    }

    public static String get(Context context, String key) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        return sp.getString(key, "");
    }

    public static void saveInt(Context context, String key, int value) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        SharedPreferences.Editor edit = sp.edit();
        edit.putInt(key, value);
        edit.commit();
    }

    public static int getInt(Context context, String key) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        return sp.getInt(key, 0);
    }

    public static void saveLong(Context context, String key, long value) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        SharedPreferences.Editor edit = sp.edit();
        edit.putLong(key, value);
        edit.commit();
    }

    public static long getLong(Context context, String key) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        return sp.getLong(key, 0);
    }


    public static void saveBool(Context context, String key, Boolean value) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        SharedPreferences.Editor edit = sp.edit();
        edit.putBoolean(key, value);
        edit.commit();
    }

    public static Boolean getBool(Context context, String key) {
        sp = context.getSharedPreferences(APP_PREF, 0);
        return sp.getBoolean(key, false);
    }

    public static void clearPreference(Context context) {
        sp = context.getSharedPreferences(APP_PREF, Context.MODE_PRIVATE);
        SharedPreferences.Editor edit = sp.edit();
        edit.clear();
        edit.apply();
    }

    public static void clearPreferenceKey(Context context,String key) {
        sp = context.getSharedPreferences(APP_PREF, Context.MODE_PRIVATE);
        SharedPreferences.Editor edit = sp.edit();
        edit.remove(key);
        edit.apply();
    }

    // ========== Device Token and Verification Methods ==========

    /**
     * Save device token from verification response
     */
    public static void saveDeviceToken(Context context, String deviceToken) {
        save(context, DEVICE_TOKEN, deviceToken);
    }

    public static String getDeviceToken(Context context) {
        return get(context, DEVICE_TOKEN);
    }

    /**
     * Save verification response data
     */
    public static void saveVerificationResponse(Context context, VerifyDisplayResponse response) {
        if (response != null) {
            save(context, DISPLAY_ID, response.getId() != null ? response.getId() : "");
            save(context, DISPLAY_NAME, response.getName() != null ? response.getName() : "");
            saveBool(context, IS_VERIFIED, response.getIsVerified() != null ? response.getIsVerified() : false);
            if (response.getDeviceToken() != null) {
                saveDeviceToken(context, response.getDeviceToken());
            }
        }
    }

    public static String getDisplayId(Context context) {
        return get(context, DISPLAY_ID);
    }

    public static String getDisplayName(Context context) {
        return get(context, DISPLAY_NAME);
    }

    public static Boolean isVerified(Context context) {
        return getBool(context, IS_VERIFIED);
    }

    // ========== Device Configuration Methods ==========

    /**
     * Save complete device configuration
     */
    public static void saveDeviceConfig(Context context, DisplayDetailsResponse config) {
        if (config != null) {
            // Save as JSON for complete object
            String configJson = gson.toJson(config);
            save(context, DEVICE_CONFIG, configJson);

            // Also save individual fields for easy access
            save(context, DISPLAY_ID, config.getId() != null ? config.getId() : "");
            save(context, DISPLAY_NAME, config.getName() != null ? config.getName() : "");
            save(context, IMAGE_URL, config.getImageUrl() != null ? config.getImageUrl() : "");
            save(context, LOGO_URL, config.getLogoUrl() != null ? config.getLogoUrl() : "");
            save(context, IMAGE_CONFIG, config.getImageConfig() != null ? config.getImageConfig() : "");
            save(context, BOOKING_URL, config.getBookingUrl() != null ? config.getBookingUrl() : "");
            save(context, ZENSPACE_MEETING_SPACE_ID, config.getZenspaceMeetingSpaceId() != null ? config.getZenspaceMeetingSpaceId() : "");

            // Save boolean settings
            saveBool(context, SHOW_MEETING_SPACE_NAME, config.getShowMeetingSpaceName() != null ? config.getShowMeetingSpaceName() : false);
            saveBool(context, SHOW_BOOKING_USER_NAME, config.getShowBookingUserName() != null ? config.getShowBookingUserName() : false);
            saveBool(context, SHOW_DAY_AVAILABILITY_SCROLLER, config.getShowDayAvailabilityScroller() != null ? config.getShowDayAvailabilityScroller() : false);
            saveBool(context, SHOW_NEXT_AVAILABLE_TIME, config.getShowNextAvailableTime() != null ? config.getShowNextAvailableTime() : false);
            saveBool(context, SHOW_BOOKED_UNTIL_END_TIME, config.getShowBookedUntilEndTime() != null ? config.getShowBookedUntilEndTime() : false);
            saveBool(context, SHOW_AVAILABLE_UNTIL_END_TIME, config.getShowAvailableUntilEndTime() != null ? config.getShowAvailableUntilEndTime() : false);
        }
    }

    /**
     * Get complete device configuration as object
     */
    public static DisplayDetailsResponse getDeviceConfig(Context context) {
        String configJson = get(context, DEVICE_CONFIG);
        if (configJson != null && !configJson.isEmpty()) {
            try {
                return gson.fromJson(configJson, DisplayDetailsResponse.class);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }
        return null;
    }

    // ========== Individual Configuration Getters ==========

    public static String getImageUrl(Context context) {
        return get(context, IMAGE_URL);
    }

    public static String getLogoUrl(Context context) {
        return get(context, LOGO_URL);
    }

    public static String getImageConfig(Context context) {
        return get(context, IMAGE_CONFIG);
    }

    public static String getBookingUrl(Context context) {
        return get(context, BOOKING_URL);
    }

    public static String getZenspaceMeetingSpaceId(Context context) {
        return get(context, ZENSPACE_MEETING_SPACE_ID);
    }

    // ========== Display Settings Getters ==========

    public static Boolean shouldShowMeetingSpaceName(Context context) {
        return getBool(context, SHOW_MEETING_SPACE_NAME);
    }

    public static Boolean shouldShowBookingUserName(Context context) {
        return getBool(context, SHOW_BOOKING_USER_NAME);
    }

    public static Boolean shouldShowDayAvailabilityScroller(Context context) {
        return getBool(context, SHOW_DAY_AVAILABILITY_SCROLLER);
    }

    public static Boolean shouldShowNextAvailableTime(Context context) {
        return getBool(context, SHOW_NEXT_AVAILABLE_TIME);
    }

    public static Boolean shouldShowBookedUntilEndTime(Context context) {
        return getBool(context, SHOW_BOOKED_UNTIL_END_TIME);
    }

    public static Boolean shouldShowAvailableUntilEndTime(Context context) {
        return getBool(context, SHOW_AVAILABLE_UNTIL_END_TIME);
    }

    // ========== Helper Methods ==========

    /**
     * Check if device is authenticated (has token)
     */
    public static boolean isDeviceAuthenticated(Context context) {
        String token = getDeviceToken(context);
        return token != null && !token.isEmpty();
    }

    /**
     * Clear all device-related preferences
     */
    public static void clearDevicePreferences(Context context) {
        clearPreferenceKey(context, DEVICE_TOKEN);
        clearPreferenceKey(context, DISPLAY_ID);
        clearPreferenceKey(context, DISPLAY_NAME);
        clearPreferenceKey(context, IS_VERIFIED);
        clearPreferenceKey(context, DEVICE_CONFIG);
        clearPreferenceKey(context, IMAGE_URL);
        clearPreferenceKey(context, LOGO_URL);
        clearPreferenceKey(context, IMAGE_CONFIG);
        clearPreferenceKey(context, BOOKING_URL);
        clearPreferenceKey(context, ZENSPACE_MEETING_SPACE_ID);
        clearPreferenceKey(context, SHOW_MEETING_SPACE_NAME);
        clearPreferenceKey(context, SHOW_BOOKING_USER_NAME);
        clearPreferenceKey(context, SHOW_DAY_AVAILABILITY_SCROLLER);
        clearPreferenceKey(context, SHOW_NEXT_AVAILABLE_TIME);
        clearPreferenceKey(context, SHOW_BOOKED_UNTIL_END_TIME);
        clearPreferenceKey(context, SHOW_AVAILABLE_UNTIL_END_TIME);
    }

}
