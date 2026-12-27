/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.extremecharging;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.widget.CompoundButton;

import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import com.android.settingslib.widget.MainSwitchPreference;

public class ExtremeChargingFragment extends PreferenceFragmentCompat
        implements CompoundButton.OnCheckedChangeListener, Preference.OnPreferenceChangeListener {

    private static final String KEY_SWITCH = "extreme_charging_switch";
    private static final String KEY_STATUS = "extreme_charging_status";
    private static final String KEY_THRESHOLD = "extreme_charging_threshold";

    private MainSwitchPreference mMainSwitch;
    private Preference mStatusPref;
    private ListPreference mThresholdPref;
    private boolean mUpdatingUi;

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateUi();
        }
    };

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.extreme_charging_preferences, rootKey);

        mMainSwitch = findPreference(KEY_SWITCH);
        if (mMainSwitch != null) {
            mMainSwitch.addOnSwitchChangeListener(this);
        }

        mStatusPref = findPreference(KEY_STATUS);

        mThresholdPref = findPreference(KEY_THRESHOLD);
        if (mThresholdPref != null) {
            mThresholdPref.setOnPreferenceChangeListener(this);
            mThresholdPref.setSummaryProvider(preference ->
                    getString(R.string.extreme_charging_threshold_summary,
                            ExtremeChargingController.getThreshold(requireContext())));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_BATTERY_CHANGED);
        filter.addAction(ExtremeChargingController.ACTION_STATE_CHANGED);
        requireContext().registerReceiver(mReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        updateUi();
    }

    @Override
    public void onPause() {
        super.onPause();
        requireContext().unregisterReceiver(mReceiver);
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        if (mUpdatingUi) {
            return;
        }
        ExtremeChargingController.setEnabled(requireContext(), isChecked);
        updateUi();
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        if (KEY_THRESHOLD.equals(preference.getKey())) {
            int threshold = Integer.parseInt((String) newValue);
            ExtremeChargingController.setThreshold(requireContext(), threshold);
            updateUi();
            return true;
        }
        return false;
    }

    private void updateUi() {
        Context context = getContext();
        if (context == null) {
            return;
        }

        mUpdatingUi = true;
        try {
            boolean enabled = ExtremeChargingController.isEnabled(context);
            int threshold = ExtremeChargingController.getThreshold(context);
            ExtremeChargingController.Eligibility eligibility =
                    ExtremeChargingController.checkEligibility(context);

            if (mMainSwitch != null) {
                mMainSwitch.setChecked(enabled);
                mMainSwitch.setEnabled(
                        enabled || eligibility == ExtremeChargingController.Eligibility.ELIGIBLE);
            }

            if (mStatusPref != null) {
                if (enabled) {
                    mStatusPref.setSummary(R.string.extreme_charging_status_active);
                } else {
                    switch (eligibility) {
                        case ELIGIBLE:
                            mStatusPref.setSummary(R.string.extreme_charging_status_ready);
                            break;
                        case UNPLUGGED:
                            mStatusPref.setSummary(R.string.extreme_charging_status_unplugged);
                            break;
                        case ABOVE_THRESHOLD:
                            mStatusPref.setSummary(getString(
                                    R.string.extreme_charging_status_above_threshold, threshold));
                            break;
                        case UNSUPPORTED:
                        default:
                            mStatusPref.setSummary(R.string.extreme_charging_status_unsupported);
                            break;
                    }
                }
            }

            if (mThresholdPref != null) {
                mThresholdPref.setValue(String.valueOf(threshold));
            }
        } finally {
            mUpdatingUi = false;
        }
    }
}
