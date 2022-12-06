package com.bkassistant.scannerapp.documents.adddocument

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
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
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.PERMISSIONS
import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.tencent.paddleocrncnn.PaddleOCRNcnn
import com.tencent.paddleocrncnn.Result
import kotlinx.android.synthetic.main.fragment_questionnaire.*
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Rect
import org.opencv.imgproc.Imgproc
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException
import java.util.*


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class AddDLPhotoActivity : BaseActivity() {

    private var recognizer: com.google.mlkit.vision.text.TextRecognizer? = null
    lateinit var activityClickPhotoBinding: ActivityClickDlPhotoBinding
    var outputFileUri: Uri? = null

    var documentsListItem: DocumentListDatum? = null
    private val LOG_TAG = "Text API"
    val dialog: BottomSheetDialog? = null
    val ocr_required = documentsListItem?.ocrNeeded
    var input_image = Mat()

    var firstname : String? = ""
    var lastname : String? = ""
    var address : String? = ""
    var city : String? = ""
    var state : String? = ""
    var zip : String? = ""
    var license : String? = ""
    var dob : String? = ""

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
                startActivity(previewIntent)
            }
        }

        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

//      sample image
        Glide.with(this).load(documentsListItem?.sampleImg)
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
//        val myYouTubeVideoUrl = "https://www.youtube.com/embed/"+SharedData.getObject<ConfigurationMainResponse>(
//            ConstantUtils.Configuration_Object
//        )?.app_tutorial_video_id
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

//                    val myYouTubeVideoUrl = "https://www.youtube.com/embed/"+SharedData.getObject<ConfigurationMainResponse>(
//                        ConstantUtils.Configuration_Object
//                    )?.app_tutorial_video_id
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
//                    )?.app_tutorial_video_id_sp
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


    override fun onBackPressed() {
        finish()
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
                outputFileUri?.let {
                    val bitmap = it?.let { decodeBitmapUri(this, it) }
                    val bmOptions = BitmapFactory.Options()
                    val byteArrayOutputStream = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
                    Log.e("TAG", "INPUT IMAGE: $input_image")
                    Utils.bitmapToMat(bitmap, input_image)
                    if (input_image.channels() == 4)
                    {
                        Imgproc.cvtColor(input_image, input_image, Imgproc.COLOR_RGBA2BGR)
                    }
                    val field_results: Array<Result> = PaddleOCRNcnn().FieldDetection(input_image.nativeObj, 416, 416, 1)
                    for (r in field_results) {
                        var left = r.left
                        var top = r.top
                        var right = r.right
                        var bottom = r.bot
                        var field_image = Mat(input_image, Rect(left, top, right - left, bottom - top))
                        val conf = Bitmap.Config.ARGB_8888 // see other conf types
                        val field_bitmap = Bitmap.createBitmap(field_image.cols(), field_image.rows(), conf) // this creates a MUTABLE bitmap
                        Utils.matToBitmap(field_image, field_bitmap)
                        val objects: Array<PaddleOCRNcnn.Obj> = PaddleOCRNcnn().Detect(field_bitmap, false)
                        var result = ""
                        for (o in objects)
                        {
                            result += o.label + " "
                        }
                        if (r.label.equals("firstname"))
                            firstname = result.replace("FN", "").replace("LN", "").replace("EN", "")
                        else if (r.label.equals("lastname"))
                            lastname = result.replace("FN", "").replace("LN", "").replace("EN", "")
                        else if (r.label.equals("dateofbirth"))
                            dob = result.replace("DOB", "").replace("DOR", "")
                        else if (r.label.equals("address"))
                            address = result
                        else if (r.label.equals("city"))
                            city = result
                        else if (r.label.equals("state"))
                            state = result
                        else if (r.label.equals("zip"))
                            zip = result
                        else if (r.label.equals("license"))
                            license = result.replace("DL", "").replace("DU", "")
                    }
                    readTextAPI(documentsListItem?.type, firstname + " " + lastname + " " + address + " " +
                            city + " " + state + " " + zip + " " + dob + " " + license)
//                    if (ocr_required == true) {
//                        try {
//                            val bitmap: Bitmap? = it?.let { decodeBitmapUri(this, it) }
//                            //                        readTextFromImage(bitmap!!)
//
//                            val options = FirebaseVisionCloudDocumentRecognizerOptions.Builder()
//                                .setLanguageHints(Arrays.asList("en", "hi"))
//                                .build()
//                            val image = FirebaseVisionImage.fromBitmap(bitmap!!)
//
//                            val detector: FirebaseVisionDocumentTextRecognizer =
//                                FirebaseVision.getInstance()
//                                    .getCloudDocumentTextRecognizer(options)
//                            val result = detector.processImage(image)
//                                .addOnSuccessListener { firebaseVisionDocumentText ->
//                                    println("Result is ${firebaseVisionDocumentText.text}")
//
//                                    val resultText = firebaseVisionDocumentText.text
//                                    val sample = resultText
//                                    val chars = sample.toCharArray()
//                                    val sb = StringBuilder()
//                                    for (c in chars) {
//                                        if (Character.isDigit(c)) {
//                                            sb.append(c)
//                                        }
//                                    }
//                                    println("Number is ${sb}")
//                                    /*for (block in firebaseVisionDocumentText.blocks) {
//                                                        val blockText = block.text
//                                                        val blockConfidence = block.confidence
//                                                        val blockRecognizedLanguages = block.recognizedLanguages
//                                                        println("blocktext $blockText")
//                                                        for (paragraph in block.paragraphs) {
//                                                            val paragraphText: String = paragraph.getText()
//                                                            val paragraphConfidence: Float = paragraph.getConfidence()!!
//                                                            val paragraphRecognizedLanguages: List<RecognizedLanguage> =
//                                                                paragraph.getRecognizedLanguages()
//                                                            println("paragraphText $paragraphText")
//                                                            for (word in paragraph.getWords()) {
//                                                                val wordText = word.text
//                                                                val wordConfidence = word.confidence
//                                                                val wordRecognizedLanguages = word.recognizedLanguages
//                                                                println("wordText $wordText")
//                                                                for (symbol in word.symbols) {
//                                                                    val symbolText = symbol.text
//                                                                    val symbolConfidence = symbol.confidence
//                                                                    val symbolRecognizedLanguages =
//                                                                        symbol.recognizedLanguages
//                    //                                                println("symbolText $symbolText")
//                                                                }
//                                                            }
//                                                        }
//                                                    }*/
//                                    readTextAPI(documentsListItem?.type, sb.toString())
//                                    // Task completed successfully
//                                    // ...
//                                }
//                                .addOnFailureListener { e ->
//                                    // Task failed with an exception
//                                    // ...
//                                }
//
//                        } catch (e: Exception) {
//                            Toast.makeText(this, "Failed to load Image", Toast.LENGTH_SHORT)
//                                .show()
//                            Log.e(LOG_TAG, e.toString())
//                        }
//                    }

                    activityClickPhotoBinding.profileImage.setImageURI(outputFileUri)
                    imageAdded()
                }
            }
        }

    private fun permissionsSetup() {
        permissionsResultCallback.launch(PERMISSIONS)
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
    }

    private fun imageDeleted() {
        outputFileUri = null
        activityClickPhotoBinding.profileImage.visibility = View.GONE
        activityClickPhotoBinding.bottomDetails.visibility = View.GONE
        activityClickPhotoBinding.addImage.visibility = View.VISIBLE
        activityClickPhotoBinding.sampleDlImg.visibility = View.VISIBLE
    }

