package com.bkassistant.scannerapp.barcode

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.view.isVisible
import com.addisonelliott.segmentedbutton.SegmentedButtonGroup
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityPreviewBarcodeBinding
import com.bkassistant.scannerapp.documents.WebviewActivity
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.OCRResponse
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.updatedocument.UpdateDocumentResponse
import com.bkassistant.scannerapp.qrcode.QRCodeScannerActivity
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConversionUtil.PdfReady
import com.bkassistant.scannerapp.utils.ConversionUtil.convertImageToPdf
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPDATE_DOCUMENT
import com.bkassistant.scannerapp.utils.barcode.DriverLicense
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class BarcodePreviewActivity : BaseActivity(), PdfReady {

    lateinit var activityPreviewBarcodeBinding: ActivityPreviewBarcodeBinding
    var textData: String = ""
    var outputFileUri: Uri? = null
    var driverLicense: DriverLicense? = null
    var documentsListItem: DocumentListDatum? = null
    var ocrResponse: OCRResponse? = null
    var isDataAddViewShow = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityPreviewBarcodeBinding = ActivityPreviewBarcodeBinding.inflate(layoutInflater)
        setContentView(activityPreviewBarcodeBinding.root)

        imageDeleted()
        val intent = intent
        if (intent.hasExtra("filepath")) {
            outputFileUri = Uri.parse(intent?.extras?.getString("filepath"))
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
            bottomsheetDilog()
        }

        activityPreviewBarcodeBinding.addImage.performClick()
    }


    fun bottomsheetDilog() {
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(R.layout.youtube_dilog)
        dialog.show()
        val webView = dialog.findViewById<WebView>(R.id.webview_tutorial)
        val webSettings = webView?.settings
        val img_cancel = dialog.findViewById<ImageView>(R.id.img_cancel)
        img_cancel?.setOnClickListener {
            dialog.cancel()
        }
        webSettings?.javaScriptEnabled = true
        webView?.settings?.layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN
        webView?.settings?.loadWithOverviewMode = true
        webView?.settings?.useWideViewPort = true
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


    override fun onBackPressed() {
        finish()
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

    val startForResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intent = result.data
                val extras = intent?.extras
                textData = extras?.getString("qrcodescanner_result", "") ?: ""

                textData.let {
                    try {
                        val license = DriverLicense(textData)
                        imageAdded(license)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        //Toast.makeText(this,e.localizedMessage, Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "null data", Toast.LENGTH_SHORT).show()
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

    @SuppressLint("SetTextI18n")
    private fun imageAdded(license: DriverLicense) {
        driverLicense = license
        if (isDataAddViewShow) {
            activityPreviewBarcodeBinding.dataAdded.visibility = View.VISIBLE
        } else {
            activityPreviewBarcodeBinding.dataAdded.visibility = View.GONE
        }

        activityPreviewBarcodeBinding.bottomDetails.visibility = View.VISIBLE
        activityPreviewBarcodeBinding.addImage.visibility = View.GONE
//        activityPreviewBarcodeBinding.profileImage.visibility = View.VISIBLE
//        activityPreviewBarcodeBinding.profileImage.setImageURI(outputFileUri)

        outputFileUri?.let {
            activityPreviewBarcodeBinding.profileImage.setImageURI(outputFileUri)
            activityPreviewBarcodeBinding.profileImage.visibility = View.VISIBLE
        }

        /* if(license.driverLicenseNumber.isEmpty() ||
                 license.address.isEmpty()|| license.city.isEmpty()||license.state.isEmpty()||license.zipCode.isEmpty()|| formatDate(license.licenseIssuedDate)!!.isEmpty() ||
                 formatDate(license.licenseExpirationDate)!!.isEmpty()) {
             Toast.makeText(this,"Please scan the QR code properly", Toast.LENGTH_SHORT).show()
         }  else {
             activityPreviewBarcodeBinding.driverName.text =
                 license.firstName + " " + license.middleName + " " + license.lastName
             activityPreviewBarcodeBinding.tvDateOfBirth.text = formatDate(license.getDOB(ocrResponse))
             activityPreviewBarcodeBinding.tvDateOfBirth.text = formatDate(license.getDOB(ocrResponse))
             //activityPreviewBarcodeBinding.tvHeight.text = license.height.toString()
             activityPreviewBarcodeBinding.tvLicenseNumber.text = license.driverLicenseNumber
             // activityPreviewBarcodeBinding.tvEyeColor.text = license.eyeColor
             activityPreviewBarcodeBinding.tvAddress.text = license.address
             activityPreviewBarcodeBinding.tvCity.text = license.city
             activityPreviewBarcodeBinding.tvState.text = license.state
             activityPreviewBarcodeBinding.tvZip.text = license.zipCode
             activityPreviewBarcodeBinding.tvDateOfIssue.text = formatDate(license.licenseIssuedDate)
             activityPreviewBarcodeBinding.tvExpiryDate.text =
                 formatDate(license.licenseExpirationDate)
         }*/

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
        activityPreviewBarcodeBinding.stateSpinner.adapter = adapter

        activityPreviewBarcodeBinding.stateSpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    val selectedItem = parent?.getItemAtPosition(position).toString()
                    activityPreviewBarcodeBinding.tvState.setText(selectedItem)
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    // Handle when nothing is selected
                }
            }

        activityPreviewBarcodeBinding.tvState.setOnClickListener {
            activityPreviewBarcodeBinding.stateSpinner.performClick()
        }

        activityPreviewBarcodeBinding.driverName.text =
            ocrResponse?.nameOnLicense + " " + ocrResponse?.lastName
        activityPreviewBarcodeBinding.firstNameTextView.setText(ocrResponse?.nameOnLicense)
        activityPreviewBarcodeBinding.lastNameTextView.setText(ocrResponse?.lastName)
        activityPreviewBarcodeBinding.middleNameTextView.setText("")
        activityPreviewBarcodeBinding.tvDateOfBirth.setText(formatDate(license.getDOB(ocrResponse)))
        activityPreviewBarcodeBinding.tvDateOfBirth.setText(formatDate(license.getDOB(ocrResponse)))
        //activityPreviewBarcodeBinding.tvHeight.text = license.height.toString()
        activityPreviewBarcodeBinding.tvLicenseNumber.setText(ocrResponse?.licenseNumber)
        // activityPreviewBarcodeBinding.tvEyeColor.text = license.eyeColor
        activityPreviewBarcodeBinding.tvAddress.setText(ocrResponse?.address)
        activityPreviewBarcodeBinding.tvCity.setText(ocrResponse?.city)
        activityPreviewBarcodeBinding.tvState.setText(ocrResponse?.state)
        activityPreviewBarcodeBinding.tvZip.setText(ocrResponse?.postalCode)
        activityPreviewBarcodeBinding.tvDateOfIssue.text = ocrResponse?.expireDate
        activityPreviewBarcodeBinding.tvExpiryDate.text = ocrResponse?.expireDate

        if (isDataAddViewShow) {
            activityPreviewBarcodeBinding.dataAdded.visibility = View.VISIBLE
        } else {
            activityPreviewBarcodeBinding.dataAdded.visibility = View.GONE
        }
        activityPreviewBarcodeBinding.bottomDetails.visibility = View.VISIBLE
        activityPreviewBarcodeBinding.addImage.visibility = View.GONE
    }

    fun formatDate(date: Calendar): String? {
        var result = ""
        val sdf = SimpleDateFormat("MM/dd/yyyy")
        result = sdf.format(date.time)
        return result
    }

    private fun imageDeleted() {
        if (isDataAddViewShow) {
            activityPreviewBarcodeBinding.dataAdded.visibility = View.VISIBLE
        } else {
            activityPreviewBarcodeBinding.dataAdded.visibility = View.GONE
        }
        activityPreviewBarcodeBinding.bottomDetails.visibility = View.GONE
        activityPreviewBarcodeBinding.addImage.visibility = View.VISIBLE
    }

    private fun uploadDetailsWS() {

        showLoading()
        val fileRealPath = outputFileUri?.let { getRealPathFromURI(it) } ?: ""

        convertImageToPdf(this, Uri.parse(fileRealPath), 1)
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
            .addMultipartFile("front_image", File(path))
            .addMultipartParameter("document_type", documentsListItem?.type ?: "")
            /*.addMultipartParameter("first_name", driverLicense?.firstName ?: "")
            .addMultipartParameter("middle_name", driverLicense?.middleName ?: "")
            .addMultipartParameter("last_name", driverLicense?.lastName ?: "")
            .addMultipartParameter("license_number", driverLicense?.driverLicenseNumber ?: "")
            .addMultipartParameter("date_of_birth", driverLicense?.let { formatDate(it.getDOB(ocrResponse)) })
            .addMultipartParameter(
                "license_expiry_date",
                driverLicense?.let { formatDate(it.licenseExpirationDate) })
            .addMultipartParameter("zip", driverLicense?.zipCode ?: "")
            .addMultipartParameter("city", driverLicense?.city ?: "")
            .addMultipartParameter("state", driverLicense?.state ?: "")
            .addMultipartParameter("address", driverLicense?.address ?: "")*/
            .addMultipartParameter(
                "first_name",
                activityPreviewBarcodeBinding.firstNameTextView.text.toString()
            )
            .addMultipartParameter(
                "middle_name",
                activityPreviewBarcodeBinding.middleNameTextView.text.toString()
            )
            .addMultipartParameter(
                "last_name",
                activityPreviewBarcodeBinding.lastNameTextView.text.toString()
            )
            .addMultipartParameter(
                "license_number",
                activityPreviewBarcodeBinding.tvLicenseNumber.text.toString()
            )
            .addMultipartParameter(
                "date_of_birth",
                activityPreviewBarcodeBinding.tvDateOfBirth.text.toString()
            )
            .addMultipartParameter(
                "license_expiry_date", ocrResponse?.expireDate
            )
            .addMultipartParameter("zip", activityPreviewBarcodeBinding.tvZip.text.toString())
            .addMultipartParameter("city", activityPreviewBarcodeBinding.tvCity.text.toString())
            .addMultipartParameter("state", activityPreviewBarcodeBinding.tvState.text.toString())
            .addMultipartParameter(
                "address",
                activityPreviewBarcodeBinding.tvAddress.text.toString()
            )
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