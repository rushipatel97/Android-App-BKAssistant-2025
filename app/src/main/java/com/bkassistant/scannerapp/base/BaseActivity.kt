package com.bkassistant.scannerapp.base

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.*
import android.provider.MediaStore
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
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.login.LoginResponse
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.LOGIN
import com.bkassistant.scannerapp.utils.NetworkAvailability
import com.bkassistant.scannerapp.utils.SharedData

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
                val keyboard =
                    getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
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

        val listPermissionsNeeded: MutableList<String> = ArrayList()
        if (CAMERA != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.CAMERA)
        }
        if (READ_CARD != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        if (SD_CARD != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }

        return listPermissionsNeeded.isEmpty()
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
        AndroidNetworking.post(LOGIN)
            .addUrlEncodeFormBodyParameter("email", email)
            .addUrlEncodeFormBodyParameter("password", password)
            .addUrlEncodeFormBodyParameter("device_type", "Android")
            .addUrlEncodeFormBodyParameter("device_token", SharedData.getString(ConstantUtils.DEVICE_TOKEN))
            .setTag("LOGIN")
            .setPriority(Priority.HIGH)
            .build()
            .getAsObject(
                LoginResponse::class.java,
                object : ParsedRequestListener<LoginResponse?> {
                    override fun onResponse(response: LoginResponse?) {
                        hideLoading()
                        responseLogin(response, email, password)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        println("LoginResponse${anError.message}")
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
                    SharedData.saveString(ConstantUtils.ATTORNEY_NAME, response.data!!.attorney_name)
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
}