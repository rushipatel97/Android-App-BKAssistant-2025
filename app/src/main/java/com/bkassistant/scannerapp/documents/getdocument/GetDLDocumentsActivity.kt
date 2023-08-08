package com.bkassistant.scannerapp.documents.getdocument

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.StrictMode
import android.util.Log
import android.view.View
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityGetDlDocumentBinding
import com.bkassistant.scannerapp.documents.adddocument.AddDLPhotoActivity
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.deletedocument.DeleteDocumentResponse
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.getdldocuments.GetDLDocument
import com.bkassistant.scannerapp.model.getdldocuments.GetDLDocumentResponse
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.DELETE_DOCUMENT
import com.bkassistant.scannerapp.utils.GET_DOCUMENT
import com.bkassistant.scannerapp.utils.SharedData
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.InputStream
import java.net.URL


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class GetDLDocumentsActivity : BaseActivity() {

    lateinit var activityGetDocumentBinding: ActivityGetDlDocumentBinding
    var documentID: String = ""
    var documentsListItem: DocumentListDatum? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityGetDocumentBinding = ActivityGetDlDocumentBinding.inflate(layoutInflater)
        setContentView(activityGetDocumentBinding.root)
        activityGetDocumentBinding.addDocument.text = "Add Additional Documents"
        val intent = intent
        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            documentsListItem.let {
                activityGetDocumentBinding.titleName.text = documentsListItem!!.title
            }
        }

        activityGetDocumentBinding.back.setOnClickListener {
            finish()
        }
        Log.d("=====","GetDLDocumentsActivity : type :: "+documentsListItem?.type)
        activityGetDocumentBinding.addDocument.visibility = View.GONE
        activityGetDocumentBinding.addDocument.setOnClickListener {
            val intentAdd = Intent(this, AddDLPhotoActivity::class.java)
            intentAdd.putExtra("documentsListItem", documentsListItem)
            startActivity(intentAdd)
        }

        activityGetDocumentBinding.deleteDetails.setOnClickListener {
            deleteDocumentPopup(
                resources.getString(
                    R.string.delete_document_text
                )
            )
        }
        if (isNetworkConnected(this)) {
            getDocumentDetailsWS()
        } else {
            showToast(resources.getString(R.string.internet_not_available))
        }
    }

    override fun onBackPressed() {
        finish()
    }

    private fun getDocumentDetailsWS() {
        showLoading()
        AndroidNetworking.upload(GET_DOCUMENT)
            .addMultipartParameter("document_type", documentsListItem?.type ?: "")
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setPriority(Priority.HIGH)
            .setTag("GET_DOCUMENT")
            .build()
            .getAsObject(
                GetDLDocumentResponse::class.java,
                object : ParsedRequestListener<GetDLDocumentResponse?> {
                    override fun onResponse(response: GetDLDocumentResponse?) {
                        hideLoading()
                        successAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successAPI(response: GetDLDocumentResponse?) {
        response?.let {
            if (response.status) {

                if (response.data?.documents != null && response.data!!.documents!!.isNotEmpty()) {
                    imageAdded(response.data?.documents!![0])
                }
            } else {
                showToast(response.message)
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun imageAdded(getDLDocument: GetDLDocument) {
        documentID = getDLDocument.id?.toString()!!
        val policy = StrictMode.ThreadPolicy.Builder().permitAll().build()
        StrictMode.setThreadPolicy(policy)

        if (getDLDocument.frontImage!!.contains(".pdf")) {
            runOnUiThread {
                try {
                    val input: InputStream = URL(getDLDocument.frontImage).openStream()
                    activityGetDocumentBinding.pdfView.fromStream(input).load()
                    activityGetDocumentBinding.profileImage.visibility = View.GONE
                    activityGetDocumentBinding.pdfView.visibility = View.VISIBLE
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } else {
            Glide.with(this).load(getDLDocument.frontImage)
                .thumbnail(Glide.with(this).load(R.drawable.image_loader))
                .into(activityGetDocumentBinding.profileImage)

            activityGetDocumentBinding.pdfView.visibility = View.GONE
            activityGetDocumentBinding.profileImage.visibility = View.VISIBLE
        }

        activityGetDocumentBinding.driverName.text = getDLDocument.firstName + " " + getDLDocument.middleName + " " + getDLDocument.lastName
        activityGetDocumentBinding.tvDateOfBirth.text = getDLDocument.dateOfBirth
        //activityGetDocumentBinding.tvHeight.text = license.height.toString()
        activityGetDocumentBinding.tvLicenseNumber.text = getDLDocument.licenseNumber
        // activityGetDocumentBinding.tvEyeColor.text = license.eyeColor
        activityGetDocumentBinding.tvAddress.text = getDLDocument.address
        activityGetDocumentBinding.tvCity.text = getDLDocument.city
        activityGetDocumentBinding.tvState.text = getDLDocument.state
        activityGetDocumentBinding.tvZip.text = getDLDocument.zip
        activityGetDocumentBinding.tvExpiryDate.text = getDLDocument.licenseExpiryDate
    }

    private fun deleteDocumentPopup(string: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(resources.getString(R.string.delete_document))
            .setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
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
                val mainIntent = Intent(this, HomeActivity::class.java)
                startActivity(mainIntent)
                finishAffinity()
            } else {
                showToast(response.message)
            }
        }
    }
}