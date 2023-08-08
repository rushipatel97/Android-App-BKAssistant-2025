package com.bkassistant.scannerapp.crop

import android.R.attr.bitmap
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.provider.MediaStore
import android.util.Log
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityCropBinding
import com.bkassistant.scannerapp.utils.ImageUtils
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.OutputStream
import java.lang.System.`in`
import java.lang.System.out
import java.util.Arrays
import java.util.Calendar


class CropScreen : BaseActivity() {

    lateinit var activityBinding: ActivityCropBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityBinding = ActivityCropBinding.inflate(layoutInflater)
        setContentView(activityBinding.root)

        activityBinding.back.setOnClickListener{
            finish()
        }

        //val isLicenseSSN = intent.getBooleanExtra("isLicenseSSN", false)
        showLoading()

        Handler().postDelayed(Runnable {
            val outputFileUri = intent.getStringExtra("outputFileUri")
            /*var bm = uriToBitmap(Uri.parse(outputFileUri))!!
            bm = getCameraPhotoOrientation(bm, outputFileUri!!)*/

            val logFile = getFileName()
            val chunkSize = 1024 // We'll read in one kB at a time
            val imageData = ByteArray(chunkSize)
            val imgUri = Uri.parse(outputFileUri)
            try {
                val `in` = contentResolver.openInputStream(imgUri!!)
                val out: OutputStream =
                    FileOutputStream(logFile) // I'm assuming you already have the File object for where you're writing to
                var bytesRead: Int
                while (`in`!!.read(imageData).also { bytesRead = it } > 0) {
                    out.write(Arrays.copyOfRange(imageData, 0, Math.max(0, bytesRead)))
                }

                `in`.close()
                out.close()
            } catch (ex: Exception) {
                Log.e("Something went wrong.", ex.message.toString())
            }

            val bitmap: Bitmap = ImageUtils.getInstant().getCompressedBitmap(logFile.absolutePath)

            activityBinding.cropImageView.setImageBitmap(bitmap)
            hideLoading()
        }, 100)

        activityBinding.saveTextView.setOnClickListener {
            val s = activityBinding.cropImageView.getCroppedImage();
            //val bitmapFile = File(Directory.DOC, Calendar.getInstance().timeInMillis.toString() + "_temp.jpg")

            val logFile = getFileName()
            try {
                // Compress the bitmap and save it to the file
                val outputStream = FileOutputStream(logFile)
                s!!.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                outputStream.flush()
                outputStream.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }
            //val authority = "com.bkassistant.scannerapp.provider"
            //val contentUri = FileProvider.getUriForFile(this, authority, logFile)

            val intent = Intent()
            intent.putExtra("uri", logFile.absolutePath)
            setResult(Activity.RESULT_OK, intent)
            Log.d("YYEyeyye", logFile.absolutePath)
            finish()
        }

        /*if(isLicenseSSN){
            (activityBinding.frameLayout.layoutParams as ConstraintLayout.LayoutParams).dimensionRatio = "1:0.707"
        }*/
    }

    override fun onBackPressed() {
        finish()
    }

    private fun uriToBitmap(selectedFileUri: Uri): Bitmap? {
        try {
            val parcelFileDescriptor = contentResolver.openFileDescriptor(selectedFileUri, "r")
            val fileDescriptor = parcelFileDescriptor!!.fileDescriptor
            val image = BitmapFactory.decodeFileDescriptor(fileDescriptor)
            parcelFileDescriptor.close()
            return image
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    fun getFileName(): File {
        val bitmapFile = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
            "BkAssistance"
        )
        if (!bitmapFile.exists()) {
            bitmapFile.mkdirs()
        }
        val logFile = File(
            bitmapFile.absolutePath,
            Calendar.getInstance().timeInMillis.toString() + "_temp.jpg"
        )
        if (!logFile.exists()) {
            try {
                logFile.createNewFile()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
        return logFile
    }

    private fun getCameraPhotoOrientation(bmp: Bitmap, imageUri: String): Bitmap {
        var exif: ExifInterface? = null;
        try {
            exif = when (Build.VERSION.SDK_INT) {
                in Int.MIN_VALUE..24 -> ExifInterface(imageUri)
                else -> ExifInterface(contentResolver.openInputStream(Uri.parse(imageUri))!!)
            }
        } catch (e: IOException) {
            e.printStackTrace();
        }
        val orientation =
            exif?.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        return rotateBitmap(bmp, orientation ?: ExifInterface.ORIENTATION_NORMAL)!!
    }

    private fun rotateBitmap(bitmap: Bitmap, orientation: Int): Bitmap? {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_NORMAL -> return bitmap
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.setRotate(180f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
            else -> return bitmap
        }
        try {
            val bmRotated =
                Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            bitmap.recycle()
            return bmRotated
        } catch (e: OutOfMemoryError) {
            e.printStackTrace()
            return null
        }
    }

    fun getImageUri(inContext: Context, inImage: Bitmap): Uri? {
        val bytes = ByteArrayOutputStream()
        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes)
        val path = MediaStore.Images.Media.insertImage(
            inContext.getContentResolver(),
            inImage,
            "Title",
            null
        )
        return Uri.parse(path)
    }
}