package com.allever.debug.google.config.project.core

import android.util.Log
import android.widget.Toast
import com.allever.debug.google.config.project.App

private const val TAG = "CoreLib"

fun toast(msg: String) {
    Toast.makeText(App.context, msg, Toast.LENGTH_SHORT).show()
}

fun log(msg: String) {
    Log.d(TAG, msg)
}


fun log(tag: String, msg: String) {
    Log.d(tag, msg)
}