//
// SPDX-FileCopyrightText: The LineageOS Project
// SPDX-License-Identifier: Apache-2.0
//

package org.lineageos.projection;

import android.os.Bundle;
import androidx.preference.PreferenceFragmentCompat;

import org.lineageos.projection.keystone.KeystoneController;
import org.lineageos.projection.rotation.RotationController;

public class ProjectionSettingsFragment extends PreferenceFragmentCompat {

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.projection_settings, rootKey);

        findPreference(ProjectionSettings.KEY_ORIENTATION)
                .setOnPreferenceChangeListener((preference, newValue) -> {
                    RotationController.apply((String) newValue);
                    return true;
                });

        findPreference("reset_keystone")
                .setOnPreferenceClickListener(preference -> {
                    KeystoneController.reset(requireContext());
                    return true;
                });
    }
}
