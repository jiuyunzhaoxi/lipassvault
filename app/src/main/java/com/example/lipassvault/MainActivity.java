package com.example.lipassvault;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private Handler handler;
    private boolean hasJumped = false;
    private long appStartTime;
    private boolean shouldCheckLock = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "应用启动");

        try {
            setContentView(R.layout.activity_main);
            appStartTime = System.currentTimeMillis();

            handler = new Handler(Looper.getMainLooper());

            // 检查是否应该直接显示锁屏界面
            checkShouldLock();

        } catch (Exception e) {
            Log.e(TAG, "加载布局失败", e);
            jumpToLogin();
        }
    }

    private void checkShouldLock() {
        AccountViewModel viewModel = new AccountViewModel(this);

        // 如果是第一次运行，直接跳转到设置页
        if (viewModel.isFirstRun()) {
            jumpBasedOnFirstRun();
            return;
        }

        // 检查自动锁定
        String autoLockStr = viewModel.getSetting("auto_lock", "5");
        int lockMinutes;

        try {
            lockMinutes = Integer.parseInt(autoLockStr);
        } catch (NumberFormatException e) {
            lockMinutes = 5;
        }

        // 获取上次退出时间
        SharedPreferences prefs = getSharedPreferences("lipass_prefs", MODE_PRIVATE);
        long lastExitTime = prefs.getLong("last_exit_time", 0);
        long currentTime = System.currentTimeMillis();

        // 检查是否超过锁定时间（注意：0表示立即锁定）
        boolean shouldLock = false;
        if (lockMinutes == 0) {
            // 立即锁定：只要上次有退出时间，就需要锁定
            shouldLock = (lastExitTime > 0);
        } else {
            // 按分钟锁定
            long lockTimeMillis = lockMinutes * 60 * 1000L;
            shouldLock = (lastExitTime > 0 && (currentTime - lastExitTime) > lockTimeMillis);
        }

        if (shouldLock) {
            // 需要重新登录
            Log.d(TAG, "超过锁定时间，需要重新登录");
            jumpToLogin();
        } else {
            // 正常跳转
            jumpBasedOnFirstRun();
        }
    }

    private void jumpBasedOnFirstRun() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed() || hasJumped) {
                    return;
                }

                try {
                    Log.d(TAG, "准备跳转");
                    AccountViewModel viewModel = new AccountViewModel(MainActivity.this);

                    Intent intent;
                    if (viewModel.isFirstRun()) {
                        Log.d(TAG, "首次运行，跳转到设置页");
                        intent = new Intent(MainActivity.this, SetupActivity.class);
                    } else {
                        Log.d(TAG, "非首次运行，跳转到登录页");
                        intent = new Intent(MainActivity.this, LoginActivity.class);
                    }

                    hasJumped = true;
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);

                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (!isFinishing()) {
                                finish();
                            }
                        }
                    }, 300);

                } catch (Exception e) {
                    Log.e(TAG, "跳转失败", e);
                    jumpToLogin();
                }
            }
        }, 1000);
    }

    private void jumpToLogin() {
        try {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            Log.e(TAG, "跳转到登录页失败", e);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        // 保存应用退出时间
        saveExitTime();
    }

    private void saveExitTime() {
        // 只有当应用确实退出时才保存时间
        if (isFinishing()) {
            SharedPreferences prefs = getSharedPreferences("lipass_prefs", MODE_PRIVATE);
            prefs.edit()
                    .putLong("last_exit_time", System.currentTimeMillis())
                    .apply();
            Log.d(TAG, "保存退出时间");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null) {
            handler.removeCallbacksAndMessages(null);
        }
        Log.d(TAG, "MainActivity销毁");
    }

    @Override
    protected void onPause() {
        super.onPause();
        // 防止在跳转过程中被回收
        if (hasJumped) {
            finish();
        }
    }
}