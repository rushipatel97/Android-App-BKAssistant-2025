package com.bkassistant.scannerapp.documents.viewdocument

import android.content.Intent
import android.os.Bundle
import android.view.View
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityViewDocumentBinding
import com.bkassistant.scannerapp.documents.getdocument.GetDocumentsActivity
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.deletedocument.DeleteDocumentResponse
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.getdocuments.GetDocument
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.DELETE_DOCUMENT
import com.bkassistant.scannerapp.utils.SharedData
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.InputStream
import java.net.URL


class ViewDocumentActivity : BaseActivity() {

    private lateinit var activityViewDocumentBinding: ActivityViewDocumentBinding
    private var documentID: String = ""
    var documentsListItem: DocumentListDatum? = null
    private var getDocument: GetDocument? = null
    private var documentSize: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityViewDocumentBinding = ActivityViewDocumentBinding.inflate(layoutInflater)
        setContentView(activityViewDocumentBinding.root)

        val intent = intent
        if (intent.hasExtra("documentsListItem")) {

            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?

            getDocument =
                intent.getSerializableExtra("getDocument") as GetDocument?

            documentSize = intent.getIntExtra("", 0)

            documentsListItem.let {
                activityViewDocumentBinding.titleName.text = documentsListItem!!.title
            }

            documentID = getDocument?.id?.toString()!!
        }

        if (getDocument?.image!!.contains(".pdf")) {
            runOnUiThread {
                try {
                    val input: InputStream = URL(getDocument?.image).openStream()
                    activityViewDocumentBinding.pdfView.fromStream(input)
                        .load()
                    activityViewDocumentBinding.profileImage.visibility = View.GONE
                    activityViewDocumentBinding.pdfView.visibility = View.VISIBLE
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else {
            Glide.with(this).load(getDocument?.image)
                .thumbnail(Glide.with(this).load(R.drawable.image_loader))
                .fitCenter()
                .into(activityViewDocumentBinding.profileImage)
            activityViewDocumentBinding.pdfView.visibility = View.GONE
            activityViewDocumentBinding.profileImage.visibility = View.VISIBLE
        }

        activityViewDocumentBinding.back.setOnClickListener {
            finish()
        }

        activityViewDocumentBinding.deleteDetails.setOnClickListener {
            deleteDocumentPopup(resources.getString(R.string.delete_document_text))
        }
    }

    private fun deleteDocumentPopup(string: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(resources.getString(R.string.delete_document))
            .setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, _ ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, _ ->
                // Respond to positive button press
                dialog.cancel()
                if (isNetworkConnected(this)) {
                    deleteDocumentWS()
                } else {
                    showToast(resources.getString(R.string.internet_not_available))
                }
            }
            .show()
    }

    private fun deleteDocumentWS() {
        showLoading()
        AndroidNetworking.upload(DELETE_DOCUMENT)
            .addMultipartParameter("document_type", documentsListItem?.type ?: "")
            .addMultipartParameter("id", documentID)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setPriority(Priority.HIGH)
            .setTag("DELETE_DOCUMENT")
            .build()
            .getAsObject(
                DeleteDocumentResponse::class.java,
                object : ParsedRequestListener<DeleteDocumentResponse?> {
                    override fun onResponse(response: DeleteDocumentResponse?) {
                        hideLoading()
                        successDeleteAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successDeleteAPI(response: DeleteDocumentResponse?) {
        response?.let {
            if (response.status) {
                if (documentSize == 1) {
                    val mainIntent = Intent(this, HomeActivity::class.java)
                    startActivity(mainIntent)
                    finishAffinity()
                } else {
                    val mainIntent = Intent(this, GetDocumentsActivity::class.java)
                    mainIntent.putExtra("documentsListItem", documentsListItem)
                    startActivity(mainIntent)
                    finishAffinity()
                }
            } else {
                showToast(response.message)
            }
        }
    }

}