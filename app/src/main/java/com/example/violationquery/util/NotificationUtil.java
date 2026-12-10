package com.example.violationquery.util;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

/** 提醒通知工具：兼容 Android 8.0 通知渠道与 13 运行时权限 */
public final class NotificationUtil {

    public static final String CHANNEL_ID = "violation_reminder";
    private static final int NOTICE_ID = 1001;

    private NotificationUtil() {
    }

    public static boolean hasPermission(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager =
                    (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                NotificationChannel channel = new NotificationChannel(
                        CHANNEL_ID, "违章提醒", NotificationManager.IMPORTANCE_HIGH);
                channel.setDescription("违章到期、扣分预警与缴费成功提醒");
                manager.createNotificationChannel(channel);
            }
        }
    }

    /** 发送一条提醒，返回是否成功 */
    public static boolean show(Context context, String title, String content) {
        createChannel(context);
        if (!hasPermission(context)) {
            return false;
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(content)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(content))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);
        NotificationManagerCompat.from(context).notify(NOTICE_ID, builder.build());
        return true;
    }
}
