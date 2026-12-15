package com.allever.debug.google.config.project

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.core.app.ActivityCompat
import com.allever.debug.google.config.project.core.toast
import com.allever.debug.google.config.project.ui.theme.Black
import com.allever.debug.google.config.project.ui.theme.DebugGoogleConfigProjectTheme
import com.allever.debug.google.config.project.ui.theme.White

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val data = mutableListOf<Data>().apply {
            add(Data("FCM 推送", "firebase cloud messaging") {
                toast(it.title)
                //请求通知权限
                requestNotification()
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

    private fun requestNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                0x01
            )
        }
    }

    data class Data(val title: String, val content: String, var option: (data: Data) -> Unit = {})
}