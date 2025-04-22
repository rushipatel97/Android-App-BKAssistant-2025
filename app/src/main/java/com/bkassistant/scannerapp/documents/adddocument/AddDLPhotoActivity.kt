package com.bkassistant.scannerapp.documents.adddocument

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.ImageView
import android.widget.MediaController
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import coil.load
import com.addisonelliott.segmentedbutton.SegmentedButtonGroup
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.barcode.BarcodePreviewActivity
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.crop.NewCropActivity
import com.bkassistant.scannerapp.databinding.ActivityClickDlPhotoBinding
import com.bkassistant.scannerapp.databinding.GuidenewdialogBinding
import com.bkassistant.scannerapp.databinding.OpenInformationBinding
import com.bkassistant.scannerapp.documents.WebviewActivity
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.OCRResponse
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.scanner.ViewerActivity
import com.bkassistant.scannerapp.utils.BkOcrLogics
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.isLicenseSSN
import com.bkassistant.scannerapp.utils.SharedData
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.livinglifetechway.quickpermissions_kotlin.runWithPermissions
import java.io.File
import java.io.FileNotFoundException


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class AddDLPhotoActivity : BaseActivity() {

    lateinit var activityClickPhotoBinding: ActivityClickDlPhotoBinding
    var outputFileUri: Uri? = null

    var documentsListItem: DocumentListDatum? = null
    val dialog: BottomSheetDialog? = null

    //var input_image = Mat()

    var firstname: String? = ""
    var lastname: String? = ""
    var address: String? = ""
    var city: String? = ""
    var state: String? = ""
    var zip: String? = ""
    var license: String? = ""
    var dob: String? = ""
    var configurationImage: String? = ""
    lateinit var ocrResponse: OCRResponse

    var photoFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityClickPhotoBinding = ActivityClickDlPhotoBinding.inflate(layoutInflater)
        setContentView(activityClickPhotoBinding.root)
        Log.i("sfasfasdfasf", "AddDLPhotoActivity")
        val intent = intent
        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            documentsListItem.let {
                activityClickPhotoBinding.titleName.text = documentsListItem!!.title
            }
            if (documentsListItem!!.type!!.contains("pre-filling bankruptcy",true)){
                activityClickPhotoBinding.instructionLayout.visibility = View.VISIBLE
            }
            activityClickPhotoBinding.btnSeeHow.visibility = View.VISIBLE
            val config = SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)
            if (!config?.scanner_guide_images.isNullOrEmpty()) {
                val matchingItem = config?.scanner_guide_images?.find { it.type == documentsListItem!!.type }
                if (matchingItem != null) {
                    // If a match is found, get the corresponding URL
                    configurationImage = matchingItem.image?.ifEmpty { "No available" }
                    println("Found matching type '${documentsListItem!!.type}'. URL: $configurationImage")
                } else {
                    println("No match found for type '${documentsListItem!!.type}'.")
                }
            }
        }

        activityClickPhotoBinding.documentPicker.visibility = View.VISIBLE
        activityClickPhotoBinding.documentPicker.setOnClickListener {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                runWithPermissions(
                    Manifest.permission.CAMERA, Manifest.permission.READ_MEDIA_IMAGES
                ) {
                    //showDialogForGallery()
                    openUploadDocWebView()
                }
            } else {
                runWithPermissions(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) {
                    //showDialogForGallery()
                    openUploadDocWebView()
                }
            }
        }

        activityClickPhotoBinding.scanImg.setOnClickListener {
            captureImage()
        }
        activityClickPhotoBinding.scanTextView.setOnClickListener {
            captureImage()
        }

        activityClickPhotoBinding.cancelDetails.setOnClickListener {
            captureImage()
        }

        activityClickPhotoBinding.back.setOnClickListener {
            finish()
        }

        activityClickPhotoBinding.submitDetails.setOnClickListener {
            if (validations()) {
                val previewIntent = Intent(this, BarcodePreviewActivity::class.java)
                previewIntent.putExtra("filepath", outputFileUri.toString())
                previewIntent.putExtra("documentsListItem", documentsListItem)
                previewIntent.putExtra("ocrResponse", ocrResponse)
                startActivityForResult(previewIntent, 121)
            }
        }
        photoFile = File(getExternalFilesDir("img"), "scan.jpg")

        if (intent.hasExtra("filePathFromShare")) {
            var filePathFromShare = intent.getStringExtra("filePathFromShare")

            if (filePathFromShare != null && filePathFromShare.isNotEmpty()) {
                Log.e("loadPdfFile", "filePathFromShare: " + filePathFromShare)
                handleScanResult(filePathFromShare)
                HomeActivity.filePathFromShare = ""
                return
            }
        }

        imageDeleted()
        Glide.with(this).load(R.drawable.driver_liscense_video)
            .into(activityClickPhotoBinding.sampleDlImg)

        activityClickPhotoBinding.videoView.setMediaController(MediaController(this))
        val video = Uri.parse("android.resource://" + packageName + "/" + R.raw.driverlicense)
        activityClickPhotoBinding.videoView.setVideoURI(video);
        activityClickPhotoBinding.videoView.visibility = View.VISIBLE
        activityClickPhotoBinding.viewforVideo.visibility = View.VISIBLE

        Handler(Looper.getMainLooper()).postDelayed(
            {
                activityClickPhotoBinding.videoView.start();
            }, 300
        )


        activityClickPhotoBinding.videoImg.visibility = View.GONE
        activityClickPhotoBinding.videoImg.setOnClickListener {

            if (isNetworkConnected(this)) {
                bottomsheetDilog()
            } else {
                showToast(resources.getString(R.string.internet_not_available))
            }
        }
        activityClickPhotoBinding.btnSeeHow.setOnClickListener{
            guideDialog()
        }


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

    private fun validations(): Boolean {
        if (outputFileUri == null) {
            showToast(resources.getString(R.string.upload_photo))
            return false
        }
        return true
    }

    private fun captureImage() {
        if (!checkPermission(this)) {
            permissionsSetup()
        } else {
            openActivityForResult()
        }
    }


    private val requiredPermissionsArray: ArrayList<String>
        private get() {
            val requiredPermissionList = ArrayList<String>()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requiredPermissionList.add(Manifest.permission.READ_MEDIA_VIDEO)
                requiredPermissionList.add(Manifest.permission.READ_MEDIA_IMAGES)
                requiredPermissionList.add(Manifest.permission.CAMERA)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                requiredPermissionList.add(Manifest.permission.CAMERA)
                requiredPermissionList.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else {
                requiredPermissionList.add(Manifest.permission.CAMERA)
                requiredPermissionList.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                requiredPermissionList.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
            //camera
            return requiredPermissionList
        }


    private fun openActivityForResult() {
        isLicenseSSN = true
        //startForResult.launch(Intent(this, AppScanActivity::class.java))
        val notGrantedPermissions = requiredPermissionsArray.filter {
            ContextCompat.checkSelfPermission(
                applicationContext,
                it
            ) != PackageManager.PERMISSION_GRANTED
        }
        if (notGrantedPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, notGrantedPermissions.toTypedArray(), 11)
        } else {
            freeCropResult.launch(
                NewCropActivity.getJumpIntent(
                    this@AddDLPhotoActivity,
                    false,
                    photoFile,
                    true
                )
            )
        }
    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }


    private val freeCropResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intent = result.data
                val extras = intent?.extras
                val savedUri = Uri.fromFile(File(extras?.getString("filepath")))
                if (ConstantUtils.isLicenseSSN) {
                    Log.e("checkViewActiity", "AddDl If: ")
                    handleScanResult(savedUri.toString())
                } else {
                    Log.e("checkViewActiity", "AddDl: ")
                    val viewIntent = Intent(this@AddDLPhotoActivity, ViewerActivity::class.java)
                    viewIntent.putExtra("fileUri", savedUri.toString())
                    viewResult.launch(viewIntent)
                }

            } else if (result.resultCode == Activity.RESULT_CANCELED) {

            } else {
                Toast.makeText(this, "Failed to load Image", Toast.LENGTH_SHORT).show()
            }
        }

    private val viewResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val path = result.data?.getStringExtra("filepath")
                if (path.isNullOrBlank().not()) {
                    handleScanResult(path!!)
                    return@registerForActivityResult
                }
            } else if ((result.resultCode == Activity.RESULT_CANCELED) ||
                (result.resultCode == Activity.RESULT_FIRST_USER)
            ) {

            } else {
                Toast.makeText(this, "Failed to load Image", Toast.LENGTH_SHORT).show()
            }
        }


    private fun handleScanResult(filePath: String) {
        isLicenseSSN = false
        //outputFileUri = Uri.fromFile(File(extras?.getString("filepath")))
        //outputFileUri = Uri.parse(filePath)

        if (HomeActivity.filePathFromShare.isNotEmpty()) {
            outputFileUri = File(filePath).toUri()
        } else {
            outputFileUri = Uri.parse(filePath)
        }

        var type = ""
        if (documentsListItem!!.type!!.contains(ConstantUtils.Drivers_License) || documentsListItem!!.type!!.contains(
                ConstantUtils.Co_Debtor_Drivers_License
            )
        ) {
            type = "driverLicense"
        }

        if (filePath.contains(".pdf")) {

            if (outputFileUri!!.path.equals("http")) {
                activityClickPhotoBinding.pdfView.fromUri(outputFileUri).load()
            } else {
                val file = File(filePath)
                if (file.exists()) {
                    activityClickPhotoBinding.pdfView.fromFile(file).load()
                    Log.e("loadPdfFile", "setPdfRelatedData: ")
                    setData(OCRResponse())
                }

            }

        } else {
            if (type.equals("driverLicense")) {
                ocrResponse = OCRResponse()
                activityClickPhotoBinding.submitDetails.performClick()
            } else {
                activityClickPhotoBinding.profileImage.setImageURI(null)
                activityClickPhotoBinding.profileImage.setImageURI(outputFileUri)
                BkOcrLogics().mlkitReader(outputFileUri!!, this@AddDLPhotoActivity, type)
            }


            /* activityClickPhotoBinding.profileImage.setImageURI(null)
             activityClickPhotoBinding.profileImage.setImageURI(outputFileUri)*/


            // BkOcrLogics().mlkitReader(outputFileUri!!, this@AddDLPhotoActivity, type)
        }

    }


