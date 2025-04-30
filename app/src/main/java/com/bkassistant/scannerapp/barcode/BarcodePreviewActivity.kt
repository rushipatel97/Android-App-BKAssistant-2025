package com.bkassistant.scannerapp.barcode

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import com.addisonelliott.segmentedbutton.SegmentedButtonGroup
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityPreviewBarcodeBinding
import com.bkassistant.scannerapp.databinding.YoutubeDilogBinding
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.OCRResponse
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.updatedocument.UpdateDocumentResponse
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConversionUtil.PdfReady
import com.bkassistant.scannerapp.utils.ConversionUtil.convertImageToPdf
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPDATE_DOCUMENT
import com.bkassistant.scannerapp.utils.barcode.DriverLicense
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import kotlin.collections.ArrayList
import androidx.core.net.toUri


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class BarcodePreviewActivity : BaseActivity(), PdfReady {

    private lateinit var activityPreviewBarcodeBinding: ActivityPreviewBarcodeBinding
    private var outputFileUri: Uri? = null
    private var driverLicense: DriverLicense? = null
    var documentsListItem: DocumentListDatum? = null
    private var ocrResponse: OCRResponse? = null
    private var isDataAddViewShow = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityPreviewBarcodeBinding = ActivityPreviewBarcodeBinding.inflate(layoutInflater)
        setContentView(activityPreviewBarcodeBinding.root)

        imageDeleted()
        val intent = intent
        if (intent.hasExtra("filepath")) {
            outputFileUri = intent?.extras?.getString("filepath")?.toUri()
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            ocrResponse = intent.getSerializableExtra("ocrResponse") as OCRResponse
        }
        Log.e("checkBarcode", "onCreate: ")

        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            documentsListItem.let {
                activityPreviewBarcodeBinding.titleName.text = documentsListItem!!.title
            }
            Log.e("checkBarcode", "documentsListItem: " + documentsListItem!!.type)

            if (documentsListItem!!.type!!.contains(ConstantUtils.Drivers_License) ||
                documentsListItem!!.type!!.contains(ConstantUtils.Co_Debtor_Drivers_License) ||
                documentsListItem!!.type!!.contains(ConstantUtils.Social_Security_Card) ||
                documentsListItem!!.type!!.contains(ConstantUtils.Co_Debtor_Social_Security_Card) ||
                (documentsListItem!!.type!!.contains("Auto_Loan") ||
                        documentsListItem!!.type!!.contains(
                            ConstantUtils.Mortgage_Statement
                        ))
            ) {
                isDataAddViewShow = false
            }
        }

        activityPreviewBarcodeBinding.addImage.setOnClickListener {
            captureImage()
        }

        activityPreviewBarcodeBinding.cancelDetails.setOnClickListener {
            setResult(RESULT_OK)
            finish()
        }

        activityPreviewBarcodeBinding.back.setOnClickListener {
            finish()
        }

        activityPreviewBarcodeBinding.submitDetails.setOnClickListener {
            if (isNetworkConnected(this)) {
                uploadDetailsWS()
            } else {
                showToast(resources.getString(R.string.internet_not_available))
            }
        }

        activityPreviewBarcodeBinding.videoImg.setOnClickListener {
            bottomSheetDailog()
        }

        activityPreviewBarcodeBinding.addImage.performClick()
    }


    @SuppressLint("SetJavaScriptEnabled")
    fun bottomSheetDailog() {
        val binding = YoutubeDilogBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(binding.root)
        dialog.show()
        binding.imgCancel.setOnClickListener {
            dialog.cancel()
        }
        true.also {  binding.webviewTutorial.settings.javaScriptEnabled = it }
        binding.webviewTutorial.settings.layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN
        binding.webviewTutorial.settings.loadWithOverviewMode = true
        binding.webviewTutorial.settings.useWideViewPort = true
        val myYouTubeVideoUrl =
            "https://www.youtube.com/embed/" + SharedData.getObject<ConfigurationMainResponse>(
                ConstantUtils.Configuration_Object
            )?.Derivers_Iic_video_id

        val dataUrl = "<html>" +
                "<body>" +
                "<iframe width=\"100%\" height=\"100%\" src=\"" + myYouTubeVideoUrl + "\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>" +
                "</body>" +
                "</html>"
        binding.webviewTutorial.loadData(dataUrl, "text/html", "utf-8")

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

                    val myYouTubeVideoUrl =
                        "https://www.youtube.com/embed/" + SharedData.getObject<ConfigurationMainResponse>(
                            ConstantUtils.Configuration_Object
                        )?.Derivers_Iic_video_id

                    val dataUrl = "<html>" +
                            "<body>" +
                            "<iframe width=\"100%\" height=\"100%\" src=\"" + myYouTubeVideoUrl + "\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>" +
                            "</body>" +
                            "</html>"
                    webView?.loadData(dataUrl, "text/html", "utf-8")

                }

                1 -> {
                    val myYouTubeVideoUrl =
                        "https://www.youtube.com/embed/" + SharedData.getObject<ConfigurationMainResponse>(
                            ConstantUtils.Configuration_Object
                        )?.Derivers_Iic_video_id_sp

                    val dataUrl = "<html>" +
                            "<body>" +
                            "<iframe width=\"100%\" height=\"100%\" src=\"" + myYouTubeVideoUrl + "\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>" +
                            "</body>" +
                            "</html>"
                    webView?.loadData(dataUrl, "text/html", "utf-8")
                }

                else -> {}
            }
        }


        dialog.setCancelable(true)
    }

    private fun captureImage() {
        if (!checkPermission(this)) {
            permissionsSetup()
        } else {
            openActivityForResult()
        }
    }

    private fun openActivityForResult() {
        /*val intent = Intent(this, QRCodeScannerActivity::class.java)
        intent.putExtra("ANSI", true)
        startForResult.launch(intent)*/

        val license = DriverLicense("textData")
        imageAdded(license)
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
        val granted = it.entries.all {it1 ->
            it1.value
        }
        if (granted) {
            captureImage()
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
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, _ ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, _ ->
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
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, _ ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, _ ->
                // Respond to positive button press
                dialog.cancel()
                permissionsSetup()
            }
            .show()
    }

    @SuppressLint("SetTextI18n")
    private fun imageAdded(license: DriverLicense) {
        driverLicense = license

        activityPreviewBarcodeBinding.bottomDetails.visibility = View.VISIBLE
        activityPreviewBarcodeBinding.addImage.visibility = View.GONE

        outputFileUri?.let {
            activityPreviewBarcodeBinding.profileImage.setImageURI(outputFileUri)
            activityPreviewBarcodeBinding.profileImage.visibility = View.VISIBLE
        }

        val states =
            SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.states
        val statesList: ArrayList<String> = ArrayList()
        if (states != null) {
            for (st in states) {
                if (st.stateName != null) {
                    statesList.add(st.stateName!!)
                }
            }
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statesList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        activityPreviewBarcodeBinding.bottomDetails.visibility = View.VISIBLE
        activityPreviewBarcodeBinding.addImage.visibility = View.GONE
    }


    private fun imageDeleted() {
        activityPreviewBarcodeBinding.bottomDetails.visibility = View.GONE
        activityPreviewBarcodeBinding.addImage.visibility = View.VISIBLE
    }

    private fun uploadDetailsWS() {
        showLoading()
        val fileRealPath = outputFileUri?.let { getRealPathFromURI(it) } ?: ""
        convertImageToPdf(this, fileRealPath.toUri(), 1)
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

    override fun onReady(path: String?, which: Int, docName: String?) {
        AndroidNetworking.upload(UPDATE_DOCUMENT)
            .addMultipartFile("front_image", File(path!!))
            .addMultipartParameter("document_type", documentsListItem?.type ?: "")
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
                        Log.e("Textz", "onResponse: " + response.toString())
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }
}