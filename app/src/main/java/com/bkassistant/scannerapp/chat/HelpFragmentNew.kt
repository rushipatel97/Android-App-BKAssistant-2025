package com.bkassistant.scannerapp.chat

import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.databinding.FragmentHelpNewBinding
import com.bkassistant.scannerapp.documents.WebviewActivity
import com.bkassistant.scannerapp.model.HelpResponse
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.HELP_SUPPORT
import com.bkassistant.scannerapp.utils.SharedData

class HelpFragmentNew : BaseFragment() {
    lateinit var helpNewBinding: FragmentHelpNewBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        helpNewBinding = FragmentHelpNewBinding.inflate(inflater, container, false)
        return helpNewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        getHelp()
    }

    private fun getHelp() {
        showLoading()
        AndroidNetworking.get(HELP_SUPPORT)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setTag("HELP_SUPPORT")
            .setPriority(Priority.HIGH)
            .build()
            .getAsObject(
                HelpResponse::class.java,
                object : ParsedRequestListener<HelpResponse?> {
                    override fun onResponse(response: HelpResponse?) {
                        hideLoading()

                        helpNewBinding.bookApointmentContactUs.setOnClickListener {
                            val intent = Intent(activity, WebviewActivity::class.java)
                            intent.putExtra("title", "Book Appointment")
                            intent.putExtra("url", response?.bk_data?.appointment_link)
                            startActivity(intent)
                        }

                        helpNewBinding.bookAppointmentContactAttorny.setOnClickListener {

                            if (response?.attorney_data?.appointment_link == ""){
                                return@setOnClickListener
                            }
                            val intent = Intent(activity, WebviewActivity::class.java)
                            intent.putExtra("title", "Book Appointment")
                            intent.putExtra("url", response?.attorney_data?.appointment_link)
                            startActivity(intent)
                        }

                        helpNewBinding.sendTextContactUs.setOnClickListener {
                            val intent = Intent(Intent.ACTION_SENDTO)
                            intent.data = Uri.parse("smsto:" + response?.bk_data?.phone_no_text)
                            startActivity(intent)
                        }
                        helpNewBinding.sendTextContactAttorny.setOnClickListener {
                            /* val intent = Intent(Intent.ACTION_SENDTO)
                             intent.data =
                                 Uri.parse("smsto:" + response?.attorney_data?.phone_no_call)
                             startActivity(intent)*/
                            val intent = Intent(Intent.ACTION_DIAL)
                            intent.data = Uri.parse("tel:" + response?.attorney_data?.phone_no_call)
                            startActivity(intent)
                        }

                        helpNewBinding.callNowLayout.setOnClickListener {
                            val intent = Intent(Intent.ACTION_DIAL)
                            intent.data = Uri.parse("tel:" + response?.bk_data?.phone_no_call)
                            startActivity(intent)
                        }

                        helpNewBinding.sendEmailContactUs.setOnClickListener {
                            val intent = Intent(Intent.ACTION_DIAL)
                            intent.data = Uri.parse("tel:" + response?.bk_data?.phone_no_call)
                            startActivity(intent)
                            /*val intent = Intent(
                                "android.intent.action.SENDTO",
                                Uri.fromParts("mailto", response?.bk_data?.email, null)
                            )
                            startActivity(Intent.createChooser(intent, "Send email..."))*/
                        }

                        helpNewBinding.sendEmailContactAttorny.setOnClickListener {
                            val intent = Intent(
                                "android.intent.action.SENDTO",
                                Uri.fromParts("mailto", response?.attorney_data?.email, null)
                            )
                            startActivity(Intent.createChooser(intent, "Send email..."))
                        }

                        if (response?.attorney_data?.appointment_link == "") {
                            helpNewBinding.bookAppointmentContactAttorny.backgroundTintList =
                                ColorStateList.valueOf(resources.getColor(R.color.receiver_layout_bg))
                            helpNewBinding.attorneyBookAppointment.imageTintList =
                                ColorStateList.valueOf(resources.getColor(R.color.gray))
                            helpNewBinding.attorneyBookAppointmentTextView.setTextColor(
                                resources.getColor(
                                    R.color.gray
                                )
                            )
                        } else {
                            helpNewBinding.bookAppointmentContactAttorny.backgroundTintList = null
                            helpNewBinding.attorneyBookAppointment.imageTintList =
                                ColorStateList.valueOf(resources.getColor(R.color.white))
                            helpNewBinding.attorneyBookAppointmentTextView.setTextColor(
                                resources.getColor(
                                    R.color.white
                                )
                            )
                        }
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }
}