/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.extremecharging;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class ExtremeChargingTileService extends TileService {

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateTile();
        }
    };

    @Override
    public void onStartListening() {
        super.onStartListening();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_BATTERY_CHANGED);
        filter.addAction(ExtremeChargingController.ACTION_STATE_CHANGED);
        registerReceiver(mReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        updateTile();
    }

    @Override
    public void onStopListening() {
        super.onStopListening();
        try {
            unregisterReceiver(mReceiver);
        } catch (IllegalArgumentException ignored) {
        }
    }

    @Override
    public void onClick() {
        super.onClick();
        boolean currentlyEnabled = ExtremeChargingController.isEnabled(this);
        ExtremeChargingController.setEnabled(this, !currentlyEnabled);
        updateTile();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }

        boolean enabled = ExtremeChargingController.isEnabled(this);
        int threshold = ExtremeChargingController.getThreshold(this);
        ExtremeChargingController.Eligibility eligibility =
                ExtremeChargingController.checkEligibility(this);

        if (enabled) {
            tile.setState(Tile.STATE_ACTIVE);
            tile.setSubtitle(getString(R.string.extreme_charging_tile_on));
        } else if (eligibility == ExtremeChargingController.Eligibility.ELIGIBLE) {
            tile.setState(Tile.STATE_INACTIVE);
            tile.setSubtitle(getString(R.string.extreme_charging_tile_off));
        } else {
            tile.setState(Tile.STATE_UNAVAILABLE);
            if (eligibility == ExtremeChargingController.Eligibility.ABOVE_THRESHOLD) {
                tile.setSubtitle(
                        getString(R.string.extreme_charging_tile_above_threshold, threshold));
            } else {
                tile.setSubtitle(getString(R.string.extreme_charging_tile_unplugged));
            }
        }

        tile.updateTile();
    }
}
