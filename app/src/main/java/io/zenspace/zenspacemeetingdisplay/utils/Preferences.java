package io.zenspace.zenspacemeetingdisplay.utils;

import android.content.Context;
import android.content.SharedPreferences;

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

}
