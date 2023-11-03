package com.bkassistant.scannerapp.camerafunctions.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File


fun String.decodeBitmapFromFile(): Bitmap {
    // First decode with inJustDecodeBounds=true to check dimensions
    val options = BitmapFactory.Options()
    options.inPreferredConfig = Bitmap.Config.ARGB_8888
    return BitmapFactory.decodeFile(this, options)
}

fun Bitmap.store(file: File, context: Context) {
    context.getUriForFile(file).run {
        context.contentResolver.openOutputStream(this)?.run {
            compress(Bitmap.CompressFormat.JPEG, 100, this)
            close()
        }
    }
}

fun File.store(bitmap: Bitmap, context: Context) {
    context.getUriForFile(this).run {
        context.contentResolver.openOutputStream(this)?.run {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, this)
            close()
        }
    }
}
