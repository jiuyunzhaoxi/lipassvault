package com.example.lipassvault;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FileUtils {
    private static final String TAG = "FileUtils";

    // 检查是否有外部存储写入权限
    public static boolean isExternalStorageWritable() {
        String state = Environment.getExternalStorageState();
        return Environment.MEDIA_MOUNTED.equals(state);
    }

    // 获取外部存储的下载目录
    public static File getExternalDownloadDir(Context context) {
        // 对于Android 10+，使用MediaStore方式
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            return context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        } else {
            // 旧版本直接使用外部存储
            return Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        }
    }

    // 备份数据库文件
    public static boolean backupDatabase(Context context) {
        try {
            // 检查外部存储是否可用
            if (!isExternalStorageWritable()) {
                Log.e(TAG, "外部存储不可用");
                return false;
            }

            // 获取数据库文件
            File databaseFile = context.getDatabasePath("lipass_vault.db");
            if (!databaseFile.exists()) {
                Log.e(TAG, "数据库文件不存在: " + databaseFile.getAbsolutePath());
                return false;
            }

            // 创建时间戳
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
            String timestamp = sdf.format(new Date());

            // 备份文件名
            String backupFileName = "lipass_backup_" + timestamp + ".db";

            // 备份文件路径
            File backupDir = getExternalDownloadDir(context);
            if (!backupDir.exists() && !backupDir.mkdirs()) {
                Log.e(TAG, "无法创建备份目录: " + backupDir.getAbsolutePath());
                return false;
            }

            File backupFile = new File(backupDir, backupFileName);

            // 复制数据库文件
            try (FileInputStream fis = new FileInputStream(databaseFile);
                 FileOutputStream fos = new FileOutputStream(backupFile)) {

                FileChannel source = fis.getChannel();
                FileChannel destination = fos.getChannel();
                destination.transferFrom(source, 0, source.size());

                Log.d(TAG, "数据库备份成功: " + backupFile.getAbsolutePath());
                return true;

            } catch (IOException e) {
                Log.e(TAG, "复制数据库文件失败", e);
                return false;
            }

        } catch (Exception e) {
            Log.e(TAG, "备份数据库失败", e);
            return false;
        }
    }

    // 获取备份文件列表
    public static File[] getBackupFiles(Context context) {
        try {
            File backupDir = getExternalDownloadDir(context);
            if (backupDir.exists() && backupDir.isDirectory()) {
                return backupDir.listFiles((dir, name) -> name.startsWith("lipass_backup_") && name.endsWith(".db"));
            }
        } catch (Exception e) {
            Log.e(TAG, "获取备份文件列表失败", e);
        }
        return new File[0];
    }

    // 恢复数据库
    public static boolean restoreDatabase(Context context, File backupFile) {
        try {
            // 检查备份文件是否存在
            if (!backupFile.exists()) {
                Log.e(TAG, "备份文件不存在: " + backupFile.getAbsolutePath());
                return false;
            }

            // 获取数据库文件
            File databaseFile = context.getDatabasePath("lipass_vault.db");

            // 先关闭数据库连接
            DBHelper.getInstance(context).close();

            // 复制备份文件到数据库位置
            try (FileInputStream fis = new FileInputStream(backupFile);
                 FileOutputStream fos = new FileOutputStream(databaseFile)) {

                FileChannel source = fis.getChannel();
                FileChannel destination = fos.getChannel();
                destination.transferFrom(source, 0, source.size());

                Log.d(TAG, "数据库恢复成功");
                return true;

            } catch (IOException e) {
                Log.e(TAG, "恢复数据库文件失败", e);
                return false;
            }

        } catch (Exception e) {
            Log.e(TAG, "恢复数据库失败", e);
            return false;
        }
    }
}