package com.example.lipassvault;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.io.File;

public class AccountListActivity extends AppCompatActivity {
    private static final String TAG = "AccountListActivity";

    private ListView listView;
    private EditText searchEditText;
    private AccountAdapter adapter;
    private AccountViewModel viewModel;
    private ArrayList<Account> allAccounts = new ArrayList<>();
    private ArrayList<Account> displayedAccounts = new ArrayList<>();

    // 底部导航栏相关
    private LinearLayout navHome, navAdd, navSettings;
    private TextView navHomeText, navAddText, navSettingsText;
    private ImageView navHomeIcon, navAddIcon, navSettingsIcon;
    private View currentFragmentView;
    private int currentPage = 0; // 0:主页, 1:添加, 2:设置

    // 自动锁定相关
    private long lastActiveTime = 0;
    private boolean isAppInForeground = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_list);

        setTitle("Li-Pass Vault");
        viewModel = new AccountViewModel(this);

        // 检查是否应该锁定（从后台返回时）
        checkAutoLockOnResume();

        initializeViews();
        setupBottomNavigation();
        loadAccounts();
        setupEventListeners();
        showHomePage(); // 默认显示主页
        updateBottomNavigation(0); // 默认选中主页
    }

    @Override
    protected void onResume() {
        super.onResume();
        isAppInForeground = true;
        checkAutoLockOnResume();

        // 当从其他Activity返回时，重新加载数据
        if (currentPage == 0) {
            loadAccounts();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        isAppInForeground = false;
        lastActiveTime = System.currentTimeMillis();
        saveLastActiveTime();
    }

    @Override
    protected void onStop() {
        super.onStop();
        saveExitTime();
    }

    private void saveLastActiveTime() {
        // 保存最后活动时间
        getSharedPreferences("lipass_prefs", MODE_PRIVATE)
                .edit()
                .putLong("last_active_time", System.currentTimeMillis())
                .apply();
    }

    private void saveExitTime() {
        // 保存退出时间
        getSharedPreferences("lipass_prefs", MODE_PRIVATE)
                .edit()
                .putLong("last_exit_time", System.currentTimeMillis())
                .apply();
    }

    private void checkAutoLockOnResume() {
        SharedPreferences prefs = getSharedPreferences("lipass_prefs", MODE_PRIVATE);
        long lastActive = prefs.getLong("last_active_time", 0);
        long currentTime = System.currentTimeMillis();

        if (lastActive > 0) {
            // 获取自动锁定设置
            String autoLockStr = viewModel.getSetting("auto_lock", "5");
            int lockMinutes;

            try {
                lockMinutes = Integer.parseInt(autoLockStr);
            } catch (NumberFormatException e) {
                lockMinutes = 5;
            }

            if (lockMinutes == 0) {
                // 立即锁定：只要有上次活动时间就需要锁定
                lockApp();
                return;
            }

            long lockTimeMillis = lockMinutes * 60 * 1000L;

            // 检查是否超过锁定时间
            if ((currentTime - lastActive) > lockTimeMillis) {
                // 锁定应用
                lockApp();
            } else {
                // 清除上次活动时间，重新开始计时
                prefs.edit().remove("last_active_time").apply();
            }
        }
    }

    private void lockApp() {
        Log.d(TAG, "锁定应用");

        // 清除活动时间
        getSharedPreferences("lipass_prefs", MODE_PRIVATE)
                .edit()
                .remove("last_active_time")
                .remove("last_exit_time")
                .apply();

        // 跳转到登录页
        Toast.makeText(this, "应用已锁定，请重新登录", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void initializeViews() {
        listView = findViewById(R.id.listView);
        searchEditText = findViewById(R.id.searchEditText);

        // 底部导航栏
        navHome = findViewById(R.id.navHome);
        navAdd = findViewById(R.id.navAdd);
        navSettings = findViewById(R.id.navSettings);

        // 获取导航栏的图标和文本
        navHomeIcon = (ImageView) navHome.getChildAt(0);
        navHomeText = (TextView) navHome.getChildAt(1);

        navAddIcon = (ImageView) navAdd.getChildAt(0);
        navAddText = (TextView) navAdd.getChildAt(1);

        navSettingsIcon = (ImageView) navSettings.getChildAt(0);
        navSettingsText = (TextView) navSettings.getChildAt(1);
    }

    private void setupBottomNavigation() {
        // 主页导航
        ClickUtils.setOnClickListener(navHome, v -> {
            showHomePage();
            updateBottomNavigation(0);
        });

        // 添加页面导航
        ClickUtils.setOnClickListener(navAdd, v -> {
            showAddPage();
            updateBottomNavigation(1);
        });

        // 设置页面导航
        ClickUtils.setOnClickListener(navSettings, v -> {
            showSettingsPage();
            updateBottomNavigation(2);
        });
    }

    private void updateBottomNavigation(int selectedIndex) {
        // 重置所有导航项颜色
        resetBottomNavigationColors();

        // 设置选中项颜色
        int selectedColor = 0xFF6200EE; // 紫色
        int normalColor = 0xFF666666;   // 灰色

        switch (selectedIndex) {
            case 0: // 主页
                if (navHomeText != null) navHomeText.setTextColor(selectedColor);
                if (navHomeIcon != null) navHomeIcon.setColorFilter(selectedColor);
                break;

            case 1: // 添加
                if (navAddText != null) navAddText.setTextColor(selectedColor);
                if (navAddIcon != null) navAddIcon.setColorFilter(selectedColor);
                break;

            case 2: // 设置
                if (navSettingsText != null) navSettingsText.setTextColor(selectedColor);
                if (navSettingsIcon != null) navSettingsIcon.setColorFilter(selectedColor);
                break;
        }

        currentPage = selectedIndex;
    }

    private void resetBottomNavigationColors() {
        int normalColor = 0xFF666666; // 灰色

        if (navHomeText != null) navHomeText.setTextColor(normalColor);
        if (navHomeIcon != null) navHomeIcon.setColorFilter(normalColor);

        if (navAddText != null) navAddText.setTextColor(normalColor);
        if (navAddIcon != null) navAddIcon.setColorFilter(normalColor);

        if (navSettingsText != null) navSettingsText.setTextColor(normalColor);
        if (navSettingsIcon != null) navSettingsIcon.setColorFilter(normalColor);
    }

    private void showHomePage() {
        // 隐藏其他页面
        hideFragments();

        // 显示主页相关控件
        searchEditText.setVisibility(View.VISIBLE);
        listView.setVisibility(View.VISIBLE);

        setTitle("账户列表");
        loadAccounts();
    }

    private void showAddPage() {
        // 隐藏其他页面
        hideFragments();

        // 显示添加页面
        View addView = LayoutInflater.from(this).inflate(R.layout.fragment_add, null);
        ViewGroup container = findViewById(R.id.fragment_container);
        container.addView(addView);
        container.setVisibility(View.VISIBLE);
        currentFragmentView = addView;

        setTitle("添加账户");
        setupAddPage(addView);
    }

    private void showSettingsPage() {
        // 隐藏其他页面
        hideFragments();

        // 显示设置页面
        View settingsView = LayoutInflater.from(this).inflate(R.layout.fragment_settings, null);
        ViewGroup container = findViewById(R.id.fragment_container);
        container.addView(settingsView);
        container.setVisibility(View.VISIBLE);
        currentFragmentView = settingsView;

        setTitle("设置");
        setupSettingsPage(settingsView);
    }

    private void hideFragments() {
        // 隐藏主页控件
        searchEditText.setVisibility(View.GONE);
        listView.setVisibility(View.GONE);

        // 隐藏Fragment容器
        ViewGroup container = findViewById(R.id.fragment_container);
        container.setVisibility(View.GONE);

        // 移除当前显示的fragment
        if (currentFragmentView != null && currentFragmentView.getParent() != null) {
            ((ViewGroup) currentFragmentView.getParent()).removeView(currentFragmentView);
            currentFragmentView = null;
        }
    }

    private void setupAddPage(View addView) {
        // 设置分类下拉框
        Spinner categorySpinner = addView.findViewById(R.id.quickCategory);

        // 构建分类列表（确保包含默认分类）
        ArrayList<String> categories = new ArrayList<>();
        categories.add("选择分类");

        // 默认分类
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

        // 添加数据库中的分类
        ArrayList<String> dbCategories = viewModel.getAllCategories();
        for (String dbCat : dbCategories) {
            if (dbCat != null && !dbCat.trim().isEmpty()
                    && !categories.contains(dbCat.trim())
                    && !"选择分类".equals(dbCat.trim())) {
                categories.add(dbCat.trim());
            }
        }

        android.widget.ArrayAdapter<String> spinnerAdapter = new android.widget.ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(spinnerAdapter);

        // 获取快速添加页面的UI元素
        EditText quickPassword = addView.findViewById(R.id.quickPassword);
        ImageButton quickTogglePasswordBtn = addView.findViewById(R.id.quickTogglePasswordBtn);
        final boolean[] isQuickPasswordVisible = {false};

        // 设置密码显示/隐藏按钮点击事件
        ClickUtils.setOnClickListener(quickTogglePasswordBtn, v -> {
            if (isQuickPasswordVisible[0]) {
                // 隐藏密码
                quickPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                quickTogglePasswordBtn.setImageResource(android.R.drawable.ic_menu_view);
                quickTogglePasswordBtn.setContentDescription("显示密码");
            } else {
                // 显示密码
                quickPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                quickTogglePasswordBtn.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
                quickTogglePasswordBtn.setContentDescription("隐藏密码");
            }
            // 移动光标到末尾
            quickPassword.setSelection(quickPassword.getText().length());
            isQuickPasswordVisible[0] = !isQuickPasswordVisible[0];
        });

        // 快速保存按钮
        ClickUtils.setOnClickListener(addView.findViewById(R.id.btnQuickSave), v -> {
            EditText titleView = addView.findViewById(R.id.quickTitle);
            EditText usernameView = addView.findViewById(R.id.quickUsername);
            EditText passwordView = addView.findViewById(R.id.quickPassword);

            String title = titleView.getText().toString().trim();
            String username = usernameView.getText().toString().trim();
            String password = passwordView.getText().toString().trim();
            String category = categorySpinner.getSelectedItem().toString();

            if (title.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "请填写必填项", Toast.LENGTH_SHORT).show();
                return;
            }

            if ("选择分类".equals(category)) {
                category = "";
            }

            Result<Long> result = viewModel.addAccount(title, "", username, password, category);
            if (result.isSuccess()) {
                Toast.makeText(this, "账户添加成功", Toast.LENGTH_SHORT).show();
                // 清空表单
                titleView.setText("");
                usernameView.setText("");
                passwordView.setText("");
                categorySpinner.setSelection(0);
                // 返回主页
                showHomePage();
                updateBottomNavigation(0);
            } else {
                Toast.makeText(this, "添加失败: " + result.getError(), Toast.LENGTH_SHORT).show();
            }
        });

        // 生成密码按钮
        ClickUtils.setOnClickListener(addView.findViewById(R.id.btnQuickGenerate), v -> {
            EditText passwordView = addView.findViewById(R.id.quickPassword);
            String password = viewModel.generatePassword();
            passwordView.setText(password);
            Toast.makeText(this, "已生成新密码", Toast.LENGTH_SHORT).show();
        });

        // 完整表单按钮
        ClickUtils.setOnClickListener(addView.findViewById(R.id.btnAdvancedAdd), v -> {
            Intent intent = new Intent(this, AddAccountActivity.class);
            startActivityForResult(intent, 1);
        });

        // 导入按钮
        ClickUtils.setOnClickListener(addView.findViewById(R.id.btnImport), v -> {
            Toast.makeText(this, "导入功能开发中", Toast.LENGTH_SHORT).show();
        });

        // 批量添加按钮
        ClickUtils.setOnClickListener(addView.findViewById(R.id.btnBatchAdd), v -> {
            Toast.makeText(this, "批量添加功能开发中", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupSettingsPage(View settingsView) {
        // 获取当前设置
        String autoLock = viewModel.getSetting("auto_lock", "5");
        String clipTimeout = viewModel.getSetting("clipboard_timeout", "30");

        // 设置自动锁定单选按钮
        RadioGroup lockGroup = settingsView.findViewById(R.id.radioLockGroup);
        if (lockGroup != null) {
            // 根据保存的值设置选中状态
            for (int i = 0; i < lockGroup.getChildCount(); i++) {
                RadioButton rb = (RadioButton) lockGroup.getChildAt(i);
                if (rb != null) {
                    String text = rb.getText().toString();
                    String value = text.replaceAll("[^0-9]", ""); // 提取数字
                    if (value.isEmpty() && text.equals("立即")) {
                        value = "0";
                    }

                    if (value.equals(autoLock)) {
                        rb.setChecked(true);
                        break;
                    }
                }
            }

            lockGroup.setOnCheckedChangeListener((group, checkedId) -> {
                RadioButton selected = group.findViewById(checkedId);
                if (selected != null) {
                    String text = selected.getText().toString();
                    String value = text.replaceAll("[^0-9]", ""); // 提取数字
                    if (value.isEmpty() && text.equals("立即")) {
                        value = "0";
                    }
                    viewModel.saveSetting("auto_lock", value);
                    Toast.makeText(this, "自动锁定时间已设置: " + selected.getText(), Toast.LENGTH_SHORT).show();

                    // 如果设置为立即锁定，立即清除活动时间
                    if ("0".equals(value)) {
                        getSharedPreferences("lipass_prefs", MODE_PRIVATE)
                                .edit()
                                .putLong("last_active_time", System.currentTimeMillis())
                                .apply();
                    }
                }
            });
        }

        // 设置剪贴板清除单选按钮
        RadioGroup clipGroup = settingsView.findViewById(R.id.radioClipGroup);
        if (clipGroup != null) {
            // 根据保存的值设置选中状态
            for (int i = 0; i < clipGroup.getChildCount(); i++) {
                RadioButton rb = (RadioButton) clipGroup.getChildAt(i);
                if (rb != null) {
                    String value = rb.getText().toString().replaceAll("[^0-9]", "");
                    if (value.equals(clipTimeout)) {
                        rb.setChecked(true);
                        break;
                    }
                }
            }

            clipGroup.setOnCheckedChangeListener((group, checkedId) -> {
                RadioButton selected = group.findViewById(checkedId);
                if (selected != null) {
                    String value = selected.getText().toString().replaceAll("[^0-9]", "");
                    viewModel.saveSetting("clipboard_timeout", value);
                    Toast.makeText(this, "剪贴板超时已设置: " + selected.getText(), Toast.LENGTH_SHORT).show();
                }
            });
        }

        // 备份按钮
        ClickUtils.setOnClickListener(settingsView.findViewById(R.id.btnBackup), v -> {
            try {
                // 显示备份确认对话框
                new AlertDialog.Builder(this)
                        .setTitle("备份数据")
                        .setMessage("是否要备份当前数据到下载目录？")
                        .setPositiveButton("备份", (dialog, which) -> {
                            // 在新线程中执行备份操作
                            new Thread(() -> {
                                boolean success = FileUtils.backupDatabase(AccountListActivity.this);

                                runOnUiThread(() -> {
                                    if (success) {
                                        Toast.makeText(AccountListActivity.this, "数据备份成功！请在下载目录查看", Toast.LENGTH_LONG).show();
                                    } else {
                                        Toast.makeText(AccountListActivity.this, "备份失败，请检查存储权限", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }).start();
                        })
                        .setNegativeButton("取消", null)
                        .show();
            } catch (Exception e) {
                Log.e(TAG, "备份数据失败", e);
                Toast.makeText(this, "备份失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // 恢复按钮
        ClickUtils.setOnClickListener(settingsView.findViewById(R.id.btnRestore), v -> {
            try {
                // 获取备份文件列表
                File[] backupFiles = FileUtils.getBackupFiles(this);

                if (backupFiles == null || backupFiles.length == 0) {
                    Toast.makeText(this, "没有找到备份文件", Toast.LENGTH_SHORT).show();
                    return;
                }

                // 创建文件列表
                String[] fileNames = new String[backupFiles.length];
                for (int i = 0; i < backupFiles.length; i++) {
                    fileNames[i] = backupFiles[i].getName();
                }

                // 显示恢复对话框
                new AlertDialog.Builder(this)
                        .setTitle("恢复数据")
                        .setMessage("选择要恢复的备份文件")
                        .setItems(fileNames, (dialog, which) -> {
                            File selectedFile = backupFiles[which];

                            // 显示确认对话框
                            new AlertDialog.Builder(this)
                                    .setTitle("确认恢复")
                                    .setMessage("是否要从 " + selectedFile.getName() + " 恢复数据？\n\n注意：当前数据将被覆盖！")
                                    .setPositiveButton("恢复", (dialog2, which2) -> {
                                        // 在新线程中执行恢复操作
                                        new Thread(() -> {
                                            boolean success = FileUtils.restoreDatabase(AccountListActivity.this, selectedFile);

                                            runOnUiThread(() -> {
                                                if (success) {
                                                    Toast.makeText(AccountListActivity.this, "数据恢复成功！请重新启动应用", Toast.LENGTH_LONG).show();

                                                    // 延迟后重启应用
                                                    new android.os.Handler().postDelayed(() -> {
                                                        Intent intent = new Intent(AccountListActivity.this, MainActivity.class);
                                                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                                        startActivity(intent);
                                                        finish();
                                                    }, 2000);
                                                } else {
                                                    Toast.makeText(AccountListActivity.this, "恢复失败", Toast.LENGTH_SHORT).show();
                                                }
                                            });
                                        }).start();
                                    })
                                    .setNegativeButton("取消", null)
                                    .show();
                        })
                        .setNegativeButton("取消", null)
                        .show();
            } catch (Exception e) {
                Log.e(TAG, "恢复数据失败", e);
                Toast.makeText(this, "恢复失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // 修改密码按钮
        ClickUtils.setOnClickListener(settingsView.findViewById(R.id.btnChangePassword), v -> {
            showChangePasswordDialog();
        });

        // 关于按钮
        ClickUtils.setOnClickListener(settingsView.findViewById(R.id.btnAbout), v -> {
            showAboutDialog();
        });

        // 退出登录按钮
        ClickUtils.setOnClickListener(settingsView.findViewById(R.id.btnLogout), v -> {
            showLogoutDialog();
        });
    }

    private void setupEventListeners() {
        // 搜索功能
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String keyword = s.toString().trim();
                filterAccounts(keyword);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 列表项点击事件（单击查看详情）
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < displayedAccounts.size()) {
                    Account account = displayedAccounts.get(position);
                    showAccountDetails(account);
                }
            }
        });

        // 列表项长按事件（用于编辑/删除）
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < displayedAccounts.size()) {
                    Account account = displayedAccounts.get(position);
                    showActionDialog(account);
                    return true;
                }
                return false;
            }
        });
    }

    private void loadAccounts() {
        try {
            Result<ArrayList<Account>> result = viewModel.getAccounts();
            if (result.isSuccess()) {
                allAccounts = result.getData();
                displayedAccounts = new ArrayList<>(allAccounts);

                if (adapter == null) {
                    adapter = new AccountAdapter();
                    listView.setAdapter(adapter);
                } else {
                    adapter.updateAccounts(displayedAccounts);
                }
            } else {
                Toast.makeText(this, "加载失败: " + result.getError(), Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "加载账户失败", e);
            Toast.makeText(this, "加载失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void filterAccounts(String keyword) {
        if (keyword.isEmpty()) {
            displayedAccounts = new ArrayList<>(allAccounts);
        } else {
            Result<ArrayList<Account>> result = viewModel.searchAccounts(keyword);
            if (result.isSuccess()) {
                displayedAccounts = result.getData();
            } else {
                displayedAccounts = new ArrayList<>();
            }
        }

        if (adapter != null) {
            adapter.updateAccounts(displayedAccounts);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            // 从添加页面返回，刷新列表
            loadAccounts();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            showSettingsPage();
            updateBottomNavigation(2);
            return true;
        } else if (item.getItemId() == R.id.action_search) {
            searchEditText.requestFocus();
            return true;
        } else if (item.getItemId() == R.id.action_add) {
            showAddPage();
            updateBottomNavigation(1);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAccountDetails(Account account) {
        try {
            String details = "🔐 账户详情\n\n" +
                    "标题: " + (account.title != null ? account.title : "") + "\n\n" +
                    "网站: " + (account.website != null && !account.website.isEmpty() ? account.website : "无网站") + "\n\n" +
                    "用户名: " + (account.username != null ? account.username : "") + "\n\n" +
                    "密码: " + "••••••••" + "\n\n" +
                    "分类: " + (account.category != null && !account.category.isEmpty() ? account.category : "未分类") + "\n\n" +
                    "创建时间: " + formatTime(account.createdTime);

            new AlertDialog.Builder(this)
                    .setTitle("账户详情")
                    .setMessage(details)
                    .setPositiveButton("复制密码", (dialog, which) -> {
                        copyToClipboard("密码", account.password);
                    })
                    .setNegativeButton("关闭", null)
                    .setNeutralButton("编辑", (dialog, which) -> {
                        showEditDialog(account);
                    })
                    .show();
        } catch (Exception e) {
            Log.e(TAG, "显示详情失败", e);
            Toast.makeText(this, "无法显示详情", Toast.LENGTH_SHORT).show();
        }
    }

    private void showActionDialog(Account account) {
        String[] options = {"编辑", "删除", "复制密码", "复制用户名", "取消"};

        new AlertDialog.Builder(this)
                .setTitle("操作选项")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0: // 编辑
                            showEditDialog(account);
                            break;
                        case 1: // 删除
                            showDeleteDialog(account);
                            break;
                        case 2: // 复制密码
                            copyToClipboard("密码", account.password);
                            break;
                        case 3: // 复制用户名
                            copyToClipboard("用户名", account.username);
                            break;
                        // case 4: 取消，不做任何操作
                    }
                })
                .show();
    }

    private void showEditDialog(Account account) {
        try {
            View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_account, null);

            EditText titleEdit = dialogView.findViewById(R.id.editTitle);
            EditText websiteEdit = dialogView.findViewById(R.id.editWebsite);
            EditText usernameEdit = dialogView.findViewById(R.id.editUsername);
            EditText passwordEdit = dialogView.findViewById(R.id.editPassword);
            EditText categoryEdit = dialogView.findViewById(R.id.editCategory);
            EditText notesEdit = dialogView.findViewById(R.id.editNotes);
            Button generateBtn = dialogView.findViewById(R.id.generateButton);
            ImageButton togglePasswordBtn = dialogView.findViewById(R.id.togglePasswordBtn);

            // 填充数据
            titleEdit.setText(account.title != null ? account.title : "");
            websiteEdit.setText(account.website != null ? account.website : "");
            usernameEdit.setText(account.username != null ? account.username : "");
            passwordEdit.setText(account.password != null ? account.password : "");
            categoryEdit.setText(account.category != null ? account.category : "");
            if (notesEdit != null) {
                notesEdit.setText(account.notes != null ? account.notes : "");
            }

            // 密码显示/隐藏功能
            final boolean[] isPasswordVisible = {false};
            ClickUtils.setOnClickListener(togglePasswordBtn, v -> {
                if (isPasswordVisible[0]) {
                    // 隐藏密码
                    passwordEdit.setInputType(
                            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    togglePasswordBtn.setImageResource(android.R.drawable.ic_menu_view);
                    togglePasswordBtn.setContentDescription("显示密码");
                } else {
                    // 显示密码
                    passwordEdit.setInputType(
                            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    togglePasswordBtn.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
                    togglePasswordBtn.setContentDescription("隐藏密码");
                }
                // 移动光标到末尾
                passwordEdit.setSelection(passwordEdit.getText().length());
                isPasswordVisible[0] = !isPasswordVisible[0];
            });

            ClickUtils.setOnClickListener(generateBtn, v -> {
                String newPassword = viewModel.generatePassword();
                passwordEdit.setText(newPassword);
                Toast.makeText(this, "已生成新密码", Toast.LENGTH_SHORT).show();
            });

            new AlertDialog.Builder(this)
                    .setTitle("编辑账户")
                    .setView(dialogView)
                    .setPositiveButton("保存", (dialog, which) -> {
                        String newTitle = titleEdit.getText().toString().trim();
                        String newWebsite = websiteEdit.getText().toString().trim();
                        String newUsername = usernameEdit.getText().toString().trim();
                        String newPassword = passwordEdit.getText().toString().trim();
                        String newCategory = categoryEdit.getText().toString().trim();
                        String newNotes = notesEdit != null ? notesEdit.getText().toString().trim() : "";

                        if (newTitle.isEmpty() || newUsername.isEmpty() || newPassword.isEmpty()) {
                            Toast.makeText(this, "请填写必填项（带*号）", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Account updatedAccount = new Account();
                        updatedAccount.id = account.id;
                        updatedAccount.title = newTitle;
                        updatedAccount.website = newWebsite;
                        updatedAccount.username = newUsername;
                        updatedAccount.password = newPassword;
                        updatedAccount.category = newCategory;
                        updatedAccount.notes = newNotes;
                        updatedAccount.createdTime = account.createdTime;

                        Result<Boolean> result = viewModel.updateAccount(updatedAccount);
                        if (result.isSuccess()) {
                            Toast.makeText(this, "账户已更新", Toast.LENGTH_SHORT).show();
                            loadAccounts();
                        } else {
                            Toast.makeText(this, "更新失败: " + result.getError(), Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();

        } catch (Exception e) {
            Log.e(TAG, "显示编辑对话框失败", e);
            Toast.makeText(this, "无法显示编辑对话框", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteDialog(Account account) {
        try {
            new AlertDialog.Builder(this)
                    .setTitle("删除确认")
                    .setMessage("确定要删除账户 \"" + account.title + "\" 吗？")
                    .setPositiveButton("删除", (dialog, which) -> {
                        Result<Boolean> result = viewModel.deleteAccount(account.id);
                        if (result.isSuccess()) {
                            Toast.makeText(this, "删除成功", Toast.LENGTH_SHORT).show();
                            loadAccounts();
                        } else {
                            Toast.makeText(this, "删除失败: " + result.getError(), Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("取消", null)
                    .show();
        } catch (Exception e) {
            Log.e(TAG, "显示删除对话框失败", e);
            Toast.makeText(this, "无法显示删除对话框", Toast.LENGTH_SHORT).show();
        }
    }

    private void showChangePasswordDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_settings, null);

        EditText oldPassword = new EditText(this);
        oldPassword.setHint("当前密码");
        oldPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        EditText newPassword = new EditText(this);
        newPassword.setHint("新密码");
        newPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        EditText confirmPassword = new EditText(this);
        confirmPassword.setHint("确认新密码");
        confirmPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
                android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);
        layout.addView(oldPassword);
        layout.addView(newPassword);
        layout.addView(confirmPassword);

        new AlertDialog.Builder(this)
                .setTitle("修改主密码")
                .setView(layout)
                .setPositiveButton("确定", (dialog, which) -> {
                    String oldPwd = oldPassword.getText().toString();
                    String newPwd = newPassword.getText().toString();
                    String confirmPwd = confirmPassword.getText().toString();

                    if (oldPwd.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
                        Toast.makeText(this, "请填写所有字段", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!newPwd.equals(confirmPwd)) {
                        Toast.makeText(this, "两次输入的新密码不一致", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (newPwd.length() < 6) {
                        Toast.makeText(this, "新密码至少需要6位", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // 验证旧密码
                    if (viewModel.verifyPassword(oldPwd)) {
                        viewModel.setMasterPassword(newPwd);
                        Toast.makeText(this, "密码修改成功", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "当前密码错误", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showAboutDialog() {
        String aboutText = "🔒 Li-Pass Vault\n\n" +
                "版本: 1.0.0\n" +
                "开发者: 李成飞\n\n" +
                "功能特色:\n" +
                "• 安全密码管理\n" +
                "• 本地加密存储\n" +
                "• 随机密码生成\n" +
                "• 分类管理\n" +
                "• 快速搜索\n\n" +
                "© 2025 Android课程大作业";

        new AlertDialog.Builder(this)
                .setTitle("关于应用")
                .setMessage(aboutText)
                .setPositiveButton("确定", null)
                .show();
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("退出登录")
                .setMessage("确定要退出登录吗？")
                .setPositiveButton("退出", (dialog, which) -> {
                    viewModel.logout();
                    Intent intent = new Intent(this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void copyToClipboard(String label, String text) {
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText(label, text);
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, label + "已复制到剪贴板", Toast.LENGTH_SHORT).show();

            // 根据设置，定时清除剪贴板
            String timeoutStr = viewModel.getSetting("clipboard_timeout", "30");
            try {
                int timeout = Integer.parseInt(timeoutStr) * 1000; // 转换为毫秒
                if (timeout > 0) {
                    new android.os.Handler().postDelayed(() -> {
                        clipboard.setPrimaryClip(ClipData.newPlainText("", ""));
                    }, timeout);
                }
            } catch (NumberFormatException e) {
                Log.e(TAG, "剪贴板超时设置错误", e);
            }
        } catch (Exception e) {
            Toast.makeText(this, "复制失败", Toast.LENGTH_SHORT).show();
        }
    }

    private String formatTime(long timeMillis) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            return sdf.format(new Date(timeMillis));
        } catch (Exception e) {
            return "未知时间";
        }
    }

    // 适配器类
    class AccountAdapter extends BaseAdapter {
        private ArrayList<Account> accounts;

        public AccountAdapter() {
            this.accounts = displayedAccounts;
        }

        public void updateAccounts(ArrayList<Account> newAccounts) {
            this.accounts = newAccounts;
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return accounts.size();
        }

        @Override
        public Object getItem(int position) {
            return accounts.get(position);
        }

        @Override
        public long getItemId(int position) {
            Account account = accounts.get(position);
            return account.id;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;

            if (convertView == null) {
                convertView = LayoutInflater.from(AccountListActivity.this)
                        .inflate(R.layout.item_account, parent, false);
                holder = new ViewHolder(convertView);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            Account account = accounts.get(position);
            holder.bind(account);

            return convertView;
        }

        class ViewHolder {
            TextView titleView;
            TextView usernameView;
            TextView websiteView;
            TextView categoryView;

            ViewHolder(View view) {
                titleView = view.findViewById(R.id.titleView);
                usernameView = view.findViewById(R.id.usernameView);
                websiteView = view.findViewById(R.id.websiteView);
                categoryView = view.findViewById(R.id.categoryView);
            }

            void bind(Account account) {
                titleView.setText(account.title != null ? account.title : "未命名");
                usernameView.setText(account.username != null ? account.username : "无用户名");
                websiteView.setText(account.website != null && !account.website.isEmpty() ? account.website : "无网站");
                categoryView.setText(account.category != null && !account.category.isEmpty() ? account.category : "未分类");
            }
        }
    }
}