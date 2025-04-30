package com.bkassistant.scannerapp.documents

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.callback.DocumentsListItemListener
import com.bkassistant.scannerapp.databinding.ActivitySubDocumentsBinding
import com.bkassistant.scannerapp.documents.adapter.DocumentsListAdapter
import com.bkassistant.scannerapp.documents.adddocument.AddDLPhotoActivity
import com.bkassistant.scannerapp.documents.adddocument.AddDocumentPhotoActivity
import com.bkassistant.scannerapp.documents.getdocument.GetDocumentsActivity
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.documentslist.DocumentsMainResponse
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.SUB_DOCUMENTS_LIST
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.setDivider
import com.google.android.material.dialog.MaterialAlertDialogBuilder


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class SubDocumentsActivity : BaseActivity(), DocumentsListItemListener {

    lateinit var activitySubDocumentsBinding: ActivitySubDocumentsBinding
    var documentsListItem: DocumentListDatum? = null
    private lateinit var documentsListAdapter: DocumentsListAdapter
    private var documentType = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activitySubDocumentsBinding = ActivitySubDocumentsBinding.inflate(layoutInflater)
        setContentView(activitySubDocumentsBinding.root)

        activitySubDocumentsBinding.back.setOnClickListener {
            val mainIntent = Intent(this, HomeActivity::class.java)
            startActivity(mainIntent)
            finishAffinity()
        }

        val intent = intent
        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            documentsListItem.let {
                activitySubDocumentsBinding.titleName.text = documentsListItem!!.title
            }
            documentType = documentsListItem!!.type.toString();
        }

        if (isNetworkConnected(this)) {
            getDocumentsListWS()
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


    private fun captureImage() {
        if (!checkPermission(this)) {
            permissionsSetup()
        } else {
            openNextActivity()
        }
    }

    private fun openNextActivity() {
        if (HomeActivity.filePathFromShare.isNotEmpty() && documentType.equals("requested_documents")) {
            val intent = Intent(this, UploadDocumentActivity::class.java)
            intent.putExtra("documentsListItem", documentsListItem)
            intent.putExtra("filePathFromShare", HomeActivity.filePathFromShare)
            startActivity(intent)
            return
        }

        if (documentsListItem?.isUploaded == false) {
            Log.i("sfasfasdfasf", "falseClikc " + documentsListItem!!.type!!)
            println("===== openNextActivity :: isUploaded :: false")
            val intent = Intent(this, AddDocumentPhotoActivity::class.java)
            intent.putExtra("documentsListItem", documentsListItem)
            startActivity(intent)
        } else {
            Log.i("sfasfasdfasf", "trueClick " + documentsListItem!!.type!!)
            println("===== openNextActivity :: isUploaded :: true")
            val intent = Intent(this, GetDocumentsActivity::class.java)
            intent.putExtra("documentsListItem", documentsListItem)
            startActivity(intent)
        }
    }

    private fun permissionsSetup() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsResultCallback.launch(ConstantUtils.PERMISSIONS_TIRAMISU)
        } else {
            permissionsResultCallback.launch(ConstantUtils.PERMISSIONS)
        }
    }

    private val permissionsResultCallback = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val granted = it.entries.all {
            it.value == true
        }
        if (granted) {
            openNextActivity()
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(
                        this,
                        Manifest.permission.CAMERA
                    ) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(
                        this,
                        Manifest.permission.READ_MEDIA_IMAGES
                    )
                ) {
                    showDialogCamera(resources.getString(R.string.some_req_permissions))
                } else {
                    explainPermission(resources.getString(R.string.open_settings))
                }
            } else {
                if (ActivityCompat.shouldShowRequestPermissionRationale(
                        this,
                        Manifest.permission.CAMERA
                    ) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(
                        this,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    ) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(
                        this,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
                ) {
                    showDialogCamera(resources.getString(R.string.some_req_permissions))
                } else {
                    explainPermission(resources.getString(R.string.open_settings))
                }
            }
        }
    }

    private fun explainPermission(string: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(resources.getString(R.string.missing_permission))
            .setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri = Uri.fromParts(
                    "package",
                    this.packageName,
                    null
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.data = uri
                startActivity(intent)
            }
            .show()
    }

    private fun showDialogCamera(string: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(resources.getString(R.string.missing_permission))
            .setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                permissionsSetup()
            }
            .show()
    }

    private fun getDocumentsListWS() {
        showLoading()
        AndroidNetworking.upload(SUB_DOCUMENTS_LIST)
            .addMultipartParameter("document_type", documentsListItem?.type ?: "")
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setTag("SUB_DOCUMENTS_LIST")
            .setPriority(Priority.HIGH)
            .build()
            .getAsObject(
                DocumentsMainResponse::class.java,
                object : ParsedRequestListener<DocumentsMainResponse?> {
                    override fun onResponse(response: DocumentsMainResponse?) {
                        hideLoading()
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
                response.data?.let {

                    val list: ArrayList<DocumentListDatum> = ArrayList()
                    for (data in response.data!!.documents?.list!!) {
                        if (!data.title.toString().contains("W-2")) {
                            list.add(data)
                        }
                    }
                    documentsListAdapter = DocumentsListAdapter(list, this, this)
                    activitySubDocumentsBinding.rvDocumentsList.layoutManager =
                        LinearLayoutManager(this)
                    activitySubDocumentsBinding.rvDocumentsList.setDivider(R.drawable.recycler_view_divider)

                    activitySubDocumentsBinding.rvDocumentsList.adapter = documentsListAdapter
                }
            } else {
                showToast(response.message)
            }
        }
    }

    override fun onItemSelected(documentsListItem: DocumentListDatum) {
        this.documentsListItem = documentsListItem
        captureImage()
    }
}