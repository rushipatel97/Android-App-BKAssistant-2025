package com.bkassistant.scannerapp.scanner

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.PointF
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.transition.TransitionManager
import android.util.Log
import android.view.*
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.camerafunctions.IScanner
import com.bkassistant.scannerapp.camerafunctions.ScanConstants
import com.bkassistant.scannerapp.camerafunctions.ScanHint
import com.bkassistant.scannerapp.camerafunctions.utils.*
import com.bkassistant.scannerapp.camerafunctions.view.ScanSurfaceView
import com.bkassistant.scannerapp.databinding.ActivityScanCamerafunctionsBinding
import com.bkassistant.scannerapp.utils.ConstantUtils
import kotlinx.coroutines.DelicateCoroutinesApi
import org.opencv.android.Utils
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Point
import org.opencv.imgproc.Imgproc
import java.io.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

class CameraScanner : BaseActivity(), IScanner, View.OnClickListener {

    private var fullSizePoints: MutableMap<Int, PointF>? = null
    private var imageSurfaceView: ScanSurfaceView? = null
    private var isCameraPermissionGranted = true
    private var isExternalStorageStatsPermissionGranted = true
    private var screenSizeBitmap: Bitmap? = null
    private var fullSizeBitmap: Bitmap? = null
    private var timeHoldStill: Long = ScanSurfaceView.DEFAULT_TIME_POST_PICTURE
    private lateinit var binding: ActivityScanCamerafunctionsBinding
    private lateinit var frameLayoutFinal: RelativeLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanCamerafunctionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        timeHoldStill = intent.getLongExtra(
            ScanConstants.TIME_HOLD_STILL,
            ScanSurfaceView.DEFAULT_TIME_POST_PICTURE
        )

        if (ConstantUtils.isLicenseSSN) {
            binding.frameLayout.visibility = View.GONE
            binding.frameLayout2.visibility = View.VISIBLE
            frameLayoutFinal = binding.containerScan
        } else {
            binding.frameLayout.visibility = View.VISIBLE
            binding.frameLayout2.visibility = View.GONE
            frameLayoutFinal = binding.containerScan
        }

        binding.buttonCropOk.setOnClickListener(this)
        binding.buttonCropReject.setOnClickListener {
            TransitionManager.beginDelayedTransition(frameLayoutFinal)
            binding.cropLayout.visibility = View.GONE
            imageSurfaceView?.setPreviewCallback()
        }

        binding.takePicture.setOnClickListener { _: View? ->
            try {
                if (imageSurfaceView != null) {
                    imageSurfaceView!!.cancelAutoCapture()
                    imageSurfaceView!!.camera!!.takePicture(
                        imageSurfaceView!!.mShutterCallBack,
                        null, imageSurfaceView!!.pictureCallback
                    )
                    imageSurfaceView!!.camera!!.setPreviewCallback(null)
                }
            } catch (e: java.lang.Exception) {
                e.printStackTrace()
            }
        }

        checkCameraPermissions()

