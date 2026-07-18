package com.example.lipassvault;

import android.os.Handler;
import android.view.View;

public class DoubleClickDetector {
    private static final int DOUBLE_CLICK_INTERVAL = 300; // 双击间隔300毫秒
    private static long lastClickTime = 0;
    private static boolean isDoubleClick = false;
    private static Handler handler = new Handler();

    public interface OnDoubleClickListener {
        void onDoubleClick(View view);
        void onSingleClick(View view);
    }

    public static void setOnClickListener(View view, OnDoubleClickListener listener) {
        view.setOnClickListener(v -> {
            long currentTime = System.currentTimeMillis();
            long interval = currentTime - lastClickTime;

            if (interval < DOUBLE_CLICK_INTERVAL) {
                // 双击
                isDoubleClick = true;
                handler.removeCallbacksAndMessages(null);
                if (listener != null) {
                    listener.onDoubleClick(v);
                }
            } else {
                // 可能是单击，延迟判断
                isDoubleClick = false;
                handler.postDelayed(() -> {
                    if (!isDoubleClick && listener != null) {
                        listener.onSingleClick(v);
                    }
                }, DOUBLE_CLICK_INTERVAL);
            }

            lastClickTime = currentTime;
        });
    }

    public static boolean isDoubleClick() {
        long currentTime = System.currentTimeMillis();
        long interval = currentTime - lastClickTime;
        return interval < DOUBLE_CLICK_INTERVAL;
    }
}