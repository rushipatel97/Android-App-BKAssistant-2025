package com.bkassistant.scannerapp.documents.getdocument

import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.callback.FetchDocumentsItemListener
import com.bkassistant.scannerapp.databinding.ActivityGetDocumentsBinding
import com.bkassistant.scannerapp.documents.adapter.VehicleInformationDocumentsAdapter
import com.bkassistant.scannerapp.documents.adddocument.AddVehicleInfoScanActivity
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.deletedocument.DeleteDocumentResponse
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.getdocuments.GetDocument
import com.bkassistant.scannerapp.model.getdocuments.GetDocumentResponse
import com.bkassistant.scannerapp.utils.*
import com.google.android.material.dialog.MaterialAlertDialogBuilder


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class GetVehicleInfoDocumentsActivity : BaseActivity(), FetchDocumentsItemListener {

    lateinit var activityGetDocumentsBinding: ActivityGetDocumentsBinding
    private lateinit var vehicleInformationDocumentsAdapter: VehicleInformationDocumentsAdapter
    var documentSize: Int = 0
    var documentsListItem: DocumentListDatum? = null
    var documentID: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityGetDocumentsBinding = ActivityGetDocumentsBinding.inflate(layoutInflater)
        setContentView(activityGetDocumentsBinding.root)
        activityGetDocumentsBinding.addDocument.text = "Add Additional Vehicles"
        val intent = intent
        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            documentsListItem.let {
                activityGetDocumentsBinding.titleName.text = documentsListItem!!.title
            }
        }

        activityGetDocumentsBinding.back.setOnClickListener {
            val mainIntent = Intent(this, HomeActivity::class.java)
            startActivity(mainIntent)
            finishAffinity()
        }

        activityGetDocumentsBinding.addDocument.setOnClickListener {
            val intentAdd = Intent(this, AddVehicleInfoScanActivity::class.java)
            intentAdd.putExtra("documentsListItem", documentsListItem)
            startActivity(intentAdd)
        }

        if (isNetworkConnected(this)) {
            getDocumentDetailsWS()
        } else {
            showToast(resources.getString(R.string.internet_not_available))
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val mainIntent = Intent(this, HomeActivity::class.java)
        startActivity(mainIntent)
        finishAffinity()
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
                GetDocumentResponse::class.java,
                object : ParsedRequestListener<GetDocumentResponse?> {
                    override fun onResponse(response: GetDocumentResponse?) {
                        hideLoading()
                        successAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successAPI(response: GetDocumentResponse?) {
        response?.let {
            if (response.status) {

                if (response.data?.documents != null && response.data!!.documents!!.isNotEmpty()) {
                    imageAdded(response.data?.documents!!)
                }
            } else {
                showToast(response.message)
            }
        }
    }

    private fun imageAdded(getDocument: List<GetDocument>) {
        documentSize = getDocument.size
        vehicleInformationDocumentsAdapter = VehicleInformationDocumentsAdapter(
            getDocument, this, this
        )
        activityGetDocumentsBinding.rvDocumentsList.layoutManager =
            LinearLayoutManager(this)
        activityGetDocumentsBinding.rvDocumentsList.setDivider(R.drawable.recycler_view_divider)
        activityGetDocumentsBinding.rvDocumentsList.adapter = vehicleInformationDocumentsAdapter
    }

    override fun onItemSelected(getDocument: GetDocument) {
        documentID = getDocument.id?.toString()!!
        deleteDocumentPopup(resources.getString(R.string.delete_document_text))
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
                if (documentSize == 1) {
                    val mainIntent = Intent(this, HomeActivity::class.java)
                    startActivity(mainIntent)
                    finishAffinity()
                } else {
                    val mainIntent = Intent(this, GetVehicleInfoDocumentsActivity::class.java)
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