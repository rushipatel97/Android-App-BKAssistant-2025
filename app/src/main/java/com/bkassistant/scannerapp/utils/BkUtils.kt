package com.bkassistant.scannerapp.utils

import android.content.Context
import android.graphics.Bitmap
import com.google.android.gms.vision.Frame
import com.google.android.gms.vision.text.TextRecognizer
import java.io.ByteArrayOutputStream


/*
* Created by Harshid
*/
class BkUtils {

    companion object {
        fun getTextInfoFromBitmap(context: Context, bitmap: Bitmap): String {
            val textRecognizer = TextRecognizer.Builder(
                context
            ).build()
            val newBitmap = bitmap
            newBitmap.compress(
                Bitmap.CompressFormat.JPEG,
                50,
                ByteArrayOutputStream()
            )

            val textBlocks = textRecognizer.detect(Frame.Builder().setBitmap(newBitmap).build())
            var ssnumber = ""
            for (i in 0 until textBlocks.size()) {
                val textBlock = textBlocks[textBlocks.keyAt(i)]
                println("====BkUtils :: textRecognizer :: " + textBlock.toString())
                println("====BkUtils :: textRecognizer :value: " + textBlock.value)
                ssnumber += textBlock.value // return string
            }
            println("====BkUtils :: textRecognizer :: value: ssnumber :: " + ssnumber)
            return ssnumber
        }
    }
}