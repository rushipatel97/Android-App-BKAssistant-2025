package com.bkassistant.scannerapp.documents.adddocument

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.InputFilter
import android.text.InputFilter.AllCaps
import android.util.Log
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import com.addisonelliott.segmentedbutton.SegmentedButtonGroup
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityVehicleInfoScanBinding
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.documentslist.AutoLoanTypes
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.updatedocument.UpdateDocumentResponse
import com.bkassistant.scannerapp.qrcode.QRCodeScannerActivity
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPDATE_DOCUMENT
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.android.synthetic.main.activity_vehicle_info_scan.*


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class AddVehicleInfoScanActivity : BaseActivity(), AdapterView.OnItemSelectedListener {

    lateinit var activityVehicleInfoScanBinding: ActivityVehicleInfoScanBinding
    var documentsListItem: DocumentListDatum? = null
    var autoLoanTypes: AutoLoanTypes? = null
    var vinNumberText: String? = null
    var vehicleType: String? = null
    private val LOG_TAG = "Text API"
    var spinnerPosition: Int? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityVehicleInfoScanBinding = ActivityVehicleInfoScanBinding.inflate(layoutInflater)
        setContentView(activityVehicleInfoScanBinding.root)

        val intent = intent
        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            documentsListItem.let {
                activityVehicleInfoScanBinding.titleName.text = documentsListItem!!.title
            }
        }
        if (intent.hasExtra("autoLoanType")) {
            autoLoanTypes =
                intent.getSerializableExtra("autoLoanType") as AutoLoanTypes?
        }

        activityVehicleInfoScanBinding.editVinNumber.setFilters(arrayOf<InputFilter>(AllCaps()))
        activityVehicleInfoScanBinding.editVinNumber.filters += InputFilter.LengthFilter(17)
        imageDeleted()

        activityVehicleInfoScanBinding.addImage.setOnClickListener {
            captureImage()
        }

        activityVehicleInfoScanBinding.cancelDetails.setOnClickListener {
            captureImage()
        }

        activityVehicleInfoScanBinding.back.setOnClickListener {
            finish()
        }

        activityVehicleInfoScanBinding.submitDetails.setOnClickListener {
            if (isNetworkConnected(this)) {
                uploadDetailsWS()
            } else {
                showToast(resources.getString(R.string.internet_not_available))
            }
        }
        activityVehicleInfoScanBinding.submitVinDetails.setOnClickListener {
            if (spinnerPosition == 0) {
                showToast("Please select Vehicle type")
            } else if (activityVehicleInfoScanBinding.editVinNumber.text.toString().length != 17) {
                showToast("Please insert valid VIN number")
            } else {
                vinNumberText = activityVehicleInfoScanBinding.editVinNumber.text.toString()
                uploadDetailsWS()
            }
        }

        activityVehicleInfoScanBinding.videoImg.setOnClickListener {
            bottomsheetDilog()
        }

        activityVehicleInfoScanBinding.spinnerSelectVinType!!.setOnItemSelectedListener(this)
        // Create an ArrayAdapter using a simple spinner layout and languages array
        val aa = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            getResources().getStringArray(R.array.vin_spinner)
        )
        // Set layout to use when the list of choices appear
        aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        // Set Adapter to Spinner
        activityVehicleInfoScanBinding.spinnerSelectVinType!!.setAdapter(aa)
    }

    override fun onBackPressed() {
        finish()
    }

    private fun captureImage() {
        if (!checkPermission(this)) {
            permissionsSetup()
        } else {
            openQRActivityForResult()
        }
    }

    private fun openQRActivityForResult() {
        val intent = Intent(this, QRCodeScannerActivity::class.java)
        intent.putExtra("ANSI", false)
        qrActivityResultLauncher.launch(intent)
    }

    var qrActivityResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // There are no request codes
            val data = result.data
            vinNumberText = data?.getStringExtra("qrcodescanner_result")

            activityVehicleInfoScanBinding.profileImage.text = "VIN Number\n\n$vinNumberText"
            imageAdded()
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
            openQRActivityForResult()
        } else {
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.CAMERA
                )
                || ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.READ_EXTERNAL_STORAGE
                ) || ActivityCompat.shouldShowRequestPermissionRationale(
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

    private fun imageAdded() {
        activityVehicleInfoScanBinding.profileImage.visibility = View.VISIBLE
        activityVehicleInfoScanBinding.bottomDetails.visibility = View.VISIBLE
        activityVehicleInfoScanBinding.bottomDetails2.visibility = View.GONE
        activityVehicleInfoScanBinding.addImage.visibility = View.GONE
    }

    private fun imageDeleted() {
        activityVehicleInfoScanBinding.profileImage.visibility = View.GONE
        activityVehicleInfoScanBinding.bottomDetails.visibility = View.GONE
        activityVehicleInfoScanBinding.bottomDetails2.visibility = View.VISIBLE
        activityVehicleInfoScanBinding.addImage.visibility = View.VISIBLE
    }

    private fun uploadDetailsWS() {

        showLoading()
        Log.e("vinNmber", vinNumberText.toString())
        Log.e("vinNmber", documentsListItem?.type ?: "")
        AndroidNetworking.upload(UPDATE_DOCUMENT)
            .addMultipartParameter("vinNumber", vinNumberText)
            .addMultipartParameter("document_type", documentsListItem?.type ?: "")
            .addMultipartParameter("vehicle_type", vehicleType ?: "")
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setPriority(Priority.HIGH)
            .setTag("UPDATE_DOCUMENT")
            .build()
            .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }
            .getAsObject(
                UpdateDocumentResponse::class.java,
                object : ParsedRequestListener<UpdateDocumentResponse?> {
                    override fun onResponse(response: UpdateDocumentResponse?) {
                        hideLoading()
                        successAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successAPI(response: UpdateDocumentResponse?) {
        response?.let {
            if (response.status!!) {
                val mainIntent = Intent(this, HomeActivity::class.java)
                startActivity(mainIntent)
                finishAffinity()
            } else {
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }

    fun bottomsheetDilog() {
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(R.layout.youtube_dilog)
        dialog.show()
        val img_cancel = dialog.findViewById<ImageView>(R.id.img_cancel)
        img_cancel?.setOnClickListener {
            dialog.cancel()
        }
        val webView = dialog.findViewById<WebView>(R.id.webview_tutorial)
        val webSettings = webView?.settings

        webSettings?.javaScriptEnabled = true
        webView?.settings?.layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN
        webView?.settings?.loadWithOverviewMode = true
        webView?.settings?.useWideViewPort = true
//        val myYouTubeVideoUrl = "https://www.youtube.com/embed/"+SharedData.getObject<ConfigurationMainResponse>(
//            ConstantUtils.Configuration_Object
//        )?.Vehical_info_video_id
//
//        val dataUrl = "<html>" +
//                "<body>" +
//                "<iframe width=\"100%\" height=\"100%\" src=\""+myYouTubeVideoUrl+"\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>"+
//                "</body>" +
//                "</html>"
//        webView?.loadData(dataUrl, "text/html", "utf-8")
        if (documentsListItem?.tutorialVideo?.en != null) {
            webView?.loadUrl(documentsListItem?.tutorialVideo?.en!!)
        }

        val segment = dialog.findViewById<SegmentedButtonGroup>(R.id.segment_group_medicine)

        segment?.setOnPositionChangedListener {

            val webView = dialog.findViewById<WebView>(R.id.webview_tutorial)
            val webSettings = webView?.settings
            webSettings?.javaScriptEnabled = true
            webView?.settings?.layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN
            webView?.settings?.loadWithOverviewMode = true
            webView?.settings?.useWideViewPort = true

            when (it) {

                0 -> {
//
//                    val myYouTubeVideoUrl = "https://www.youtube.com/embed/"+SharedData.getObject<ConfigurationMainResponse>(
//                        ConstantUtils.Configuration_Object
//                    )?.Vehical_info_video_id
//
//                    val dataUrl = "<html>" +
//                            "<body>" +
//                            "<iframe width=\"100%\" height=\"100%\" src=\""+myYouTubeVideoUrl+"\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>"+
//                            "</body>" +
//                            "</html>"
//                    webView?.loadData(dataUrl, "text/html", "utf-8")

                    if (documentsListItem?.tutorialVideo?.en != null) {
                        webView?.loadUrl(documentsListItem?.tutorialVideo?.en!!)
                    }

                }
                1 -> {
//                    val myYouTubeVideoUrl = "https://www.youtube.com/embed/"+SharedData.getObject<ConfigurationMainResponse>(
//                        ConstantUtils.Configuration_Object
//                    )?.Vehical_info_video_id_sp
//
//                    val dataUrl = "<html>" +
//                            "<body>" +
//                            "<iframe width=\"100%\" height=\"100%\" src=\""+myYouTubeVideoUrl+"\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>"+
//                            "</body>" +
//                            "</html>"
//                    webView?.loadData(dataUrl, "text/html", "utf-8")

                    if (documentsListItem?.tutorialVideo?.sp != null) {
                        webView?.loadUrl(documentsListItem?.tutorialVideo?.sp!!)
                    }
                }
                else -> {}
            }
        }
        dialog.setCancelable(true)

    }

    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        spinnerPosition = position
        Log.e("position", position.toString())
        if (position == 1) {
            vehicleType = autoLoanTypes?.currentAutoLoanStatement1?.replace(" ","_")
        } else if (position == 2) {
            vehicleType = autoLoanTypes?.currentAutoLoanStatement2?.replace(" ","_")
        } else if (position == 3) {
            vehicleType = autoLoanTypes?.currentAutoLoanStatement3?.replace(" ","_")
        } else if (position == 4) {
            vehicleType = autoLoanTypes?.currentAutoLoanStatement4?.replace(" ","_")
        } else if (position == 5) {
            vehicleType = autoLoanTypes?.otherLoanStatement1?.replace(" ","_")
        } else if (position == 6) {
            vehicleType = autoLoanTypes?.otherLoanStatement2?.replace(" ","_")
        } else {

        }
        Log.e("vehicleType", vehicleType.toString())
    }

    override fun onNothingSelected(parent: AdapterView<*>?) {
    }
}