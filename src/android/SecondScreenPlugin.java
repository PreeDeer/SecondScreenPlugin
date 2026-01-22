package com.secondscreencordova.secondscreen;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.view.Display;
import android.util.Log;

import org.apache.cordova.*;
import org.json.JSONArray;
import org.json.JSONException;

public class SecondScreenPlugin extends CordovaPlugin {

    private static final String TAG = "SecondScreenPlugin";

    /** callback สำหรับส่ง event กลับ JS (main webview) */
    private static CallbackContext eventCallback;

    /** presentation (second screen) */
    private static SecondScreenPresentation presentation;

    private DisplayManager displayManager;

    // =========================
    // Lifecycle
    // =========================

    @Override
    public void initialize(CordovaInterface cordova, CordovaWebView webView) {
        super.initialize(cordova, webView);

        displayManager = (DisplayManager)
                cordova.getActivity().getSystemService(Context.DISPLAY_SERVICE);

        Log.d(TAG, "Plugin initialized");
    }

    // =========================
    // Execute
    // =========================

    @Override
    public boolean execute(
            String action,
            JSONArray args,
            CallbackContext callbackContext
    ) throws JSONException {

        switch (action) {

            case "register":
                registerListener(callbackContext);
                return true;

            case "isConnected":
                callbackContext.success(isSecondScreenConnected() ? 1 : 0);
                return true;

            case "sendToMain":
                if (args != null && args.length() > 0) {
                    sendToMain(args.getString(0));
                }
                callbackContext.success();
                return true;
        }

        return false;
    }

    // =========================
    // Register listener
    // =========================

    private void registerListener(CallbackContext callbackContext) {

        eventCallback = callbackContext;

        displayManager.registerDisplayListener(displayListener, null);

        // 🔥 ส่งสถานะเริ่มต้นทันที
        notifyConnection(isSecondScreenConnected());

        PluginResult pr = new PluginResult(PluginResult.Status.NO_RESULT);
        pr.setKeepCallback(true);
        callbackContext.sendPluginResult(pr);

        Log.d(TAG, "Second screen listener registered");
    }

    // =========================
    // Display Listener
    // =========================

    private final DisplayManager.DisplayListener displayListener =
            new DisplayManager.DisplayListener() {

                @Override
                public void onDisplayAdded(int displayId) {
                    Log.d(TAG, "Display added: " + displayId);
                    notifyConnection(true);
                }

                @Override
                public void onDisplayRemoved(int displayId) {
                    Log.d(TAG, "Display removed: " + displayId);
                    notifyConnection(false);
                }

                @Override
                public void onDisplayChanged(int displayId) {
                    // ไม่ต้องทำอะไร
                }
            };

    // =========================
    // Helpers
    // =========================

    /** เช็คว่ามี second screen ต่ออยู่หรือไม่ */
    private boolean isSecondScreenConnected() {

        Display[] displays = displayManager.getDisplays(
                DisplayManager.DISPLAY_CATEGORY_PRESENTATION
        );

        return displays != null && displays.length > 0;
    }

    /** เปิด second screen */
    private void showSecondScreen() {

        Display[] displays = displayManager.getDisplays(
                DisplayManager.DISPLAY_CATEGORY_PRESENTATION
        );

        if (displays == null || displays.length == 0) return;

        cordova.getActivity().runOnUiThread(() -> {

            if (presentation != null) {
                presentation.dismiss();
            }

            presentation = new SecondScreenPresentation(
                    cordova.getActivity(),
                    displays[0]
            );
            presentation.show();

            Log.d(TAG, "Second screen shown");
        });
    }

    /** แจ้งสถานะ connection ไป JS */
    private void notifyConnection(boolean connected) {

        if (connected) {
            showSecondScreen();
        } else {
            if (presentation != null) {
                presentation.dismiss();
                presentation = null;
            }
        }

        if (eventCallback == null) return;

        String json =
                "{\"type\":\"connection\",\"connected\":" + connected + "}";

        PluginResult result = new PluginResult(
                PluginResult.Status.OK,
                json
        );

        result.setKeepCallback(true);
        eventCallback.sendPluginResult(result);

        Log.d(TAG, "notifyConnection = " + connected);
    }

