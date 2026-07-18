package com.example.lipassvault;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "lipass_vault.db";
    private static final int DATABASE_VERSION = 1;
    private static volatile DBHelper instance;

    public static synchronized DBHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DBHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            String sql = "CREATE TABLE accounts (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "title TEXT NOT NULL," +
                    "website TEXT," +
                    "username TEXT NOT NULL," +
                    "password TEXT NOT NULL," +
                    "category TEXT," +
                    "notes TEXT," +
                    "created_time INTEGER)";
            db.execSQL(sql);
            Log.d("DBHelper", "数据库表创建成功");
        } catch (Exception e) {
            Log.e("DBHelper", "创建表失败: " + e.getMessage());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            db.execSQL("DROP TABLE IF EXISTS accounts");
            onCreate(db);
        } catch (Exception e) {
            Log.e("DBHelper", "升级数据库失败: " + e.getMessage());
        }
    }

    // 添加账户（带事务处理）
    public long addAccount(Account account) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            db.beginTransaction();

            ContentValues values = new ContentValues();
            values.put("title", account.title);
            values.put("website", account.website);
            values.put("username", account.username);
            values.put("password", account.password);
            values.put("category", account.category);
            values.put("notes", account.notes);
            values.put("created_time", account.createdTime);

            long id = db.insert("accounts", null, values);
            db.setTransactionSuccessful();
            return id;
        } catch (Exception e) {
            Log.e("DBHelper", "添加账户失败: " + e.getMessage());
            return -1;
        } finally {
            if (db != null) {
                if (db.inTransaction()) {
                    db.endTransaction();
                }
            }
        }
    }

    // 获取所有账户
    public ArrayList<Account> getAllAccounts() {
        ArrayList<Account> accounts = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM accounts ORDER BY title", null);

            if (cursor.moveToFirst()) {
                do {
                    Account account = new Account();
                    account.id = cursor.getInt(0);
                    account.title = cursor.getString(1);
                    account.website = cursor.getString(2);
                    account.username = cursor.getString(3);
                    account.password = cursor.getString(4);
                    account.category = cursor.getString(5);
                    account.notes = cursor.getString(6);
                    account.createdTime = cursor.getLong(7);
                    accounts.add(account);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper", "获取账户失败: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return accounts;
    }

    // 删除账户
    public boolean deleteAccount(int id) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            int rows = db.delete("accounts", "id = ?", new String[]{String.valueOf(id)});
            return rows > 0;
        } catch (Exception e) {
            Log.e("DBHelper", "删除账户失败: " + e.getMessage());
            return false;
        } finally {
            // 不关闭数据库连接，由SQLiteOpenHelper管理
        }
    }

    // 更新账户
    public boolean updateAccount(Account account) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("title", account.title);
            values.put("website", account.website);
            values.put("username", account.username);
            values.put("password", account.password);
            values.put("category", account.category);
            values.put("notes", account.notes);

            int rows = db.update("accounts", values, "id = ?",
                    new String[]{String.valueOf(account.id)});
            return rows > 0;
        } catch (Exception e) {
            Log.e("DBHelper", "更新账户失败: " + e.getMessage());
            return false;
        } finally {
            // 不关闭数据库连接，由SQLiteOpenHelper管理
        }
    }

    // 搜索账户
    public ArrayList<Account> searchAccounts(String keyword) {
        ArrayList<Account> accounts = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            String query = "SELECT * FROM accounts WHERE " +
                    "title LIKE ? OR " +
                    "website LIKE ? OR " +
                    "username LIKE ? OR " +
                    "category LIKE ? " +
                    "ORDER BY title";

            String likeKeyword = "%" + keyword + "%";
            cursor = db.rawQuery(query,
                    new String[]{likeKeyword, likeKeyword, likeKeyword, likeKeyword});

            if (cursor.moveToFirst()) {
                do {
                    Account account = new Account();
                    account.id = cursor.getInt(0);
                    account.title = cursor.getString(1);
                    account.website = cursor.getString(2);
                    account.username = cursor.getString(3);
                    account.password = cursor.getString(4);
                    account.category = cursor.getString(5);
                    account.notes = cursor.getString(6);
                    account.createdTime = cursor.getLong(7);
                    accounts.add(account);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper", "搜索账户失败: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            // 不关闭数据库连接，由SQLiteOpenHelper管理
        }
        return accounts;
    }

    // 获取所有分类
    public ArrayList<String> getAllCategories() {
        ArrayList<String> categories = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT DISTINCT category FROM accounts WHERE category IS NOT NULL AND category != ''", null);

            if (cursor.moveToFirst()) {
                do {
                    String category = cursor.getString(0);
                    if (!categories.contains(category)) {
                        categories.add(category);
                    }
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Log.e("DBHelper", "获取分类失败: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            // 不关闭数据库连接，由SQLiteOpenHelper管理
        }
        return categories;
    }
}