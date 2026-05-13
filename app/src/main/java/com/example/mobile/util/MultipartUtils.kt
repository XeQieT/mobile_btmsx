package com.example.mobile.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

fun Context.toMultipartImagePart(
    uri: Uri,
    partName: String = "receipt_photo",
): MultipartBody.Part {
    val resolver = contentResolver
    val mimeType = resolver.getType(uri) ?: "image/*"
    val fileName = resolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIndex >= 0 && cursor.moveToFirst()) cursor.getString(nameIndex) else null
    } ?: "receipt"

    val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
        ?: error("Не удалось прочитать файл")

    val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
    return MultipartBody.Part.createFormData(partName, fileName, requestBody)
}