    /** ส่ง message จาก JS → second screen */
    public static void sendToMain(String message) {

        // ส่งไป second screen
        if (presentation != null) {
            presentation.sendMessage(message);
        }

        // echo กลับ main webview (debug / sync state)
        if (eventCallback != null) {
            PluginResult result = new PluginResult(
                    PluginResult.Status.OK,
                    message
            );
            result.setKeepCallback(true);
            eventCallback.sendPluginResult(result);
        }

        Log.d(TAG, "sendToMain: " + message);
    }
}

// package com.secondscreencordova.secondscreen;

// import android.content.Context;
// import android.hardware.display.DisplayManager;
// import android.view.Display;
// import android.util.Log;

// import org.apache.cordova.*;
// import org.json.JSONArray;
// import org.json.JSONException;

// public class SecondScreenPlugin extends CordovaPlugin {

//     private static final String TAG = "SecondScreenPlugin";

//     /** callback สำหรับส่ง event กลับ JS */
//     private static CallbackContext eventCallback;

//     private DisplayManager displayManager;

//     // =========================
//     // Lifecycle
//     // =========================

//     @Override
//     public void initialize(CordovaInterface cordova, CordovaWebView webView) {
//         super.initialize(cordova, webView);

//         displayManager = (DisplayManager)
//                 cordova.getActivity().getSystemService(Context.DISPLAY_SERVICE);

//         Log.d(TAG, "Plugin initialized");
//     }

//     // =========================
//     // Execute
//     // =========================

//     @Override
//     public boolean execute(
//             String action,
//             JSONArray args,
//             CallbackContext callbackContext
//     ) throws JSONException {

//         switch (action) {

//             case "register":
//                 registerListener(callbackContext);
//                 return true;

//             case "isConnected":
//                 callbackContext.success(isSecondScreenConnected() ? 1 : 0);
//                 return true;

//             case "sendToMain":
//                 if (args != null && args.length() > 0) {
//                     sendToMain(args.getString(0));
//                 }
//                 callbackContext.success();
//                 return true;
//         }

//         return false;
//     }

//     // =========================
//     // Register
//     // =========================

//     private void registerListener(CallbackContext callbackContext) {

//         eventCallback = callbackContext;

//         displayManager.registerDisplayListener(displayListener, null);

//         // 🔥 สำคัญที่สุด: ส่งสถานะ connection ทันที
//         notifyConnection(isSecondScreenConnected());

//         // keep callback ไว้รอ event ต่อ ๆ ไป
//         PluginResult pr = new PluginResult(PluginResult.Status.NO_RESULT);
//         pr.setKeepCallback(true);
//         callbackContext.sendPluginResult(pr);

//         Log.d(TAG, "Second screen listener registered");
//     }

//     // =========================
//     // Display Listener
//     // =========================

//     private final DisplayManager.DisplayListener displayListener =
//             new DisplayManager.DisplayListener() {

//                 @Override
//                 public void onDisplayAdded(int displayId) {
//                     Log.d(TAG, "Display added: " + displayId);
//                     notifyConnection(true);
//                 }

//                 @Override
//                 public void onDisplayRemoved(int displayId) {
//                     Log.d(TAG, "Display removed: " + displayId);
//                     notifyConnection(false);
//                 }

//                 @Override
//                 public void onDisplayChanged(int displayId) {
//                     // ไม่ต้องทำอะไร
//                 }
//             };

//     // =========================
//     // Helpers
//     // =========================

//     /** เช็คว่ามี presentation display ต่ออยู่หรือไม่ */
//     private boolean isSecondScreenConnected() {
//         if (displayManager == null) return false;

//         Display[] displays = displayManager.getDisplays(
//                 DisplayManager.DISPLAY_CATEGORY_PRESENTATION
//         );

//         return displays != null && displays.length > 0;
//     }

//     /** ส่ง connection event ไป JS */
//     private static void notifyConnection(boolean connected) {

//         if (eventCallback == null) return;

//         String json =
//                 "{\"type\":\"connection\",\"connected\":" + connected + "}";

//         PluginResult result = new PluginResult(
//                 PluginResult.Status.OK,
//                 json
//         );

//         result.setKeepCallback(true);
//         eventCallback.sendPluginResult(result);

//         Log.d(TAG, "notifyConnection = " + connected);
//     }

//     /** ส่ง message จาก native → main JS */
//     public static void sendToMain(String message) {

//         if (eventCallback == null) return;

//         PluginResult result = new PluginResult(
//                 PluginResult.Status.OK,
//                 message
//         );

//         result.setKeepCallback(true);
//         eventCallback.sendPluginResult(result);

//         Log.d(TAG, "sendToMain: " + message);
//     }
// }
