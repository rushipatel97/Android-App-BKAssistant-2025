package com.bkassistant.scannerapp.pdf

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException

suspend fun downloadPdf(url: String, context: Context): File {
    val client = OkHttpClient()
    val request = Request.Builder().url(url).build()
    val response = client.newCall(request).execute()
    if (!response.isSuccessful) {
        throw IOException("Failed to download PDF: ${response.message}")
    }

    val inputStream = response.body!!.byteStream()
    val file = File(context.filesDir, "sample.pdf")
    file.outputStream().use { output ->
        inputStream.copyTo(output)
    }
    return file
}