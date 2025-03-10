package com.bkassistant.scannerapp.utils

import android.content.Context
import android.graphics.Bitmap
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.model.QuestionnaireModel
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

        enum class DocumentType {
            Auto_Loan,
            Other_Loan,
            Mortgage_Statement,
            Vehicle_Registration,
            Vehicle_Information,
            W2_Last_Year,
            W2_Year_Before,
            Insurance_Documents,
            PayStubs,
            Debtor_Pay_Stubs,
            Co_Debtor_Pay_Stubs
        }

        fun getQuestionnaireList(): ArrayList<QuestionnaireModel> {
            val questionnaireModelList = ArrayList<QuestionnaireModel>()
            questionnaireModelList.add(
                QuestionnaireModel(
                    "Basic Information",
                    100,
                    R.drawable.person
                )
            )
            questionnaireModelList.add(
                QuestionnaireModel(
                    "Properties",
                    100,
                    R.drawable.money
                )
            )
            questionnaireModelList.add(
                QuestionnaireModel(
                    "Debts",
                    100,
                    R.drawable.debts
                )
            )
            questionnaireModelList.add(
                QuestionnaireModel(
                    "Current Income",
                    70,
                    R.drawable.current_income
                )
            )
            questionnaireModelList.add(
                QuestionnaireModel(
                    "Current Expences",
                    70,
                    R.drawable.current_expense_24
                )
            )
            questionnaireModelList.add(
                QuestionnaireModel(
                    "Statement of Financial Affairs",
                    100,
                    R.drawable.note
                )
            )
            return questionnaireModelList
        }

        fun getProgressColor(progress: Int, context: Context): Int {
            var color = context.getColor(R.color.greynew);
            if (progress > 0 && progress <= 20) {
                color = context.getColor(R.color.red)
            } else if (progress > 20 && progress <= 50) {
                color = context.getColor(R.color.main_color)
            } else if (progress > 50 && progress <= 80) {
                color = context.getColor(R.color.progressYellow)
            } else if (progress > 80 && progress <= 100) {
                color = context.getColor(R.color.progressGreen)
            }
            return color
        }
    }
}