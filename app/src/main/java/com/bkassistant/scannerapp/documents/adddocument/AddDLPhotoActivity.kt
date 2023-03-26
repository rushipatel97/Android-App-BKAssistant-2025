package com.bkassistant.scannerapp.documents.adddocument

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.ImageView
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import com.addisonelliott.segmentedbutton.SegmentedButtonGroup
import com.bkassistant.scannerapp.AppScanActivity
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.barcode.BarcodePreviewActivity
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityClickDlPhotoBinding
import com.bkassistant.scannerapp.model.OCRResponse
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.utils.BkOcrLogics
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.PERMISSIONS
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.ByteArrayOutputStream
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
    lateinit var ocrResponse: OCRResponse

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityClickPhotoBinding = ActivityClickDlPhotoBinding.inflate(layoutInflater)
        setContentView(activityClickPhotoBinding.root)
        val intent = intent
        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            documentsListItem.let {
                activityClickPhotoBinding.titleName.text = documentsListItem!!.title

            }
        }

        imageDeleted()
        activityClickPhotoBinding.scanImg.setOnClickListener {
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
                startActivity(previewIntent)
            }
        }


//      sample image
        //Harshid
        /*Glide.with(this).load(documentsListItem?.sampleImg)
            .into(activityClickPhotoBinding.sampleDlImg)*/

        Glide.with(this).load(R.drawable.front_of_dl)
            .into(activityClickPhotoBinding.sampleDlImg)


        activityClickPhotoBinding.videoImg.setOnClickListener {

            if (isNetworkConnected(this)) {
                bottomsheetDilog()
            } else {
                showToast(resources.getString(R.string.internet_not_available))
            }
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

    fun openActivityForResult() {
        startForResult.launch(Intent(this, AppScanActivity::class.java))
    }

    val startForResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intent = result.data
                val extras = intent?.extras
                outputFileUri = Uri.parse(extras?.getString("filepath"))

                var type = ""
                if (documentsListItem!!.type!!.contains(ConstantUtils.Drivers_License) || documentsListItem!!.type!!.contains(
                        ConstantUtils.Co_Debtor_Drivers_License)
                ) {
                    type = "driverLicense"
                }
                BkOcrLogics().mlkitReader(outputFileUri!!, this@AddDLPhotoActivity, type)

                /*outputFileUri?.let {
                    val bitmap = it?.let { decodeBitmapUri(this, it) }
                    val bmOptions = BitmapFactory.Options()
                    val byteArrayOutputStream = ByteArrayOutputStream()
                    bitmap?.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
                    *//*Log.e("TAG", "INPUT IMAGE: $input_image")
                    Utils.bitmapToMat(bitmap, input_image)
                    if (input_image.channels() == 4) {
                        Imgproc.cvtColor(input_image, input_image, Imgproc.COLOR_RGBA2BGR)
                    }*//*
                    //Harshid

                    *//*val textRecognizer = TextRecognizer.Builder(
                        applicationContext
                    ).build()
                    val newBitmap = bitmap
                    newBitmap?.compress(
                        Bitmap.CompressFormat.JPEG,
                        50,
                        ByteArrayOutputStream()
                    )

                    //val textBlocks = textRecognizer.detect(Frame.Builder().setBitmap(newBitmap).build())
                    val textBlocks = textRecognizer.dete
                    for (i in 0 until textBlocks.size()) {
                        val textBlock = textBlocks[textBlocks.keyAt(i)]
                        if (textBlock.value.equals("firstname"))
                            firstname = textBlock.value.replace("FN", "").replace("LN", "")
                                .replace("EN", "")
                        else if (textBlock.value.equals("lastname"))
                            lastname = textBlock.value.replace("FN", "").replace("LN", "")
                                .replace("EN", "")
                        else if (textBlock.value.equals("dateofbirth"))
                            dob = textBlock.value.replace("DOB", "").replace("DOR", "")
                        else if (textBlock.value.equals("address"))
                            address = textBlock.value
                        else if (textBlock.value.equals("city"))
                            city = textBlock.value
                        else if (textBlock.value.equals("state"))
                            state = textBlock.value
                        else if (textBlock.value.equals("zip"))
                            zip = textBlock.value
                        else if (textBlock.value.equals("license"))
                            license = textBlock.value.replace("DL", "").replace("DU", "")
                    }*//*
                    // End of Harshid

                    readTextAPI(
                        documentsListItem?.type, firstname + " " + lastname + " " + address + " " +
                                city + " " + state + " " + zip + " " + dob + " " + license
                    )
                    activityClickPhotoBinding.profileImage.setImageURI(outputFileUri)
                    imageAdded()
                }*/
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
            openActivityForResult()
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
                ) || ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.READ_MEDIA_IMAGES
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
        activityClickPhotoBinding.profileImage.visibility = View.VISIBLE
        activityClickPhotoBinding.bottomDetails.visibility = View.VISIBLE
        activityClickPhotoBinding.addImage.visibility = View.GONE
        activityClickPhotoBinding.sampleDlImg.visibility = View.GONE
        activityClickPhotoBinding.scanImg.visibility = View.GONE
    }

    private fun imageDeleted() {
        outputFileUri = null
        activityClickPhotoBinding.profileImage.visibility = View.GONE
        activityClickPhotoBinding.bottomDetails.visibility = View.GONE
        activityClickPhotoBinding.addImage.visibility = View.VISIBLE
        activityClickPhotoBinding.sampleDlImg.visibility = View.VISIBLE
        activityClickPhotoBinding.scanImg.visibility = View.VISIBLE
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
            ctx.contentResolver
                .openInputStream(uri), null, bmOptions
        )!!
    }

    fun setData(ocrResponses: OCRResponse){
        ocrResponse = ocrResponses

        readTextAPI(
            documentsListItem?.type, firstname + " " + lastname + " " + address + " " +
                    city + " " + state + " " + zip + " " + dob + " " + license
        )
        activityClickPhotoBinding.profileImage.setImageURI(outputFileUri)
        imageAdded()
    }
}