package com.bkassistant.scannerapp.utils

import android.Manifest
import android.content.Context
import android.view.Window
import androidx.appcompat.app.AlertDialog
import com.bkassistant.scannerapp.R
import java.util.regex.Pattern


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */

class ConstantUtils {

    companion object {
        fun isEmailValid(email: String): Boolean {
            val expression = "^[\\w.-]+@([\\w\\-]+\\.)+[A-Z]{2,4}$"
            val pattern = Pattern.compile(expression, Pattern.CASE_INSENSITIVE)
            val matcher = pattern.matcher(email)
            return matcher.matches()
        }

        val SPLASH_DELAY = 3000L
        val ACCESS_TOKEN = "ACCESS_TOKEN"
        val SOCKET_TOKEN = "SOCKET_TOKEN"
        val DEVICE_TOKEN = "DEVICE_TOKEN"
        val NAME = "NAME"
        val ATTORNEY_NAME = "ATTORNEY_NAME"
        val EMAIL = "EMAIL"
        val PASSWORD = "PASSWORD"
        val NOOWNED = "NOOWNED"
        val LOGGED_IN = "LOGGED_IN"
        val ISSPANISH = "LANGUAGE"
        val TUTORIAL = "TUTORIAL"
        val WEBVIEW_LINK = "WEBVIEW_LINK"
        val Drivers_License = "Drivers_License"
        val Co_Debtor_Drivers_License = "Co_Debtor_Drivers_License"
        val Miscellaneous_Doucments = "Miscellaneous_Doucments"
        val Vehicle_Information = "Vehicle_Information"
        val Configuration_Object = "Configuration_Object"
        val Last_Year_Tax_Returns = "Last_Year_Tax_Returns"
        val Last_Year_Two_Tax_Returns = "Prior_Year_Two_Tax_Returns"
        val Prior_Year_Tax_Returns = "Prior_Year_Tax_Returns"
        val Prior_Year_Three_Tax_Returns = "Prior_Year_Three_Tax_Returns"
        val Social_Security_Card = "Social_Security_Card"
        val Co_Debtor_Social_Security_Card = "Co_Debtor_Social_Security_Card"
        val Current_Auto_Loan_Statement = "Current_Auto_Loan_Statement"
        val Current_Auto_Loan_Statement_1 = "Current_Auto_Loan_Statement_1"
        val Current_Auto_Loan_Statement_2 = "Current_Auto_Loan_Statement_2"
        val Current_Auto_Loan_Statement_3 = "Current_Auto_Loan_Statement_3"
        val Current_Auto_Loan_Statement_4 = "Current_Auto_Loan_Statement_4"
        val Current_Auto_Loan_Statement_5 = "Current_Auto_Loan_Statement_5"
        val Current_Auto_Loan_Statement_6 = "Current_Auto_Loan_Statement_6"
        val Current_Mortgage_Statement_1_1 = "Current_Mortgage_Statement_1_1"
        val Debtor_Pay_Stubs = "Debtor_Pay_Stubs"
        val Co_Debtor_Pay_Stubs = "Co_Debtor_Pay_Stubs"
        val Debtor_Bank_Assistance = "bank_assistant_debtor"
        val Co_Debtor_Bank_Assistance = "bank_assistant_codebtor"
        val Vehicle_Registration = "Vehicle_Registration"
        val W2_Last_Year = "W2_Last_Year"
        val W2_Year_Before = "W2_Year_Before"
        val Insurance_Documents = "Insurance_Documents"
        val Other_Misc_Documents = "Other_Misc_Documents"
        val BK_Questionnaire_edited = "BK Questionnaire edited"
        val Just_Added_this_Document_Scanner = "Just Added this Document Scanner"
        val Mortgage_Statement = "Mortgage_Statement"
        val Requested_documents = "requested_documents"

        val Android_test_1 = "Android Test 1"
        val Android_test_2 = "Android Test 2"
        val VIDEO_LOAD = "videoLoad"


        var PERMISSIONS = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE
        )

        var PERMISSIONS_TIRAMISU = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.READ_MEDIA_IMAGES
        )

        fun showLoadingDialog(context: Context): AlertDialog {
            val builder: AlertDialog.Builder = AlertDialog.Builder(context)
            builder.setCancelable(false) // if you want user to wait for some process to finish,

            builder.setView(R.layout.progress_dialog)
            val dialog = builder.create()
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.window?.setBackgroundDrawableResource(R.color.transparent);

            dialog.show()
            return dialog
        }

        const val ACC_NO = "account number"
        const val LOAN_NO = "loan number"
        const val IN_RATE = "interest rate"
        const val PRINCIPAL = "outstanding principal"
        const val OVERDUE = "overdue payment"
        const val MONTHLY = "monthly payment"

        var isLicenseSSN = false
    }


}
//activity_click_document_photo.xml
//activity_click_dl_photo.xml
//activity_preview_barcode.xml
//activity_vehicle_info_scan.xml
//