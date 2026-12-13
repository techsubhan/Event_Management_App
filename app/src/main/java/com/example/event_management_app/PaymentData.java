package com.example.event_management_app;

import android.content.Context;
import android.content.SharedPreferences;

// The user's selected payment method, saved in the phone.
// It can be changed from Profile -> Payment Methods and is
// selected automatically on the Booking screen.
public class PaymentData {

    public static final String[] METHODS = {
            "JazzCash", "Easypaisa", "Bank Account", "Pay at Venue"
    };

    private static Context appContext = null;

    public static void init(Context context) {
        if (appContext == null) {
            appContext = context.getApplicationContext();
        }
    }

    private static SharedPreferences prefs() {
        return appContext.getSharedPreferences("eventnest", Context.MODE_PRIVATE);
    }

    public static int getMethodIndex() {
        if (appContext == null) return 3;
        return prefs().getInt("payment_method", 3);
    }

    public static String getMethod() {
        return METHODS[getMethodIndex()];
    }

    public static String getAccount() {
        if (appContext == null) return "";
        return prefs().getString("payment_account", "");
    }

    public static void save(int methodIndex, String account) {
        if (appContext == null) return;
        prefs().edit()
                .putInt("payment_method", methodIndex)
                .putString("payment_account", account == null ? "" : account.trim())
                .apply();
    }
}