//    val startForResult =
//        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
//            if (result.resultCode == Activity.RESULT_OK) {
//                isLicenseSSN = false
//
//                val intent = result.data
//                val extras = intent?.extras
//                //outputFileUri = Uri.fromFile(File(extras?.getString("filepath")))
//                outputFileUri = Uri.parse(extras?.getString("filepath"))
//
//                var type = ""
//                if (documentsListItem!!.type!!.contains(ConstantUtils.Drivers_License) || documentsListItem!!.type!!.contains(ConstantUtils.Co_Debtor_Drivers_License)) {
//                    type = "driverLicense"
//                }
//                activityClickPhotoBinding.profileImage.setImageURI(null)
//
//                activityClickPhotoBinding.profileImage.setImageURI(outputFileUri)
//
//                BkOcrLogics().mlkitReader(outputFileUri!!, this@AddDLPhotoActivity, type)
//            }
//        }

    private fun permissionsSetup() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsResultCallback.launch(ConstantUtils.PERMISSIONS_TIRAMISU)
        } else {
            permissionsResultCallback.launch(ConstantUtils.PERMISSIONS)
        }
    }

    private val permissionsResultCallback =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            val granted = it.entries.all {
                it.value == true
            }
            if (granted) {
                openActivityForResult()
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ActivityCompat.shouldShowRequestPermissionRationale(
                            this,
                            Manifest.permission.CAMERA
                        ) || ActivityCompat.shouldShowRequestPermissionRationale(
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
                        ) || ActivityCompat.shouldShowRequestPermissionRationale(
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
        }

    private fun explainPermission(string: String) {
        MaterialAlertDialogBuilder(this).setTitle(resources.getString(R.string.missing_permission))
            .setMessage(string).setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }.setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri = Uri.fromParts("package", this.packageName, null)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.data = uri
                startActivity(intent)
            }.show()
    }

    private fun showDialogCamera(string: String) {
        MaterialAlertDialogBuilder(this).setTitle(resources.getString(R.string.missing_permission))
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

    private fun imageAdded() {
        if (outputFileUri!!.path?.contains(".pdf") == true) {
            activityClickPhotoBinding.profileImage.visibility = View.GONE
            activityClickPhotoBinding.pdfView.visibility = View.VISIBLE
        } else {
            activityClickPhotoBinding.profileImage.visibility = View.VISIBLE
            activityClickPhotoBinding.pdfView.visibility = View.GONE
        }

        //activityClickPhotoBinding.profileImage.visibility = View.VISIBLE
        activityClickPhotoBinding.bottomDetails.visibility = View.VISIBLE
        activityClickPhotoBinding.addImage.visibility = View.GONE
        activityClickPhotoBinding.sampleDlImg.visibility = View.GONE
        activityClickPhotoBinding.videoView.stopPlayback()
        activityClickPhotoBinding.sampleDlImg2.visibility = View.GONE
        activityClickPhotoBinding.viewforVideo.visibility = View.INVISIBLE
        activityClickPhotoBinding.scanImg.visibility = View.GONE
        activityClickPhotoBinding.scanTextView.visibility = View.GONE
    }

    private fun imageDeleted() {
        outputFileUri = null
        activityClickPhotoBinding.profileImage.visibility = View.GONE
        activityClickPhotoBinding.bottomDetails.visibility = View.GONE
        activityClickPhotoBinding.addImage.visibility = View.VISIBLE
        //activityClickPhotoBinding.sampleDlImg.visibility = View.VISIBLE
        activityClickPhotoBinding.sampleDlImg2.visibility = View.VISIBLE
        activityClickPhotoBinding.scanImg.visibility = View.VISIBLE
        activityClickPhotoBinding.scanTextView.visibility = View.VISIBLE
    }

    @Throws(FileNotFoundException::class)
    private fun decodeBitmapUri(ctx: Context, uri: Uri): Bitmap {
        val targetW = 600
        val targetH = 600
        val bmOptions = BitmapFactory.Options()
        bmOptions.inJustDecodeBounds = true
        BitmapFactory.decodeStream(ctx.contentResolver.openInputStream(uri), null, bmOptions)
        val photoW = bmOptions.outWidth
        val photoH = bmOptions.outHeight
        val scaleFactor = Math.min(photoW / targetW, photoH / targetH)
        bmOptions.inJustDecodeBounds = false
        bmOptions.inSampleSize = scaleFactor
        return BitmapFactory.decodeStream(
            ctx.contentResolver.openInputStream(uri),
            null,
            bmOptions
        )!!
    }

    fun setData(ocrResponses: OCRResponse) {
        ocrResponse = ocrResponses

        // comment OCR
        /*readTextAPI(
            documentsListItem?.type,
            firstname + " " + lastname + " " + address + " " + city + " " + state + " " + zip + " " + ocrResponse.dob + " " + license
        )*/
        activityClickPhotoBinding.profileImage.setImageURI(outputFileUri)
        Log.e("loadPdfFile", "setData:AddDlPhoto ")
        imageAdded()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 121 && resultCode == RESULT_OK) {
            captureImage()
        }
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
            // Set up your image loader without using placeholder or error images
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

    private fun openUploadDocWebView() {
        if (SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link == null || SharedData.getObject<ConfigurationMainResponse>(
                ConstantUtils.Configuration_Object
            )?.manual_doc_upload_link == ""
        ) {
            showToast("Please log-in to the application again to use this feature.")
            return
        }
        val loadURL =
            "${SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link}?document_type=${documentsListItem?.type}"
        println("URL==>$loadURL")
        val intent = Intent(this, WebviewActivity::class.java)
        intent.putExtra("title", "Document Upload")
        intent.putExtra("url", loadURL)
        startActivity(intent)/*val intent = Intent(this, WebviewActivity::class.java)
        intent.putExtra("title", "Document Upload")
        intent.putExtra(
            "url",
            SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link
        )
        startActivity(intent)*/
    }

}