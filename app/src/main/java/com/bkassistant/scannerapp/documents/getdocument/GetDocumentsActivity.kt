package com.bkassistant.scannerapp.documents.getdocument

import android.content.Intent
import android.os.Bundle
import android.os.StrictMode
import android.util.Log
import androidx.recyclerview.widget.GridLayoutManager
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.callback.FetchDocumentsItemListener
import com.bkassistant.scannerapp.databinding.ActivityGetDocumentsBinding
import com.bkassistant.scannerapp.documents.UploadDocumentActivity
import com.bkassistant.scannerapp.documents.adapter.FetchDocumentsAdapter
import com.bkassistant.scannerapp.documents.adddocument.AddDocumentPhotoActivity
import com.bkassistant.scannerapp.documents.viewdocument.ViewDocumentActivity
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.documentslist.DocumentsMainResponse
import com.bkassistant.scannerapp.model.getdocuments.GetDocument
import com.bkassistant.scannerapp.model.getdocuments.GetDocumentResponse
import com.bkassistant.scannerapp.utils.*
import org.json.JSONObject
import java.util.Collections


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class GetDocumentsActivity : BaseActivity(), FetchDocumentsItemListener {

    lateinit var activityGetDocumentsBinding: ActivityGetDocumentsBinding
    private lateinit var fetchDocumentsAdapter: FetchDocumentsAdapter
    private var documentSize: Int = 0
    var documentsListItem: DocumentListDatum? = null
    private var spanCount = 2
    private var spacing = 5
    var includeEdge = false
    var autoLoan_documents_temp_list: ArrayList<DocumentListDatum>? = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityGetDocumentsBinding = ActivityGetDocumentsBinding.inflate(layoutInflater)
        setContentView(activityGetDocumentsBinding.root)

        val policy: StrictMode.ThreadPolicy = StrictMode.ThreadPolicy.Builder().permitAll().build()
        StrictMode.setThreadPolicy(policy)

        val intent = intent
        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?

            documentsListItem.let {
                activityGetDocumentsBinding.titleName.text = documentsListItem?.title
            }
            if (documentsListItem?.title?.contains("Loan") == true || documentsListItem?.title?.contains(
                    "Mortgage"
                ) == true
            ) {
                activityGetDocumentsBinding.addDocument.text = "Add Additional Loan Documents"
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
        Log.i("sfasfasdfasf", "GetDocumentsActivity " + documentsListItem!!.type!!)

        if (intent.hasExtra("autoLoan_documents_temp_list")) {
            autoLoan_documents_temp_list =
                intent.getSerializableExtra("autoLoan_documents_temp_list") as ArrayList<DocumentListDatum>

        }

        println("===== GetDocumentActivity :documentsListItem : type:: " + documentsListItem?.type)
        activityGetDocumentsBinding.back.setOnClickListener {
            val mainIntent = Intent(this, HomeActivity::class.java)
            startActivity(mainIntent)
            finishAffinity()
        }

        activityGetDocumentsBinding.addDocument.setOnClickListener {

            var final_type = documentsListItem!!.type
            val temp_list: ArrayList<String> = ArrayList()
            val mortgage_temp_list: ArrayList<String> = ArrayList()
            var final_type_mortgage = documentsListItem!!.type

            if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                    "Other_Loan"
                ) || documentsListItem!!.type!!.contains(
                    "Mortgage_Statement"
                )
            ) {
                for (documentListDatum in autoLoan_documents_temp_list!!) {
                    if (documentListDatum.type!!.contains("Auto_Loan") || documentListDatum.type!!.contains(
                            "Other_Loan"
                        )
                    ) {
                        /*Log.d(
                            "=====",
                            "autoLoan_documents_temp_list ::: " + documentListDatum.type!! + " ::: isUploaded ::: " + documentListDatum.isUploaded!!
                        )*/
                        if (!temp_list.contains(documentListDatum.type!!) && documentListDatum.isUploaded!!) {
                            temp_list.add(documentListDatum.type!!)
                        }
                    }

                    if (documentListDatum.type!!.contains("Mortgage_Statement")) {
                        /*Log.d(
                            "=====",
                            "Mortgage_Statement ::: " + documentListDatum.type!! + " ::: isUploaded ::: " + documentListDatum.isUploaded!!
                        )*/
                        if (!mortgage_temp_list.contains(documentListDatum.type!!) && documentListDatum.isUploaded!!) {
                            mortgage_temp_list.add(documentListDatum.type!!)
                        }
                    }
                }
                //Log.d("=====", "temp_list ::: " + temp_list)


                val list_auto_laon_all_data: ArrayList<String> = ArrayList()
                list_auto_laon_all_data.add("Current_Auto_Loan_Statement_1")
                list_auto_laon_all_data.add("Current_Auto_Loan_Statement_2")
                list_auto_laon_all_data.add("Current_Auto_Loan_Statement_3")
                list_auto_laon_all_data.add("Current_Auto_Loan_Statement_4")
                list_auto_laon_all_data.add("Other_Loan_Statement_1")
                list_auto_laon_all_data.add("Other_Loan_Statement_2")

                for (i in 0 until list_auto_laon_all_data.size) {
                    if (i >= temp_list.size) {
                        //Log.d("=====", "i : " + i)
                        //Log.d("=====", "Final Type Passed : " + list_auto_laon_all_data.get(i))
                        final_type = list_auto_laon_all_data.get(i)
                        break
                    }
                    if (!temp_list.contains(list_auto_laon_all_data.get(i))) {
                        //temp_list_all_data.removeAt(i)
                        /*Log.d(
                            "=====",
                            "Final Type Passed 2 :  " + list_auto_laon_all_data.get(i)
                        )*/
                        final_type = list_auto_laon_all_data.get(i)
                        break
                    }
                }


                val list_mortagage_laon_all_data: ArrayList<String> = ArrayList()
                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_1_1")
                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_2_1")
                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_3_1")

                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_1_2")
                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_2_2")
                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_3_2")

                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_1_3")
                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_2_3")
                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_3_3")

                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_1_4")
                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_2_4")
                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_3_4")

                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_1_5")
                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_2_5")
                list_mortagage_laon_all_data.add("Current_Mortgage_Statement_3_5")

                //Log.d("=====", "mortgage_temp_list : ::: " + mortgage_temp_list)

                for (i in 0 until list_mortagage_laon_all_data.size) {
                    if (i >= mortgage_temp_list.size) {
                        /*Log.d("=====", "mortgage : i : " + i)
                        Log.d(
                            "=====",
                            "mortgage : Final Type Passed : " + list_mortagage_laon_all_data.get(i)
                        )*/
                        final_type_mortgage = list_mortagage_laon_all_data.get(i)
                        break
                    }
                    if (!mortgage_temp_list.contains(list_mortagage_laon_all_data.get(i))) {
                        //temp_list_all_data.removeAt(i)
                        /*Log.d(
                            "=====",
                            "mortgage : Final Type Passed 2 :  " + list_mortagage_laon_all_data.get(
                                i
                            )
                        )*/
                        final_type_mortgage = list_mortagage_laon_all_data.get(i)
                        break
                    }
                }

                if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                        "Other_Loan"
                    )
                ) {
                    documentsListItem!!.type = final_type

                } else if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
                    documentsListItem!!.type = final_type_mortgage

                }
            }
            /*Log.d(
                "=====",
                "GoToNext :  " + documentsListItem!!.type
            )*/

            if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                    ConstantUtils.Mortgage_Statement
                )
            ) {
                val intent = Intent(this, UploadDocumentActivity::class.java)
                intent.putExtra("documentsListItem", documentsListItem)
                startActivity(intent)
            } else {
                val intentAdd = Intent(this, AddDocumentPhotoActivity::class.java)
                intentAdd.putExtra("documentsListItem", documentsListItem)
                intentAdd.putExtra("isFromGetDocument", true)
                startActivity(intentAdd)
            }

            /* val intentAdd = Intent(this, AddDocumentPhotoActivity::class.java)
             intentAdd.putExtra("documentsListItem", documentsListItem)
             intentAdd.putExtra("isFromGetDocument", true)
             startActivity(intentAdd) */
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
        println("===== getDocumentDetailsWS : " + documentsListItem?.type)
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
                        println("===== getDocumentDetailsWS : " + response!!.status)
                        //hideLoading()
                        Log.e("checkResponse", "onResponse: " + response)
                        successAPI(response)
                        getDocumentsListWS()
                    }

                    override fun onError(anError: ANError) {
                        //hideLoading()
                        getDocumentsListWS()
                        //anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successAPI(response: GetDocumentResponse?) {
        response?.let {
            if (response.status) {

                if (response.data?.documents != null && response.data!!.documents!!.isNotEmpty()) {
                    println("===== getDocumentDetailsWS : " + response.data!!.documents!!.get(0).id)
                    Log.d("====response list how many images back", "${response.data!!.documents}")
                    Log.e("checkResponse", "data: " + response.data?.documents!!.size)


                    imageAdded(response.data?.documents!!)
                }
            } else {
                showToast(response.message)
            }
        }
    }

    private fun getDocumentsListWS() {
        AndroidNetworking.get(DOCUMENTS_LIST)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setTag("DOCUMENTS_LIST")
            .setPriority(Priority.HIGH)
            .build()
            .getAsObject(
                DocumentsMainResponse::class.java,
                object : ParsedRequestListener<DocumentsMainResponse?> {
                    override fun onResponse(response: DocumentsMainResponse?) {
                        hideLoading()
                        Log.e("checkResponse", "getDocumentsListWS: " + response)
                        successDocumentsListAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successDocumentsListAPI(response: DocumentsMainResponse?) {
        response?.let {
            if (response.status) {
                autoLoan_documents_temp_list = ArrayList()
                autoLoan_documents_temp_list!!.addAll(response.data!!.documents!!.list!!)

                Log.e("checkResponse", "size: " + autoLoan_documents_temp_list!!.size)
            } else {
                //showToast(response.message)
            }
        }
    }


    private fun imageAdded(getDocument: List<GetDocument>) {
        documentSize = getDocument.size

        if (documentsListItem!!.title?.contains("Tax Return") == true) {
            Collections.reverse(getDocument)
        }

        fetchDocumentsAdapter = FetchDocumentsAdapter(
            getDocument, this, this, documentsListItem!!.type!!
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