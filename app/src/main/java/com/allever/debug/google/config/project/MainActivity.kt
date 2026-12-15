package com.allever.debug.google.config.project

import android.app.NotificationManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.allever.debug.google.config.project.core.NotifyManager
import com.allever.debug.google.config.project.core.toast
import com.allever.debug.google.config.project.ui.theme.Black
import com.allever.debug.google.config.project.ui.theme.DebugGoogleConfigProjectTheme
import com.allever.debug.google.config.project.ui.theme.White

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val data = mutableListOf<Data>().apply {
            add(Data("FCM 推送", "firebase cloud messaging") { data ->
                toast(data.title)
                //配置通知渠道 + 请求权限
                NotifyManager.createChannels(listOf(
                    NotifyManager.ChannelConfig("channel_fcm", "FCM 推送", importance = NotificationManager.IMPORTANCE_DEFAULT),
                    NotifyManager.ChannelConfig("channel_default", "默认通知", importance = NotificationManager.IMPORTANCE_DEFAULT)
                ))
                if (!NotifyManager.hasNotificationPermission(this@MainActivity)) {
                    NotifyManager.requestNotificationPermission(this@MainActivity, 0x01)
                }
            })
            add(Data("谷歌登录", "google login") {
                toast(it.title)
            })
            //订阅
            add(Data("订阅", "subscribe") {
                toast(it.title)
            })
        }
        setContent {
            DebugGoogleConfigProjectTheme(darkTheme = false) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LazyColumn(modifier = Modifier.padding(innerPadding)) {
                        itemsIndexed(data) { index, item ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        item.option(item)
                                    }
                                    .padding(
                                        vertical = 8.dp
                                    )
                            ) {
                                Text(
                                    text = item.title,
                                    color = Black,
                                    fontSize = 15.sp,
                                    lineHeight = 15.sp
                                )
                                Text(
                                    text = item.content,
                                    color = Color.Gray,
                                    fontSize = 13.sp,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    data class Data(val title: String, val content: String, var option: (data: Data) -> Unit = {})
}