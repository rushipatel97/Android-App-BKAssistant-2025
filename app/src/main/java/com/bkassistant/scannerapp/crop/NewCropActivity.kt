package com.bkassistant.scannerapp.crop

import android.Manifest
import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Point
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.text.SpannableString
import android.text.style.UnderlineSpan
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.acamera.ACameraActivity
import me.pqpo.smartcropperlib.view.CropImageView
import pub.devrel.easypermissions.EasyPermissions
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException


class NewCropActivity : AppCompatActivity(), EasyPermissions.PermissionCallbacks {
    var ivCrop: CropImageView? = null
    private lateinit var animObjectLayout: RelativeLayout
    private lateinit var verticalViewLayout: RelativeLayout
    private lateinit var horizontalViewLayout: RelativeLayout
    var btnCancel: Button? = null
    var btnOk: Button? = null
    var mFromAlbum = false
    var mCroppedFile: File? = null
    var tempFile: File? = null
    var verticalLineView: View? = null
    var horizontalLineView: View? = null
    var upArrowIv: ImageView? = null
    var rightArrowIv: ImageView? = null
    var leftArrowIv: ImageView? = null
    var downArrowIv: ImageView? = null
    private lateinit var cropPoints: Array<Point>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.new_crop_activity)
        ivCrop = findViewById<View>(R.id.iv_crop) as CropImageView
        animObjectLayout = findViewById<RelativeLayout>(R.id.animObjectLayout)
        verticalViewLayout = findViewById<RelativeLayout>(R.id.verticalViewLayout)
        horizontalViewLayout = findViewById<RelativeLayout>(R.id.horizontalViewLayout)
        btnCancel = findViewById<View>(R.id.btn_cancel) as Button
        btnOk = findViewById<View>(R.id.btn_ok) as Button
        verticalLineView = findViewById<View>(R.id.verticalLineView)
        horizontalLineView = findViewById<View>(R.id.horizontalLineView)
        upArrowIv = findViewById<ImageView>(R.id.upArrowIv)
        rightArrowIv = findViewById<ImageView>(R.id.rightArrowIv)
        leftArrowIv = findViewById<ImageView>(R.id.leftArrowIv)
        downArrowIv = findViewById<ImageView>(R.id.downArrowIv)
        val infoOne = findViewById<View>(R.id.infoOne) as TextView
        supportActionBar?.title = "Crop Image"

        val fullText =
            "Please crop the image before submitting. The Court does not accept pictures with backgrounds."
        val spannableString = SpannableString(fullText)

        val startIndex = fullText.indexOf("Court does not")
        val endIndex = startIndex + "Court does not".length

        spannableString.setSpan(UnderlineSpan(), startIndex, endIndex, 0)

        infoOne.text = spannableString

        btnCancel!!.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
        btnOk!!.setOnClickListener {
            if (ivCrop!!.canRightCrop()) {
                val crop = ivCrop!!.crop()
                if (crop != null) {
                    saveImage(crop, mCroppedFile)
                    // setResult(RESULT_OK)
                    val returnIntent = Intent()
                    returnIntent.putExtra("filepath", mCroppedFile?.absolutePath)
                    setResult(RESULT_OK, returnIntent)
                } else {
                    setResult(RESULT_CANCELED)
                }
                finish()
            } else {
                Toast.makeText(this@NewCropActivity, "cannot crop correctly", Toast.LENGTH_SHORT)
                    .show()
            }
        }
        mFromAlbum = intent.getBooleanExtra(EXTRA_FROM_ALBUM, true)
        mCroppedFile = intent.getSerializableExtra(EXTRA_CROPPED_FILE) as File?
        if (mCroppedFile == null) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }
        tempFile = try {
            File.createTempFile("IMG_", ".jpg", getExternalFilesDir(Environment.DIRECTORY_PICTURES))
        } catch (e: IOException) {
            throw RuntimeException(e)
        }
        Log.e("checkCameraLib", "onCreate: NewCropActvity")

        //new File(getExternalFilesDir("img"), "temp.jpg");
        EasyPermissions.requestPermissions(
            this@NewCropActivity,
            "",
            0,
            *requiredPermissionsArray.toTypedArray()
        )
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

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        // Forward results to EasyPermissions
        EasyPermissions.onRequestPermissionsResult(requestCode, permissions, grantResults, this)
    }


    override fun onPermissionsGranted(requestCode: Int, perms: MutableList<String>) {
        // Some permissions have been granted
        // ...
        selectPhoto()
    }

    override fun onPermissionsDenied(requestCode: Int, perms: MutableList<String>) {
        // Some permissions have been denied
        // ...
    }

    private fun selectPhoto() {
        if (mFromAlbum) {
            val selectIntent = Intent(Intent.ACTION_PICK)
            selectIntent.type = "image/*"
            if (selectIntent.resolveActivity(packageManager) != null) {
                startActivityForResult(selectIntent, REQUEST_CODE_SELECT_ALBUM)
            }
        } else {
//            val startCameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
//            val uri: Uri
//            uri = FileProvider.getUriForFile(this, "com.bkassistant.scannerapp.FileProvider", tempFile!!)
//            startCameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, uri)
//            if (startCameraIntent.resolveActivity(packageManager) != null) {
//                startActivityForResult(startCameraIntent, REQUEST_CODE_TAKE_PHOTO)
//            }
            val isRectangleType = intent.getBooleanExtra(EXTRA_KEY_IS_RECTANGEL, false)
            customCameraLauncher.launch(
                ACameraActivity.getIntent(
                    this,
                    mCroppedFile,
                    isRectangleType
                )
            )
        }
    }


    private val customCameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode != RESULT_OK) {
                setResult(RESULT_CANCELED, Intent())
                finish()
                Log.i(TAG, "camera capture result not ok")
                return@registerForActivityResult
            }
            if (result.data?.getStringExtra(ACameraActivity.EXTRA_KEY_CAPTURE_STATUS) == ACameraActivity.RESULT_CAPTURE_ERROR) {
                setResult(RESULT_CANCELED, Intent())
                finish()
                Log.i(TAG, "camera capture result error")
                return@registerForActivityResult
            }

            try {
                val incomingFile =
                    result.data?.getSerializableExtra(ACameraActivity.EXTRA_KEY_CAPTURE_FILE_PATH) as File?
                var selectedBitmap: Bitmap? = null
                val options = BitmapFactory.Options()
                options.inJustDecodeBounds = true
                BitmapFactory.decodeFile(incomingFile!!.path, options)
                options.inJustDecodeBounds = false
                options.inSampleSize = calculateSampleSize(options)
                selectedBitmap = BitmapFactory.decodeFile(incomingFile!!.path, options)
                if (selectedBitmap != null) {
                    selectedBitmap = rotate(incomingFile.path, selectedBitmap)
                    val isRectangleType = intent.getBooleanExtra(EXTRA_KEY_IS_RECTANGEL, false)
                    Log.e("checkCrop", "first: " + isRectangleType)
                    ivCrop!!.setImageToCrop(selectedBitmap, isRectangleType)
                    ivCrop!!.setFullImgCrop()
                    cropPoints = ivCrop!!.cropPoints
                    animateCropPoints()
                }
            } catch (e: Exception) {
                setResult(RESULT_CANCELED, Intent())
                finish()
                Log.i(TAG, "camera capture file crop error")
                return@registerForActivityResult
            }
        }

    private fun animateCropPoints() {
        animObjectLayout.visibility = View.VISIBLE
        val initialHorizontalX = horizontalViewLayout.x
        val initialVerticalY = verticalViewLayout.y

        // Animation for horizontal movement (left to right)
        val leftAnimator =
            ValueAnimator.ofFloat(cropPoints[0].x.toFloat(), cropPoints[0].x + 300f).apply {
                duration = 2000
                repeatCount = 1 // Only one cycle
                repeatMode = ValueAnimator.REVERSE
                addUpdateListener { animation ->
                    val animatedValue = (animation.animatedValue as Float).toInt()
                    cropPoints[0].x = animatedValue
                    cropPoints[3].x = animatedValue

                    animObjectLayout.translationX =
                        (cropPoints[0].x + cropPoints[3].x + 500) / 2f - animObjectLayout.width / 2f
                    animObjectLayout.translationY =
                        (cropPoints[0].y + cropPoints[3].y - 300) / 2f - animObjectLayout.height / 2f

                    horizontalViewLayout.translationX =
                        (initialHorizontalX + animatedValue - initialHorizontalX) / 16f

                    val isRectangleType = intent.getBooleanExtra(EXTRA_KEY_IS_RECTANGEL, false)
                    ivCrop!!.setCropPoints(cropPoints, true)
                }
            }


        val topAnimator =
            ValueAnimator.ofFloat(cropPoints[0].y.toFloat(), cropPoints[0].y + 300f).apply {
                duration = 2000
                repeatCount = 1 // Only one cycle
                repeatMode = ValueAnimator.REVERSE
                addUpdateListener { animation ->
                    val animatedValue = (animation.animatedValue as Float).toInt()
                    cropPoints[0].y = animatedValue
                    cropPoints[1].y = animatedValue

                    animObjectLayout.translationY =
                        (cropPoints[0].y + cropPoints[1].y + 400) / 2f - animObjectLayout.height / 2f
                    animObjectLayout.translationX =
                        (cropPoints[0].x + cropPoints[1].x) / 2f - animObjectLayout.width / 2f

                    verticalViewLayout.translationY =
                        (initialVerticalY + animatedValue - initialVerticalY) / 16f

                    val isRectangleType = intent.getBooleanExtra(EXTRA_KEY_IS_RECTANGEL, false)
                    ivCrop!!.setCropPoints(cropPoints, true)
                }
            }

        // Create and start the animator set
        val animatorSet = AnimatorSet().apply {
            playSequentially(leftAnimator, topAnimator)

            addListener(object : Animator.AnimatorListener {
                override fun onAnimationStart(animation: Animator) {
                    // Optionally, you can perform actions here
                }

                override fun onAnimationEnd(animation: Animator) {
                    animObjectLayout.visibility = View.GONE
                    horizontalViewLayout.translationX = 0f // Reset position
                    verticalViewLayout.translationY = 0f // Reset position
                }

                override fun onAnimationCancel(animation: Animator) {
                    // Handle animation cancel if needed
                }

                override fun onAnimationRepeat(animation: Animator) {
                    // Handle animation repeat if needed
                }
            })
        }

        // Start the animations
        animatorSet.start()
    }


    override fun onTouchEvent(event: MotionEvent): Boolean {
        return super.onTouchEvent(event)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }
        var selectedBitmap: Bitmap? = null
        if (requestCode == REQUEST_CODE_TAKE_PHOTO && tempFile!!.exists()) {
            val options = BitmapFactory.Options()
            options.inJustDecodeBounds = true
            BitmapFactory.decodeFile(tempFile!!.path, options)
            options.inJustDecodeBounds = false
            options.inSampleSize = calculateSampleSize(options)
            selectedBitmap = BitmapFactory.decodeFile(tempFile!!.path, options)
        } else if (requestCode == REQUEST_CODE_SELECT_ALBUM && data != null && data.data != null) {
            val cr = contentResolver
            val bmpUri = data.data
            try {
                val options = BitmapFactory.Options()
                options.inJustDecodeBounds = true
                BitmapFactory.decodeStream(cr.openInputStream(bmpUri!!), Rect(), options)
                options.inJustDecodeBounds = false
                options.inSampleSize = calculateSampleSize(options)
                selectedBitmap =
                    BitmapFactory.decodeStream(cr.openInputStream(bmpUri), Rect(), options)
            } catch (e: FileNotFoundException) {
                e.printStackTrace()
            }
        }
        if (selectedBitmap != null) {
            selectedBitmap = rotate(tempFile!!.path, selectedBitmap)
            val isRectangleType = intent.getBooleanExtra(EXTRA_KEY_IS_RECTANGEL, false)
            ivCrop!!.setImageToCrop(selectedBitmap, isRectangleType)
            ivCrop!!.setFullImgCrop()
            cropPoints = ivCrop!!.cropPoints
            Log.e("checkCrop", "second: " + isRectangleType)
            animateCropPoints()
        }
    }


