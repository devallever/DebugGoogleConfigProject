package com.allever.debug.google.config.project.module.fcm

import android.app.Notification
import android.content.Intent
import com.allever.debug.google.config.project.MainActivity
import com.allever.debug.google.config.project.R
import com.allever.debug.google.config.project.core.NotifyManager
import com.allever.debug.google.config.project.core.log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "FCMService"
        private const val CHANNEL_ID = "channel_fcm"
        private const val NOTIFICATION_ID_BASE = 1000

        // 用于生成唯一 id
        private var notificationId = NOTIFICATION_ID_BASE
    }

    override fun onNewToken(token: String) {
        log(TAG, "Refreshed token: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        log(TAG, "onMessageReceived from: ${message.from}")

        val title = message.notification?.title
            ?: message.data["title"]
            ?: "新消息"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: ""

        log(TAG, "Title: $title, Body: $body")
        log(TAG, "Data payload: ${message.data}")

        showNotification(title, body)
    }

    /**
     * 显示通知
     */
    private fun showNotification(title: String, body: String) {
        // 构建点击跳转 Intent
        val clickIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = NotifyManager.buildPendingIntent(
            context = this,
            requestCode = 0,
            intent = clickIntent
        )

        val notification: Notification = NotifyManager.builder(CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotifyManager.show(notificationId++, notification)
    }
}
