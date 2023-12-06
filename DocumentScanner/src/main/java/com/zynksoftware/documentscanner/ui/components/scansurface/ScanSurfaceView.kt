package com.zynksoftware.documentscanner.ui.components.scansurface

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.CountDownTimer
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.Surface
import android.view.View
import android.view.ViewTreeObserver
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.camera.core.Camera
import androidx.camera.core.CameraInfoUnavailableException
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY
import androidx.camera.core.ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.zynksoftware.documentscanner.R
import com.zynksoftware.documentscanner.common.utils.ImageDetectionProperties
import com.zynksoftware.documentscanner.common.utils.OpenCvNativeBridge
import com.zynksoftware.documentscanner.model.DocumentScannerErrorModel
import com.zynksoftware.documentscanner.model.DocumentScannerErrorModel.ErrorMessage
import com.zynksoftware.documentscanner.ui.components.ScanCanvasView
import com.zynksoftware.documentscanner.ui.scan.InternalScanActivity.Companion.isImageDetected
import com.zynksoftware.documentscanner.ui.scan.InternalScanActivity.Companion.isLicenseSSN
import org.opencv.core.MatOfPoint2f
import org.opencv.core.Point
import org.opencv.core.Size
import java.io.File
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt


internal class ScanSurfaceView : FrameLayout {

    companion object {
        private val TAG = ScanSurfaceView::class.simpleName

        private const val TIME_POST_PICTURE = 800L
        private const val DEFAULT_TIME_POST_PICTURE = 800L
        private const val IMAGE_ANALYSIS_SCALE_WIDTH = 400
    }