//    private fun startFreeCrop() {
//        val options = BitmapFactory.Options()
//        options.inJustDecodeBounds = true
//        BitmapFactory.decodeFile(tempFile!!.path, options)
//        options.inJustDecodeBounds = false
//        options.inSampleSize = calculateSampleSize(options)
//        val selectedBitmap = BitmapFactory.decodeFile(tempFile!!.path, options)
//        if (selectedBitmap != null) {
//            ivCrop!!.setImageToCrop(selectedBitmap)
//        }
//    }


    private fun saveImage(bitmap: Bitmap, saveFile: File?) {
        try {
            val fos = FileOutputStream(saveFile)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos)
            fos.flush()
            fos.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    private fun calculateSampleSize(options: BitmapFactory.Options): Int {
        val outHeight = options.outHeight
        val outWidth = options.outWidth
        var sampleSize = 1
        val destHeight = 2000
        val destWidth = 2000
        if (outHeight > destHeight || outWidth > destHeight) {
            sampleSize = if (outHeight > outWidth) {
                outHeight / destHeight
            } else {
                outWidth / destWidth
            }
        }
        if (sampleSize < 1) {
            sampleSize = 1
        }
        return sampleSize
    }


    private fun rotate(photoPath: String, bitmap: Bitmap): Bitmap {
        val ei = ExifInterface(photoPath)
        val orientation: Int =
            ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)

        var rotatedBitmap: Bitmap? = null
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> rotatedBitmap = rotateImage(bitmap, 90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> rotatedBitmap = rotateImage(bitmap, 180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> rotatedBitmap = rotateImage(bitmap, 270f)
            ExifInterface.ORIENTATION_NORMAL -> rotatedBitmap = bitmap
            else -> rotatedBitmap = bitmap
        }
        return rotatedBitmap
    }


    private fun rotateImage(source: Bitmap, angle: Float): Bitmap {
        val matrix = Matrix()
        matrix.postRotate(angle)
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }


    companion object {
        private const val TAG = "NewCropActivity"
        private const val EXTRA_FROM_ALBUM = "extra_from_album"
        private const val EXTRA_CROPPED_FILE = "extra_cropped_file"
        private const val REQUEST_CODE_TAKE_PHOTO = 100
        private const val REQUEST_CODE_SELECT_ALBUM = 200
        private const val EXTRA_KEY_IS_RECTANGEL = "key.is.rectangle"
        fun getJumpIntent(
            context: Context?,
            fromAlbum: Boolean = false,
            croppedFile: File?,
            isRectangleDoc: Boolean = false
        ): Intent {
            val intent = Intent(context, NewCropActivity::class.java)
            intent.putExtra(EXTRA_FROM_ALBUM, fromAlbum)
            intent.putExtra(EXTRA_CROPPED_FILE, croppedFile)
            intent.putExtra(EXTRA_KEY_IS_RECTANGEL, isRectangleDoc)
            return intent
        }
    }
}
