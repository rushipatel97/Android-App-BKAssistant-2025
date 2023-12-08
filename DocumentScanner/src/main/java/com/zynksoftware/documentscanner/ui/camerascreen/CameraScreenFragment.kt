/**
Copyright 2020 ZynkSoftware SRL

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
associated documentation files (the "Software"), to deal in the Software without restriction,
including without limitation the rights to use, copy, modify, merge, publish, distribute,
sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or
substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package com.zynksoftware.documentscanner.ui.camerascreen

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.PointF
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.tbruyelle.rxpermissions3.RxPermissions
import com.zynksoftware.documentscanner.ImageUtils
import com.zynksoftware.documentscanner.R
import com.zynksoftware.documentscanner.common.extensions.hide
import com.zynksoftware.documentscanner.common.extensions.scaledBitmap
import com.zynksoftware.documentscanner.common.extensions.show
import com.zynksoftware.documentscanner.common.utils.FileUriUtils
import com.zynksoftware.documentscanner.common.utils.OpenCvNativeBridge
import com.zynksoftware.documentscanner.databinding.FragmentCameraScreenBinding
import com.zynksoftware.documentscanner.databinding.FragmentCameraScreenSsnBinding
import com.zynksoftware.documentscanner.model.DocumentScannerErrorModel
import com.zynksoftware.documentscanner.model.ScannerResults
import com.zynksoftware.documentscanner.ui.base.BaseFragment
import com.zynksoftware.documentscanner.ui.components.scansurface.ScanSurfaceListener
import com.zynksoftware.documentscanner.ui.scan.InternalScanActivity
import com.zynksoftware.documentscanner.ui.scan.InternalScanActivity.Companion.isButtonClicked
import com.zynksoftware.documentscanner.ui.scan.InternalScanActivity.Companion.isLicenseSSN
import id.zelory.compressor.extension
import id.zelory.compressor.saveBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileNotFoundException


internal class CameraScreenFragment : BaseFragment(), ScanSurfaceListener {

    private var selectedImage: Bitmap? = null
    private val nativeClass = OpenCvNativeBridge()


    companion object {
        private const val GALLERY_REQUEST_CODE = 878
        private val TAG = CameraScreenFragment::class.simpleName

        fun newInstance(): CameraScreenFragment {
            InternalScanActivity.isImageDetected = false
            return CameraScreenFragment()
        }
    }

    lateinit var bindSSN: FragmentCameraScreenSsnBinding
    lateinit var binding: FragmentCameraScreenBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        if (isLicenseSSN) {
            bindSSN = FragmentCameraScreenSsnBinding.inflate(inflater)
            return bindSSN.root
        } else {
            binding = FragmentCameraScreenBinding.inflate(inflater)
            return binding.root
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (isLicenseSSN) {
            bindSSN.scanSurfaceView.lifecycleOwner = this
            bindSSN.scanSurfaceView.listener = this
            bindSSN.scanSurfaceView.originalImageFile = getScanActivity().originalImageFile
        } else {
            binding.scanSurfaceView.lifecycleOwner = this
            binding.scanSurfaceView.listener = this
            binding.scanSurfaceView.originalImageFile = getScanActivity().originalImageFile
        }

        checkForCameraPermissions()
        initListeners()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (getScanActivity().shouldCallOnClose) {
            getScanActivity().onClose()
        }
        if (isLicenseSSN) {
            bindSSN.scanSurfaceView.stop()
        } else {
            binding.scanSurfaceView.stop()
        }
    }

    override fun onResume() {
        super.onResume()
        getScanActivity().reInitOriginalImageFile()
        if (isLicenseSSN) {
            bindSSN.scanSurfaceView.originalImageFile = getScanActivity().originalImageFile
        } else {
            binding.scanSurfaceView.originalImageFile = getScanActivity().originalImageFile
        }
    }

    private fun initListeners() {

        if (isLicenseSSN) {
            bindSSN.cameraCaptureButton.setOnClickListener {
                takePhoto()
            }
            bindSSN.cancelButton.setOnClickListener {
                finishActivity()
            }
            bindSSN.flashButton.setOnClickListener {
                switchFlashState()
            }
            bindSSN.galleryButton.setOnClickListener {
                checkForStoragePermissions()
            }
            bindSSN.autoButton.setOnClickListener {
                toggleAutoManualButton()
            }
        } else {
            binding.cameraCaptureButton.setOnClickListener {
                takePhoto()
            }
            binding.cancelButton.setOnClickListener {
                finishActivity()
            }
            binding.flashButton.setOnClickListener {
                switchFlashState()
            }
            binding.galleryButton.setOnClickListener {
                checkForStoragePermissions()
            }
            binding.autoButton.setOnClickListener {
                toggleAutoManualButton()
            }
        }
    }

    private fun toggleAutoManualButton() {
        if (isLicenseSSN) {
            bindSSN.scanSurfaceView.isAutoCaptureOn = !bindSSN.scanSurfaceView.isAutoCaptureOn
            if (bindSSN.scanSurfaceView.isAutoCaptureOn) {
                bindSSN.autoButton.text = getString(R.string.zdc_auto)
            } else {
                bindSSN.autoButton.text = getString(R.string.zdc_manual)
            }
        } else {
            binding.scanSurfaceView.isAutoCaptureOn = !binding.scanSurfaceView.isAutoCaptureOn
            if (binding.scanSurfaceView.isAutoCaptureOn) {
                binding.autoButton.text = getString(R.string.zdc_auto)
            } else {
                binding.autoButton.text = getString(R.string.zdc_manual)
            }
        }
    }

    private fun checkForCameraPermissions() {
        RxPermissions(this)
            .requestEach(Manifest.permission.CAMERA)
            .subscribe { permission ->
                when {
                    permission.granted -> {
                        startCamera()
                    }

                    permission.shouldShowRequestPermissionRationale -> {
                        onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.CAMERA_PERMISSION_REFUSED_WITHOUT_NEVER_ASK_AGAIN))
                    }

                    else -> {
                        onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.CAMERA_PERMISSION_REFUSED_GO_TO_SETTINGS))
                    }
                }
            }
    }

    private fun checkForStoragePermissions() {
        RxPermissions(this)
            .requestEach(Manifest.permission.READ_EXTERNAL_STORAGE)
            .subscribe { permission ->
                when {
                    permission.granted -> {
                        selectImageFromGallery()
                    }

                    permission.shouldShowRequestPermissionRationale -> {
                        onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.STORAGE_PERMISSION_REFUSED_WITHOUT_NEVER_ASK_AGAIN))
                    }

                    else -> {
                        onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.STORAGE_PERMISSION_REFUSED_GO_TO_SETTINGS))
                    }
                }
            }
    }

    private fun startCamera() {
        if (isLicenseSSN) {
            bindSSN.scanSurfaceView.start()
        } else {
            binding.scanSurfaceView.start()
        }
    }

    private fun takePhoto() {
        isButtonClicked = true;
        if (isLicenseSSN) {
            bindSSN.scanSurfaceView.takePicture()
        } else {
            binding.scanSurfaceView.takePicture()
        }
    }

    private fun getScanActivity(): InternalScanActivity {
        return (requireActivity() as InternalScanActivity)
    }

    private fun finishActivity() {
        val intent = Intent()
        getScanActivity().setResult(Activity.RESULT_FIRST_USER, intent)
        getScanActivity().finish()
    }

    private fun switchFlashState() {
        if (isLicenseSSN) {
            bindSSN.scanSurfaceView.switchFlashState()
        } else {
            binding.scanSurfaceView.switchFlashState()
        }
    }

    override fun showFlash() {
        if (isLicenseSSN) {
            bindSSN.flashButton?.show()
        } else {
            binding.flashButton?.show()
        }
    }

    override fun hideFlash() {
        if (isLicenseSSN) {
            bindSSN.flashButton?.hide()
        } else {
            binding.flashButton?.hide()
        }
    }

    private fun selectImageFromGallery() {
        val photoPickerIntent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        photoPickerIntent.addCategory(Intent.CATEGORY_OPENABLE)
        photoPickerIntent.type = "image/*"
        startActivityForResult(photoPickerIntent, GALLERY_REQUEST_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == GALLERY_REQUEST_CODE) {
            try {
                val imageUri = data?.data
                if (imageUri != null) {
                    val realPath = FileUriUtils.getRealPath(getScanActivity(), imageUri)
                    if (realPath != null) {
                        getScanActivity().reInitOriginalImageFile()
                        getScanActivity().originalImageFile = File(realPath)
                        startCroppingProcess()
                    } else {
                        Log.e(
                            TAG,
                            DocumentScannerErrorModel.ErrorMessage.TAKE_IMAGE_FROM_GALLERY_ERROR.error
                        )
                        onError(
                            DocumentScannerErrorModel(
                                DocumentScannerErrorModel.ErrorMessage.TAKE_IMAGE_FROM_GALLERY_ERROR,
                                null
                            )
                        )
                    }
                } else {
                    Log.e(
                        TAG,
                        DocumentScannerErrorModel.ErrorMessage.TAKE_IMAGE_FROM_GALLERY_ERROR.error
                    )
                    onError(
                        DocumentScannerErrorModel(
                            DocumentScannerErrorModel.ErrorMessage.TAKE_IMAGE_FROM_GALLERY_ERROR,
                            null
                        )
                    )
                }
            } catch (e: FileNotFoundException) {
                Log.e(TAG, "FileNotFoundException", e)
                onError(
                    DocumentScannerErrorModel(
                        DocumentScannerErrorModel.ErrorMessage.TAKE_IMAGE_FROM_GALLERY_ERROR, e
                    )
                )
            }
        }
    }

    override fun scanSurfacePictureTaken(originalImageFile: File) {
        getScanActivity().originalImageFile = originalImageFile
        startCroppingProcess()
    }

    private fun startCroppingProcess() {
        if (isButtonClicked) {
            selectedImage = ImageUtils.getInstant()
                .getCompressedBitmap(getScanActivity().originalImageFile.absolutePath)

            getScanActivity().imageQuality = 100
            getScanActivity().imageSize = 5000000
            val imageWidth = selectedImage?.width!!
            val imageHeight = selectedImage?.height!!

            val displayMetrics = DisplayMetrics()
            activity?.windowManager?.defaultDisplay?.getMetrics(displayMetrics)

            val w = displayMetrics.widthPixels
            val h = displayMetrics.heightPixels

            if (isLicenseSSN) {
                val leftPosition = bindSSN.frameLayout.left
                val topPosition = bindSSN.frameLayout.top

                val croppedBitmap = cropCenter(selectedImage!!, 1.586F)
                /*val calculatedHeight = ((bindSSN.frameLayout.height) * imageHeight)/h
                val croppedBitmap = cropBitmap(selectedImage!!, (leftPosition * imageWidth)/w + dpToPx(
                    45F
                ), (topPosition * imageHeight)/h ,
                    (calculatedHeight * 1.586).toInt(), calculatedHeight)*/
                /*val croppedBitmap = cropBitmap(selectedImage!!, w/5, (h / 3).toInt() + dpToPx(10f).toInt(), w - (w/2.5).toInt(),
                    (h / 3) - dpToPx(25f).toInt())*/
                getScanActivity().croppedImage = croppedBitmap

                finalProcess()
                isButtonClicked = false;
                return
            } else {
                val croppedBitmap = cropCenter(selectedImage!!, 0.748F)
                /*val calculatedHeight = ((binding.frameLayout.height) * imageHeight) / h
                val croppedBitmap = cropBitmap(
                    selectedImage!!, dpToPx(25F), 0,
                    (calculatedHeight * 0.748).toInt(), calculatedHeight
                )*/
                /*val croppedBitmap = cropBitmap(selectedImage!!, w/10, (h / 14).toInt() + dpToPx(6f).toInt(), w - (w/8).toInt(),
                    h - (h / 14) - dpToPx(25f).toInt())*/
                getScanActivity().croppedImage = croppedBitmap

                finalProcess()
                isButtonClicked = false;
                return
            }

            /* else {
                    val sourceBitmap =
                        BitmapFactory.decodeFile(getScanActivity().originalImageFile.absolutePath)
                    selectedImage =
                        determineImageRotation(getScanActivity().originalImageFile, sourceBitmap)

                    getScanActivity().imageQuality = 100
                    getScanActivity().imageSize = 3000000
                    getScanActivity().croppedImage = selectedImage
                }

                finalProcess()
                isButtonClicked = false;
                return*/
        }

        getScanActivity().imageQuality = 100
        getScanActivity().imageSize = 5000000

        selectedImage = ImageUtils.getInstant()
            .getCompressedBitmap(getScanActivity().originalImageFile.absolutePath)

        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val image = InputImage.fromBitmap(selectedImage!!, 0)
        recognizer.process(image).addOnSuccessListener { visionText ->
            val resultText = visionText.text
            if (resultText == "" || resultText.length < 10) {
                scanSurfaceHideProgress()

                onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.NOT_DOCUMENT))
                Handler(Looper.getMainLooper()).post {
                    getScanActivity().showCameraScreen()
                }
            } else {
                binding.holderImageView.post {
                    initializeCropping()
                }
            }
        }.addOnFailureListener { e ->
            scanSurfaceHideProgress()
            Log.d("MLKITRESULT", e.message.toString())
        }
    }

    private fun initializeCropping() {
        if (selectedImage != null && selectedImage!!.width > 0 && selectedImage!!.height > 0) {

            val scaledBitmap: Bitmap = selectedImage!!.scaledBitmap(
                binding.holderImageCrop.width,
                binding.holderImageCrop.height
            )
            binding.imagePreview.setImageBitmap(scaledBitmap)
            val tempBitmap = (binding.imagePreview.drawable as BitmapDrawable).bitmap
            val pointFs = getEdgePoints(tempBitmap)
            Log.d("ImageCropFragment.TAG", "ZDCgetEdgePoints ends ${System.currentTimeMillis()}")
            binding.polygonView.setPoints(pointFs)
            binding.polygonView.visibility = View.VISIBLE
            val padding = resources.getDimension(R.dimen.zdc_polygon_dimens).toInt()
            val layoutParams =
                FrameLayout.LayoutParams(tempBitmap.width + padding, tempBitmap.height + padding)
            layoutParams.gravity = Gravity.CENTER
            binding.polygonView.layoutParams = layoutParams

            Handler(Looper.getMainLooper()).postDelayed({
                getCroppedImage()
            }, 500)
        }
    }

    private fun getEdgePoints(tempBitmap: Bitmap): Map<Int, PointF> {
        Log.d("ImageCropFragment.TAG", "ZDCgetEdgePoints Starts ${System.currentTimeMillis()}")
        val pointFs: List<PointF> = nativeClass.getContourEdgePoints(tempBitmap)
        return binding.polygonView.getOrderedValidEdgePoints(tempBitmap, pointFs)
    }

    private fun cropCenter(bitmap: Bitmap, aspectRatio: Float): Bitmap {
        val originalWidth = bitmap.width
        val originalHeight = bitmap.height

        val centerX = originalWidth / 2
        val centerY = originalHeight / 2

        var newWidth = originalWidth
        var newHeight = originalHeight

        // Calculate new dimensions to maintain the aspect ratio
        if (originalWidth.toFloat() / originalHeight.toFloat() > aspectRatio) {
            newWidth = (originalHeight * aspectRatio).toInt()
        } else {
            newHeight = (originalWidth / aspectRatio).toInt()
        }

        // Calculate the crop region
        val left = centerX - newWidth / 2
        val top = centerY - newHeight / 2

        if (aspectRatio == 0.748F) {
            return Bitmap.createBitmap(
                bitmap,
                left + dpToPx(25f),
                top + dpToPx(25f),
                newWidth - (2 * dpToPx(25f)),
                newHeight - (2 * dpToPx(25f))
            )
        } else {
            var isReturn = false
            var x = left + (aspectRatio * (bindSSN.frameLayout.width - newWidth)).toInt()
            if (x < 0) {
                isReturn = true
                x = centerX - (bindSSN.frameLayout.width / 2)
            }

            var y = top + (aspectRatio * (bindSSN.frameLayout.height - newHeight)).toInt()
            if (y < 0) {
                isReturn = true
                y = centerY - (bindSSN.frameLayout.height / 2)
            }

            if (isReturn) {
                return Bitmap.createBitmap(
                    bitmap,
                    x,
                    y,
                    bindSSN.frameLayout.width,
                    bindSSN.frameLayout.height
                )
            }

            var finalW =
                newWidth - (2 * aspectRatio * (bindSSN.frameLayout.width - newWidth)).toInt()
            if (finalW < 0) {
                finalW = bindSSN.frameLayout.width
            }

            var finalH =
                newHeight - (2 * aspectRatio * (bindSSN.frameLayout.height - newHeight)).toInt()
            if (finalH < 0) {
                finalH = bindSSN.frameLayout.height
            }

            return Bitmap.createBitmap(bitmap, x, y, finalW, finalH)
        }
    }

    private fun cropBitmap(
        originalBitmap: Bitmap,
        startX: Int,
        startY: Int,
        width: Int,
        height: Int
    ): Bitmap {
        // Create a new Bitmap with the desired dimensions
        val croppedBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

        // Create a Canvas object with the cropped Bitmap
        val canvas = Canvas(croppedBitmap)

        // Define the source rectangle from the original Bitmap
        val srcRect = Rect(startX, startY, startX + width, startY + height)

        // Define the destination rectangle on the cropped Bitmap
        val dstRect = Rect(0, 0, width, height)

        // Draw the portion of the original Bitmap onto the cropped Bitmap
        canvas.drawBitmap(originalBitmap, srcRect, dstRect, null)
        return croppedBitmap
    }


    private fun getCroppedImage() {
        if (selectedImage != null) {
            try {
                Log.d(
                    "ImageCropFragment.TAG",
                    "ZDCgetCroppedImage starts ${System.currentTimeMillis()}"
                )
                val points: Map<Int, PointF> = binding.polygonView.getPoints()

                if (points.size < 4) {
                    onError(
                        DocumentScannerErrorModel(
                            DocumentScannerErrorModel.ErrorMessage.INVALID_IMAGE,
                            null
                        )
                    )
                    return
                }

                val xRatio: Float = selectedImage!!.width.toFloat() / binding.imagePreview.width
                val yRatio: Float = selectedImage!!.height.toFloat() / binding.imagePreview.height
                val pointPadding =
                    requireContext().resources.getDimension(R.dimen.zdc_point_padding).toInt()
                val x1: Float = (points.getValue(0).x + pointPadding) * xRatio
                val x2: Float = (points.getValue(1).x + pointPadding) * xRatio
                val x3: Float = (points.getValue(2).x + pointPadding) * xRatio
                val x4: Float = (points.getValue(3).x + pointPadding) * xRatio
                val y1: Float = (points.getValue(0).y + pointPadding) * yRatio
                val y2: Float = (points.getValue(1).y + pointPadding) * yRatio
                val y3: Float = (points.getValue(2).y + pointPadding) * yRatio
                val y4: Float = (points.getValue(3).y + pointPadding) * yRatio
                getScanActivity().croppedImage =
                    nativeClass.getScannedBitmap(selectedImage!!, x1, y1, x2, y2, x3, y3, x4, y4)

                finalProcess()
                Log.d(
                    "ImageCropFragment.TAG",
                    "ZDCgetCroppedImage ends ${System.currentTimeMillis()}"
                )
            } catch (e: java.lang.Exception) {
                Log.e(
                    "ImageCropFragment.TAG",
                    DocumentScannerErrorModel.ErrorMessage.CROPPING_FAILED.error,
                    e
                )
                onError(
                    DocumentScannerErrorModel(
                        DocumentScannerErrorModel.ErrorMessage.CROPPING_FAILED,
                        e
                    )
                )
            }
        } else {
            Log.e(
                "ImageCropFragment.TAG",
                DocumentScannerErrorModel.ErrorMessage.INVALID_IMAGE.error
            )
            onError(DocumentScannerErrorModel(DocumentScannerErrorModel.ErrorMessage.INVALID_IMAGE))
        }

        scanSurfaceHideProgress()
    }

    private fun finalProcess() {

        GlobalScope.launch(Dispatchers.IO) {
            var croppedImageFile: File? = null
            getScanActivity().croppedImage?.let {
                croppedImageFile = File(
                    getScanActivity().filesDir,
                    "${InternalScanActivity.CROPPED_IMAGE_NAME}.${getScanActivity().imageType.extension()}"
                )
                saveBitmap(
                    it,
                    croppedImageFile!!,
                    getScanActivity().imageType,
                    getScanActivity().imageQuality
                )
            }

            val scannerResults = ScannerResults(
                getScanActivity().originalImageFile,
                croppedImageFile,
                null, selectedImage?.height, selectedImage?.width
            )
            getScanActivity().runOnUiThread {
                scanSurfaceHideProgress()
                getScanActivity().shouldCallOnClose = false
                getScanActivity().shouldCallOnClose = true
                getScanActivity().onSuccess(scannerResults)
            }
        }
    }

    override fun scanSurfaceShowProgress() {
        showProgressBar()
    }

    override fun scanSurfaceHideProgress() {
        hideProgressBar()
    }

    override fun onError(error: DocumentScannerErrorModel) {
        if (isAdded) {
            getScanActivity().onError(error)
        }
    }

    override fun showFlashModeOn() {
        if (isLicenseSSN) {
            bindSSN.flashButton.setImageResource(R.drawable.zdc_flash_on)
        } else {
            binding.flashButton.setImageResource(R.drawable.zdc_flash_on)
        }
    }

    override fun showFlashModeOff() {
        if (isLicenseSSN) {
            bindSSN.flashButton.setImageResource(R.drawable.zdc_flash_off)
        } else {
            binding.flashButton.setImageResource(R.drawable.zdc_flash_off)
        }
    }

    fun dpToPx(dp: Float): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            Resources.getSystem().displayMetrics
        ).toInt()
    }
}