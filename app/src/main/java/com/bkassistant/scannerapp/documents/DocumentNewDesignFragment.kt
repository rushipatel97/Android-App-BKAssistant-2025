package com.bkassistant.scannerapp.documents

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Html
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
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.callback.DocumentsListItemListener
import com.bkassistant.scannerapp.databinding.FragmentDocumentNewDesignBinding
import com.bkassistant.scannerapp.databinding.GuideDialogBinding
import com.bkassistant.scannerapp.databinding.GuidenewdialogBinding
import com.bkassistant.scannerapp.documents.adddocument.AddDLPhotoActivity
import com.bkassistant.scannerapp.documents.adddocument.AddDocumentPhotoActivity
import com.bkassistant.scannerapp.documents.adddocument.AddVehicleInfoScanActivity
import com.bkassistant.scannerapp.documents.getdocument.GetDLDocumentsActivity
import com.bkassistant.scannerapp.documents.getdocument.GetDocumentsActivity
import com.bkassistant.scannerapp.documents.getdocument.GetVehicleInfoDocumentsActivity
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.documentslist.AutoLoanTypes
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.documentslist.DocumentsMainResponse
import com.bkassistant.scannerapp.model.updatedocument.UpdateSettingsDocumentResponse
import com.bkassistant.scannerapp.pdf.DocListItem
import com.bkassistant.scannerapp.utils.CONFIGURATION
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.DOCUMENTS_LIST
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPDATE_SETTING
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement


class DocumentNewDesignFragment : BaseFragment(), DocumentsListItemListener {
    lateinit var fragmentDocumentNewBinding: FragmentDocumentNewDesignBinding
    var documentsListItem: DocumentListDatum? = null
    var autoLonType: java.util.ArrayList<AutoLoanTypes>? = null
    var autoLoan_documents_temp_list: ArrayList<DocumentListDatum>? = ArrayList()

    var docList: MutableList<DocListItem>? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        fragmentDocumentNewBinding =
            FragmentDocumentNewDesignBinding.inflate(inflater, container, false)
        return fragmentDocumentNewBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val userName =SharedData.getString(ConstantUtils.NAME)
        fragmentDocumentNewBinding.tvUserName.text = "Welcome, $userName"
        onClickListener()

