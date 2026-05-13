package com.example.mobile.ui.util

import com.example.mobile.BuildConfig

fun apiAbsoluteUrl(path: String): String {
    val base = BuildConfig.API_BASE_URL.trimEnd('/')
    return if (path.startsWith("/")) "$base$path" else "$base/$path"
}

