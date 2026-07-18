package com.example.lipassvault;

import android.content.Context;
import android.util.Log;
import java.util.ArrayList;

public class AccountRepository {
    private DBHelper dbHelper;

    public AccountRepository(Context context) {
        dbHelper = DBHelper.getInstance(context);
    }

    // 获取所有账户
    public Result<ArrayList<Account>> getAllAccounts() {
        try {
            ArrayList<Account> accounts = dbHelper.getAllAccounts();
            return Result.success(accounts);
        } catch (Exception e) {
            Log.e("AccountRepository", "获取账户失败: ", e);
            return Result.error("获取账户失败: " + e.getMessage());
        }
    }

    // 添加账户
    public Result<Long> addAccount(Account account) {
        try {
            if (account.title == null || account.title.trim().isEmpty()) {
                return Result.error("标题不能为空");
            }
            if (account.username == null || account.username.trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (account.password == null || account.password.trim().isEmpty()) {
                return Result.error("密码不能为空");
            }

            long id = dbHelper.addAccount(account);
            if (id == -1) {
                return Result.error("添加失败，请重试");
            }
            return Result.success(id);
        } catch (Exception e) {
            Log.e("AccountRepository", "添加账户失败: ", e);
            return Result.error("添加账户失败: " + e.getMessage());
        }
    }

    // 删除账户
    public Result<Boolean> deleteAccount(int id) {
        try {
            boolean success = dbHelper.deleteAccount(id);
            if (success) {
                return Result.success(true);
            } else {
                return Result.error("删除失败，账户可能不存在");
            }
        } catch (Exception e) {
            Log.e("AccountRepository", "删除账户失败: ", e);
            return Result.error("删除账户失败: " + e.getMessage());
        }
    }

    // 更新账户
    public Result<Boolean> updateAccount(Account account) {
        try {
            if (account.title == null || account.title.trim().isEmpty()) {
                return Result.error("标题不能为空");
            }
            if (account.username == null || account.username.trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }
            if (account.password == null || account.password.trim().isEmpty()) {
                return Result.error("密码不能为空");
            }

            boolean success = dbHelper.updateAccount(account);
            if (success) {
                return Result.success(true);
            } else {
                return Result.error("更新失败，账户可能不存在");
            }
        } catch (Exception e) {
            Log.e("AccountRepository", "更新账户失败: ", e);
            return Result.error("更新账户失败: " + e.getMessage());
        }
    }

    // 搜索账户
    public Result<ArrayList<Account>> searchAccounts(String keyword) {
        try {
            ArrayList<Account> accounts = dbHelper.searchAccounts(keyword);
            return Result.success(accounts);
        } catch (Exception e) {
            Log.e("AccountRepository", "搜索账户失败: ", e);
            return Result.error("搜索失败: " + e.getMessage());
        }
    }

    // 获取所有分类
    public ArrayList<String> getAllCategories() {
        try {
            return dbHelper.getAllCategories();
        } catch (Exception e) {
            Log.e("AccountRepository", "获取分类失败: ", e);
            return new ArrayList<>();
        }
    }
}