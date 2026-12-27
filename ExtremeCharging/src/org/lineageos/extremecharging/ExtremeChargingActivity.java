/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.extremecharging;

import android.os.Bundle;

import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity;

public class ExtremeChargingActivity extends CollapsingToolbarBaseActivity {
    private static final String TAG_FRAGMENT = "extreme_charging";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(
                            com.android.settingslib.collapsingtoolbar.R.id.content_frame,
                            new ExtremeChargingFragment(),
                            TAG_FRAGMENT)
                    .commit();
        }
    }
}