    constructor(context: Context) : super(context)
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context, attrs: AttributeSet?, defStyle: Int) : super(
        context,
        attrs,
        defStyle
    )

    lateinit var lifecycleOwner: LifecycleOwner
    lateinit var listener: ScanSurfaceListener
    lateinit var originalImageFile: File

    private val nativeClass = OpenCvNativeBridge()
    private var autoCaptureTimer: CountDownTimer? = null
    private var millisLeft = 0L
    private var isAutoCaptureScheduled = false
    private var isCapturing = false

    private var imageAnalysis: ImageAnalysis? = null
    private var camera: Camera? = null
    private var imageCapture: ImageCapture? = null
    private var preview: Preview? = null
    private var cameraProvider: ProcessCameraProvider? = null
    private lateinit var previewSize: android.util.Size

    var isAutoCaptureOn: Boolean = true
    private var isFlashEnabled: Boolean = false
    private var flashMode: Int = ImageCapture.FLASH_MODE_OFF
    private var systemMillis: Long = 0
    private lateinit var viewFinder: PreviewView
    private lateinit var scanCanvasView: ScanCanvasView
    private lateinit var capture_hint_layout: LinearLayout
    private lateinit var capture_hint_text: TextView

    init {
        LayoutInflater.from(context).inflate(R.layout.scan_surface_view, this, true)
    }

    fun stop() {
        if (camera != null && cameraProvider != null){
            cameraProvider?.unbindAll()
        }
    }

    fun start() {
        viewFinder = findViewById(R.id.viewFinder)
        scanCanvasView = findViewById(R.id.scanCanvasView)
        capture_hint_layout = findViewById(R.id.capture_hint_layout)
        capture_hint_text = findViewById(R.id.capture_hint_text)

        if (!isLicenseSSN) {
            viewFinder.scaleType = PreviewView.ScaleType.FIT_CENTER
            viewFinder.post {
                viewFinder.measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED)
                previewSize = android.util.Size(viewFinder.width, viewFinder.height)
                Log.e("Size is", "${viewFinder.width - viewFinder.height} ")

                openCamera()
            }
        } else {
            //viewFinder.scaleType = PreviewView.ScaleType.FIT_CENTER
            viewFinder.post {
                viewFinder.measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED)
                previewSize = android.util.Size(viewFinder.width, viewFinder.width)
                Log.e("Size is", "${viewFinder.width - viewFinder.height} ")
                openCamera()
            }
        }
    }

    private fun clearAndInvalidateCanvas() {
        scanCanvasView.clearShape()
    }

    private fun openCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()

            try {
                bindCamera()
                checkIfFlashIsPresent()
            } catch (exc: Exception) {
                Log.e(TAG, ErrorMessage.CAMERA_USE_CASE_BINDING_FAILED.error, exc)
                listener.onError(
                    DocumentScannerErrorModel(
                        ErrorMessage.CAMERA_USE_CASE_BINDING_FAILED,
                        exc
                    )
                )
            }
        }, ContextCompat.getMainExecutor(context))
    }

    private fun bindCamera() {
        cameraProvider?.unbindAll()
        camera = null
        setUseCases()
    }

    private fun setImageCapture() {
        if (imageCapture != null && cameraProvider?.isBound(imageCapture!!) == true) {
            cameraProvider?.unbind(imageCapture)
        }

        imageCapture = null
        imageCapture = ImageCapture.Builder()
            .setCaptureMode(CAPTURE_MODE_MINIMIZE_LATENCY)
            .setJpegQuality(100)
            .setTargetRotation(Surface.ROTATION_0)
            .setFlashMode(flashMode)
            .build()
    }

    fun unbindCamera() {
        cameraProvider?.unbind(imageAnalysis)
    }

    private fun setUseCases() {
        preview = Preview.Builder()
            //.setTargetResolution(previewSize)
            //.setTargetRotation(Surface.ROTATION_0)
            .build()
            .also {
                it.setSurfaceProvider(viewFinder.surfaceProvider)
            }

        if (imageCapture != null && cameraProvider?.isBound(imageCapture!!) == true) {
            cameraProvider?.unbind(imageCapture)
        }

        imageCapture = null
        imageCapture = ImageCapture.Builder()
            .setCaptureMode(CAPTURE_MODE_MAXIMIZE_QUALITY)
            //.setJpegQuality(100)
            //.setTargetRotation(Surface.ROTATION_0)
            .setFlashMode(flashMode)
            .build()

        val aspectRatio: Float = previewSize.width / previewSize.height.toFloat()
        val width = IMAGE_ANALYSIS_SCALE_WIDTH
        val height = (width / aspectRatio).roundToInt()

        imageAnalysis = ImageAnalysis.Builder()
             .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            //.setTargetResolution(android.util.Size(width, height))
            .setTargetRotation(Surface.ROTATION_0)
            .build()

       /* if (!isLicenseSSN) {
            imageAnalysis?.setAnalyzer(ContextCompat.getMainExecutor(context)) { image ->
                if (isAutoCaptureOn) {
                    try {
                        val mat = image.yuvToRgba()
                        val originalPreviewSize = mat.size()
                        val largestQuad = nativeClass.detectLargestQuadrilateral(mat)
                        mat.release()
                        if (null != largestQuad) {
                            drawLargestRect(
                                largestQuad.contour,
                                largestQuad.points,
                                originalPreviewSize
                            )
                        } else {
                            clearAndInvalidateCanvas()
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, ErrorMessage.DETECT_LARGEST_QUADRILATERAL_FAILED.error, e)
                        listener.onError(
                            DocumentScannerErrorModel(
                                ErrorMessage.DETECT_LARGEST_QUADRILATERAL_FAILED,
                                e
                            )
                        )
                        clearAndInvalidateCanvas()
                    }
                } else {
                    clearAndInvalidateCanvas()
                }
                image.close()
            }
        } else {
            isAutoCaptureOn = false;
        }*/
        isAutoCaptureOn = false;
        camera = cameraProvider!!.bindToLifecycle(
            lifecycleOwner,
            CameraSelector.DEFAULT_BACK_CAMERA,
            preview,
            imageAnalysis,
            imageCapture
        )

        setFocusOnTap()
    }

    private fun drawLargestRect(approx: MatOfPoint2f, points: Array<Point>, stdSize: Size) {
        // Attention: axis are swapped
        val previewWidth = stdSize.height.toFloat()
        val previewHeight = stdSize.width.toFloat()

        val resultWidth =
            max(previewWidth - points[0].y.toFloat(), previewWidth - points[1].y.toFloat()) -
                    min(previewWidth - points[2].y.toFloat(), previewWidth - points[3].y.toFloat())

        val resultHeight = max(points[1].x.toFloat(), points[2].x.toFloat()) - min(
            points[0].x.toFloat(),
            points[3].x.toFloat()
        )

        val imgDetectionPropsObj = ImageDetectionProperties(previewWidth.toDouble(), previewHeight.toDouble(),
            points[0], points[1], points[2], points[3], resultWidth.toInt(), resultHeight.toInt())

        if (!isImageDetected) {
            if (capture_hint_layout.visibility != View.VISIBLE) {
                capture_hint_layout.visibility = View.VISIBLE
            }
        } else {
            capture_hint_layout.visibility = View.GONE
        }

        if (imgDetectionPropsObj.isDetectedAreaBelowLimits()) {
            if (imgDetectionPropsObj.isEdgeTouching) {
                if ((systemMillis + 100) < System.currentTimeMillis()) {
                    systemMillis = System.currentTimeMillis()
                    capture_hint_text.text = resources.getString(R.string.move_away)
                    capture_hint_layout.background =
                        ContextCompat.getDrawable(context, R.drawable.hint_red)
                }
                scanCanvasView.clearShape()
                cancelAutoCapture()
            } else {
                if ((systemMillis + 100) < System.currentTimeMillis()) {
                    systemMillis = System.currentTimeMillis()
                    capture_hint_text.text = resources.getString(R.string.move_closer)
                    capture_hint_layout.background =
                        ContextCompat.getDrawable(context, R.drawable.hint_red)
                }
                scanCanvasView.clearShape()
                cancelAutoCapture()
            }
        } else if (imgDetectionPropsObj.isNotValidImage3(approx)) {
            if ((systemMillis + 100) < System.currentTimeMillis()) {
                systemMillis = System.currentTimeMillis()
                capture_hint_text.text = resources.getString(R.string.adjust_angle)
                capture_hint_layout.background =
                    ContextCompat.getDrawable(context, R.drawable.hint_red)
            }
            scanCanvasView.clearShape()
            cancelAutoCapture()

        } else {
            if ((systemMillis + 100) < System.currentTimeMillis()) {
                systemMillis = System.currentTimeMillis()
                capture_hint_text.text = "Hold still\nApp will capture automatically"
                capture_hint_layout.background =
                    ContextCompat.getDrawable(context, R.drawable.hint_green)
            }

            if (!isAutoCaptureScheduled) {
                capture_hint_layout.visibility = View.GONE
                scheduleAutoCapture()
            }

            scanCanvasView.showShape(previewWidth, previewHeight, points)
        }
    }

    private fun scheduleAutoCapture() {
        isAutoCaptureScheduled = true
        millisLeft = 0L
        autoCaptureTimer = object : CountDownTimer(DEFAULT_TIME_POST_PICTURE, 100) {
            override fun onTick(millisUntilFinished: Long) {
                if (millisUntilFinished != millisLeft) {
                    millisLeft = millisUntilFinished
                }
            }

            override fun onFinish() {
                isAutoCaptureScheduled = false
                autoCapture()
            }
        }
        autoCaptureTimer?.start()
    }

    private fun autoCapture() {
        if (isCapturing)
            return
        cancelAutoCapture()
        takePicture()
    }

    fun takePicture() {
        val downTime = SystemClock.uptimeMillis()
        val eventTime = SystemClock.uptimeMillis() + 100

        val width = viewFinder.width
        val height = viewFinder.height

        val centerX = width / 2
        val centerY = height / 2

        val x = centerX.toFloat()
        val y = centerY.toFloat()
        val metaState = 0
        val motionEvent = MotionEvent.obtain(downTime, eventTime, MotionEvent.ACTION_DOWN, x, y, metaState)

        viewFinder.dispatchTouchEvent(motionEvent)
        isImageDetected = true
    }

    private fun checkIfFlashIsPresent() {
        if (camera?.cameraInfo?.hasFlashUnit() == true) {
            listener.showFlash()
        } else {
            listener.hideFlash()
        }
    }

    private fun cancelAutoCapture() {
        if (isAutoCaptureScheduled) {
            isAutoCaptureScheduled = false
            autoCaptureTimer?.cancel()
        }
    }

    fun switchFlashState() {
        isFlashEnabled = !isFlashEnabled
        flashMode = if (isFlashEnabled) {
            listener.showFlashModeOn()
            ImageCapture.FLASH_MODE_ON
        } else {
            listener.showFlashModeOff()
            ImageCapture.FLASH_MODE_OFF
        }
        setImageCapture()
        camera = cameraProvider!!.bindToLifecycle(
            lifecycleOwner,
            CameraSelector.DEFAULT_BACK_CAMERA,
            imageCapture
        )

        setFocusOnTap()
    }

    private fun setFocusOnTap() {

        val width = viewFinder.width
        val height = viewFinder.height

        val centerX = width / 2
        val centerY = height / 2

        val x = centerX.toFloat()
        val y = centerY.toFloat()

        viewFinder.afterMeasured {
            val autoFocusPoint = SurfaceOrientedMeteringPointFactory(width.toFloat(), height.toFloat())
                .createPoint(x, y)
            try {
                var autoFocusAction = FocusMeteringAction.Builder(
                    autoFocusPoint,
                    FocusMeteringAction.FLAG_AF
                ).apply {
                    //start auto-focusing after 6 seconds
                    setAutoCancelDuration(10, TimeUnit.SECONDS)
                }.build()

                val isSupported = camera!!.cameraInfo.isFocusMeteringSupported(autoFocusAction)

                if (!isSupported){
                    autoFocusAction = FocusMeteringAction.Builder(
                        autoFocusPoint
                    ).apply {
                        //start auto-focusing after 6 seconds
                        setAutoCancelDuration(10, TimeUnit.SECONDS)
                    }.build()
                }

                camera?.cameraControl?.startFocusAndMetering(autoFocusAction)
                camera?.cameraControl?.setZoomRatio(2f);
                /*if (!isLicenseSSN) {
                    camera?.cameraControl?.setZoomRatio(2.5f);
                }else {
                    camera?.cameraControl?.setZoomRatio(1f);
                }*/

            } catch (e: CameraInfoUnavailableException) {
                Log.d("ERROR", "cannot access camera", e)
            }
        }

        viewFinder.setOnTouchListener { _, event ->
            if (camera != null && event.action == MotionEvent.ACTION_DOWN) {

                var focusMeteringAction = FocusMeteringAction.Builder(
                    viewFinder.meteringPointFactory.createPoint(event.x, event.y), FocusMeteringAction.FLAG_AF
                ).build()

                val isSupported = camera!!.cameraInfo.isFocusMeteringSupported(focusMeteringAction)

                if (!isSupported){
                    focusMeteringAction = FocusMeteringAction.Builder(
                        viewFinder.meteringPointFactory.createPoint(event.x, event.y)
                    ).build()
                }

                val future = camera?.cameraControl?.startFocusAndMetering(focusMeteringAction)
                future?.addListener({
                    try {
                        val result = future.get()
                        if (result.isFocusSuccessful) {
                            // Focus and metering were successful
                            if (!isImageDetected){
                                return@addListener
                            }

                            Log.d(TAG, "ZDCtakePicture Starts ${System.currentTimeMillis()}")

                            isCapturing = true

                            val contentValues = ContentValues()
                            contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, "NEW_IMAGE" + Calendar.getInstance().timeInMillis)
                            contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")

                            val imageCapture = imageCapture ?: return@addListener
                            val outputOptions = ImageCapture.OutputFileOptions.Builder(context.contentResolver,
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                                contentValues).build();

                            Handler(Looper.getMainLooper()).postDelayed(Runnable {
                                listener.scanSurfaceShowProgress()
                            }, 1000)

                            imageCapture?.takePicture(outputOptions, ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {

                                    override fun onError(exc: ImageCaptureException) {
                                        listener.scanSurfaceHideProgress()
                                        Log.e(
                                            TAG,
                                            "${ErrorMessage.PHOTO_CAPTURE_FAILED.error}: ${exc.message}",
                                            exc
                                        )
                                        listener.onError(
                                            DocumentScannerErrorModel(
                                                ErrorMessage.PHOTO_CAPTURE_FAILED,
                                                exc
                                            )
                                        )
                                    }

                                    override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                        unbindCamera()

                                        originalImageFile = File(getPathFromURI(context, output.savedUri!!).toString())

                                        clearAndInvalidateCanvas()
                                        listener.scanSurfacePictureTaken(originalImageFile)
                                        postDelayed({ isCapturing = false }, TIME_POST_PICTURE)
                                    }
                                })
                        } else {
                            // Focus and/or metering failed
                            listener.scanSurfaceHideProgress()
                            Log.e(TAG, "${ErrorMessage.PHOTO_CAPTURE_FAILED.error}", null)
                            listener.onError(DocumentScannerErrorModel(ErrorMessage.PHOTO_CAPTURE_FAILED, null))
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, ContextCompat.getMainExecutor(context))
            }
            true
        }
    }

    private inline fun View.afterMeasured(crossinline block: () -> Unit) {
        viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                if (measuredWidth > 0 && measuredHeight > 0) {
                    viewTreeObserver.removeOnGlobalLayoutListener(this)
                    block()
                }
            }
        })
    }

    fun getPathFromURI(context: Context, uri: Uri): String? {
        val isKitKat = Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT

        // DocumentProvider
        if (isKitKat && DocumentsContract.isDocumentUri(context, uri)) {
            // ExternalStorageProvider
            if (isExternalStorageDocument(uri)) {
                val docId = DocumentsContract.getDocumentId(uri)
                val split = docId.split(":".toRegex()).dropLastWhile { it.isEmpty() }
                    .toTypedArray()
                val type = split[0]
                if ("primary".equals(type, ignoreCase = true)) {
                    return Environment.getExternalStorageDirectory().toString() + "/" + split[1]
                }
            } else if (isDownloadsDocument(uri)) {
                val id = DocumentsContract.getDocumentId(uri)
                val contentUri = ContentUris.withAppendedId(
                    Uri.parse("content://downloads/public_downloads"),
                    java.lang.Long.valueOf(id)
                )
                return getDataColumn(context, contentUri, null, null)
            } else if (isMediaDocument(uri)) {
                val docId = DocumentsContract.getDocumentId(uri)
                val split = docId.split(":".toRegex()).dropLastWhile { it.isEmpty() }
                    .toTypedArray()
                val type = split[0]
                var contentUri: Uri? = null
                if ("image" == type) {
                    contentUri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
                } else if ("video" == type) {
                    contentUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                } else if ("audio" == type) {
                    contentUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                }
                val selection = "_id=?"
                val selectionArgs = arrayOf(
                    split[1]
                )
                return getDataColumn(context, contentUri, selection, selectionArgs)
            }
        } else if ("content".equals(uri.scheme, ignoreCase = true)) {
            return getDataColumn(context, uri, null, null)
        } else if ("file".equals(uri.scheme, ignoreCase = true)) {
            return uri.path
        }
        return null
    }

    fun getDataColumn(
        context: Context, uri: Uri?, selection: String?,
        selectionArgs: Array<String>?
    ): String? {
        var cursor: Cursor? = null
        val column = "_data"
        val projection = arrayOf(
            column
        )
        try {
            cursor = context.contentResolver.query(
                uri!!, projection, selection, selectionArgs,
                null
            )
            if (cursor != null && cursor.moveToFirst()) {
                val column_index = cursor.getColumnIndexOrThrow(column)
                return cursor.getString(column_index)
            }
        } finally {
            cursor?.close()
        }
        return null
    }

    fun isExternalStorageDocument(uri: Uri): Boolean {
        return "com.android.externalstorage.documents" == uri.authority
    }

    fun isDownloadsDocument(uri: Uri): Boolean {
        return "com.android.providers.downloads.documents" == uri.authority
    }

    fun isMediaDocument(uri: Uri): Boolean {
        return "com.android.providers.media.documents" == uri.authority
    }
}