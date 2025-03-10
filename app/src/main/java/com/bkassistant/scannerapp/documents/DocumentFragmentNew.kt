package com.bkassistant.scannerapp.documents

import android.Manifest
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.JSONObjectRequestListener
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.callback.DocumentsListItemListener
import com.bkassistant.scannerapp.databinding.FragmentDocumentNewBinding
import com.bkassistant.scannerapp.databinding.GuideDialogBinding
import com.bkassistant.scannerapp.documents.adapter.DocumentsListAdapter
import com.bkassistant.scannerapp.documents.adddocument.AddDLPhotoActivity
import com.bkassistant.scannerapp.documents.adddocument.AddDocumentPhotoActivity
import com.bkassistant.scannerapp.documents.adddocument.AddVehicleInfoScanActivity
import com.bkassistant.scannerapp.documents.getdocument.GetDLDocumentsActivity
import com.bkassistant.scannerapp.documents.getdocument.GetDocumentsActivity
import com.bkassistant.scannerapp.documents.getdocument.GetVehicleInfoDocumentsActivity
import com.bkassistant.scannerapp.home.HomeActivity.Companion.filePathFromShare
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.documentslist.AutoLoanTypes
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.documentslist.DocumentsMainResponse
import com.bkassistant.scannerapp.model.updatedocument.UpdateSettingsDocumentResponse
import com.bkassistant.scannerapp.pdf.DocListItem
import com.bkassistant.scannerapp.utils.BottomSheetFragment
import com.bkassistant.scannerapp.utils.CONFIGURATION
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Mortgage_Statement
import com.bkassistant.scannerapp.utils.DOCUMENTS_LIST
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPDATE_SETTING
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.json.JSONObject

class DocumentFragmentNew : BaseFragment(), DocumentsListItemListener {
    lateinit var fragmentDocumentNewBinding: FragmentDocumentNewBinding
    private lateinit var documentsListAdapter: DocumentsListAdapter
    var documentsListItem: DocumentListDatum? = null
    var autoLonType: java.util.ArrayList<AutoLoanTypes>? = null
    var autoLoan_documents_temp_list: ArrayList<DocumentListDatum>? = ArrayList()

    var docList: MutableList<DocListItem>? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        fragmentDocumentNewBinding = FragmentDocumentNewBinding.inflate(inflater, container, false)
        return fragmentDocumentNewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        guideDialog()
        val clientCode = SharedData.getObject<ConfigurationMainResponse>(
            ConstantUtils.Configuration_Object
        )?.client_id.toString()

        if (clientCode == null || clientCode.equals("null")) {
            if (isNetworkConnected(requireActivity())) {
                getProfileSetupWS()
                Log.e("callApiForClintId", "onViewCreated: ")
            } else {
                showToast(resources.getString(R.string.internet_not_available))
            }
        } else {
            fragmentDocumentNewBinding.clientIdTv.text = clientCode
        }


        fragmentDocumentNewBinding.uploadDocumentLayout.setOnClickListener {
            openUploadDocWebView()
        }

        fragmentDocumentNewBinding.tvDocument.setOnClickListener {
            //   docList?.let { it1 -> dialogUploadDocument(it1) }
            val bottomSheetFragment = docList?.let { it1 ->
                BottomSheetFragment(it1) {

                    if (it == "1") {
                        captureImage()
                    }
                }
            }
            bottomSheetFragment?.show(
                requireActivity().supportFragmentManager,
                bottomSheetFragment.tag
            )

        }

        fragmentDocumentNewBinding.copyClientIdIv.setOnClickListener {
            if (clientCode.isNotEmpty()) {
                val clipboardManager =
                    requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clipData = ClipData.newPlainText("label", clientCode)
                clipboardManager.setPrimaryClip(clipData)
                showToast("Copied!")
            }

        }
        fragmentDocumentNewBinding.instructionLayout.setOnClickListener {
            val android_share_video = SharedData.getObject<ConfigurationMainResponse>(
                ConstantUtils.Configuration_Object
            )?.android_share_video.toString()

            Log.e("checkUrl", ": " + android_share_video)

            if (android_share_video.isNotEmpty()) {
                val intent = Intent(activity, WebviewActivity::class.java)
                intent.putExtra("title", "")
                intent.putExtra(
                    "url",
                    android_share_video
                )
                startActivity(intent)
            }
        }

