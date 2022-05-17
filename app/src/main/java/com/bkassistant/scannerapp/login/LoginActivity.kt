package com.bkassistant.scannerapp.login

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityLoginBinding
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.login.LoginResponse
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.ACCESS_TOKEN
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.ATTORNEY_NAME
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.DEVICE_TOKEN
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.EMAIL
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.LOGGED_IN
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.NAME
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.SOCKET_TOKEN
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.isEmailValid
import com.bkassistant.scannerapp.utils.LOGIN
import com.bkassistant.scannerapp.utils.SharedData


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class LoginActivity : BaseActivity() {

    lateinit var activityLoginBinding: ActivityLoginBinding
    var email: String = ""
    var password: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityLoginBinding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(activityLoginBinding.root)

        activityLoginBinding.btnContinue.setOnClickListener {
            if (validation()) {
                hideKeyboard()
                if (isNetworkConnected(this)) {
                    loginAPI()
                } else {
                    showToast(resources.getString(R.string.internet_not_available))
                }
            }
        }
    }

    override fun onBackPressed() {
        finish()
    }

    private fun validation(): Boolean {

        email = activityLoginBinding.etEmail.text.toString().trim()
        password = activityLoginBinding.etPassword.text.toString().trim()

        if (TextUtils.isEmpty(email)) {
            showToast(resources.getString(R.string.enter_email))
            return false
        } else if (!isEmailValid(email)) {
            showToast(resources.getString(R.string.enter_valid_email))
            return false
        } else if (TextUtils.isEmpty(password)) {
            showToast(resources.getString(R.string.enter_password))
            return false
        }
        return true
    }

    private fun loginAPI() {

        showLoading()
        AndroidNetworking.post(LOGIN)
            .addUrlEncodeFormBodyParameter("email", email)
            .addUrlEncodeFormBodyParameter("password", password)
            .addUrlEncodeFormBodyParameter("device_type", "Android")
            .addUrlEncodeFormBodyParameter("device_token", SharedData.getString(DEVICE_TOKEN))
            .setTag("LOGIN")
            .setPriority(Priority.HIGH)
            .build()
            .getAsObject(
                LoginResponse::class.java,
                object : ParsedRequestListener<LoginResponse?> {
                    override fun onResponse(response: LoginResponse?) {
                        hideLoading()
                        responseLogin(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        println("LoginResponse${anError.message}")
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun responseLogin(response: LoginResponse?) {
        response?.let {
            if (response.status) {
                println("LoginResponse${response.data.toString()}")
                response.data?.let {
                    SharedData.saveString(ACCESS_TOKEN, response.data!!.token)
                    SharedData.saveString(SOCKET_TOKEN, response.data!!.socket_token)
                    SharedData.saveString(NAME, response.data!!.name)
                    SharedData.saveString(ATTORNEY_NAME, response.data!!.attorney_name)
                    SharedData.saveString(EMAIL, response.data!!.email)
                    SharedData.saveBool(LOGGED_IN, true)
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