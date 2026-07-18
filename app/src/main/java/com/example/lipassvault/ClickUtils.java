package com.example.lipassvault;

import android.view.View;

public class ClickUtils {
    private static long lastClickTime = 0;
    private static final int MIN_CLICK_INTERVAL = 1000; // 1秒间隔防止快速点击

    public static boolean isFastClick() {
        long currentTime = System.currentTimeMillis();
        long interval = currentTime - lastClickTime;
        if (interval < MIN_CLICK_INTERVAL) {
            return true;
        }
        lastClickTime = currentTime;
        return false;
    }

    public static void setOnClickListener(View view, View.OnClickListener listener) {
        view.setOnClickListener(v -> {
            if (!isFastClick()) {
                listener.onClick(v);
            }
        });
    }
}