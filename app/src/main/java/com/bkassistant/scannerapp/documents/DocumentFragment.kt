package com.bkassistant.scannerapp.documents

import android.Manifest
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.*
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.addisonelliott.segmentedbutton.SegmentedButtonGroup
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseFragment
import com.bkassistant.scannerapp.callback.DocumentsListItemListener
import com.bkassistant.scannerapp.databinding.FragmentDocumentBinding
import com.bkassistant.scannerapp.documents.adapter.AutoLoanCompanyAdapter
import com.bkassistant.scannerapp.documents.adapter.DocumentsListAdapter
import com.bkassistant.scannerapp.documents.adddocumen.AddDocumentPhotoActivity
import com.bkassistant.scannerapp.documents.adddocument.AddDLPhotoActivity
import com.bkassistant.scannerapp.documents.adddocument.AddVehicleInfoScanActivity
import com.bkassistant.scannerapp.documents.getdocument.GetDLDocumentsActivity
import com.bkassistant.scannerapp.documents.getdocument.GetDocumentsActivity
import com.bkassistant.scannerapp.documents.getdocument.GetVehicleInfoDocumentsActivity
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.documentslist.*
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Co_Debtor_Drivers_License
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Configuration_Object
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Drivers_License
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Miscellaneous_Doucments
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Vehicle_Information
import com.bkassistant.scannerapp.utils.DOCUMENTS_LIST
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.setDivider
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.youtube.player.internal.d
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.FirebaseRemoteConfig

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
    var autoLonType: AutoLoanTypes? = null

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
        if (isNetworkConnected(requireActivity())) {
            getDocumentsListWS()
        } else {
            showToast(resources.getString(R.string.internet_not_available))
        }

        fragmentDocumentBinding.llStepBystepVideo.setOnClickListener {
            dialog()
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
                documentsListItem!!.type.equals(Drivers_License, true) -> {
                    val intent = Intent(requireActivity(), GetDLDocumentsActivity::class.java)
                    intent.putExtra("documentsListItem", documentsListItem)
                    startActivity(intent)
                }
                documentsListItem!!.type.equals(Co_Debtor_Drivers_License, true) -> {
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
                    startActivity(intent)
                }
            }
        }
    }

    private fun permissionsSetup() {
        permissionsResultCallback.launch(ConstantUtils.PERMISSIONS)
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
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    requireActivity(),
                    Manifest.permission.CAMERA
                )
                || ActivityCompat.shouldShowRequestPermissionRationale(
                    requireActivity(),
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) || ActivityCompat.shouldShowRequestPermissionRationale(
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
                documentVideo = response.data?.documents?.document_video
                autoLonType = response.data?.documents?.autoLoanTypes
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
        val dialog = activity?.let { Dialog(it) }
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setContentView(R.layout.youtube_dilog)
//        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
//        val dialogBtn_remove = dialog.findViewById<TextView>(R.id.txtClose)
//        dialogBtn_remove.setOnClickListener {
//            dialog.dismiss()
//            activity!!.finish()
//        }
        dialog?.show()
        dialog?.getWindow()?.setGravity(Gravity.TOP);
        val webView = dialog?.findViewById<WebView>(R.id.webview_tutorial)
        val img_cancel = dialog?.findViewById<ImageView>(R.id.img_cancel)
        img_cancel?.setOnClickListener {
            dialog?.cancel()
        }
        val webSettings = webView?.settings
        webSettings?.javaScriptEnabled = true
        webView?.settings?.layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN
        webView?.settings?.loadWithOverviewMode = true
        webView?.settings?.useWideViewPort = true

        if (documentVideo?.en != null) {
            webView?.loadUrl(documentVideo?.en!!)
        }
        val segment = dialog?.findViewById<SegmentedButtonGroup>(R.id.segment_group_medicine)

        segment?.setOnPositionChangedListener {
            val webSettings = webView?.settings
            webSettings?.javaScriptEnabled = true
            webView?.settings?.layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN
            webView?.settings?.loadWithOverviewMode = true
            webView?.settings?.useWideViewPort = true

            when (it) {

                0 -> {

//                    val myYouTubeVideoUrl =
//                        "https://www.youtube.com/embed/" + SharedData.getObject<ConfigurationMainResponse>(
//                            ConstantUtils.Configuration_Object
//                        )?.Derivers_Iic_video_id
//
//                    val dataUrl = "<html>" +
//                            "<body>" +
//                            "<iframe width=\"100%\" height=\"100%\" src=\"" + myYouTubeVideoUrl + "\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>" +
//                            "</body>" +
//                            "</html>"
//                    webView?.loadData(dataUrl, "text/html", "utf-8")
//                    val videoLinkEng = documentsListItem?.tutorialVideo?.en
//                    if (videoLinkEng != null) {
//                        webView?.loadUrl(videoLinkEng)
//                    }
                    webView?.loadUrl(documentVideo?.en!!)


                }
                1 -> {
//                    val myYouTubeVideoUrl =
//                        "https://www.youtube.com/embed/" + SharedData.getObject<ConfigurationMainResponse>(
//                            ConstantUtils.Configuration_Object
//                        )?.Derivers_Iic_video_id_sp
//
//                    val dataUrl = "<html>" +
//                            "<body>" +
//                            "<iframe width=\"100%\" height=\"100%\" src=\"" + myYouTubeVideoUrl + "\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>" +
//                            "</body>" +
//                            "</html>"
//                    webView?.loadData(dataUrl, "text/html", "utf-8"
//                    val videoLinkSP = documentsListItem?.tutorialVideo?.sp
//                    if (videoLinkSP != null) {
                    webView?.loadUrl(documentVideo?.sp!!)
//                    }
                }
                else -> {}
            }
        }

        dialog?.setCancelable(true)

    }


}