        if (intent.hasExtra(ScanConstants.IMAGE_PATH)) {
            checkExternalStoragePermissions()
        }
    }

    private fun checkCameraPermissions() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            isCameraPermissionGranted = false
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.CAMERA
                )
            ) {
                Toast.makeText(
                    this,
                    "Enable camera permission from settings",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.CAMERA), PERMISSIONS_REQUEST_CAMERA
                )
            }
        } else {
            if (isCameraPermissionGranted) {
                imageSurfaceView = ScanSurfaceView(this, this, timeHoldStill)

                if (ConstantUtils.isLicenseSSN) {
                    binding.cameraPreview2.addView(imageSurfaceView)
                } else {
                    binding.cameraPreview.addView(imageSurfaceView)
                }
            } else {
                isCameraPermissionGranted = true
            }
        }
    }

    private fun checkExternalStoragePermissions() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            isExternalStorageStatsPermissionGranted = false
            if (ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            ) {
                Toast.makeText(this, "Enable external storage permission", Toast.LENGTH_SHORT)
                    .show()
            } else {
                ActivityCompat.requestPermissions(
                    this, arrayOf(Manifest.permission.CAMERA),
                    PERMISSIONS_REQUEST_EXTERNAL_STORAGE
                )
            }
        } else {
            if (!isExternalStorageStatsPermissionGranted) {
                isExternalStorageStatsPermissionGranted = true
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            PERMISSIONS_REQUEST_CAMERA -> onRequestCamera(grantResults)
            PERMISSIONS_REQUEST_EXTERNAL_STORAGE -> onRequestExternalStorage(grantResults)
            else -> {
            }
        }
    }

    private fun onRequestCamera(grantResults: IntArray) {
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Handler(Looper.getMainLooper()).post {
                imageSurfaceView = ScanSurfaceView(this, this, timeHoldStill)
                binding.cameraPreview.addView(imageSurfaceView)
            }
        } else {
            Toast.makeText(
                this,
                getString(R.string.permission_denied_camera_toast),
                Toast.LENGTH_SHORT
            ).show()
            (this).finish()
        }
    }

    private fun onRequestExternalStorage(grantResults: IntArray) {
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(
                this,
                getString(R.string.permission_denied_external_storage_toast),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @OptIn(DelicateCoroutinesApi::class)
    @SuppressLint("SimpleDateFormat")
    override fun onClick(view: View) {
        val points = fullSizePoints!!.toMap()
        val croppedBitmap = if (ScanUtils.isScanPointsValid(points)) {
            val point1 = Point(
                points.getValue(0).x.toDouble(),
                points.getValue(0).y.toDouble()
            )
            val point2 = org.opencv.core.Point(
                points.getValue(1).x.toDouble(),
                points.getValue(1).y.toDouble()
            )
            val point3 = Point(points.getValue(2).x.toDouble(), points.getValue(2).y.toDouble())
            val point4 = Point(points.getValue(3).x.toDouble(), points.getValue(3).y.toDouble())
            fullSizeBitmap?.enhanceReceipt(point1, point2, point3, point4)
        } else {
            fullSizeBitmap
        }
        var path: String? = null
        val imageName =
            ScanConstants.IMAGE_NAME + SimpleDateFormat("-yyyy-MM-dd_HHmmss").format(Date()) + ".png"
        croppedBitmap?.let { bitmap ->
            (this).intent.getStringExtra(ScanConstants.IMAGE_PATH)?.let {
                path = bitmap.saveToExternalMemory(it, imageName, 100).first
            } ?: run {
                path = bitmap.saveToInternalMemory(
                    ScanConstants.INTERNAL_IMAGE_DIR,
                    imageName,
                    this,
                    100
                ).first
            }

            val filePath = path + File.separator + imageName
            Log.d("filePathfilePath", filePath)
            (this).setResult(Activity.RESULT_OK, Intent().putExtra("filepath", filePath))
            finish()
        }
        //bitmap.recycle();

        /*var croppedImageFile: File? = null
        croppedBitmap?.let {
            croppedImageFile = File(filesDir, Calendar.getInstance().timeInMillis.toString() +  ".png")
            saveBitmap(it, croppedImageFile!!, Bitmap.CompressFormat.PNG, 100)
        }

        GlobalScope.launch(Dispatchers.IO) {
            croppedImageFile = croppedImageFile?.let {
                Compressor.compress(this@CameraScanner, it) {
                    quality(100)
                    size(3000000)
                    format(Bitmap.CompressFormat.PNG)
                }
            }


            if (!isFinishing) {
                val intent = Intent()
                intent.putExtra("filepath", croppedImageFile?.absolutePath)
                setResult(Activity.RESULT_OK, intent)
                finish()
            }
        }*/

        binding.buttonCropReject.performClick();
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 999) {
            finish()
        }
    }

    override fun onPictureClicked(bitmap: Bitmap) {
        try {
            fullSizeBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
            screenSizeBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
            val height =
                (this).window.findViewById<View>(Window.ID_ANDROID_CONTENT).height
            val width =
                (this).window.findViewById<View>(Window.ID_ANDROID_CONTENT).width
            screenSizeBitmap = screenSizeBitmap?.resizeToScreenContentSize(width, height)
            screenSizeBitmap?.let {
                val originalMat = Mat(it.height, it.width, CvType.CV_8UC1)
                Utils.bitmapToMat(it, originalMat)
                val points: ArrayList<PointF>
                val pointFs: MutableMap<Int, PointF> = HashMap()
                val quad = ScanUtils.detectLargestQuadrilateral(originalMat)
                if (null != quad) {
                    val resultArea = abs(Imgproc.contourArea(quad.contour))
                    val previewArea = originalMat.rows() * originalMat.cols().toDouble()
                    if (resultArea > previewArea * 0.08) {
                        points = ArrayList()
                        points.add(PointF(quad.points[0].x.toFloat(), quad.points[0].y.toFloat()))
                        points.add(PointF(quad.points[1].x.toFloat(), quad.points[1].y.toFloat()))
                        points.add(PointF(quad.points[3].x.toFloat(), quad.points[3].y.toFloat()))
                        points.add(PointF(quad.points[2].x.toFloat(), quad.points[2].y.toFloat()))
                    } else {
                        points = it.getPolygonDefaultPoints()
                    }
                } else {
                    points = it.getPolygonDefaultPoints()
                }
                var index = -1
                for (pointF in points) {
                    pointFs[++index] = pointF
                }
                binding.polygonView.points = pointFs
                val padding = resources.getDimension(R.dimen.scan_padding).toInt()
                val layoutParams =
                    FrameLayout.LayoutParams(it.width + 2 * padding, it.height + 2 * padding)
                layoutParams.gravity = Gravity.CENTER
                binding.polygonView.layoutParams = layoutParams
                TransitionManager.beginDelayedTransition(frameLayoutFinal)
                binding.cropLayout.visibility = View.VISIBLE
                binding.cropImageView.setImageBitmap(it)
                binding.cropImageView.scaleType = ImageView.ScaleType.FIT_XY
            }
            fullSizeBitmap?.let {
                val originalMat = Mat(it.height, it.width, CvType.CV_8UC1)
                Utils.bitmapToMat(it, originalMat)
                val points: ArrayList<PointF>
                val pointFs: MutableMap<Int, PointF> = HashMap()
                val quad = ScanUtils.detectLargestQuadrilateral(originalMat)
                if (null != quad) {
                    val resultArea = abs(Imgproc.contourArea(quad.contour))
                    val previewArea = originalMat.rows() * originalMat.cols().toDouble()
                    if (resultArea > previewArea * 0.08) {
                        points = ArrayList()
                        points.add(PointF(quad.points[0].x.toFloat(), quad.points[0].y.toFloat()))
                        points.add(PointF(quad.points[1].x.toFloat(), quad.points[1].y.toFloat()))
                        points.add(PointF(quad.points[3].x.toFloat(), quad.points[3].y.toFloat()))
                        points.add(PointF(quad.points[2].x.toFloat(), quad.points[2].y.toFloat()))
                    } else {
                        points = it.getPolygonDefaultPoints()
                    }
                } else {
                    points = it.getPolygonDefaultPoints()
                }
                var index = -1
                for (pointF in points) {
                    pointFs[++index] = pointF
                }
                fullSizePoints = pointFs
            }

            onClick(binding.buttonCropOk)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun displayHint(scanHint: ScanHint) {
        binding.captureHintLayout.visibility = View.VISIBLE
        when (scanHint) {
            ScanHint.MOVE_CLOSER -> {
                binding.captureHintText.text = resources.getString(R.string.move_closer)
                binding.captureHintLayout.background =
                    ContextCompat.getDrawable(this, R.drawable.hint_red)
            }

            ScanHint.MOVE_AWAY -> {
                binding.captureHintText.text = resources.getString(R.string.move_away)
                binding.captureHintLayout.background =
                    ContextCompat.getDrawable(this, R.drawable.hint_red)
            }

            ScanHint.ADJUST_ANGLE -> {
                binding.captureHintText.text = resources.getString(R.string.adjust_angle)
                binding.captureHintLayout.background =
                    ContextCompat.getDrawable(this, R.drawable.hint_red)
            }

            ScanHint.FIND_RECT -> {
                binding.captureHintText.text = resources.getString(R.string.finding_rect)
                binding.captureHintLayout.background =
                    ContextCompat.getDrawable(this, R.drawable.hint_white)
            }

            ScanHint.CAPTURING_IMAGE -> {
                binding.captureHintText.text = resources.getString(R.string.hold_still)
                binding.captureHintLayout.background =
                    ContextCompat.getDrawable(this, R.drawable.hint_green)
            }

            ScanHint.NO_MESSAGE -> binding.captureHintLayout.visibility = View.GONE
        }
    }

    companion object {
        private const val PERMISSIONS_REQUEST_CAMERA = 101
        private const val PERMISSIONS_REQUEST_EXTERNAL_STORAGE = 102
        private const val openCvLibrary = "opencv_java4"

        init {
            System.loadLibrary("c++_shared")
            System.loadLibrary(openCvLibrary)
        }
    }
}