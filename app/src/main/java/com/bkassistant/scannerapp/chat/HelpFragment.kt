package com.bkassistant.scannerapp.chat

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.databinding.FragmentHelpBinding
import com.bkassistant.scannerapp.documents.WebviewActivity
import com.bkassistant.scannerapp.model.HelpResponse
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.HELP_SUPPORT
import com.bkassistant.scannerapp.utils.SharedData

class HelpFragment : BaseFragment() {

    lateinit var fragmentChatBinding: FragmentHelpBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        fragmentChatBinding = FragmentHelpBinding.inflate(inflater, container, false)

        return fragmentChatBinding.root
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

                        fragmentChatBinding.textView12.text = response?.bk_data?.phone_no_call
                        fragmentChatBinding.textView121.text = response?.bk_data?.phone_no_text
                        fragmentChatBinding.textView122.text = response?.bk_data?.email
                        fragmentChatBinding.textView4.text = response?.bk_data?.appointment_link

                        fragmentChatBinding.textView88.text = response?.attorney_data?.phone_no_call
                        fragmentChatBinding.textView882.text = response?.attorney_data?.email
                        fragmentChatBinding.textView9.text =
                            response?.attorney_data?.appointment_link

                        fragmentChatBinding.textView4.setOnClickListener {
                            val intent = Intent(activity, WebviewActivity::class.java)
                            intent.putExtra("title", "Book Appointment")
                            intent.putExtra("url", response?.bk_data?.appointment_link)
                            startActivity(intent)
                        }

                        fragmentChatBinding.textView9.setOnClickListener {
                            val intent = Intent(activity, WebviewActivity::class.java)
                            intent.putExtra("title", "Book Appointment")
                            intent.putExtra("url", response?.attorney_data?.appointment_link)
                            startActivity(intent)
                        }

                        fragmentChatBinding.textView121.setOnClickListener {
                            val intent = Intent(Intent.ACTION_SENDTO)
                            intent.data = Uri.parse("smsto:" + response?.bk_data?.phone_no_text)
                            startActivity(intent)
                        }

                        fragmentChatBinding.textView12.setOnClickListener {
                            val intent = Intent(Intent.ACTION_DIAL)
                            intent.data = Uri.parse("tel:" + response?.bk_data?.phone_no_call)
                            startActivity(intent)
                        }

                        fragmentChatBinding.textView88.setOnClickListener {
                            val intent = Intent(Intent.ACTION_DIAL)
                            intent.data = Uri.parse("tel:" + response?.attorney_data?.phone_no_call)
                            startActivity(intent)
                        }

                        fragmentChatBinding.textView122.setOnClickListener {
                            val intent = Intent(
                                "android.intent.action.SENDTO",
                                Uri.fromParts("mailto", response?.bk_data?.email, null)
                            )
                            startActivity(Intent.createChooser(intent, "Send email..."))
                        }

                        fragmentChatBinding.textView882.setOnClickListener {
                            val intent = Intent(
                                "android.intent.action.SENDTO",
                                Uri.fromParts("mailto", response?.attorney_data?.email, null)
                            )
                            startActivity(Intent.createChooser(intent, "Send email..."))
                        }
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }
}