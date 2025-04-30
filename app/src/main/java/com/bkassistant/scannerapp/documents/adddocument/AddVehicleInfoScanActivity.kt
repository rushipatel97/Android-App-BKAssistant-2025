package com.bkassistant.scannerapp.documents.adddocument

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputFilter
import android.text.InputFilter.AllCaps
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.net.toUri
import coil.load
import com.addisonelliott.segmentedbutton.SegmentedButtonGroup
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.ScannerApplication
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityVehicleInfoScanBinding
import com.bkassistant.scannerapp.databinding.OpenInformationBinding
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.documentslist.AutoLoanTypes
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.updatedocument.UpdateDocumentResponse
import com.bkassistant.scannerapp.model.updatedocument.UpdateSettingsDocumentResponse
import com.bkassistant.scannerapp.qrcode.QRCodeScannerActivity
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPDATE_DOCUMENT
import com.bkassistant.scannerapp.utils.UPDATE_SETTING
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AddVehicleInfoScanActivity : BaseActivity(), AdapterView.OnItemSelectedListener {

    lateinit var activityVehicleInfoScanBinding: ActivityVehicleInfoScanBinding
    var documentsListItem: DocumentListDatum? = null
    var autoLoanTypes: List<AutoLoanTypes>? = null
    var vinNumberText: String? = null
    var vehicleType: String? = null
    var spinnerPosition: Int? = null
    var isCalledByAPi: Boolean = false
    var propertyInt = 0
    var configurationImage: String? = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityVehicleInfoScanBinding = ActivityVehicleInfoScanBinding.inflate(layoutInflater)
        setContentView(activityVehicleInfoScanBinding.root)
        Log.i("sfasfasdfasf","AddVehicleInfoScanActivity")
        val intent = intent
        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            documentsListItem.let {
                activityVehicleInfoScanBinding.titleName.text = documentsListItem!!.title
            }
            if (documentsListItem!!.type!!.contains("pre-filling bankruptcy",true)){
                activityVehicleInfoScanBinding.instructionLayout.visibility = View.VISIBLE
            }
            val config = SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)
            if (!config?.scanner_guide_images.isNullOrEmpty()) {
                val matchingItem = config?.scanner_guide_images?.find { it.type == documentsListItem!!.type }
                if (matchingItem != null) {
                    // If a match is found, get the corresponding URL
                    activityVehicleInfoScanBinding.btnSeeHow.visibility = View.VISIBLE
                    configurationImage = matchingItem.image?.ifEmpty { "No available" }
                    println("Found matching type '${documentsListItem!!.type}'. URL: $configurationImage")
                } else {
                    println("No match found for type '${documentsListItem!!.type}'.")
                }
            }
        }
        if (intent.hasExtra("autoLoanType")) {
            /*autoLoanTypes =
                intent.getSerializableExtra("autoLoanType") as AutoLoanTypes?*/
            autoLoanTypes =
                intent.getSerializableExtra("autoLoanType") as List<AutoLoanTypes>?
        }

        activityVehicleInfoScanBinding.editVinNumber.setFilters(arrayOf<InputFilter>(AllCaps()))
        activityVehicleInfoScanBinding.editVinNumber.filters += InputFilter.LengthFilter(17)
        imageDeleted()

        activityVehicleInfoScanBinding.checkbox.setOnCheckedChangeListener { _, isChecked ->

            if (isCalledByAPi){
                isCalledByAPi = false
                return@setOnCheckedChangeListener
            }

            var message = ""
            if (isChecked) {
                propertyInt = 1
                message = "Are you sure you don't have any vehicles?";
            } else {
                propertyInt = 0
                message = "Are you sure you want to deselect \"I don't have any vehicles?\"";
            }

            AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("Confirm") { dialog, which ->
                    noVehichles()
                    if (propertyInt == 0){
                        showToast("You have successfully deselected \"I don't have any vehicles?\"")
                    }
                }.setNegativeButton("Cancel") { dialog, which ->
                    isCalledByAPi = true
                    activityVehicleInfoScanBinding.checkbox.isChecked = !activityVehicleInfoScanBinding.checkbox.isChecked
                }.show()
        }

        getVehicles()

        activityVehicleInfoScanBinding.documentPicker.setOnClickListener {
            if (activityVehicleInfoScanBinding.checkbox.isChecked){
                activityVehicleInfoScanBinding.checkbox.isChecked = false
                return@setOnClickListener
            }
        }

        /*activityVehicleInfoScanBinding.addImage.setOnClickListener {

            var array=resources.getStringArray(R.array.vin_spinner)
            array= array.filter { it !="Select Type" }.toTypedArray()
       val bottomsheet=  BottomSheetFragmentVehcileInnfromation(array){
           slecteSpinnerItem(it+1)
           captureImage()
       }
            bottomsheet.show(supportFragmentManager, bottomsheet.tag)
        }*/

        activityVehicleInfoScanBinding.ivAdd.setOnClickListener {
            if (activityVehicleInfoScanBinding.checkbox.isChecked){
                activityVehicleInfoScanBinding.checkbox.isChecked = false
                return@setOnClickListener
            }

            if (activityVehicleInfoScanBinding.spinnerSelectVinType.selectedItemPosition == 0) {
                Toast.makeText(
                    this@AddVehicleInfoScanActivity,
                    "Please select type",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                captureImage()
            }
        }

        activityVehicleInfoScanBinding.scanTextView.setOnClickListener {
            if (activityVehicleInfoScanBinding.checkbox.isChecked){
                activityVehicleInfoScanBinding.checkbox.isChecked = false
                return@setOnClickListener
            }

            if (activityVehicleInfoScanBinding.spinnerSelectVinType.selectedItemPosition == 0) {
                Toast.makeText(
                    this@AddVehicleInfoScanActivity,
                    "Please select type",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                captureImage()
            }
        }

        activityVehicleInfoScanBinding.cancelDetails.setOnClickListener {
            captureImage()
        }

        activityVehicleInfoScanBinding.back.setOnClickListener {
            val mainIntent = Intent(this, HomeActivity::class.java)
            startActivity(mainIntent)
            finishAffinity()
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

        activityVehicleInfoScanBinding.spinnerSelectVinType!!.onItemSelectedListener = this
        // Create an ArrayAdapter using a simple spinner layout and languages array
        val aa = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            getResources().getStringArray(R.array.vin_spinner)
        )
        // Set layout to use when the list of choices appear
        aa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        // Set Adapter to Spinner
        activityVehicleInfoScanBinding.spinnerSelectVinType!!.adapter = aa

        activityVehicleInfoScanBinding.btnSeeHow.setOnClickListener{
            guideDialog()
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val mainIntent = Intent(this, HomeActivity::class.java)
        startActivity(mainIntent)
        finishAffinity()
    }


    fun slecteSpinnerItem(post: Int) {
        activityVehicleInfoScanBinding.spinnerSelectVinType.setSelection(post)
        captureImage()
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

            if(vinNumberText!!.startsWith("I") || vinNumberText!!.startsWith("O") || vinNumberText!!.startsWith("Q")) {
                vinNumberText = vinNumberText!!.drop(1)
            }

            activityVehicleInfoScanBinding.profileImage.text = "VIN Number\n\n$vinNumberText"
            imageAdded()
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
            openQRActivityForResult()
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_MEDIA_IMAGES)) {
                    showDialogCamera(resources.getString(R.string.some_req_permissions))
                } else {
                    explainPermission(resources.getString(R.string.open_settings))
                }
            } else {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.READ_EXTERNAL_STORAGE) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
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

    private fun imageAdded() {
        activityVehicleInfoScanBinding.checkbox.visibility = View.GONE

        activityVehicleInfoScanBinding.profileImage.visibility = View.VISIBLE
        activityVehicleInfoScanBinding.bottomDetails.visibility = View.VISIBLE
        activityVehicleInfoScanBinding.bottomDetails2.visibility = View.GONE
        activityVehicleInfoScanBinding.addImage.visibility = View.GONE
        activityVehicleInfoScanBinding.ivAdd.visibility = View.GONE
        activityVehicleInfoScanBinding.scanTextView.visibility = View.GONE
        activityVehicleInfoScanBinding.scanDocLayout.visibility = View.GONE
    }

    private fun imageDeleted() {
        activityVehicleInfoScanBinding.profileImage.visibility = View.GONE
        activityVehicleInfoScanBinding.bottomDetails.visibility = View.GONE
        activityVehicleInfoScanBinding.bottomDetails2.visibility = View.VISIBLE
        activityVehicleInfoScanBinding.addImage.visibility = View.VISIBLE
        activityVehicleInfoScanBinding.ivAdd.visibility = View.VISIBLE
        activityVehicleInfoScanBinding.scanTextView.visibility = View.VISIBLE
        activityVehicleInfoScanBinding.scanDocLayout.visibility = View.VISIBLE
    }

    private fun uploadDetailsWS() {
        showLoading()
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

    private fun noVehichles(){
        val documentType = documentsListItem?.title
        val s = documentType?.replace(" ", "_")
        AndroidNetworking.post(UPDATE_SETTING)
            .addBodyParameter("document_type", s)
            .addBodyParameter("not_own", propertyInt.toString())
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
                        ScannerApplication.isLoaded = true

                        hideLoading()

                        if (propertyInt == 1) {
                            finish()
                        }
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun getVehicles(){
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
                        val s = response?.data.toString()
                        val notowned = s.replace("_", " ")
                        SharedData.saveString(ConstantUtils.NOOWNED, s)

                        if (documentsListItem?.title!! in notowned){
                            propertyInt = 1
                            isCalledByAPi = true
                            activityVehicleInfoScanBinding.checkbox.isChecked = true
                        }else{
                            propertyInt = 0
                        }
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
                    if (documentsListItem?.tutorialVideo?.en != null) {
                        webView?.loadUrl(documentsListItem?.tutorialVideo?.en!!)
                    }
                }
                1 -> {
                    if (documentsListItem?.tutorialVideo?.sp != null) {
                        webView?.loadUrl(documentsListItem?.tutorialVideo?.sp!!)
                    }
                }
            }
        }
        dialog.setCancelable(true)
    }

    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        spinnerPosition = position
        /*if (position == 1) {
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
        }*/

        if (position == 1) {
            vehicleType = autoLoanTypes?.get(0)?.key?.replace(" ", "_")
        } else if (position == 2) {
            vehicleType = autoLoanTypes?.get(1)?.key?.replace(" ", "_")
        } else if (position == 3) {
            vehicleType = autoLoanTypes?.get(2)?.key?.replace(" ", "_")
        } else if (position == 4) {
            vehicleType = autoLoanTypes?.get(3)?.key?.replace(" ", "_")
        } else if (position == 5) {
            vehicleType = autoLoanTypes?.get(4)?.key?.replace(" ", "_")
        } else if (position == 6) {
            vehicleType = autoLoanTypes?.get(5)?.key?.replace(" ", "_")
        }
    }

    override fun onNothingSelected(parent: AdapterView<*>?) {
    }

    private fun guideDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        // Use ViewBinding to inflate layout
        val binding = OpenInformationBinding.inflate(LayoutInflater.from(this))
        dialog.setContentView(binding.root)
        dialog.setCancelable(false) // Prevent dismissing by clicking outside
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        binding.imgCertification.load(configurationImage) {
            listener(
                onStart = {
                    // Show progress bar when loading starts
                    binding.progressLayout.visibility = View.VISIBLE
                },
                onSuccess = { _, _ ->
                    // Hide progress bar when image is successfully loaded
                    binding. progressLayout.visibility = View.GONE
                },
                onError = { _, _ ->
                    // Hide progress bar if loading fails
                    binding.progressLayout.visibility = View.GONE
                })
        }

        // Handle the button click inside the dialog
        binding.imgCancel.setOnClickListener {
            dialog.dismiss() // Close the dialog
        }
        // Show the dialog
        dialog.show()
    }
}