/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.extremecharging;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.BatteryManager;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.service.quicksettings.TileService;
import android.util.Log;

import google.hardware.power.extension.pixel.IPowerExt;

public final class ExtremeChargingController {
    private static final String TAG = "ExtremeCharging";

    private static final String POWER_SERVICE = "android.hardware.power.IPower/default";
    private static final String POWER_MODE_BODEGA = "BODEGA";

    private static final String PREFS_NAME = "extreme_charging_prefs";
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_THRESHOLD = "threshold";
    public static final int DEFAULT_THRESHOLD = 50;

    public static final String ACTION_STATE_CHANGED =
            "org.lineageos.extremecharging.ACTION_STATE_CHANGED";

    public enum Eligibility {
        ELIGIBLE,
        UNSUPPORTED,
        UNPLUGGED,
        ABOVE_THRESHOLD,
    }

    private ExtremeChargingController() {}

    private static SharedPreferences getPrefs(Context context) {
        return context.createDeviceProtectedStorageContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static IPowerExt getPowerExt() {
        try {
            IBinder powerBinder = ServiceManager.getService(POWER_SERVICE);
            if (powerBinder == null) {
                Log.e(TAG, "Power HAL service not found: " + POWER_SERVICE);
                return null;
            }
            IBinder extBinder = powerBinder.getExtension();
            if (extBinder == null) {
                Log.e(TAG, "Power HAL extension binder is null");
                return null;
            }
            return IPowerExt.Stub.asInterface(extBinder);
        } catch (RemoteException e) {
            Log.e(TAG, "Failed to get IPowerExt", e);
            return null;
        }
    }

    public static boolean isSupported() {
        IPowerExt powerExt = getPowerExt();
        if (powerExt == null) {
            return false;
        }
        try {
            return powerExt.isModeSupported(POWER_MODE_BODEGA);
        } catch (RemoteException e) {
            Log.e(TAG, "isModeSupported(BODEGA) failed", e);
            return false;
        }
    }

    public static boolean isEnabled(Context context) {
        return getPrefs(context).getBoolean(KEY_ENABLED, false);
    }

    public static int getThreshold(Context context) {
        return getPrefs(context).getInt(KEY_THRESHOLD, DEFAULT_THRESHOLD);
    }

    public static void setThreshold(Context context, int threshold) {
        getPrefs(context).edit().putInt(KEY_THRESHOLD, threshold).apply();
        if (isEnabled(context) && getBatteryLevel(context) >= threshold) {
            setEnabled(context, false);
        } else {
            notifyStateChanged(context);
        }
    }

    public static boolean isCharging(Context context) {
        Intent battery = getBatteryIntent(context);
        if (battery == null) {
            return false;
        }
        int status = battery.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        int plugged = battery.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
        return plugged != 0 && (status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL);
    }

    public static int getBatteryLevel(Context context) {
        Intent battery = getBatteryIntent(context);
        if (battery == null) {
            return -1;
        }
        int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        if (level < 0 || scale <= 0) {
            return -1;
        }
        return (level * 100) / scale;
    }

    private static Intent getBatteryIntent(Context context) {
        return context.getApplicationContext().registerReceiver(
                null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
    }

    public static Eligibility checkEligibility(Context context) {
        if (!isSupported()) {
            return Eligibility.UNSUPPORTED;
        }
        if (!isCharging(context)) {
            return Eligibility.UNPLUGGED;
        }
        int level = getBatteryLevel(context);
        int threshold = getThreshold(context);
        if (level >= threshold) {
            return Eligibility.ABOVE_THRESHOLD;
        }
        return Eligibility.ELIGIBLE;
    }

    public static boolean setEnabled(Context context, boolean enable) {
        if (enable && checkEligibility(context) != Eligibility.ELIGIBLE) {
            Log.w(TAG, "Cannot enable Extreme Charging: " + checkEligibility(context));
            return false;
        }

        IPowerExt powerExt = getPowerExt();
        if (powerExt == null) {
            return false;
        }

        try {
            powerExt.setMode(POWER_MODE_BODEGA, enable);
            Log.i(TAG, "Set PowerExt mode " + POWER_MODE_BODEGA + " = " + enable);
        } catch (RemoteException e) {
            Log.e(TAG, "Failed to set PowerExt mode " + POWER_MODE_BODEGA, e);
            return false;
        }

        getPrefs(context).edit().putBoolean(KEY_ENABLED, enable).apply();

        Intent serviceIntent = new Intent(context, ExtremeChargingMonitorService.class);
        if (enable) {
            context.startService(serviceIntent);
        } else {
            context.stopService(serviceIntent);
        }

        notifyStateChanged(context);
        return true;
    }

    public static void resetOnBoot(Context context) {
        getPrefs(context).edit().putBoolean(KEY_ENABLED, false).apply();
        IPowerExt powerExt = getPowerExt();
        if (powerExt != null) {
            try {
                if (powerExt.isModeSupported(POWER_MODE_BODEGA)) {
                    powerExt.setMode(POWER_MODE_BODEGA, false);
                }
            } catch (RemoteException e) {
                Log.e(TAG, "Failed to reset PowerExt mode on boot", e);
            }
        }
        notifyStateChanged(context);
    }

    public static void notifyStateChanged(Context context) {
        Intent intent = new Intent(ACTION_STATE_CHANGED);
        intent.setPackage(context.getPackageName());
        context.sendBroadcast(intent);
        TileService.requestListeningState(
                context, new ComponentName(context, ExtremeChargingTileService.class));
    }
}