        if (isNetworkConnected(requireActivity())) {
            getNotOwnedApi()
        } else {
            showToast(resources.getString(R.string.internet_not_available))
        }
    }

    private fun onClickListener() {
        fragmentDocumentNewBinding.uploadDocumentLayout.setOnClickListener {
            openUploadDocWebView()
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
                    "url", android_share_video
                )
                startActivity(intent)
            }
        }
        fragmentDocumentNewBinding.imgInfo.setOnClickListener {
            guideDialog()
        }

    }

    private fun getProfileSetupWS() {
        showLoading()
        AndroidNetworking.get(CONFIGURATION).addHeaders(
                "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            ).setTag("CONFIGURATION").setPriority(Priority.MEDIUM).build().getAsObject(
                ConfigurationMainResponse::class.java,
                object : ParsedRequestListener<ConfigurationMainResponse?> {
                    override fun onResponse(response: ConfigurationMainResponse?) {
                        hideLoading()
                        Log.e(
                            "checkResponse", "onResponse:tuto " + response?.android_tutorial_video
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
            } else {
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }

    private fun openUploadDocWebView() {
        if (SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link == null || SharedData.getObject<ConfigurationMainResponse>(
                ConstantUtils.Configuration_Object
            )?.manual_doc_upload_link == ""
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
        AndroidNetworking.get(UPDATE_SETTING).addHeaders(
                "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            ).setPriority(Priority.HIGH).setTag("UPDATE_SETTING").build()
            .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }.getAsObject(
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
        AndroidNetworking.get(DOCUMENTS_LIST).addHeaders(
                "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            ).setTag("DOCUMENTS_LIST").setPriority(Priority.HIGH).build().getAsObject(
                DocumentsMainResponse::class.java,
                object : ParsedRequestListener<DocumentsMainResponse?> {
                    override fun onResponse(response: DocumentsMainResponse?) {
                        hideLoading()
                        docList = response?.data?.documents?.signDocument?.docList
                        if (response?.data?.documents?.signDocument?.enableUpload?.equals(1) == true) {
                            //  fragmentDocumentNewBinding.tvDocument.visibility = View.VISIBLE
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
                fragmentDocumentNewBinding.lymain.visibility = View.VISIBLE
                autoLonType = response.data?.documents?.autoLoanTypes
                val documentList = moveRequestedDocumentsToFirst(response.data!!.documents!!.list!!)
                autoLoan_documents_temp_list!!.addAll(documentList)

                val myDocuments = documentList.filter { it.title!!.contains("Drivers Lic.") || it.title!!.contains("Social Security Card") }

                // 2. Attorney documents (is_attorney_doc == 1)
                val attorneyDocuments = documentList.filter { it.is_attorney_doc == 1 }

                // 3. Tax-related documents (e.g., Prior Year Tax Returns, W-2)
                val taxDocuments = documentList.filter { it.type!!.contains("Tax_Returns") || it.type!!.contains("W2") }

                // 4. Miscellaneous documents (e.g., Misc. Documents)
                val miscDocuments = documentList.filter {  it.type != "Drivers_License" &&
                        it.type != "Social_Security_Card" &&
                        !(it.type!!.contains("Tax_Returns") || it.type!!.contains("W2")) &&
                        it.is_attorney_doc != 1 }

                if (myDocuments.isNotEmpty()){
                    val documentsListAdapter =   DocumentsListDesignAdapter(
                        myDocuments, this, requireActivity()
                    )
                    fragmentDocumentNewBinding.rvDocumentsList.adapter = documentsListAdapter
                }
                if (attorneyDocuments.isNotEmpty()){
                    val documentsListAdapter =   DocumentsListDesignAdapter(
                        attorneyDocuments, this, requireActivity()
                    )
                    fragmentDocumentNewBinding.rvAdditionalList.adapter = documentsListAdapter
                }
                if (taxDocuments.isNotEmpty()){
                    val documentsListAdapter =   DocumentsListDesignAdapter(
                        taxDocuments, this, requireActivity()
                    )
                    fragmentDocumentNewBinding.rvTaxReturns.adapter = documentsListAdapter
                }
                if (miscDocuments.isNotEmpty()){
                    val documentsListAdapter =   DocumentsListDesignAdapter(
                        miscDocuments, this, requireActivity()
                    )
                    fragmentDocumentNewBinding.rvMiscDocs.adapter = documentsListAdapter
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
                    ) || ActivityCompat.shouldShowRequestPermissionRationale(
                        requireActivity(), Manifest.permission.READ_MEDIA_IMAGES
                    )
                ) {
                    showDialogCamera(resources.getString(R.string.some_req_permissions))
                } else {
                    explainPermission(resources.getString(R.string.open_settings))
                }
            } else {
                if (ActivityCompat.shouldShowRequestPermissionRationale(
                        requireActivity(), Manifest.permission.CAMERA
                    ) || ActivityCompat.shouldShowRequestPermissionRationale(
                        requireActivity(), Manifest.permission.READ_EXTERNAL_STORAGE
                    ) || ActivityCompat.shouldShowRequestPermissionRationale(
                        requireActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE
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
        if (HomeActivity.filePathFromShare.isNotEmpty()) {
            if (documentsListItem!!.type.equals(
                    ConstantUtils.Drivers_License,
                    true
                ) || documentsListItem!!.type.equals(ConstantUtils.Co_Debtor_Drivers_License, true)
            ) {
                val intent = Intent(requireActivity(), AddDLPhotoActivity::class.java)
                intent.putExtra("documentsListItem", documentsListItem)
                intent.putExtra("filePathFromShare", HomeActivity.filePathFromShare)
                startActivity(intent)
            } else if (documentsListItem!!.type.equals("requested_documents")) {
                val intent = Intent(requireActivity(), SubDocumentsActivity::class.java)
                intent.putExtra("documentsListItem", documentsListItem)
                startActivity(intent)
            } else {
                val intent = Intent(requireActivity(), UploadDocumentActivity::class.java)
                intent.putExtra("documentsListItem", documentsListItem)
                intent.putExtra("filePathFromShare", HomeActivity.filePathFromShare)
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

                documentsListItem!!.type.equals(ConstantUtils.Miscellaneous_Doucments, true) -> {/*val intent = Intent(requireActivity(), SubDocumentsActivity::class.java)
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
                    ConstantUtils.Mortgage_Statement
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

                documentsListItem!!.type.equals(ConstantUtils.Miscellaneous_Doucments, true) -> {/*   val intent = Intent(requireActivity(), SubDocumentsActivity::class.java)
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
        MaterialAlertDialogBuilder(requireActivity()).setTitle(resources.getString(R.string.missing_permission))
            .setMessage(string).setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }.setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri = Uri.fromParts(
                    "package", requireActivity().packageName, null
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.data = uri
                startActivity(intent)
            }.show()
    }

    private fun showDialogCamera(string: String) {
        MaterialAlertDialogBuilder(requireActivity()).setTitle(resources.getString(R.string.missing_permission))
            .setMessage(string).setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }.setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                permissionsSetup()
            }.show()
    }

    private fun guideDialog() {
        // Inflate the custom dialog layout using ViewBinding
        val dialogBinding = GuidenewdialogBinding.inflate(LayoutInflater.from(requireActivity()))

        // Create the AlertDialog.Builder and set the view to the inflated custom dialog layout
        val dialogBuilder = AlertDialog.Builder(requireActivity()).setView(dialogBinding.root)

        // Create the dialog
        val alertDialog = dialogBuilder.create()

        val htmlText = """<font color='#00008B'><b>•</b></font> The documents you haven't uploaded will start out as: <font color='#00d1fe'><b>LIGHT BLUE</b></font><br> """.trimIndent()
        val htmlText1 = """<font color='#00008B'><b>•</b></font> When you upload a document it will turn <font color='#00008B'><b>DARK BLUE</b></font><br>""".trimIndent()
        val htmlText2 = """<font color='#00008B'><b>•</b></font> When the document is accepted by the law firm it will turn <font color='#008000'><b>GREEN</b></font><br>""".trimIndent()
        val htmlText3 = """<font color='#00008B'><b>•</b></font> If it's rejected by the law firm it will turn <font color='#FF0000'><b>RED</b></font>.""".trimIndent()

        dialogBinding.lblLightblue.text =  Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY)
        dialogBinding.lblDarkblue.text =  Html.fromHtml(htmlText1, Html.FROM_HTML_MODE_LEGACY)
        dialogBinding.lblGreen.text =  Html.fromHtml(htmlText2, Html.FROM_HTML_MODE_LEGACY)
        dialogBinding.lblRed.text =  Html.fromHtml(htmlText3, Html.FROM_HTML_MODE_LEGACY)
        // Handle the button click inside the dialog
        dialogBinding.btnOK.setOnClickListener {
            alertDialog.dismiss() // Close the dialog
        }
        dialogBinding.imgCancel.setOnClickListener {
            alertDialog.dismiss() // Close the dialog
        }

        // Show the dialog
        alertDialog.show()
    }
}