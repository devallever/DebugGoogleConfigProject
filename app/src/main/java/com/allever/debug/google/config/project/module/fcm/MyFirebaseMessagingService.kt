package com.allever.debug.google.config.project.module.fcm

import com.allever.debug.google.config.project.core.log
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService: FirebaseMessagingService() {

    private val TAG = "FCMService"
    //pixel5
    //cbAuwO13SCyuO8HftIJtYq:APA91bEnZ5-vt_SM-RILa3CbFMF6RcIQJbfRga6p70CbzRq7wxAk9yLqkg7EYbK7_sR4ZcdYTdza0U530yqSctRz4qP_RkhMmr5Q_W8hNgH62UEEzO8Vqxc

    override fun onNewToken(token: String) {
        log(TAG, "Refreshed token: $token")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        message.notification?.title?.let {
            log(TAG, "Message Notification Title: $it")
        }
        message.notification?.body?.let {
            log(TAG, "Message Notification Body: $it")
        }
    }
}