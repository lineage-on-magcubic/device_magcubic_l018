//
// SPDX-FileCopyrightText: The LineageOS Project
// SPDX-License-Identifier: Apache-2.0
//

package org.lineageos.projection.rotation;

import org.lineageos.projection.ProjectionSettings;
import org.lineageos.projection.utils.HardwareUtils;

public final class RotationController {

    private RotationController() {}

    public static void apply(String orientation) {
        if (ProjectionSettings.ORIENTATION_CEILING.equals(orientation)) {
            HardwareUtils.setFlip(true, true);
        } else {
            HardwareUtils.setFlip(false, false);
        }
    }
}
