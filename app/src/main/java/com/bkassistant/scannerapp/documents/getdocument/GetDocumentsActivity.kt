package com.bkassistant.scannerapp.documents.getdocument

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.recyclerview.widget.GridLayoutManager
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.callback.FetchDocumentsItemListener
import com.bkassistant.scannerapp.databinding.ActivityGetDocumentsBinding
import com.bkassistant.scannerapp.documents.adapter.FetchDocumentsAdapter
import com.bkassistant.scannerapp.documents.adddocumen.AddDocumentPhotoActivity
import com.bkassistant.scannerapp.documents.viewdocument.ViewDocumentActivity
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.getdocuments.GetDocument
import com.bkassistant.scannerapp.model.getdocuments.GetDocumentResponse
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.GET_DOCUMENT
import com.bkassistant.scannerapp.utils.GridSpacingItemDecoration
import com.bkassistant.scannerapp.utils.SharedData
import com.google.android.material.bottomsheet.BottomSheetDialog


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class GetDocumentsActivity : BaseActivity(), FetchDocumentsItemListener {

    lateinit var activityGetDocumentsBinding: ActivityGetDocumentsBinding
    private lateinit var fetchDocumentsAdapter: FetchDocumentsAdapter
    var documentSize: Int = 0
    var documentsListItem: DocumentListDatum? = null
    var spanCount = 2
    var spacing = 5
    var includeEdge = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityGetDocumentsBinding = ActivityGetDocumentsBinding.inflate(layoutInflater)
        setContentView(activityGetDocumentsBinding.root)

        val intent = intent
        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            documentsListItem.let {
                activityGetDocumentsBinding.titleName.text = documentsListItem!!.title
            }
            if (documentsListItem!!.title?.contains("Loan") == true || documentsListItem!!.title?.contains(
                    "Mortgage"
                ) == true
            ) {
                activityGetDocumentsBinding.addDocument.text = "Add Additiona Loan Documents"
            } else if (documentsListItem!!.title?.contains("Tax Return") == true) {
                activityGetDocumentsBinding.addDocument.text = "Add Additional Tax Pages"
            } else if (documentsListItem!!.title?.contains("W2") == true) {
                activityGetDocumentsBinding.addDocument.text = "Add Additional W2 Statments "
            } else if (documentsListItem!!.title?.contains("Insurance") == true) {
                activityGetDocumentsBinding.addDocument.text = "Add Additional Insurance Documents"
            } else if (documentsListItem!!.title?.contains("Other Misc") == true) {
                activityGetDocumentsBinding.addDocument.text = "Add Additional Documents"
            } else if (documentsListItem!!.title?.contains("Pay Stubs") == true) {
                activityGetDocumentsBinding.addDocument.text = "Add Additional Pay Stubs"
            } else if (documentsListItem!!.title?.contains("Vehicle Registration") == true) {
                activityGetDocumentsBinding.addDocument.text = "Add Additional Vehicles"
            } else if (documentsListItem!!.title?.contains("W-2") == true) {
                activityGetDocumentsBinding.addDocument.text = "Add Additional W-2 Documents"
            } else {
                activityGetDocumentsBinding.addDocument.text = "Add Additional Document"
            }

        }

        activityGetDocumentsBinding.back.setOnClickListener {
            val mainIntent = Intent(this, HomeActivity::class.java)
            startActivity(mainIntent)
            finishAffinity()
        }

        activityGetDocumentsBinding.addDocument.setOnClickListener {
            val intentAdd = Intent(this, AddDocumentPhotoActivity::class.java)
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
                    Log.e("response list how many images back", "${response.data!!.documents}")
                    imageAdded(response.data?.documents!!)
                }
            } else {
                showToast(response.message)
            }
        }
    }

    private fun imageAdded(getDocument: List<GetDocument>) {

        documentSize = getDocument.size
        fetchDocumentsAdapter = FetchDocumentsAdapter(
            getDocument, this, this
        )
        activityGetDocumentsBinding.rvDocumentsList.layoutManager =
            GridLayoutManager(this, spanCount)
        activityGetDocumentsBinding.rvDocumentsList.addItemDecoration(
            GridSpacingItemDecoration(
                spanCount,
                spacing,
                includeEdge
            )
        )
        activityGetDocumentsBinding.rvDocumentsList.adapter = fetchDocumentsAdapter
    }

    override fun onItemSelected(getDocument: GetDocument) {
        val intentAdd = Intent(this, ViewDocumentActivity::class.java)
        intentAdd.putExtra("documentsListItem", documentsListItem)
        intentAdd.putExtra("getDocument", getDocument)
        intentAdd.putExtra("documentSize", documentSize)
        startActivity(intentAdd)
    }

}