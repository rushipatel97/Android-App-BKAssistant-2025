package com.bkassistant.scannerapp.utils

import android.content.Context
import android.graphics.Bitmap
import java.io.ByteArrayOutputStream


/*
* Created by Harshid
*/
class BkUtils {

    companion object {
        /*fun getTextInfoFromBitmap(context: Context, bitmap: Bitmap): String {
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
                ssnumber += textBlock.value // return string
            }
            return ssnumber
        }*/

        enum class ChatList {
            english,
            spanish
        }

        enum class DocumentType{
            Auto_Loan,
            Other_Loan,
            Mortgage_Statement,
            Vehicle_Registration,
            Vehicle_Information,
            W2_Last_Year,
            W2_Year_Before,
            Insurance_Documents,
            PayStubs
        }
    }
}