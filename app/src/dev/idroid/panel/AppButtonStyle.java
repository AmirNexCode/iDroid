// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;

final class AppButtonStyle {
    private AppButtonStyle() { }

    static void dialogButton(Button button, Context context, boolean primary) {
        int fill = primary ? ThemePrefs.accent(context) : ThemePrefs.card(context);
        int text = primary ? ThemePrefs.onAccent(context) : ThemePrefs.accent(context);
        int stroke = primary ? Color.TRANSPARENT : ThemePrefs.line(context);
        pill(button, context, fill, text, stroke, 48);
    }

    static void tintDialogButton(Button button, Context context, int color, boolean primary) {
        int fill = primary ? color : ThemePrefs.card(context);
        int text = primary ? ThemePrefs.onColor(color) : color;
        int stroke = primary ? Color.TRANSPARENT : ThemePrefs.line(context);
        int rippleInk = primary ? ThemePrefs.onColor(text) : text;
        pill(button, context, fill, text, stroke, 48, rippleInk);
    }

    static void press(View view) {
        if (view instanceof Button && !ThemePrefs.isDark(view.getContext())) {
            ((Button) view).setStateListAnimator(null);
            view.setElevation(0f);
            view.setTranslationZ(0f);
        }
        view.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                v.animate().cancel();
                v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(80).start();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                v.animate().cancel();
                v.animate().scaleX(1f).scaleY(1f).setDuration(110).start();
            }
            return false;
        });
    }

    static RippleDrawable pillDrawable(Context context, int fill, int rippleInk, int stroke, int heightDp) {
        float density = context.getResources().getDisplayMetrics().density;
        float radius = Math.round(heightDp * density) / 2f;
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(radius);
        if (stroke != Color.TRANSPARENT) shape.setStroke(Math.max(1, Math.round(density)), stroke);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(radius);
        int rippleColor = (rippleInk & 0x00ffffff) | 0x33000000;
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), shape, mask);
    }

    private static void pill(Button button, Context context, int fill, int text, int stroke, int heightDp) {
        pill(button, context, fill, text, stroke, heightDp, text);
    }

    private static void pill(Button button, Context context, int fill, int text, int stroke,
                            int heightDp, int rippleInk) {
        float density = context.getResources().getDisplayMetrics().density;
        int height = Math.round(heightDp * density);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(height);
        button.setMinimumHeight(height);
        button.setMinimumWidth(0);
        int horizontal = Math.round(16 * density);
        int vertical = Math.round(8 * density);
        button.setPadding(horizontal, vertical, horizontal, vertical);
        button.setStateListAnimator(null);
        if (!ThemePrefs.isDark(context)) {
            button.setElevation(0f);
            button.setTranslationZ(0f);
        }
        button.setTextColor(text);
        button.setBackground(pillDrawable(context, fill, rippleInk, stroke, heightDp));
        press(button);
    }
}