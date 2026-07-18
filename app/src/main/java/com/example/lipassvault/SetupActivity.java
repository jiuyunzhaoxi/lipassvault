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

public class SetupActivity extends AppCompatActivity {
    private EditText passwordEditText;
    private EditText confirmEditText;
    private Button setupButton;
    private ImageButton togglePasswordBtn1;
    private ImageButton togglePasswordBtn2;
    private AccountViewModel viewModel;
    private boolean isPassword1Visible = false;
    private boolean isPassword2Visible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup);

        // 设置全屏显示，但不隐藏状态栏
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        );

        setTitle("设置主密码");
        viewModel = new AccountViewModel(this);

        passwordEditText = findViewById(R.id.passwordEditText);
        confirmEditText = findViewById(R.id.confirmEditText);
        setupButton = findViewById(R.id.setupButton);
        togglePasswordBtn1 = findViewById(R.id.togglePasswordBtn1);
        togglePasswordBtn2 = findViewById(R.id.togglePasswordBtn2);

        // 设置密码显示/隐藏按钮点击事件
        ClickUtils.setOnClickListener(togglePasswordBtn1, v -> togglePassword1Visibility());
        ClickUtils.setOnClickListener(togglePasswordBtn2, v -> togglePassword2Visibility());

        // 自动弹出软键盘并获取焦点
        passwordEditText.requestFocus();
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);

        setupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String password = passwordEditText.getText().toString();
                String confirm = confirmEditText.getText().toString();

                if (password.isEmpty() || confirm.isEmpty()) {
                    Toast.makeText(SetupActivity.this, "请输入密码", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!password.equals(confirm)) {
                    Toast.makeText(SetupActivity.this, "两次密码不一致", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (password.length() < 6) {
                    Toast.makeText(SetupActivity.this, "密码至少6位", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 设置密码成功，隐藏软键盘
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null && getCurrentFocus() != null) {
                    imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
                }

                viewModel.setMasterPassword(password);

                // 清除锁定状态
                clearAutoLockTimes();

                Toast.makeText(SetupActivity.this, "主密码设置成功", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(SetupActivity.this, AccountListActivity.class);
                startActivity(intent);
                finish();
            }
        });

        // 当第一个输入框输入完成后，自动跳到第二个输入框
        passwordEditText.setOnEditorActionListener((v, actionId, event) -> {
            confirmEditText.requestFocus();
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 每次回到页面时重新获取焦点
        passwordEditText.postDelayed(new Runnable() {
            @Override
            public void run() {
                passwordEditText.requestFocus();
                getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
            }
        }, 100);
    }

    private void clearAutoLockTimes() {
        SharedPreferences prefs = getSharedPreferences("lipass_prefs", MODE_PRIVATE);
        prefs.edit()
                .remove("last_exit_time")
                .remove("last_active_time")
                .apply();
    }

    private void togglePassword1Visibility() {
        if (isPassword1Visible) {
            // 隐藏密码
            passwordEditText.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            togglePasswordBtn1.setImageResource(android.R.drawable.ic_menu_view);
            togglePasswordBtn1.setContentDescription("显示密码");
        } else {
            // 显示密码
            passwordEditText.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            togglePasswordBtn1.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            togglePasswordBtn1.setContentDescription("隐藏密码");
        }
        // 移动光标到末尾
        passwordEditText.setSelection(passwordEditText.getText().length());
        isPassword1Visible = !isPassword1Visible;
    }

    private void togglePassword2Visibility() {
        if (isPassword2Visible) {
            // 隐藏密码
            confirmEditText.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            togglePasswordBtn2.setImageResource(android.R.drawable.ic_menu_view);
            togglePasswordBtn2.setContentDescription("显示密码");
        } else {
            // 显示密码
            confirmEditText.setInputType(
                    InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            togglePasswordBtn2.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
            togglePasswordBtn2.setContentDescription("隐藏密码");
        }
        // 移动光标到末尾
        confirmEditText.setSelection(confirmEditText.getText().length());
        isPassword2Visible = !isPassword2Visible;
    }
}