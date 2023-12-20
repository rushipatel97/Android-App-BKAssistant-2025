package com.bkassistant.scannerapp.documents

import android.Manifest
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getColor
import androidx.recyclerview.widget.LinearLayoutManager
import com.addisonelliott.segmentedbutton.SegmentedButtonGroup
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.ScannerApplication
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.callback.DocumentsListItemListener
import com.bkassistant.scannerapp.databinding.FragmentDocumentBinding
import com.bkassistant.scannerapp.documents.adapter.AutoLoanCompanyAdapter
import com.bkassistant.scannerapp.documents.adapter.DocumentsListAdapter
import com.bkassistant.scannerapp.documents.adddocument.AddDLPhotoActivity
import com.bkassistant.scannerapp.documents.adddocument.AddDocumentPhotoActivity
import com.bkassistant.scannerapp.documents.adddocument.AddVehicleInfoScanActivity
import com.bkassistant.scannerapp.documents.getdocument.GetDLDocumentsActivity
import com.bkassistant.scannerapp.documents.getdocument.GetDocumentsActivity
import com.bkassistant.scannerapp.documents.getdocument.GetVehicleInfoDocumentsActivity
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.documentslist.AutoLoanCompanyListData
import com.bkassistant.scannerapp.model.documentslist.AutoLoanTypes
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.documentslist.DocumentsMainResponse
import com.bkassistant.scannerapp.model.documentslist.MortgageLoanCompanyListData
import com.bkassistant.scannerapp.model.documentslist.TutorialVideoModel
import com.bkassistant.scannerapp.model.updatedocument.UpdateSettingsDocumentResponse
import com.bkassistant.scannerapp.pdf.Api
import com.bkassistant.scannerapp.pdf.DocListItem
import com.bkassistant.scannerapp.pdf.DocumentList
import com.bkassistant.scannerapp.pdf.RetrofitBuilder.retrofit
import com.bkassistant.scannerapp.utils.BottomSheetFragment
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Co_Debtor_Drivers_License
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Configuration_Object
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Drivers_License
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Miscellaneous_Doucments
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Vehicle_Information
import com.bkassistant.scannerapp.utils.DOCUMENTS_LIST
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPDATE_SETTING
import com.bkassistant.scannerapp.utils.setDivider
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class DocumentFragment : BaseFragment(), DocumentsListItemListener {

    lateinit var fragmentDocumentBinding: FragmentDocumentBinding
    var documentsListItem: DocumentListDatum? = null
    private lateinit var documentsListAdapter: DocumentsListAdapter
    private lateinit var autoLoanCompanyAdapter: AutoLoanCompanyAdapter
    private var db: FirebaseFirestore? = null
    var autoLoanCompanyList: List<AutoLoanCompanyListData> = arrayListOf()
    var mortgageLoanCompanyList: List<MortgageLoanCompanyListData> = arrayListOf()
    private var mFirebaseRemoteConfig: FirebaseRemoteConfig? = null
    var documentVideo: TutorialVideoModel? = null
    var autoLonType: java.util.ArrayList<AutoLoanTypes>? = null
    var docList: MutableList<DocListItem>? = null
//    var autoLonType: AutoLoanTypes? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        fragmentDocumentBinding = FragmentDocumentBinding.inflate(inflater, container, false)
        return fragmentDocumentBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Glide.with(this)
            .load(SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)?.attorneyLogo)
            .fallback(ContextCompat.getDrawable(requireContext(), R.drawable.splash_logo))
            .into(fragmentDocumentBinding.logo)

        fragmentDocumentBinding.clientIdValue.text = SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)?.client_id.toString()
        if (isNetworkConnected(requireActivity())) {
            getNotOwnedApi()

            //   getDocumentsList()
        } else {
            showToast(resources.getString(R.string.internet_not_available))
        }

        fragmentDocumentBinding.llStepBystepVideo.setOnClickListener {
            dialog()
        }


        /*if (SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)?.drop_box_link != null &&
            !SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)?.drop_box_link.equals(
                ""
            )
        ) {
            fragmentDocumentBinding.dropBox.visibility = View.VISIBLE
        } else {
            fragmentDocumentBinding.dropBox.visibility = View.GONE
        }*/

        fragmentDocumentBinding.dropBox.visibility = View.GONE
        fragmentDocumentBinding.dropBox.setOnClickListener {
            if (SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)?.drop_box_link != null &&
                !SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)?.drop_box_link.equals(
                    "")) {
                val intent = Intent(activity, WebviewActivity::class.java)
                intent.putExtra("title", "Dropbox")
                intent.putExtra("url", SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)?.drop_box_link)
                startActivity(intent)
            }
        }

        fragmentDocumentBinding.tvDocument.setOnClickListener {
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

        /*        db = FirebaseFirestore.getInstance()
                db!!.collection("VersionCheck").get().addOnSuccessListener {
                        queryDocumentSnapshots -> val list = queryDocumentSnapshots.documents[0].get("Version")
                    Log.e("List",list.toString())

                    if (list.toString().toInt() > getCurrentVersionCode()){
                        val message = queryDocumentSnapshots.documents[0].get("Message")

                        updatePopup(message as String?)
                    }

                }.addOnFailureListener {

                }*/

        Log.d("====", "ACCESS_TOKEN ::: " + SharedData.getString(ConstantUtils.ACCESS_TOKEN))

        val ss = SpannableString("Use this link to upload any documents you already have in electronic form: Document Upload Link")
        val clickableSpan: ClickableSpan = object : ClickableSpan() {
            override fun onClick(textView: View) {
                if (SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)?.manual_doc_upload_link == null ||
                    SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)?.manual_doc_upload_link == ""){
                    showToast("Please log-in to the application again to use this feature.")
                    return
                }

               val weburl =  SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)?.manual_doc_upload_link
               Log.i("fdsdffasd",weburl.toString())

                val intent = Intent(activity, WebviewActivity::class.java)
                intent.putExtra("title", "Document Upload")
                intent.putExtra("url", SharedData.getObject<ConfigurationMainResponse>(Configuration_Object)?.manual_doc_upload_link)
                startActivity(intent)
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = false
                ds.bgColor = getColor(activity!!, R.color.white)
            }
        }

        ss.setSpan(clickableSpan, 75, 95, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        fragmentDocumentBinding.uploadDocs.text = ss
        fragmentDocumentBinding.uploadDocs.movementMethod = LinkMovementMethod.getInstance()
        fragmentDocumentBinding.uploadDocs.highlightColor = Color.parseColor("#012BB3")
    }

    private fun captureImage() {
        if (!checkPermission(requireActivity())) {
            permissionsSetup()
        } else {

            openNextActivity()

        }
    }

    fun updatePopup(message: String?) {

        val dialog: Dialog?
        dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.update_dialog)
        dialog.show()
        dialog.setCancelable(false)
        val text_message = dialog.findViewById<TextView>(R.id.text_message)
        text_message.setText(message)

        val txt_later = dialog.findViewById<TextView>(R.id.txt_later)
        txt_later.setOnClickListener {
            dialog.cancel()
        }

        val txt_update = dialog.findViewById<TextView>(R.id.txt_update)
        txt_update.setOnClickListener {
            val appStoreIntent =
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=com.bkassistant.scannerapp")
                )
            startActivity(appStoreIntent)
        }

    }

    private fun getCurrentVersionCode(): Int {
        val versionCode = 1
        try {
            val pInfo = requireContext().packageManager.getPackageInfo(
                requireContext().packageName, 0
            )
            val versionCode = pInfo.versionCode;
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        }
        return versionCode
    }

    private fun openNextActivity() {
        if (documentsListItem?.isUploaded == false) {
            when {
                documentsListItem!!.type.equals(Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), AddDLPhotoActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem!!.type.equals(Co_Debtor_Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), AddDLPhotoActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem!!.type.equals(Miscellaneous_Doucments, true) -> {
                    val intent = Intent(requireActivity(), SubDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem!!.type.equals(Vehicle_Information, true) -> {
                    val intent = Intent(requireActivity(), AddVehicleInfoScanActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    intent.putExtra("autoLoanType", autoLonType)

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
                documentsListItem?.type.equals(Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), GetDLDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem?.type.equals(Co_Debtor_Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), GetDLDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem!!.type.equals(Miscellaneous_Doucments, true) -> {
                    val intent = Intent(requireActivity(), SubDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }

                documentsListItem!!.type.equals(Vehicle_Information, true) -> {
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
                if (ActivityCompat.shouldShowRequestPermissionRationale(activity!!, Manifest.permission.CAMERA) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(activity!!, Manifest.permission.READ_MEDIA_IMAGES)) {
                    showDialogCamera(resources.getString(R.string.some_req_permissions))
                } else {
                    explainPermission(resources.getString(R.string.open_settings))
                }
            } else {
                if (ActivityCompat.shouldShowRequestPermissionRationale(activity!!, Manifest.permission.CAMERA) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(activity!!, Manifest.permission.READ_EXTERNAL_STORAGE) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(activity!!, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    showDialogCamera(resources.getString(R.string.some_req_permissions))
                } else {
                    explainPermission(resources.getString(R.string.open_settings))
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
                            fragmentDocumentBinding.tvDocument.visibility = View.VISIBLE
                        }

                        successDocumentsListAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun getDocumentsList() {
        showLoading()
        val api = retrofit.create(Api::class.java)
        val call = api.getData("Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN))
        call.enqueue(object : Callback<DocumentList> {
            override fun onResponse(call: Call<DocumentList>, response: Response<DocumentList>) {
                hideLoading()
                if (response.isSuccessful && response.body()?.isStatus == true) {
                    var data: DocumentList? = response.body()
                    Log.e(
                        "responecheck",
                        "successDocumentsListAPI: ${
                            data?.data?.documents?.signDocument?.docList?.get(0)?.name
                        }" +
                                "URL: ${data?.data?.documents?.signDocument?.docList?.get(0)?.path}"
                    )
                } else {
                    Log.e("responecheck", " else  successDocumentsListAPI: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<DocumentList>, t: Throwable) {
                hideLoading()
                Log.e("responecheck", " fail successDocumentsListAPI: ${t.message}")
                t.message?.let { showToast(it) }
            }

        })

    }

    var autoLoan_documents_temp_list: ArrayList<DocumentListDatum>? = ArrayList()

    private fun successDocumentsListAPI(response: DocumentsMainResponse?) {
        response?.let {
            if (response.status) {

                documentVideo = response.data?.documents?.document_video
                autoLonType = response.data?.documents?.autoLoanTypes
                autoLoan_documents_temp_list!!.addAll(response.data!!.documents!!.list!!)

                response.data?.let {
                    documentsListAdapter = response.data!!.documents?.list?.let { it1 ->
                        DocumentsListAdapter(
                            it1, this, requireActivity()
                        )
                    }!!
                    fragmentDocumentBinding.rvDocumentsList.layoutManager =
                        LinearLayoutManager(requireActivity())
                    fragmentDocumentBinding.rvDocumentsList.setDivider(R.drawable.recycler_view_divider)

                    fragmentDocumentBinding.rvDocumentsList.adapter = documentsListAdapter
                }
                response.data?.let {
                    autoLoanCompanyList = response.data!!.documents?.auto_loan_companies!!
                    autoLoanCompanyAdapter = response.data!!.documents?.auto_loan_companies.let {
                        AutoLoanCompanyAdapter(requireActivity(), autoLoanCompanyList)
                    }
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

    fun dialog() {

        if ((activity == null) || (activity?.isDestroyed == true)) {
            return
        }

        val dialog = Dialog(activity!!)

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.youtube_dilog)
        dialog.window?.setGravity(Gravity.TOP);
        val webView = dialog.findViewById<WebView>(R.id.webview_tutorial)
        val img_cancel = dialog.findViewById<ImageView>(R.id.img_cancel)
        img_cancel?.setOnClickListener {
            dialog.cancel()
        }

        val webSettings = webView?.settings
        webSettings?.javaScriptEnabled = true
        webView?.settings?.layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN
        webView?.settings?.loadWithOverviewMode = true
        webView?.settings?.useWideViewPort = true

        if (documentVideo?.en != null) {
            webView?.loadUrl(documentVideo?.en!!)
        }
        val segment = dialog.findViewById<SegmentedButtonGroup>(R.id.segment_group_medicine)

        segment?.setOnPositionChangedListener {
            val webSettings = webView?.settings
            webSettings?.javaScriptEnabled = true
            webView?.settings?.layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN
            webView?.settings?.loadWithOverviewMode = true
            webView?.settings?.useWideViewPort = true

            when (it) {
                0 -> {
                    webView?.loadUrl(documentVideo?.en!!)
                }

                1 -> {
                    webView?.loadUrl(documentVideo?.sp!!)
                }
            }
        }
        dialog.setCancelable(true)
        dialog.show()

    }
    /*fun dialogUploadDocument(docList: MutableList<DocListItem>) {
        val bottomSheetDialog = BottomSheetDialog(requireContext())
        val view = layoutInflater.inflate(R.layout.doc_dialog, null)
        bottomSheetDialog.setContentView(view)

        val rcv=bottomSheetDialog.findViewById<RecyclerView>(R.id.pdf_rcv)
        val adapter= PDFAdapter(docList){


        }
        rcv?.adapter=adapter
        bottomSheetDialog.show()

    }*/

    override fun onResume() {
        super.onResume()

        if (ScannerApplication.isLoaded) {
            ScannerApplication.isLoaded = false
            getNotOwnedApi()
        }
    }
}