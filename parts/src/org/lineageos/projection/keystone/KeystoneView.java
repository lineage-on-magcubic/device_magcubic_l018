//
// SPDX-FileCopyrightText: The LineageOS Project
// SPDX-License-Identifier: Apache-2.0
//

package org.lineageos.projection.keystone;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class KeystoneView extends View {
    private static final String[] CORNER_NAMES = {
            "Top left", "Top right", "Bottom left", "Bottom right"
    };

    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] values = new int[8];
    private int selected = 0;

    public KeystoneView(Context c, AttributeSet a) {
        super(c, a);
        line.setColor(0xFFFFFFFF);
        line.setStrokeWidth(3f);
        line.setStyle(Paint.Style.STROKE);
        text.setColor(0xFFFFFFFF);
        text.setTextSize(36f);
        text.setTextAlign(Paint.Align.CENTER);
    }

    public void setState(int selected, int[] newValues) {
        this.selected = Math.max(0, Math.min(3, selected));
        if (newValues != null) {
            int n = Math.min(values.length, newValues.length);
            System.arraycopy(newValues, 0, values, 0, n);
            for (int i = n; i < values.length; i++) {
                values[i] = 0;
            }
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        c.drawColor(0xFF000000);

        // Grid
        line.setAlpha(110);
        for (int i = 1; i < 16; i++) {
            float x = w * i / 16f;
            c.drawLine(x, 0, x, h, line);
        }
        for (int i = 1; i < 9; i++) {
            float y = h * i / 9f;
            c.drawLine(0, y, w, y, line);
        }

        // Border and diagonals
        line.setAlpha(255);
        c.drawRect(2, 2, w - 2, h - 2, line);
        c.drawLine(0, 0, w, h, line);
        c.drawLine(w, 0, 0, h, line);

        // Corner markers; the selected one is larger and yellow
        float[][] pos = {
                {40f, 40f},
                {w - 40f, 40f},
                {40f, h - 40f},
                {w - 40f, h - 40f}
        };
        for (int i = 0; i < 4; i++) {
            boolean sel = i == selected;
            dot.setColor(sel ? 0xFFFFCC00 : 0xFF2D5BFF);
            c.drawCircle(pos[i][0], pos[i][1], sel ? 40f : 24f, dot);
        }

        int idx = selected * 2;
        String label = CORNER_NAMES[selected] + "  x:" + values[idx] + "  y:" + values[idx + 1];
        c.drawText(label, w / 2f, h / 2f - 20f, text);
        c.drawText("D-pad: move   OK: next corner   Back: done", w / 2f, h / 2f + 40f, text);
    }
}
