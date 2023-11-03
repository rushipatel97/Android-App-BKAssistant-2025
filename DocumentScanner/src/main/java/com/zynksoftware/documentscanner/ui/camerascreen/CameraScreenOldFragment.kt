///**
//Copyright 2020 ZynkSoftware SRL
//
//Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
//associated documentation files (the "Software"), to deal in the Software without restriction,
//including without limitation the rights to use, copy, modify, merge, publish, distribute,
//sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
//furnished to do so, subject to the following conditions:
//
//The above copyright notice and this permission notice shall be included in all copies or
//substantial portions of the Software.
//
//THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
//INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
//NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
//DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
//OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
// */
//
//package com.zynksoftware.documentscanner.ui.camerascreen
//
//import android.Manifest
//import android.app.Activity
//import android.content.Context
//import android.content.Intent
//import android.graphics.Bitmap
//import android.graphics.BitmapFactory
//import android.graphics.Canvas
//import android.graphics.PointF
//import android.graphics.Rect
//import android.graphics.drawable.BitmapDrawable
//import android.net.Uri
//import android.os.Bundle
//import android.os.Handler
//import android.os.Looper
//import android.util.DisplayMetrics
//import android.util.Log
//import android.view.Gravity
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.FrameLayout
//import com.google.mlkit.vision.common.InputImage
//import com.google.mlkit.vision.text.TextRecognition
//import com.google.mlkit.vision.text.latin.TextRecognizerOptions
//import com.tbruyelle.rxpermissions3.RxPermissions
//import com.zynksoftware.documentscanner.ImageUtils
//import com.zynksoftware.documentscanner.R
//import com.zynksoftware.documentscanner.common.extensions.hide
//import com.zynksoftware.documentscanner.common.extensions.scaledBitmap
//import com.zynksoftware.documentscanner.common.extensions.show
//import com.zynksoftware.documentscanner.common.utils.FileUriUtils
//import com.zynksoftware.documentscanner.common.utils.OpenCvNativeBridge
//import com.zynksoftware.documentscanner.model.DocumentScannerErrorModel
//import com.zynksoftware.documentscanner.model.ScannerResults
//import com.zynksoftware.documentscanner.ui.base.BaseFragment
//import com.zynksoftware.documentscanner.ui.components.scansurface.ScanSurfaceListener
//import com.zynksoftware.documentscanner.ui.scan.InternalScanActivity
//import com.zynksoftware.documentscanner.ui.scan.InternalScanActivity.Companion.isButtonClicked
//import com.zynksoftware.documentscanner.ui.scan.InternalScanActivity.Companion.isLicenseSSN
//import id.zelory.compressor.Compressor
//import id.zelory.compressor.constraint.format
//import id.zelory.compressor.constraint.quality
//import id.zelory.compressor.constraint.size
//import id.zelory.compressor.determineImageRotation
//import id.zelory.compressor.extension
//import id.zelory.compressor.saveBitmap
//import kotlinx.android.synthetic.main.fragment_camera_screen.autoButton
//import kotlinx.android.synthetic.main.fragment_camera_screen.cameraCaptureButton
//import kotlinx.android.synthetic.main.fragment_camera_screen.cancelButton
//import kotlinx.android.synthetic.main.fragment_camera_screen.flashButton
//import kotlinx.android.synthetic.main.fragment_camera_screen.galleryButton
//import kotlinx.android.synthetic.main.fragment_camera_screen.holderImageCrop
//import kotlinx.android.synthetic.main.fragment_camera_screen.holderImageView
//import kotlinx.android.synthetic.main.fragment_camera_screen.imagePreview
//import kotlinx.android.synthetic.main.fragment_camera_screen.polygonView
//import kotlinx.android.synthetic.main.fragment_camera_screen.scanSurfaceView
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.GlobalScope
//import kotlinx.coroutines.launch
//import java.io.File
//import java.io.FileNotFoundException
//import kotlinx.android.synthetic.main.fragment_camera_screen_ssn.autoButton as autoButtonSSN
//import kotlinx.android.synthetic.main.fragment_camera_screen_ssn.cameraCaptureButton as cameraCaptureButtonSSN
//import kotlinx.android.synthetic.main.fragment_camera_screen_ssn.cancelButton as cancelButtonSSN
//import kotlinx.android.synthetic.main.fragment_camera_screen_ssn.flashButton as flashButtonSSN
//import kotlinx.android.synthetic.main.fragment_camera_screen_ssn.galleryButton as galleryButtonSSN
//import kotlinx.android.synthetic.main.fragment_camera_screen_ssn.scanSurfaceView as scanSurfaceViewSSN
//
//
//internal class CameraScreenOldFragment : BaseFragment(), ScanSurfaceListener {
//
//    private var selectedImage: Bitmap? = null
//    private val nativeClass = OpenCvNativeBridge()
//
//    companion object {
//        private const val GALLERY_REQUEST_CODE = 878
//        private val TAG = CameraScreenOldFragment::class.simpleName
//
//        fun newInstance(): CameraScreenOldFragment {
//            return CameraScreenOldFragment()
//        }
//    }
//
//    override fun onCreateView(
//        inflater: LayoutInflater,
//        container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View? {
//        return if (isLicenseSSN) {
//            inflater.inflate(R.layout.fragment_camera_screen_ssn, container, false)
//        } else {
//            inflater.inflate(R.layout.fragment_camera_screen, container, false)
//        }
//    }
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        if (isLicenseSSN) {
//            scanSurfaceViewSSN.lifecycleOwner = this
//            scanSurfaceViewSSN.listener = this
//            scanSurfaceViewSSN.originalImageFile = getScanActivity().originalImageFile
//        } else {
//            scanSurfaceView.lifecycleOwner = this
//            scanSurfaceView.listener = this
//            scanSurfaceView.originalImageFile = getScanActivity().originalImageFile
//        }
//
//        /*val displayMetrics = DisplayMetrics()
//        requireActivity().windowManager.defaultDisplay.getMetrics(displayMetrics)
//        val height = displayMetrics.heightPixels
//
//        viewDown.layoutParams = RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height / 10)
//        viewTop.layoutParams = RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height / 10)
//
//        val params2 = RelativeLayout.LayoutParams(
//            ViewGroup.LayoutParams.MATCH_PARENT, (height / 8.5).toInt()
//        )
//        params2.addRule(RelativeLayout.BELOW, R.id.topBar)
//        params2.topMargin = convertDpToPixel(60F, requireActivity()).toInt();
//        viewTop.layoutParams = params2
//
//        val params = RelativeLayout.LayoutParams(
//            ViewGroup.LayoutParams.MATCH_PARENT, height / 9
//        )
//        params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM)
//        params.bottomMargin = convertDpToPixel(100F, requireActivity()).toInt();
//
//        viewDown.layoutParams = params
//
//        viewDown.requestLayout()
//        viewTop.requestLayout()*/
//
//        checkForCameraPermissions()
//        initListeners()
//    }
//
//    override fun onDestroy() {
//        super.onDestroy()
//        if (getScanActivity().shouldCallOnClose) {
//            getScanActivity().onClose()
//        }
//    }
//
//    override fun onResume() {
//        super.onResume()
//        getScanActivity().reInitOriginalImageFile()
//        if (isLicenseSSN) {
//            scanSurfaceViewSSN.originalImageFile = getScanActivity().originalImageFile
//        } else {
//            scanSurfaceView.originalImageFile = getScanActivity().originalImageFile
//        }
//    }
//
//    private fun initListeners() {
//
//        if (isLicenseSSN) {
//            cameraCaptureButtonSSN.setOnClickListener {
//                takePhoto()
//            }
//            cancelButtonSSN.setOnClickListener {
//                finishActivity()
//            }
//            flashButtonSSN.setOnClickListener {
//                switchFlashState()
//            }
//            galleryButtonSSN.setOnClickListener {
//                checkForStoragePermissions()
//            }
//            autoButtonSSN.setOnClickListener {
//                toggleAutoManualButton()
//            }
//        } else {
//            cameraCaptureButton.setOnClickListener {
//                takePhoto()
//            }
//            cancelButton.setOnClickListener {
//                finishActivity()
//            }
//            flashButton.setOnClickListener {
//                switchFlashState()
//            }
//            galleryButton.setOnClickListener {
//                checkForStoragePermissions()
//            }
//            autoButton.setOnClickListener {
//                toggleAutoManualButton()
//            }
//        }
//    }
//
//    private fun toggleAutoManualButton() {
//        if (isLicenseSSN) {
//            scanSurfaceViewSSN.isAutoCaptureOn = !scanSurfaceViewSSN.isAutoCaptureOn
//            if (scanSurfaceViewSSN.isAutoCaptureOn) {
//                autoButtonSSN.text = getString(R.string.zdc_auto)
//            } else {
//                autoButtonSSN.text = getString(R.string.zdc_manual)
//            }
//        } else {
//            scanSurfaceView.isAutoCaptureOn = !scanSurfaceView.isAutoCaptureOn
//            if (scanSurfaceView.isAutoCaptureOn) {
//                autoButton.text = getString(R.string.zdc_auto)
//            } else {
//                autoButton.text = getString(R.string.zdc_manual)
//            }
//        }
//    }
//
//    private fun checkForCameraPermissions() {
//        RxPermissions(this)
//            .requestEach(Manifest.permission.CAMERA)
//            .subscribe { permission ->
//                when {
//                    permission.granted -> {
//                        startCamera()
//                    }
//
//                    permission.shouldShowRequestPermissionRationale -> {
//                        onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.CAMERA_PERMISSION_REFUSED_WITHOUT_NEVER_ASK_AGAIN))
//                    }
//
//                    else -> {
//                        onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.CAMERA_PERMISSION_REFUSED_GO_TO_SETTINGS))
//                    }
//                }
//            }
//    }
//
//    private fun checkForStoragePermissions() {
//        RxPermissions(this)
//            .requestEach(Manifest.permission.READ_EXTERNAL_STORAGE)
//            .subscribe { permission ->
//                when {
//                    permission.granted -> {
//                        selectImageFromGallery()
//                    }
//
//                    permission.shouldShowRequestPermissionRationale -> {
//                        onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.STORAGE_PERMISSION_REFUSED_WITHOUT_NEVER_ASK_AGAIN))
//                    }
//
//                    else -> {
//                        onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.STORAGE_PERMISSION_REFUSED_GO_TO_SETTINGS))
//                    }
//                }
//            }
//    }
//
//    private fun startCamera() {
//        if (isLicenseSSN) {
//            scanSurfaceViewSSN.start()
//        } else {
//            scanSurfaceView.start()
//        }
//    }
//
//    private fun takePhoto() {
//        isButtonClicked = true;
//        if (isLicenseSSN) {
//            scanSurfaceViewSSN.takePicture()
//        } else {
//            scanSurfaceView.takePicture()
//        }
//    }
//
//    private fun getScanActivity(): InternalScanActivity {
//        return (requireActivity() as InternalScanActivity)
//    }
//
//    private fun finishActivity() {
//        getScanActivity().finish()
//    }
//
//    private fun switchFlashState() {
//        if (isLicenseSSN) {
//            scanSurfaceViewSSN.switchFlashState()
//        } else {
//            scanSurfaceView.switchFlashState()
//        }
//    }
//
//    override fun showFlash() {
//        if (isLicenseSSN) {
//            flashButtonSSN?.show()
//        } else {
//            flashButton?.show()
//        }
//    }
//
//    override fun hideFlash() {
//        if (isLicenseSSN) {
//            flashButtonSSN?.hide()
//        } else {
//            flashButton?.hide()
//        }
//    }
//
//    private fun selectImageFromGallery() {
//        val photoPickerIntent = Intent(Intent.ACTION_OPEN_DOCUMENT)
//        photoPickerIntent.addCategory(Intent.CATEGORY_OPENABLE)
//        photoPickerIntent.type = "image/*"
//        startActivityForResult(photoPickerIntent, GALLERY_REQUEST_CODE)
//    }
//
//    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
//        super.onActivityResult(requestCode, resultCode, data)
//        if (resultCode == Activity.RESULT_OK && requestCode == GALLERY_REQUEST_CODE) {
//            try {
//                val imageUri = data?.data
//                if (imageUri != null) {
//                    val realPath = FileUriUtils.getRealPath(getScanActivity(), imageUri)
//                    if (realPath != null) {
//                        getScanActivity().reInitOriginalImageFile()
//                        getScanActivity().originalImageFile = File(realPath)
//                        startCroppingProcess()
//                    } else {
//                        Log.e(
//                            TAG,
//                            DocumentScannerErrorModel.ErrorMessage.TAKE_IMAGE_FROM_GALLERY_ERROR.error
//                        )
//                        onError(
//                            DocumentScannerErrorModel(
//                                DocumentScannerErrorModel.ErrorMessage.TAKE_IMAGE_FROM_GALLERY_ERROR,
//                                null
//                            )
//                        )
//                    }
//                } else {
//                    Log.e(
//                        TAG,
//                        DocumentScannerErrorModel.ErrorMessage.TAKE_IMAGE_FROM_GALLERY_ERROR.error
//                    )
//                    onError(
//                        DocumentScannerErrorModel(
//                            DocumentScannerErrorModel.ErrorMessage.TAKE_IMAGE_FROM_GALLERY_ERROR,
//                            null
//                        )
//                    )
//                }
//            } catch (e: FileNotFoundException) {
//                Log.e(TAG, "FileNotFoundException", e)
//                onError(
//                    DocumentScannerErrorModel(
//                        DocumentScannerErrorModel.ErrorMessage.TAKE_IMAGE_FROM_GALLERY_ERROR, e
//                    )
//                )
//            }
//        }
//    }
//
//    override fun scanSurfacePictureTaken() {
//        startCroppingProcess()
//        //getScanActivity().showImageCropFragment()
//
//        //startCroppingProcess2()
//    }
//
//    private fun startCroppingProcess2() {
//        val image = InputImage.fromFilePath(
//            getScanActivity(),
//            Uri.fromFile(getScanActivity().originalImageFile)
//        )
//        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
//        /*val result = */recognizer.process(image)
//            .addOnSuccessListener { visionText ->
//
//                val resultText = visionText.text
//
//                if (resultText == "") {
//                    Log.e("NEW", DocumentScannerErrorModel.ErrorMessage.INVALID_IMAGE.error)
//                    onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.INVALID_IMAGE))
//                    Handler(Looper.getMainLooper()).post {
//                        getScanActivity().closeCurrentFragment()
//                    }
//                } else {
//                    val sourceBitmap =
//                        BitmapFactory.decodeFile(getScanActivity().originalImageFile.absolutePath)
//                    if (sourceBitmap != null) {
//                        selectedImage = determineImageRotation(
//                            getScanActivity().originalImageFile,
//                            sourceBitmap
//                        )
//                    }
//                    holderImageView.post {
//                        initializeCropping()
//                    }
//
//                    initListeners()
//                }
//            }
//            .addOnFailureListener { e ->
//                Log.d("MLKITRESULT", e.message.toString())
//            }
//    }
//
//    private fun startCroppingProcess() {
//        if (isButtonClicked){
//            if (isLicenseSSN) {
//                selectedImage = ImageUtils.getInstant().getCompressedBitmap(getScanActivity().originalImageFile.absolutePath)
//
//                getScanActivity().imageQuality = 30
//                getScanActivity().imageSize = 1500000
//                val w = selectedImage?.width!!
//                val h = selectedImage?.height!!
//                val croppedBitmap = cropBitmap(selectedImage!!, 0, h / 4, w, h / 2)
//                getScanActivity().croppedImage = croppedBitmap
//            } else {
//                val sourceBitmap = BitmapFactory.decodeFile(getScanActivity().originalImageFile.absolutePath)
//                selectedImage = determineImageRotation(getScanActivity().originalImageFile, sourceBitmap)
//
//                getScanActivity().imageQuality = 100
//                getScanActivity().imageSize = 3000000
//                getScanActivity().croppedImage = selectedImage
//                //Log.d("TAGTAGTAGTAG", getScanActivity().imageQuality.toString())
//            }
//
//            GlobalScope.launch(Dispatchers.IO) {
//                var croppedImageFile: File? = null
//                getScanActivity().croppedImage?.let {
//                    croppedImageFile = File(
//                        getScanActivity().filesDir,
//                        "${InternalScanActivity.CROPPED_IMAGE_NAME}.${getScanActivity().imageType.extension()}"
//                    )
//                    saveBitmap(
//                        it,
//                        croppedImageFile!!,
//                        getScanActivity().imageType,
//                        getScanActivity().imageQuality
//                    )
//                }
//
//                var transformedImageFile: File? = null
//                getScanActivity().transformedImage?.let {
//                    transformedImageFile = File(
//                        getScanActivity().filesDir,
//                        "${InternalScanActivity.TRANSFORMED_IMAGE_NAME}.${getScanActivity().imageType.extension()}"
//                    )
//                    saveBitmap(
//                        it,
//                        transformedImageFile!!,
//                        getScanActivity().imageType,
//                        getScanActivity().imageQuality
//                    )
//                }
//
//                getScanActivity().originalImageFile =
//                    Compressor.compress(getScanActivity(), getScanActivity().originalImageFile) {
//                        quality(getScanActivity().imageQuality)
//                        if (getScanActivity().imageSize != InternalScanActivity.NOT_INITIALIZED) size(
//                            getScanActivity().imageSize
//                        )
//                        format(getScanActivity().imageType)
//                    }
//
//                croppedImageFile = croppedImageFile?.let {
//                    Compressor.compress(getScanActivity(), it) {
//                        quality(getScanActivity().imageQuality)
//                        if (getScanActivity().imageSize != InternalScanActivity.NOT_INITIALIZED) size(
//                            getScanActivity().imageSize
//                        )
//                        format(getScanActivity().imageType)
//                    }
//                }
//
//                transformedImageFile = transformedImageFile?.let {
//                    Compressor.compress(getScanActivity(), it) {
//                        quality(getScanActivity().imageQuality)
//                        if (getScanActivity().imageSize != InternalScanActivity.NOT_INITIALIZED) size(
//                            getScanActivity().imageSize
//                        )
//                        format(getScanActivity().imageType)
//                    }
//                }
//
//                val scannerResults = ScannerResults(
//                    getScanActivity().originalImageFile,
//                    croppedImageFile,
//                    transformedImageFile
//                )
//                getScanActivity().runOnUiThread {
//                    scanSurfaceHideProgress()
//                    getScanActivity().shouldCallOnClose = false
//                    //getScanActivity().supportFragmentManager.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
//                    getScanActivity().shouldCallOnClose = true
//                    getScanActivity().onSuccess(scannerResults)
//                    //Log.d("InternalScanAct", "ZDCcompress ends ${System.currentTimeMillis()}")
//                }
//            }
//            isButtonClicked =false;
//            return
//        }
//
//        val image = InputImage.fromFilePath(
//            getScanActivity(),
//            Uri.fromFile(getScanActivity().originalImageFile)
//        )
//        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
//
//        val result = recognizer.process(image)
//            .addOnSuccessListener { visionText ->
//
//                val resultText = visionText.text
//
//                Log.d("resultTextresultText", resultText + "")
//
//                if (resultText == "" || resultText.length < 10) {
//                    scanSurfaceHideProgress()
//                    Log.e("NEW", DocumentScannerErrorModel.ErrorMessage.NOT_DOCUMENT.error)
//                    onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.NOT_DOCUMENT))
//                    Handler(Looper.getMainLooper()).post {
//                        getScanActivity().showCameraScreen()
//                    }
//                } else {
//                    selectedImage = ImageUtils.getInstant().getCompressedBitmap(getScanActivity().originalImageFile.absolutePath)
//                    /*val sourceBitmap =
//                        BitmapFactory.decodeFile(getScanActivity().originalImageFile.absolutePath)
//                    if (sourceBitmap != null) {
//                        selectedImage = determineImageRotation(
//                            getScanActivity().originalImageFile,
//                            sourceBitmap
//                        )
//                    } else {
//                        Log.e(
//                            "ImageCropFragment.TAG",
//                            DocumentScannerErrorModel.ErrorMessage.INVALID_IMAGE.error
//                        )
//                        onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.INVALID_IMAGE))
//                        Handler(Looper.getMainLooper()).post {
//                            getScanActivity().showCameraScreen()
//                        }
//                    }*/
//
//                    holderImageView.post {
//                        initializeCropping()
//                    }
//                }
//            }
//            .addOnFailureListener { e ->
//                scanSurfaceHideProgress()
//                Log.d("MLKITRESULT", e.message.toString())
//            }
//    }
//
//    private fun initializeCropping() {
//        if (selectedImage != null && selectedImage!!.width > 0 && selectedImage!!.height > 0) {
//            val scaledBitmap: Bitmap =
//                selectedImage!!.scaledBitmap(holderImageCrop.width, holderImageCrop.height)
//            imagePreview.setImageBitmap(scaledBitmap)
//            val tempBitmap = (imagePreview.drawable as BitmapDrawable).bitmap
//            val pointFs = getEdgePoints(tempBitmap)
//            Log.d("ImageCropFragment.TAG", "ZDCgetEdgePoints ends ${System.currentTimeMillis()}")
//            polygonView.setPoints(pointFs)
//            polygonView.visibility = View.VISIBLE
//            val padding = resources.getDimension(R.dimen.zdc_polygon_dimens).toInt()
//            val layoutParams =
//                FrameLayout.LayoutParams(tempBitmap.width + padding, tempBitmap.height + padding)
//            layoutParams.gravity = Gravity.CENTER
//            polygonView.layoutParams = layoutParams
//
//            Handler(Looper.getMainLooper()).postDelayed({
//                getCroppedImage()
//            }, 500)
//         }
//    }
//
//    private fun getEdgePoints(tempBitmap: Bitmap): Map<Int, PointF> {
//        Log.d("ImageCropFragment.TAG", "ZDCgetEdgePoints Starts ${System.currentTimeMillis()}")
//        val pointFs: List<PointF> = nativeClass.getContourEdgePoints(tempBitmap)
//        return polygonView.getOrderedValidEdgePoints(tempBitmap, pointFs)
//    }
//
//    fun cropBitmap(
//        originalBitmap: Bitmap,
//        startX: Int,
//        startY: Int,
//        width: Int,
//        height: Int
//    ): Bitmap {
//        // Create a new Bitmap with the desired dimensions
//        val croppedBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
//
//        // Create a Canvas object with the cropped Bitmap
//        val canvas = Canvas(croppedBitmap)
//
//        // Define the source rectangle from the original Bitmap
//        val srcRect = Rect(startX, startY, startX + width, startY + height)
//
//        // Define the destination rectangle on the cropped Bitmap
//        val dstRect = Rect(0, 0, width, height)
//
//        // Draw the portion of the original Bitmap onto the cropped Bitmap
//        canvas.drawBitmap(originalBitmap, srcRect, dstRect, null)
//        return croppedBitmap
//    }
//
//
//     private fun getCroppedImage() {
//         if (selectedImage != null) {
//             try {
//                 Log.d(
//                     "ImageCropFragment.TAG",
//                     "ZDCgetCroppedImage starts ${System.currentTimeMillis()}"
//                 )
//                 val points: Map<Int, PointF> = polygonView.getPoints()
//                 val xRatio: Float = selectedImage!!.width.toFloat() / imagePreview.width
//                 val yRatio: Float = selectedImage!!.height.toFloat() / imagePreview.height
//                 val pointPadding =
//                     requireContext().resources.getDimension(R.dimen.zdc_point_padding).toInt()
//                 val x1: Float = (points.getValue(0).x + pointPadding) * xRatio
//                 val x2: Float = (points.getValue(1).x + pointPadding) * xRatio
//                 val x3: Float = (points.getValue(2).x + pointPadding) * xRatio
//                 val x4: Float = (points.getValue(3).x + pointPadding) * xRatio
//                 val y1: Float = (points.getValue(0).y + pointPadding) * yRatio
//                 val y2: Float = (points.getValue(1).y + pointPadding) * yRatio
//                 val y3: Float = (points.getValue(2).y + pointPadding) * yRatio
//                 val y4: Float = (points.getValue(3).y + pointPadding) * yRatio
//                 getScanActivity().croppedImage =
//                     nativeClass.getScannedBitmap(selectedImage!!, x1, y1, x2, y2, x3, y3, x4, y4)
//                 Log.d(
//                     "ImageCropFragment.TAG",
//                     "ZDCgetCroppedImage ends ${System.currentTimeMillis()}"
//                 )
//             } catch (e: java.lang.Exception) {
//                 Log.e(
//                     "ImageCropFragment.TAG",
//                     DocumentScannerErrorModel.ErrorMessage.CROPPING_FAILED.error,
//                     e
//                 )
//                 onError(
//                     DocumentScannerErrorModel(
//                         DocumentScannerErrorModel.ErrorMessage.CROPPING_FAILED,
//                         e
//                     )
//                 )
//             }
//         } else {
//             Log.e(
//                 "ImageCropFragment.TAG",
//                 DocumentScannerErrorModel.ErrorMessage.INVALID_IMAGE.error
//             )
//             onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.INVALID_IMAGE))
//         }
//
//         scanSurfaceHideProgress()
//
//         GlobalScope.launch(Dispatchers.IO) {
//             var croppedImageFile: File? = null
//             getScanActivity().croppedImage?.let {
//                 croppedImageFile = File(
//                     getScanActivity().filesDir,
//                     "${InternalScanActivity.CROPPED_IMAGE_NAME}.${getScanActivity().imageType.extension()}"
//                 )
//                 saveBitmap(
//                     it,
//                     croppedImageFile!!,
//                     getScanActivity().imageType,
//                     getScanActivity().imageQuality
//                 )
//             }
//
//             var transformedImageFile: File? = null
//             getScanActivity().transformedImage?.let {
//                 transformedImageFile = File(
//                     getScanActivity().filesDir,
//                     "${InternalScanActivity.TRANSFORMED_IMAGE_NAME}.${getScanActivity().imageType.extension()}"
//                 )
//                 saveBitmap(
//                     it,
//                     transformedImageFile!!,
//                     getScanActivity().imageType,
//                     getScanActivity().imageQuality
//                 )
//             }
//
//             getScanActivity().originalImageFile =
//                 Compressor.compress(getScanActivity(), getScanActivity().originalImageFile) {
//                     quality(getScanActivity().imageQuality)
//                     if (getScanActivity().imageSize != InternalScanActivity.NOT_INITIALIZED) size(
//                         getScanActivity().imageSize
//                     )
//                     format(getScanActivity().imageType)
//                 }
//
//             croppedImageFile = croppedImageFile?.let {
//                 Compressor.compress(getScanActivity(), it) {
//                     quality(getScanActivity().imageQuality)
//                     if (getScanActivity().imageSize != InternalScanActivity.NOT_INITIALIZED) size(
//                         getScanActivity().imageSize
//                     )
//                     format(getScanActivity().imageType)
//                 }
//             }
//
//             transformedImageFile = transformedImageFile?.let {
//                 Compressor.compress(getScanActivity(), it) {
//                     quality(getScanActivity().imageQuality)
//                     if (getScanActivity().imageSize != InternalScanActivity.NOT_INITIALIZED) size(
//                         getScanActivity().imageSize
//                     )
//                     format(getScanActivity().imageType)
//                 }
//             }
//
//             val scannerResults = ScannerResults(
//                 getScanActivity().originalImageFile,
//                 croppedImageFile,
//                 transformedImageFile
//             )
//             getScanActivity().runOnUiThread {
//                 getScanActivity().shouldCallOnClose = false
//                 getScanActivity().shouldCallOnClose = true
//                 getScanActivity().onSuccess(scannerResults)
//                 Log.d("InternalScanAct", "ZDCcompress ends ${System.currentTimeMillis()}")
//             }
//         }
//     }
//
//    override fun scanSurfaceShowProgress() {
//        showProgressBar()
//    }
//
//    override fun scanSurfaceHideProgress() {
//        hideProgressBar()
//    }
//
//    override fun onError(error: DocumentScannerErrorModel) {
//        if (isAdded) {
//            getScanActivity().onError(error)
//        }
//    }
//
//    override fun showFlashModeOn() {
//        if (isLicenseSSN) {
//            flashButtonSSN.setImageResource(R.drawable.zdc_flash_on)
//        } else {
//            flashButton.setImageResource(R.drawable.zdc_flash_on)
//        }
//    }
//
//    override fun showFlashModeOff() {
//        if (isLicenseSSN) {
//            flashButtonSSN.setImageResource(R.drawable.zdc_flash_off)
//        } else {
//            flashButton.setImageResource(R.drawable.zdc_flash_off)
//        }
//    }
//
//    fun convertDpToPixel(dp: Float, context: Context): Float {
//        return dp * (context.resources.displayMetrics.densityDpi.toFloat() / DisplayMetrics.DENSITY_DEFAULT)
//    }
//}