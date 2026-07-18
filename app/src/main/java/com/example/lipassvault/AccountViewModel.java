package com.example.lipassvault;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AccountViewModel {
    private final AccountRepository repository;
    private final SharedPrefHelper prefHelper;

    public AccountViewModel(Context context) {
        repository = new AccountRepository(context);
        prefHelper = new SharedPrefHelper(context);
    }

    public Result<ArrayList<Account>> getAccounts() {
        return repository.getAllAccounts();
    }

    public Result<Long> addAccount(Account account) {
        if (!account.isValid()) {
            return Result.error("账户信息不完整");
        }
        return repository.addAccount(account);
    }

    public Result<Long> addAccount(String title, String website, String username, String password, String category) {
        Account account = new Account(title, website, username, password, category);
        return addAccount(account);
    }

    public Result<Boolean> deleteAccount(int id) {
        return repository.deleteAccount(id);
    }

    public Result<Boolean> updateAccount(Account account) {
        if (!account.isValid()) {
            return Result.error("账户信息不完整");
        }
        return repository.updateAccount(account);
    }

    public boolean verifyPassword(String password) {
        return prefHelper.verifyMasterPassword(password);
    }

    public void setMasterPassword(String password) {
        prefHelper.saveMasterPassword(password);
    }

    public boolean isFirstRun() {
        return !prefHelper.hasMasterPassword();
    }

    public String generatePassword() {
        return PasswordGenerator.generatePassword();
    }

    public String generatePassword(PasswordGenerator.Strength strength) {
        return PasswordGenerator.generatePassword(strength);
    }

    public int checkPasswordStrength(String password) {
        return PasswordGenerator.calculateStrength(password);
    }

    public Result<ArrayList<Account>> searchAccounts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return repository.getAllAccounts();
        }
        return repository.searchAccounts(keyword.trim());
    }

    public Map<String, Object> getStatistics() {
        Result<ArrayList<Account>> result = repository.getAllAccounts();
        Map<String, Object> stats = new HashMap<>();

        if (result.isSuccess()) {
            ArrayList<Account> accounts = result.getData();
            stats.put("total", accounts.size());

            // 分类统计
            Map<String, Integer> categoryCount = new HashMap<>();
            for (Account account : accounts) {
                String category = account.getDisplayCategory();
                categoryCount.put(category, categoryCount.getOrDefault(category, 0) + 1);
            }
            stats.put("categories", categoryCount);

            // 最近添加的账户
            ArrayList<String> recentAccounts = new ArrayList<>();
            int count = Math.min(accounts.size(), 3);
            for (int i = 0; i < count; i++) {
                recentAccounts.add(accounts.get(i).title);
            }
            stats.put("recent", recentAccounts);

            // 密码强度统计
            int weakPasswords = 0;
            int mediumPasswords = 0;
            int strongPasswords = 0;

            for (Account account : accounts) {
                int strength = checkPasswordStrength(account.password);
                if (strength <= 3) weakPasswords++;
                else if (strength <= 6) mediumPasswords++;
                else strongPasswords++;
            }

            Map<String, Integer> strengthStats = new HashMap<>();
            strengthStats.put("weak", weakPasswords);
            strengthStats.put("medium", mediumPasswords);
            strengthStats.put("strong", strongPasswords);
            stats.put("password_strength", strengthStats);
        }

        return stats;
    }

    public ArrayList<String> getAllCategories() {
        try {
            ArrayList<String> categories = repository.getAllCategories();

            // 去重和清理
            ArrayList<String> uniqueCategories = new ArrayList<>();
            for (String category : categories) {
                if (category != null && !category.trim().isEmpty() && !uniqueCategories.contains(category.trim())) {
                    uniqueCategories.add(category.trim());
                }
            }

            return uniqueCategories;
        } catch (Exception e) {
            Log.e("AccountViewModel", "获取分类失败", e);
            return new ArrayList<>(); // 返回空列表，而不是默认分类
        }
    }

    private ArrayList<String> getDefaultCategories() {
        ArrayList<String> defaultCategories = new ArrayList<>();
        defaultCategories.add("社交");
        defaultCategories.add("邮箱");
        defaultCategories.add("金融");
        defaultCategories.add("工作");
        defaultCategories.add("购物");
        defaultCategories.add("娱乐");
        defaultCategories.add("开发");
        defaultCategories.add("游戏");
        defaultCategories.add("学习");
        return defaultCategories;
    }

    public void saveSetting(String key, String value) {
        prefHelper.saveSetting(key, value);
    }

    public String getSetting(String key, String defaultValue) {
        return prefHelper.getSetting(key, defaultValue);
    }

    public void logout() {
        // 可以在这里添加清理逻辑
        // prefHelper.clearAll(); // 如果需要清除所有数据
    }
}