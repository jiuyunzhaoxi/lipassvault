package com.example.lipassvault;

import android.text.TextUtils;

public class Account {
    public int id;
    public String title;
    public String website;
    public String username;
    public String password;
    public String category;
    public String notes;
    public long createdTime;

    public Account() {
        this.createdTime = System.currentTimeMillis();
    }

    public Account(String title, String website, String username, String password, String category) {
        this.title = title;
        this.website = website;
        this.username = username;
        this.password = password;
        this.category = category;
        this.createdTime = System.currentTimeMillis();
    }

    public Account(String title, String website, String username, String password, String category, String notes) {
        this.title = title;
        this.website = website;
        this.username = username;
        this.password = password;
        this.category = category;
        this.notes = notes;
        this.createdTime = System.currentTimeMillis();
    }

    public boolean isValid() {
        return !TextUtils.isEmpty(title) &&
                !TextUtils.isEmpty(username) &&
                !TextUtils.isEmpty(password);
    }

    public String getDisplayCategory() {
        return TextUtils.isEmpty(category) ? "未分类" : category;
    }

    public String getDisplayWebsite() {
        return TextUtils.isEmpty(website) ? "无网站" : website;
    }

    public String getDisplayUsername() {
        return TextUtils.isEmpty(username) ? "无用户名" : username;
    }
}