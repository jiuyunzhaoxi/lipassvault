package com.example.lipassvault;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    private EditText passwordEditText;
    private Button loginButton;
    private ImageButton togglePasswordBtn;
    private AccountViewModel viewModel;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        setTitle("登录 Li-Pass Vault");
        viewModel = new AccountViewModel(this);

        // 确保窗口可以获得焦点
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);

        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        togglePasswordBtn = findViewById(R.id.togglePasswordBtn);

        // 清除之前的锁定状态
        clearAutoLockTimes();

        // 设置密码显示/隐藏按钮点击事件
        ClickUtils.setOnClickListener(togglePasswordBtn, v -> togglePasswordVisibility());

        // 自动获取焦点并显示键盘
        passwordEditText.requestFocus();
        showSoftKeyboard(passwordEditText);

        ClickUtils.setOnClickListener(loginButton, v -> {
            String password = passwordEditText.getText().toString();
            if (password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "请输入密码", Toast.LENGTH_SHORT).show();
                return;
            }

            if (viewModel.verifyPassword(password)) {
                // 清除锁定状态
                clearAutoLockTimes();
                Toast.makeText(LoginActivity.this, "登录成功", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(LoginActivity.this, AccountListActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(LoginActivity.this, "密码错误", Toast.LENGTH_SHORT).show();
                passwordEditText.setText("");
                passwordEditText.requestFocus();
                showSoftKeyboard(passwordEditText);
            }
        });

        // 监听EditText焦点变化
        passwordEditText.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    showSoftKeyboard(passwordEditText);
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 确保每次回到Activity时都能获得焦点
        if (passwordEditText != null) {
            passwordEditText.postDelayed(new Runnable() {
                @Override
                public void run() {
                    passwordEditText.requestFocus();
                    showSoftKeyboard(passwordEditText);
                }
            }, 100);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        hideSoftKeyboard();
    }

    private void showSoftKeyboard(View view) {
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
            }
        }
    }

    private void hideSoftKeyboard() {
        View view = this.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    private void clearAutoLockTimes() {
        SharedPreferences prefs = getSharedPreferences("lipass_prefs", MODE_PRIVATE);
        prefs.edit()
                .remove("last_exit_time")
                .remove("last_active_time")
                .apply();
    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            // 隐藏密码
            passwordEditText.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            togglePasswordBtn.setImageResource(android.R.drawable.ic_menu_view);
            togglePasswordBtn.setContentDescription("显示密码");
        } else {
            // 显示密码
            passwordEditText.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            togglePasswordBtn.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            togglePasswordBtn.setContentDescription("隐藏密码");
        }
        // 移动光标到末尾
        passwordEditText.setSelection(passwordEditText.getText().length());
        isPasswordVisible = !isPasswordVisible;
    }
}