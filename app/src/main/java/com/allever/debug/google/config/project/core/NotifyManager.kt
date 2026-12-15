package com.allever.debug.google.config.project.core

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.allever.debug.google.config.project.App

/**
 * 通知管理工具类
 * 纯系统通知能力封装，不包含任何业务逻辑
 */
object NotifyManager {

    // ========== 渠道管理 ==========

    /**
     * 创建通知渠道（Android 8.0+ 必须调用，否则通知不显示）
     */
    fun createChannel(
        channelId: String,
        channelName: String,
        importance: Int = NotificationManager.IMPORTANCE_DEFAULT,
        description: String = "",
        sound: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
        vibrate: Boolean = true
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, channelName, importance).apply {
                this.description = description
                this.setSound(sound, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build())
                this.enableVibration(vibrate)
                if (vibrate) {
                    this.vibrationPattern = longArrayOf(100, 200, 100, 200)
                }
            }
            val nm = App.context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    /**
     * 批量创建通知渠道
     */
    fun createChannels(channels: List<ChannelConfig>) {
        channels.forEach { config ->
            createChannel(
                channelId = config.id,
                channelName = config.name,
                importance = config.importance,
                description = config.description,
                sound = config.sound,
                vibrate = config.vibrate
            )
        }
    }

    /**
     * 删除通知渠道
     */
    fun deleteChannel(channelId: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = App.context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.deleteNotificationChannel(channelId)
        }
    }

    /**
     * 检查指定渠道是否启用
     * 注意：用户可在系统设置中单独关闭某个渠道，此方法检查的是渠道级别开关
     */
    fun isChannelEnabled(channelId: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return true
        }
        val nm = App.context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = nm.getNotificationChannel(channelId) ?: return false
        return channel.importance != NotificationManager.IMPORTANCE_NONE
    }

    // ========== 权限管理 ==========

    /**
     * 检查通知总权限是否开启
     */
    fun hasNotificationPermission(context: Context = App.context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    /**
     * 请求通知权限（Android 13+ 需要动态申请）
     */
    fun requestNotificationPermission(activity: Activity, requestCode: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!hasNotificationPermission(activity)) {
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    requestCode
                )
            }
        }
    }

    // ========== Builder 构建 ==========

    /**
     * 创建通知 Builder
     */
    fun builder(channelId: String): NotificationBuilder = NotificationBuilder(channelId)

    // ========== 发送 / 更新 / 取消 ==========

    /**
     * 发送通知
     */
    fun show(id: Int, notification: Notification) {
        NotificationManagerCompat.from(App.context).notify(id, notification)
    }

    /**
     * 更新通知（同一个 id 即覆盖）
     */
    fun update(id: Int, notification: Notification) {
        NotificationManagerCompat.from(App.context).notify(id, notification)
    }

    /**
     * 取消单个通知
     */
    fun cancel(id: Int) {
        NotificationManagerCompat.from(App.context).cancel(id)
    }

    /**
     * 取消全部通知
     */
    fun cancelAll() {
        NotificationManagerCompat.from(App.context).cancelAll()
    }

    // ========== 前台服务 ==========

    /**
     * 启动前台服务通知
     */
    fun startForeground(service: Service, id: Int, notification: Notification) {
        service.startForeground(id, notification)
    }

    /**
     * 停止前台服务通知
     * @param removeNotification true 表示移除通知，false 表示保留为普通通知
     */
    fun stopForeground(service: Service, removeNotification: Boolean = true) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            service.stopForeground(
                if (removeNotification) Service.STOP_FOREGROUND_REMOVE
                else Service.STOP_FOREGROUND_DETACH
            )
        } else {
            @Suppress("DEPRECATION")
            service.stopForeground(removeNotification)
        }
    }

    // ========== 工具方法 ==========

    /**
     * 安全构建 PendingIntent，自动处理 Android 12+ 的 FLAG_IMMUTABLE / FLAG_MUTABLE
     */
    fun buildPendingIntent(
        context: Context,
        requestCode: Int,
        intent: Intent,
        mutable: Boolean = false
    ): PendingIntent {
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (mutable) PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            else PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        return PendingIntent.getActivity(context, requestCode, intent, flags)
    }

    /**
     * 获取 Vibrator（兼容 Android 12+ VibratorManager）
     */
    fun getVibrator(context: Context = App.context): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 触发震动
     */
    fun vibrate(pattern: LongArray = longArrayOf(100, 200, 100, 200)) {
        val vibrator = getVibrator() ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(pattern, -1)
        }
    }

    // ========== 数据类 ==========

    /**
     * 渠道配置
     */
    data class ChannelConfig(
        val id: String,
        val name: String,
        val importance: Int = NotificationManager.IMPORTANCE_DEFAULT,
        val description: String = "",
        val sound: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
        val vibrate: Boolean = true
    )

    // ========== Builder 内部类 ==========

    /**
     * 通知构建器，链式调用
     */
    class NotificationBuilder(private val channelId: String) {

        private val builder: NotificationCompat.Builder = NotificationCompat.Builder(App.context, channelId)

        fun setSmallIcon(icon: Int): NotificationBuilder {
            builder.setSmallIcon(icon)
            return this
        }

        fun setContentTitle(title: CharSequence): NotificationBuilder {
            builder.setContentTitle(title)
            return this
        }

        fun setContentText(text: CharSequence): NotificationBuilder {
            builder.setContentText(text)
            return this
        }

        fun setContentIntent(pendingIntent: PendingIntent): NotificationBuilder {
            builder.setContentIntent(pendingIntent)
            return this
        }

        fun setLargeIcon(bitmap: Bitmap): NotificationBuilder {
            builder.setLargeIcon(bitmap)
            return this
        }

        fun setAutoCancel(autoCancel: Boolean): NotificationBuilder {
            builder.setAutoCancel(autoCancel)
            return this
        }

        fun setOngoing(ongoing: Boolean): NotificationBuilder {
            builder.setOngoing(ongoing)
            return this
        }

        fun setPriority(priority: Int): NotificationBuilder {
            builder.priority = priority
            return this
        }

        fun setStyle(style: NotificationCompat.Style): NotificationBuilder {
            builder.setStyle(style)
            return this
        }

        /**
         * 便捷：长文本样式
         */
        fun bigText(text: CharSequence): NotificationBuilder {
            builder.setStyle(NotificationCompat.BigTextStyle().bigText(text))
            return this
        }

        /**
         * 便捷：大图样式
         */
        fun bigPicture(bitmap: Bitmap): NotificationBuilder {
            builder.setStyle(NotificationCompat.BigPictureStyle().bigPicture(bitmap))
            return this
        }

        /**
         * 便捷：收件箱样式
         */
        fun inboxStyle(lines: List<CharSequence>, summary: CharSequence? = null): NotificationBuilder {
            val style = NotificationCompat.InboxStyle()
            lines.forEach { style.addLine(it) }
            summary?.let { style.setSummaryText(it) }
            builder.setStyle(style)
            return this
        }

        /**
         * 添加操作按钮
         */
        fun addAction(icon: Int, title: CharSequence, pendingIntent: PendingIntent): NotificationBuilder {
            builder.addAction(icon, title, pendingIntent)
            return this
        }

        /**
         * 设置声音
         */
        fun setSound(sound: Uri): NotificationBuilder {
            builder.setSound(sound)
            return this
        }

        /**
         * 设置震动模式
         */
        fun setVibrate(pattern: LongArray): NotificationBuilder {
            builder.setVibrate(pattern)
            return this
        }

        /**
         * 设置呼吸灯
         */
        fun setLights(argb: Int, onMs: Int, offMs: Int): NotificationBuilder {
            builder.setLights(argb, onMs, offMs)
            return this
        }

        /**
         * 设置分组（Android 7.0+）
         */
        fun setGroup(groupKey: String, isSummary: Boolean = false): NotificationBuilder {
            builder.setGroup(groupKey)
            builder.setGroupSummary(isSummary)
            return this
        }

        /**
         * 设置进度条（0-100）
         */
        fun setProgress(max: Int, progress: Int, indeterminate: Boolean = false): NotificationBuilder {
            builder.setProgress(max, progress, indeterminate)
            return this
        }

        /**
         * 设置通知点击后自动取消
         */
        fun setSubText(text: CharSequence): NotificationBuilder {
            builder.setSubText(text)
            return this
        }

        /**
         * 设置通知标记（Android 12+）
         */
        fun setForegroundServiceBehavior(behavior: Int): NotificationBuilder {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                builder.setForegroundServiceBehavior(behavior)
            }
            return this
        }

        /**
         * 构建 Notification 对象
         */
        fun build(): Notification = builder.build()

        /**
         * 构建并直接发送
         */
        fun show(id: Int): Notification {
            val notification = build()
            NotifyManager.show(id, notification)
            return notification
        }
    }
}