//    private fun viewadded() {
//        activityClickPhotoBinding.profileImage.visibility = View.GONE
//        activityClickPhotoBinding.bottomDetails.visibility = View.GONE
//        activityClickPhotoBinding.addImage.visibility = View.VISIBLE
//        activityClickPhotoBinding.sampleDlImg.visibility = View.VISIBLE
//    }

    private fun readTextFromImage(bitmap: Bitmap) {
        if (bitmap != null) {


            val image = InputImage.fromBitmap(bitmap, 0)
            val result = recognizer?.process(image)
                ?.addOnSuccessListener { visionText ->
                    val resultText = visionText.text
                    for (block in visionText.textBlocks) {
                        val blockText = block.text
                        val blockCornerPoints = block.cornerPoints
                        val blockFrame = block.boundingBox
                        for (line in block.lines) {
                            val lineText = line.text
                            val lineCornerPoints = line.cornerPoints
                            val lineFrame = line.boundingBox
                            for (element in line.elements) {
                                val elementText = element.text
                                val elementCornerPoints = element.cornerPoints
                                val elementFrame = element.boundingBox
                            }
                        }
                    }

//                    readTextAPI(resultText)
                    Log.e("resulttextmessage", "readTextFromImage: " + resultText)
                }?.addOnFailureListener { e ->
                    e.printStackTrace()
                }
        } else {

        }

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

/*

    override fun onInitializationSuccess(
        provider: YouTubePlayer.Provider,
        player: YouTubePlayer,
        wasRestored: Boolean,
    ) {

    }

    override fun onInitializationFailure(
        provider: YouTubePlayer.Provider,
        result: YouTubeInitializationResult,
    ) {
            showToast("Error in loading the video")

    }
*/

}