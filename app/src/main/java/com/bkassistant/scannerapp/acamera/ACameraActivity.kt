package com.bkassistant.scannerapp.acamera

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.CameraState
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.databinding.CameraActivityBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min


class ACameraActivity : AppCompatActivity() {

    private lateinit var binding: CameraActivityBinding


    private var imageCapture: ImageCapture? = null
    private var imageAnalyzer: ImageAnalysis? = null

    private lateinit var cameraExecutor: ExecutorService
    private var camera: Camera? = null

    private var preview :Preview? = null

    private val activityResultLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
        // Handle Permission granted/rejected
        var permissionGranted = true
        permissions.entries.forEach {
            if (it.key in requiredPermissionsArray && it.value == false) permissionGranted = false
        }
        if (!permissionGranted) {
            Toast.makeText(baseContext, "Permission request denied", Toast.LENGTH_SHORT).show()
        } else {
            startCamera()
        }
    }

    private var flashState = false


    private lateinit var mCroppedFile: File
    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = CameraActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        this.supportActionBar?.setDisplayHomeAsUpEnabled(true)
        mCroppedFile = intent.getSerializableExtra(EXTRA_CROPPED_FILE)!! as File
        val scanFrameType = intent?.getStringExtra(EXTRA_KEY_SCAN_TYPE) ?: SCAN_TYPE_SQUARE
        if(scanFrameType == SCAN_TYPE_SQUARE){
            binding.frameImageView.setImageResource(R.drawable.ic_cam_cap_full_frame)
        }else{
            binding.frameImageView.setImageResource(R.drawable.ic_cam_cap_rectangle_frame)
        }





        // Request camera permissions
        if (allPermissionsGranted()) {
            startCamera()
        } else {
            requestPermissions()
        }

        // Set up the listeners for take photo and video capture buttons
        binding.captureImage.setOnClickListener { takePhoto() }
        binding.flashOnOff.setOnClickListener {
            toggleFlashState()
        }

        cameraExecutor = Executors.newSingleThreadExecutor()

        binding.viewFinder.setOnTouchListener(cameraPreviewOnTouchListener)

        binding.frameImageView.setOnTouchListener(cameraPreviewOnTouchListener)

        binding
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        val inflater = menuInflater
        inflater.inflate(com.bkassistant.scannerapp.R.menu.cam_cap_toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle item selection
        return when (item.itemId) {
            com.bkassistant.scannerapp.R.id.cam_cap_close -> {
                finish()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private val cameraPreviewOnTouchListener = View.OnTouchListener { view: View, motionEvent: MotionEvent ->
        when (motionEvent.action) {
            MotionEvent.ACTION_DOWN -> return@OnTouchListener true
            MotionEvent.ACTION_UP -> {
                // Get the MeteringPointFactory from PreviewView
                val factory = binding.viewFinder.meteringPointFactory

                // Create a MeteringPoint from the tap coordinates
                val point = factory.createPoint(motionEvent.x, motionEvent.y)

                // Create a MeteringAction from the MeteringPoint, you can configure it to specify the metering mode
                val action = FocusMeteringAction.Builder(point).build()

                // Trigger the focus and metering. The method returns a ListenableFuture since the operation
                // is asynchronous. You can use it get notified when the focus is successful or if it fails.
                camera?.cameraControl?.startFocusAndMetering(action)

                return@OnTouchListener true
            }

            else -> return@OnTouchListener false
        }
    }




    private fun toggleFlashState(){
        flashState  = flashState.not()
        if(flashState){
            imageCapture?.flashMode = ImageCapture.FLASH_MODE_ON
            binding.flashOnOff.setImageResource(R.drawable.ic_flash_on)
        }else{
            imageCapture?.flashMode = ImageCapture.FLASH_MODE_OFF
            binding.flashOnOff.setImageResource(R.drawable.ic_flash_off)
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


    private fun takePhoto() {
        // Get a stable reference of the modifiable image capture use case
        val imageCapture = imageCapture ?: return

        // Create time stamped name and MediaStore entry.
        val name = SimpleDateFormat(FILENAME_FORMAT, Locale.US).format(System.currentTimeMillis())
//        val contentValues = ContentValues().apply {
//            put(MediaStore.MediaColumns.DISPLAY_NAME, name)
//            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
//            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
//                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/bkassistant")
//            }
//        }

        // Create output options object which contains file + metadata
        val outputOptions = ImageCapture.OutputFileOptions.Builder(mCroppedFile).build()

        // Set up image capture listener, which is triggered after photo has
        // been taken
        imageCapture.takePicture(outputOptions, ContextCompat.getMainExecutor(this), object : ImageCapture.OnImageSavedCallback {
            override fun onError(exc: ImageCaptureException) {
                Log.e(TAG, "Photo capture failed: ${exc.message}", exc)
                val returnIntent = Intent()
                returnIntent.putExtra(EXTRA_KEY_CAPTURE_STATUS, RESULT_CAPTURE_ERROR)
                setResult(RESULT_OK, returnIntent)
                finish()
            }

            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                val msg = "Photo capture succeeded: ${output.savedUri}"
              //  Toast.makeText(baseContext, msg, Toast.LENGTH_SHORT).show()
                val returnIntent = Intent()
                returnIntent.putExtra(EXTRA_KEY_CAPTURE_FILE_PATH, File(URI(output.savedUri.toString())))
                returnIntent.putExtra(EXTRA_KEY_CAPTURE_STATUS, RESULT_CAPTURE_SUCCESS)
                setResult(RESULT_OK, returnIntent)
                Log.d(TAG, msg)
                finish()
            }
        })
    }


    private fun startCamera() {
        // Get screen metrics used to setup camera for full screen resolution
        val metrics = resources.displayMetrics;
        Log.d(TAG, "Screen metrics: ${metrics.widthPixels} x ${metrics.heightPixels}")

        val screenAspectRatio = aspectRatio(metrics.widthPixels, metrics.heightPixels)
        Log.d(TAG, "Preview aspect ratio: $screenAspectRatio")

      //  val rotation = binding.viewFinder.display.rotation



        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            // Used to bind the lifecycle of cameras to the lifecycle owner
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            // Preview
             preview = Preview.Builder()
                // We request aspect ratio but no resolution
                .setTargetAspectRatio(screenAspectRatio)
                // Set initial target rotation
             //   .setTargetRotation(rotation)
                .build().also {
                    it.setSurfaceProvider(binding.viewFinder.surfaceProvider)
                }


            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .setTargetAspectRatio(screenAspectRatio)
                // during the lifecycle of this use case
            //    .setTargetRotation(rotation)

           //     .setFlashMode( ImageCapture.FLASH_MODE_ON)
                .build()


            imageAnalyzer = ImageAnalysis.Builder()
                // We request aspect ratio but no resolution
                .setTargetAspectRatio(screenAspectRatio)
                // Set initial target rotation, we will have to call this again if rotation changes
                // during the lifecycle of this use case
              //  .setTargetRotation(rotation)
                .build()
                // The analyzer can then be assigned to the instance
                .also {
                    it.setAnalyzer(cameraExecutor, LuminosityAnalyzer { luma  ->
                        // Values returned from our analyzer are passed to the attached listener
                        // We log image analysis results here - you should do something useful
                        // instead!
                        Log.d(TAG, "Average luminosity: $luma")
                    })
                }

            // Select back camera as a default
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA


            // Must unbind the use-cases before rebinding them
            cameraProvider.unbindAll()

            if (camera != null) {
                // Must remove observers from the previous camera instance
                removeCameraStateObservers(camera!!.cameraInfo)
            }

            try {
                // Unbind use cases before rebinding
                cameraProvider.unbindAll()

                // Bind use cases to camera
               camera =  cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture,imageAnalyzer)

               // camera?.cameraControl?.enableTorch(true)
                lifecycleScope.launch {
                    delay(300)
                   // camera?.cameraControl?.enableTorch(true)

                }

                // Attach the viewfinder's surface provider to preview use case
                preview?.setSurfaceProvider(binding.viewFinder.surfaceProvider)
                observeCameraState(camera?.cameraInfo!!)
            } catch (exc: Exception) {
                Log.e(TAG, "Use case binding failed", exc)
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun removeCameraStateObservers(cameraInfo: CameraInfo) {
        cameraInfo.cameraState.removeObservers(this)
    }

    private fun requestPermissions() {
        activityResultLauncher.launch(requiredPermissionsArray.toTypedArray())
    }

    private fun allPermissionsGranted() = requiredPermissionsArray.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }

    private fun observeCameraState(cameraInfo: CameraInfo) {
        cameraInfo.cameraState.observe(this) { cameraState ->
            run {
                when (cameraState.type) {
                    CameraState.Type.PENDING_OPEN -> {
                        // Ask the user to close other camera apps
                    }
                    CameraState.Type.OPENING -> {
                        // Show the Camera UI
                    }
                    CameraState.Type.OPEN -> {
                        // Setup Camera resources and begin processing
                    }
                    CameraState.Type.CLOSING -> {
                        // Close camera UI
                    }
                    CameraState.Type.CLOSED -> {
                        // Free camera resources
                    }
                }
            }

            cameraState.error?.let { error ->
                when (error.code) {
                    // Open errors
                    CameraState.ERROR_STREAM_CONFIG -> {
                        // Make sure to setup the use cases properly
                    }
                    // Opening errors
                    CameraState.ERROR_CAMERA_IN_USE -> {
                        // Close the camera or ask user to close another camera app that's using the
                        // camera
                    }
                    CameraState.ERROR_MAX_CAMERAS_IN_USE -> {
                        // Close another open camera in the app, or ask the user to close another
                        // camera app that's using the camera
                    }
                    CameraState.ERROR_OTHER_RECOVERABLE_ERROR -> {
                    }
                    // Closing errors
                    CameraState.ERROR_CAMERA_DISABLED -> {
                        // Ask the user to enable the device's cameras
                    }
                    CameraState.ERROR_CAMERA_FATAL_ERROR -> {
                        // Ask the user to reboot the device to restore camera function
                    }
                    // Closed errors
                    CameraState.ERROR_DO_NOT_DISTURB_MODE_ENABLED -> {
                        // Ask the user to disable the "Do Not Disturb" mode, then reopen the camera
                    }
                }
            }
        }
    }


    /**
     *  [androidx.camera.core.ImageAnalysis.Builder] requires enum value of
     *  [androidx.camera.core.AspectRatio]. Currently it has values of 4:3 & 16:9.
     *
     *  Detecting the most suitable ratio for dimensions provided in @params by counting absolute
     *  of preview ratio to one of the provided values.
     *
     *  @param width - preview width
     *  @param height - preview height
     *  @return suitable aspect ratio
     */
    private fun aspectRatio(width: Int, height: Int): Int {
        val previewRatio = max(width, height).toDouble() / min(width, height)
        if (abs(previewRatio - RATIO_4_3_VALUE) <= abs(previewRatio - RATIO_16_9_VALUE)) {
            return AspectRatio.RATIO_4_3
        }
        return AspectRatio.RATIO_16_9
    }


    companion object {
        private const val TAG = "CameraXApp"
        private const val FILENAME_FORMAT = "yyyy-MM-dd-HH-mm-ss-SSS"
        const val EXTRA_CROPPED_FILE = "extra.croppeeeeee.fil"
        
        const val EXTRA_KEY_SCAN_TYPE = "extra.key.scan.type"
        const val SCAN_TYPE_RECTANGLE = "scan.type.rectangle"
        const val SCAN_TYPE_SQUARE = "scan.type.square"

        fun getIntent(context: Context?, croppedFile: File?,isRectangleType:Boolean = false): Intent {

            val scanType =  if(isRectangleType){
                SCAN_TYPE_RECTANGLE
            }else{
                SCAN_TYPE_SQUARE
            }

            val intent = Intent(context, ACameraActivity::class.java)
            intent.putExtra(EXTRA_CROPPED_FILE, croppedFile)



            intent.putExtra(EXTRA_KEY_SCAN_TYPE,scanType)
            return intent
        }

        const val EXTRA_KEY_CAPTURE_STATUS = "extra.key.result.status"
        const val RESULT_CAPTURE_ERROR = "result.capture.error"
        const val RESULT_CAPTURE_SUCCESS = "result.capture.success"
        const val EXTRA_KEY_CAPTURE_FILE_PATH = "extra.key.capture.file.path"

        private const val RATIO_4_3_VALUE = 4.0 / 3.0
        private const val RATIO_16_9_VALUE = 16.0 / 9.0
    }


}