        if (isNetworkConnected(requireActivity())) {
            getNotOwnedApi()
        } else {
            showToast(resources.getString(R.string.internet_not_available))
        }
    }

    private fun getProfileSetupWS() {
        showLoading()
        AndroidNetworking.get(CONFIGURATION)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setTag("CONFIGURATION")
            .setPriority(Priority.MEDIUM)
            .build()
            .getAsObject(
                ConfigurationMainResponse::class.java,
                object : ParsedRequestListener<ConfigurationMainResponse?> {
                    override fun onResponse(response: ConfigurationMainResponse?) {
                        hideLoading()
                        Log.e(
                            "checkResponse",
                            "onResponse:tuto " + response?.android_tutorial_video
                        )
                        Log.e("checkResponse", "onResponse:share " + response?.android_share_video)
                        successConfigurationAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successConfigurationAPI(response: ConfigurationMainResponse?) {
        response?.let {
            if (response.status!!) {
                SharedData.saveObject(ConstantUtils.Configuration_Object, response)

                val clientCode = SharedData.getObject<ConfigurationMainResponse>(
                    ConstantUtils.Configuration_Object
                )?.client_id.toString()
                fragmentDocumentNewBinding.clientIdTv.text = clientCode

                //startVideo("https://rumble.com/embed/v2xthx2/?pub=wb5ec")
                //startVideo(response.android_tutorial_video)
            } else {
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }

    private fun openUploadDocWebView() {
        if (SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link == null ||
            SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link == ""
        ) {
            showToast("Please log-in to the application again to use this feature.")
            return
        }

        val intent = Intent(activity, WebviewActivity::class.java)
        intent.putExtra("title", "Document Upload")
        intent.putExtra(
            "url",
            SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link
        )
        startActivity(intent)
    }

    private fun getNotOwnedApi() {
        AndroidNetworking.get(UPDATE_SETTING)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setPriority(Priority.HIGH)
            .setTag("UPDATE_SETTING")
            .build()
            .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }
            .getAsObject(
                UpdateSettingsDocumentResponse::class.java,
                object : ParsedRequestListener<UpdateSettingsDocumentResponse?> {
                    override fun onResponse(response: UpdateSettingsDocumentResponse?) {
                        hideLoading()
                        var s = response?.data.toString()
                        s = s.replace("_", " ")
                        SharedData.saveString(ConstantUtils.NOOWNED, s)
                        getDocumentsListWS()
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun getDocumentsListWS() {
        showLoading()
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
                        docList = response?.data?.documents?.signDocument?.docList
                        if (response?.data?.documents?.signDocument?.enableUpload?.equals(1) == true) {
                            fragmentDocumentNewBinding.tvDocument.visibility = View.VISIBLE
                        }
                        successDocumentsListAPI(response)
                        getProfileSetupWS()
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
                autoLonType = response.data?.documents?.autoLoanTypes
                val documentList = moveRequestedDocumentsToFirst(response.data!!.documents!!.list!!)
                autoLoan_documents_temp_list!!.addAll(documentList)

                response.data?.let {
                    documentsListAdapter = documentList.let { it1 ->
                        DocumentsListAdapter(
                            it1, this, requireActivity()
                        )
                    }!!
                    fragmentDocumentNewBinding.rvDocumentsList.layoutManager =
                        LinearLayoutManager(requireActivity())

                    fragmentDocumentNewBinding.rvDocumentsList.adapter = documentsListAdapter
                }

            } else {
                showToast(response.message)
            }
        }
    }

    fun moveRequestedDocumentsToFirst(documents: List<DocumentListDatum>): List<DocumentListDatum> {
        // Convert to mutable list
        val mutableDocuments = documents.toMutableList()

        // Find the index of the document with type "requested_documents"
        val index = mutableDocuments.indexOfFirst { it.type == "requested_documents" }

        // If found, move it to the first position
        if (index != -1) {
            val requestedDocument = mutableDocuments.removeAt(index)
            mutableDocuments.add(0, requestedDocument)
        }

        // Return the modified list as an immutable list
        return mutableDocuments.toList()
    }

    override fun onItemSelected(documentsListItem: DocumentListDatum) {
        this.documentsListItem = documentsListItem
        captureImage()
    }

    private fun captureImage() {
        if (!checkPermission(requireActivity())) {
            permissionsSetup()
        } else {

            openNextActivity()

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
                       requireActivity(), Manifest.permission.CAMERA
                    ) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(
                       requireActivity(),
                        Manifest.permission.READ_MEDIA_IMAGES
                    )
                ) {
                    showDialogCamera(resources.getString(R.string.some_req_permissions))
                } else {
                    explainPermission(resources.getString(R.string.open_settings))
                }
            } else {
                if (ActivityCompat.shouldShowRequestPermissionRationale(
                        requireActivity(),
                        Manifest.permission.CAMERA
                    ) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(
                       requireActivity(),
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    ) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(
                       requireActivity(),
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

    private fun openNextActivity() {
        if (filePathFromShare.isNotEmpty()) {
            if (documentsListItem!!.type.equals(ConstantUtils.Drivers_License, true) ||
                documentsListItem!!.type.equals(ConstantUtils.Co_Debtor_Drivers_License, true)
            ) {
                val intent = Intent(requireActivity(), AddDLPhotoActivity::class.java)
                intent.putExtra("documentsListItem", documentsListItem)
                intent.putExtra("filePathFromShare", filePathFromShare)
                startActivity(intent)
            } else if (documentsListItem!!.type.equals("requested_documents")) {
                val intent = Intent(requireActivity(), SubDocumentsActivity::class.java)
                intent.putExtra("documentsListItem", documentsListItem)
                startActivity(intent)
            } else {
                val intent = Intent(requireActivity(), UploadDocumentActivity::class.java)
                intent.putExtra("documentsListItem", documentsListItem)
                intent.putExtra("filePathFromShare", filePathFromShare)
                startActivity(intent)
            }

            return

        }
        if (documentsListItem?.isUploaded == false) {
            when {
                documentsListItem!!.type.equals(ConstantUtils.Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), AddDLPhotoActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem!!.type.equals(ConstantUtils.Co_Debtor_Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), AddDLPhotoActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem!!.type.equals(ConstantUtils.Miscellaneous_Doucments, true) -> {
                    /*val intent = Intent(requireActivity(), SubDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)*/
                    val intent = Intent(requireActivity(), AddDocumentPhotoActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem!!.type.equals("requested_documents", true) -> {
                    val intent = Intent(requireActivity(), SubDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem!!.type.equals(ConstantUtils.Vehicle_Information, true) -> {
                    val intent = Intent(requireActivity(), AddVehicleInfoScanActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    intent.putExtra("autoLoanType", autoLonType)

                    startActivity(intent)
                }

                (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                    Mortgage_Statement
                )) -> {
                    val intent = Intent(requireActivity(), UploadDocumentActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                else -> {
                    val intent = Intent(requireActivity(), AddDocumentPhotoActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }
            }
        } else {
            when {
                documentsListItem?.type.equals(ConstantUtils.Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), GetDLDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem?.type.equals(ConstantUtils.Co_Debtor_Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), GetDLDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem!!.type.equals(ConstantUtils.Miscellaneous_Doucments, true) -> {
                    /*   val intent = Intent(requireActivity(), SubDocumentsActivity::class.java)
                       intent.putExtra("documentsListItem", documentsListItem)
                       startActivity(intent)*/
                    val intent = Intent(requireActivity(), GetDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem!!.type.equals(ConstantUtils.Vehicle_Information, true) -> {
                    val intent =
                        Intent(requireActivity(), GetVehicleInfoDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                else -> {
                    val intent = Intent(requireActivity(), GetDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    intent.putExtra("autoLoan_documents_temp_list", autoLoan_documents_temp_list)
                    startActivity(intent)
                }
            }
        }
    }

    private fun explainPermission(string: String) {
        MaterialAlertDialogBuilder(requireActivity())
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
                    requireActivity().packageName,
                    null
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.data = uri
                startActivity(intent)
            }
            .show()
    }

    private fun showDialogCamera(string: String) {
        MaterialAlertDialogBuilder(requireActivity())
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
    private fun guideDialog(){
        // Inflate the custom dialog layout using ViewBinding
        val dialogBinding = GuideDialogBinding.inflate(LayoutInflater.from(requireActivity()))

        // Create the AlertDialog.Builder and set the view to the inflated custom dialog layout
        val dialogBuilder = AlertDialog.Builder(requireActivity())
            .setView(dialogBinding.root)

        // Create the dialog
        val alertDialog = dialogBuilder.create()

        // Handle the button click inside the dialog
        dialogBinding.btnOK.setOnClickListener {
            alertDialog.dismiss() // Close the dialog
        }

        // Show the dialog
        alertDialog.show()
    }

}