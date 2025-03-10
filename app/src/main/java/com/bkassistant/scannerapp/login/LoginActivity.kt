package com.bkassistant.scannerapp.login

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityLoginBinding
import com.bkassistant.scannerapp.documents.WebviewActivity
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.isEmailValid


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class LoginActivity : BaseActivity() {

    lateinit var activityLoginBinding: ActivityLoginBinding
    var email: String = ""
    var password: String = ""
    var forogot_password_page: String = "https://www.bkquestionnaire.com/password/reset"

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

        activityLoginBinding.forgotPasswordTextView.setOnClickListener {
            if (forogot_password_page != "") {
                val intent = Intent(this@LoginActivity, WebviewActivity::class.java)
                intent.putExtra("title", resources.getString(R.string.select_change_reset_password))
                intent.putExtra("url", forogot_password_page)
                startActivity(intent)
            }
        }

        val ss =
            SpannableString("If you need any technical support\nCall: 1-888-356-5777\nor\nText: (949) 994-4190")
        val clickableSpan: ClickableSpan = object : ClickableSpan() {
            override fun onClick(textView: View) {
                val intent = Intent(Intent.ACTION_DIAL)
                intent.data = Uri.parse("tel:1-888-356-5777")
                startActivity(intent)
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = false
                ds.bgColor = getColor(R.color.white)
            }
        }

        val clickableSpan2: ClickableSpan = object : ClickableSpan() {
            override fun onClick(textView: View) {
                val intent = Intent(Intent.ACTION_SENDTO)
                intent.data = Uri.parse("smsto:(949) 994-4190")
                startActivity(intent)
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = false
                ds.bgColor = getColor(R.color.white)
            }
        }
        ss.setSpan(clickableSpan, 40, 54, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        ss.setSpan(clickableSpan2, 64, 78, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        activityLoginBinding.textViewInfo.text = ss
        activityLoginBinding.textViewInfo.movementMethod = LinkMovementMethod.getInstance()
        activityLoginBinding.textViewInfo.highlightColor = Color.parseColor("#012BB3")
    }

    override fun onBackPressed() {
        super.onBackPressed()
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