package com.bkassistant.scannerapp.base

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.multidex.BuildConfig
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.login.LoginResponse
import com.bkassistant.scannerapp.model.login.ReadTextResponse
import com.bkassistant.scannerapp.model.updateOCR.UpdateOCRResponse
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.LOGIN
import com.bkassistant.scannerapp.utils.NetworkAvailability
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPLOAD_OCR
import org.json.JSONObject

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
abstract class BaseActivity : AppCompatActivity() {

    var alertDialog: AlertDialog? = null
    private var vibrator: Vibrator? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                this.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
    }

    fun vibrate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator?.vibrate(200)
        }
    }

    fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    fun isNetworkConnected(context: Context): Boolean {
        return NetworkAvailability.checkNetworkStatus(context)
    }

    fun showLoading() {
        try {
            hideLoading()
            alertDialog = ConstantUtils.showLoadingDialog(this)
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) e.printStackTrace()
        }
    }

    fun hideLoading() {
        try {
            if (alertDialog != null && alertDialog!!.isShowing) {
                alertDialog!!.dismiss()
            }
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) e.printStackTrace()
        }
    }

    fun showKeyboard(view: View) {
        view.requestFocus()
        view.postDelayed(
            {
                val keyboard = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                keyboard.showSoftInput(view, 0)
            }, 200
        )
    }

    fun hideKeyboard() {
        val view = this.currentFocus
        if (view != null) {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }

    open fun checkPermission(packageContext: Activity?): Boolean {
        val SD_CARD =
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
        val READ_CARD =
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
        val CAMERA = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        val MediaImages =
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)

        val listPermissionsNeeded: MutableList<String> = ArrayList()

        if (CAMERA != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.CAMERA)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (MediaImages != PackageManager.PERMISSION_GRANTED) {
                listPermissionsNeeded.add(Manifest.permission.READ_MEDIA_IMAGES)
            }
        } else {
            if (READ_CARD != PackageManager.PERMISSION_GRANTED) {
                listPermissionsNeeded.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            if (SD_CARD != PackageManager.PERMISSION_GRANTED) {
                listPermissionsNeeded.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }

        return listPermissionsNeeded.isEmpty()
    }

    fun getRealPathFromURI2(uri: Uri): String? {
        var realPath: String? = null
        val projection = arrayOf(MediaStore.Images.Media.DATA)
        val cursor: Cursor? = contentResolver.query(uri, projection, null, null, null)
        cursor?.use {
            val columnIndex: Int = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
            it.moveToFirst()
            realPath = it.getString(columnIndex)
        }
        return realPath
    }

    fun getRealPathFromURI(contentURI: Uri): String? {
        var result: String? = null

        try {
            val cursor: Cursor? = contentResolver.query(contentURI, null, null, null, null)
            if (cursor == null) {
                result = contentURI.path
            } else {
                cursor.moveToFirst()
                val idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA)
                result = cursor.getString(idx)
                cursor.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    fun loginAPI(email: String?, password: String?, showLoading: Boolean = true) {
        if (showLoading) {
            showLoading()
        }
        AndroidNetworking.post(LOGIN).addUrlEncodeFormBodyParameter("email", email)
            .addUrlEncodeFormBodyParameter("password", password)
            .addUrlEncodeFormBodyParameter("device_type", "Android").addUrlEncodeFormBodyParameter(
                "device_token", SharedData.getString(ConstantUtils.DEVICE_TOKEN)
            ).setTag("LOGIN").setPriority(Priority.HIGH).build()
            .getAsObject(LoginResponse::class.java, object : ParsedRequestListener<LoginResponse?> {
                override fun onResponse(response: LoginResponse?) {
                    hideLoading()
                    responseLogin(response, email, password)
                    println("LoginResponse${response}")
                }

                override fun onError(anError: ANError) {
                    hideLoading()
                    println("LoginResponsee error ${anError.message}")
                    anError.message?.let { showToast(it) }
                }
            })
    }

    private fun responseLogin(response: LoginResponse?, email: String?, password: String?) {
        response?.let {
            if (response.status) {
                println("LoginResponse${response.data.toString()}")
                response.data?.let {
                    SharedData.saveString(ConstantUtils.ACCESS_TOKEN, response.data!!.token)
                    SharedData.saveString(ConstantUtils.SOCKET_TOKEN, response.data!!.socket_token)
                    SharedData.saveString(ConstantUtils.NAME, response.data!!.name)
                    SharedData.saveString(
                        ConstantUtils.ATTORNEY_NAME, response.data!!.attorney_name
                    )
                    SharedData.saveString(ConstantUtils.EMAIL, email)
                    SharedData.saveString(ConstantUtils.PASSWORD, password)
                    SharedData.saveString(ConstantUtils.WEBVIEW_LINK, response.data!!.link)
                    SharedData.saveBool(ConstantUtils.LOGGED_IN, true)
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finishAffinity()
                }
            } else {
                println("LoginResponse${response.data.toString()}")
                showToast(response.message)
            }
        }
    }

    fun readTextAPIforSSN(
        document_type: String?, social_security_number: String?, has_security_number: String?
    ) {
        println("====document_type = [${document_type}], social_security_number = [${social_security_number}], has_security_number = [${has_security_number}]")
        var jsonObject = JSONObject()
        jsonObject.put("document_type", document_type)
        jsonObject.put("social_security_number", social_security_number)
        jsonObject.put("has_security_number", has_security_number)

        if (social_security_number!!.length == 9) {
            Log.e("===readTextAPIforSSN", " iff ")
            AndroidNetworking.post(UPLOAD_OCR).addJSONObjectBody(jsonObject)
                .addUrlEncodeFormBodyParameter("social_security_number", social_security_number)
                .addUrlEncodeFormBodyParameter("has_security_number", has_security_number)
                .addHeaders(
                    "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
                ).setTag("UPLOAD_OCR").setPriority(Priority.HIGH).build()
                .getAsJSONObject(object : JSONObjectRequestListener {
                    override fun onResponse(response: JSONObject?) {
                        Log.e("===Text", "onResponse: " + response.toString())
                    }

                    override fun onError(anError: ANError?) {
                        hideLoading()
                        Log.e("loadPdfFile", "readyTextApiSSN: "+anError!!.message )
                        anError!!.message?.let { showToast(it) }
                    }
                })
            Log.e("===SSNNNN", "onResponse: " + social_security_number.toString())
        }
        if (social_security_number.length < 9) {
            Log.e("===readTextAPIforSSN", "second iff ")
            AndroidNetworking.post(UPLOAD_OCR).addJSONObjectBody(jsonObject)
                .addUrlEncodeFormBodyParameter("social_security_number", social_security_number)
                .addUrlEncodeFormBodyParameter("has_security_number", has_security_number)
                .addHeaders(
                    "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
                ).setTag("UPLOAD_OCR").setPriority(Priority.HIGH).build().getAsObject(
                    UpdateOCRResponse::class.java,
                    object : ParsedRequestListener<UpdateOCRResponse?> {
                        override fun onResponse(response: UpdateOCRResponse?) {
                            hideLoading()
                            responseOCR(response, social_security_number)
                            println("====LqoginResponse${response.toString()}")
                        }

                        override fun onError(anError: ANError) {
                            hideLoading()
                            println("===LowginResponsee${anError.message}")
                            Log.e("loadPdfFile", "readyTextApiSSN: "+anError!!.message )
                            anError.message?.let { showToast(it) }
                        }
                    })
            Log.e("SSNNNN", "onResponse: " + social_security_number.toString())
        }
    }

    fun readTextAPIforAutoLoanDataUpload(
        document_type: String?,
        loan_company: String?,
        amount_own: String?,
        account_number: String?,
        monthly_payment: String?,
        address: String?,
        city: String?,
        state: String?,
        zip: String?,
        past_due_amount: String?,
        interestRate: String

    ) {
        val document_type = document_type?.replace("\n", "")
        val loan_company = loan_company?.replace("\n", "")
        val amount_own = amount_own?.replace("\n", "")
        val account_number = account_number?.replace("\n", "")
//        val date = date?.replace("\n", "")
        val monthly_payment = monthly_payment?.replace("\n", "")
        val address = address?.replace("\n", "")
        val city = city?.replace("\n", "")
        val state = state?.replace("\n", "")
        val zip = zip?.replace("\n", "")
        val past_due_amount = past_due_amount?.replace("\n", "")
//        val vin_number = vin_number?.replace("\n", "")
        println("document_type = [${document_type}], loan_company = [${loan_company}], amount_own = [${amount_own}], account_number = [${account_number}], address = [${address}], city = [${city}],state = [${state}], zip = [${zip}], past_due_amount = [${past_due_amount}]")
        var jsonObject = JSONObject()
        jsonObject.put("document_type", document_type)
        jsonObject.put("loan_company", loan_company)
        jsonObject.put("amount_own", amount_own)
        jsonObject.put("account_number", account_number)
//        jsonObject.put("date", date)
        jsonObject.put("monthly_payment", monthly_payment)
        jsonObject.put("address", address)
        jsonObject.put("city", city)
        jsonObject.put("state", state)
        jsonObject.put("zip", zip)
        jsonObject.put("past_due_amount", past_due_amount)
        //if (interestRate.equals("")){
        jsonObject.put("interest_rate", interestRate)
        //}
//        jsonObject.put("vin_number", vin_number)
        AndroidNetworking.post(UPLOAD_OCR).addJSONObjectBody(jsonObject).addHeaders(
                "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            ).setTag("UPLOAD_OCR").setPriority(Priority.HIGH).build()
            .getAsObject(UpdateOCRResponse::class.java,
                object : ParsedRequestListener<UpdateOCRResponse?> {
                    override fun onResponse(response: UpdateOCRResponse?) {
                        hideLoading()
                        responseOCRforautoloan(response)
                        println("=====autoText ::: " + response?.message.toString())
                        println("=====autoText ::: " + response?.message.toString())
                        println("=====autoText ::: " + response?.message.toString())

                    }

                    override fun onError(anError: ANError?) {
                        hideLoading()
                        Log.e("loadPdfFile", "onOcrError: "+anError!!.message )
                        anError!!.message?.let { showToast(it) }

                    }
                })
        println("=====jsonobj" + jsonObject.toString())
    }


    private fun responseOCR(response: UpdateOCRResponse?, social_security_number: String?) {
        if (response!!.status == false) {
            if (social_security_number!!.length in 1..9) {
                Log.e("loadPdfFile", "successreadyTextApiSSN: "+response!!.message )
                showToast(response.message)
            }
        } else {
            println("responseOCRsucess${response.message}")
        }
    }

    private fun responseOCRforautoloan(response: UpdateOCRResponse?) {
        if (response!!.status == false) {
            Log.e("loadPdfFile", "onOcrError: "+response!!.message )
           // showToast(response.message)

        } else {
            println("responseOCRsucess${response.message}")
        }
    }

    private fun responseOCRfor_codebtor(
        response: UpdateOCRResponse?, co_debtor_social_security_number: String?
    ) {
        if (response!!.status == false) {
            if (co_debtor_social_security_number!!.length in 1..9) {
                showToast(response.message)
            }
        } else {
            println("responseOCRsucess${response.message}")
        }
    }

    fun readTextAPI(document_type: String?, social_security_number: String?) {
        println("document_type = [${document_type}], social_security_number = [${social_security_number}]")
        var jsonObject = JSONObject()
        jsonObject.put("document_type", document_type)
        jsonObject.put("social_security_number", social_security_number)
        AndroidNetworking.post(UPLOAD_OCR).addJSONObjectBody(jsonObject)
            .addUrlEncodeFormBodyParameter("social_security_number", social_security_number)
            .addHeaders(
                "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            ).setTag("UPLOAD_OCR").setPriority(Priority.HIGH).build()
            .getAsJSONObject(object : JSONObjectRequestListener {
                override fun onResponse(response: JSONObject?) {
                    hideLoading()
                    Log.e("Text", "onResponse: " + response.toString())
                }

                override fun onError(anError: ANError?) {
                    hideLoading()
                }
            })
        Log.e("SSNNNN", "onResponse: " + social_security_number.toString())


    }

    fun responseReadText(response: ReadTextResponse, text: String?) {
        response.let {
            response.data?.let {
                SharedData.saveString("test", text)
            }

        }

    }

}