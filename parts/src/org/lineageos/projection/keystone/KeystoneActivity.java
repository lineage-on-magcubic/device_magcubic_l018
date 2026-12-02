//
// SPDX-FileCopyrightText: The LineageOS Project
// SPDX-License-Identifier: Apache-2.0
//

package org.lineageos.projection.keystone;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.KeyEvent;

import org.lineageos.projection.ProjectionSettings;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

public class KeystoneActivity extends Activity {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final AtomicReference<int[]> latest = new AtomicReference<>();

    private Context appContext;
    private KeystoneView view;
    private int[] corners;
    private int selected = 0;   // 0=TL 1=TR 2=BL 3=BR

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        appContext = getApplicationContext();
        view = new KeystoneView(this, null);
        setContentView(view);

        int[] saved = ProjectionSettings.getCorners(this);
        corners = saved.length >= 8 ? saved : new int[8];
        view.setState(selected, corners);
    }

    @Override
    protected void onPause() {
        super.onPause();
        latest.set(null);
        int[] snapshot = corners.clone();
        executor.execute(() -> KeystoneController.applyAndSave(appContext, snapshot));
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        int r = event.getRepeatCount();
        int step = r > 12 ? 4 : r > 4 ? 2 : 1;
        int dx = 0, dy = 0;

        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_LEFT:
                dx = -step;
                break;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                dx =  step;
                break;
            case KeyEvent.KEYCODE_DPAD_UP:
                dy = -step;
                break;
            case KeyEvent.KEYCODE_DPAD_DOWN:
                dy =  step;
                break;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
                if (r == 0) {
                    selected = (selected + 1) % 4;
                    view.setState(selected, corners);
                }
                return true;
            default:
                return super.onKeyDown(keyCode, event);
        }

        int i = selected * 2;
        int nx = ProjectionSettings.clampCorner(i, corners[i] + dx);
        int ny = ProjectionSettings.clampCorner(i + 1, corners[i + 1] + dy);
        if (nx == corners[i] && ny == corners[i + 1]) return true;   // at the limit, send nothing
        corners[i] = nx;
        corners[i + 1] = ny;

        view.setState(selected, corners);
        latest.set(corners.clone());
        executor.execute(() -> {
            int[] next = latest.getAndSet(null);
            if (next != null) {
                KeystoneController.apply(appContext, next);
            }
        });
        return true;
    }
}
