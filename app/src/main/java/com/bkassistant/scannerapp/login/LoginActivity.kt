package com.bkassistant.scannerapp.login

import android.os.Bundle
import android.text.TextUtils
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityLoginBinding
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.isEmailValid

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
                    loginAPI(email, password)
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
}