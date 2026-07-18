package com.example.lipassvault;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class AddAccountActivity extends AppCompatActivity {
    private EditText titleEditText;
    private EditText websiteEditText;
    private EditText usernameEditText;
    private EditText passwordEditText;
    private Spinner categorySpinner;
    private Button saveButton;
    private Button generateButton;
    private ImageButton togglePasswordBtn;
    private AccountViewModel viewModel;
    private boolean isPasswordVisible = false;

    private final View.OnClickListener generatePasswordListener = v -> {
        String password = viewModel.generatePassword();
        passwordEditText.setText(password);
        Toast.makeText(this, "已生成新密码", Toast.LENGTH_SHORT).show();
    };

    private final View.OnClickListener saveAccountListener = v -> {
        saveAccount();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_account);

        setTitle("添加新账户");
        viewModel = new AccountViewModel(this);

        initializeViews();
        setupCategorySpinner();
        setupEventListeners();
    }

    private void initializeViews() {
        titleEditText = findViewById(R.id.titleEditText);
        websiteEditText = findViewById(R.id.websiteEditText);
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        categorySpinner = findViewById(R.id.categorySpinner);
        saveButton = findViewById(R.id.saveButton);
        generateButton = findViewById(R.id.generateButton);
        togglePasswordBtn = findViewById(R.id.togglePasswordBtn);
    }

    private void setupEventListeners() {
        ClickUtils.setOnClickListener(generateButton, generatePasswordListener);
        ClickUtils.setOnClickListener(saveButton, saveAccountListener);
        ClickUtils.setOnClickListener(togglePasswordBtn, v -> togglePasswordVisibility());
    }

    private void setupCategorySpinner() {
        // 创建新的分类列表
        ArrayList<String> categories = new ArrayList<>();
        categories.add("选择分类");

        // 默认分类列表（始终包含）
        String[] defaultCategories = {
                "社交", "邮箱", "金融", "工作",
                "购物", "娱乐", "开发", "游戏", "学习"
        };

        // 先添加默认分类
        for (String defaultCat : defaultCategories) {
            if (!categories.contains(defaultCat)) {
                categories.add(defaultCat);
            }
        }

        // 获取数据库中的分类
        ArrayList<String> dbCategories = viewModel.getAllCategories();

        // 然后添加数据库中的分类，排除重复项
        for (String category : dbCategories) {
            if (category != null && !category.trim().isEmpty()
                    && !categories.contains(category.trim())
                    && !"选择分类".equals(category.trim())) {
                categories.add(category.trim());
            }
        }

        // 创建新的适配器
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);
        categorySpinner.setSelection(0);
    }

    private void saveAccount() {
        String title = titleEditText.getText().toString().trim();
        String website = websiteEditText.getText().toString().trim();
        String username = usernameEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String category = categorySpinner.getSelectedItem().toString();

        if (TextUtils.isEmpty(title) ||
                TextUtils.isEmpty(username) ||
                TextUtils.isEmpty(password)) {
            Toast.makeText(this, "请填写必填项", Toast.LENGTH_SHORT).show();
            return;
        }

        if ("选择分类".equals(category)) {
            category = "";
        }

        Result<Long> result = viewModel.addAccount(title, website, username, password, category);

        if (result.isSuccess()) {
            Toast.makeText(this, "账户添加成功", Toast.LENGTH_SHORT).show();

            // 重置表单
            titleEditText.setText("");
            websiteEditText.setText("");
            usernameEditText.setText("");
            passwordEditText.setText("");

            // 重新设置分类下拉框，确保显示最新的分类
            setupCategorySpinner();

            // 返回结果
            Intent resultIntent = new Intent();
            setResult(RESULT_OK, resultIntent);
            finish();
        } else {
            Toast.makeText(this, "添加失败: " + result.getError(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        Intent resultIntent = new Intent();
        setResult(RESULT_OK, resultIntent);
        super.onBackPressed();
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