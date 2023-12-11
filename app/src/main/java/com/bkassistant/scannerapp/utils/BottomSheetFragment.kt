package com.bkassistant.scannerapp.utils

import android.Manifest
import android.app.Activity
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.DialogFragment
import androidx.multidex.BuildConfig
import androidx.recyclerview.widget.GridLayoutManager
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.databinding.BottomSheetBinding
import com.bkassistant.scannerapp.databinding.DialogPickerBinding
import com.bkassistant.scannerapp.model.updatedocument.UpdateDocumentResponse
import com.bkassistant.scannerapp.pdf.DocListItem
import com.bkassistant.scannerapp.pdf.PDFAdapter
import com.bkassistant.scannerapp.pdf.PdfShowActivity
import com.bkassistant.scannerapp.utils.ConversionUtil.PdfReady
import com.bkassistant.scannerapp.utils.ConversionUtil.convertImageToPdf
import com.bkassistant.scannerapp.utils.FilePath.getFile
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException


class BottomSheetFragment(
    val list: MutableList<DocListItem>,
    private val listner: ((url: String) -> Unit)
) : DialogFragment(), PdfReady {
    private lateinit var binding: BottomSheetBinding
    var alertDialog: AlertDialog? = null
    private var outputFileUri: Uri? = null
    private var documentUri: Uri? = null

    var filePath: String? = null
    lateinit var file: File

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = BottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        val bottomSheet = dialog?.findViewById<View>(R.id.design_bottom_sheet)
        bottomSheet?.layoutParams?.height = ViewGroup.LayoutParams.MATCH_PARENT

        Log.e("token", SharedData.getString(ConstantUtils.ACCESS_TOKEN)!!)
    }

    private fun showCustomDialog() {
        val pickerBinding = DialogPickerBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(requireContext(), R.style.BottomSheetStyle).apply {
            setContentView(pickerBinding.root)
            setCancelable(false)
        }

        pickerBinding.btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        pickerBinding.btnGallery.setOnClickListener {
            dialog.dismiss()
            pickPhoto.launch("image/*")
        }

        pickerBinding.btnCamera.setOnClickListener {
            dialog.dismiss()

            if (!checkPermission(requireActivity())) {
                permissionsSetup()
            } else {
                callTakePictureIntent()
            }
        }


        pickerBinding.btnBrowse.setOnClickListener {
            dialog.dismiss()

            try {


                selectImageFromGalleryResult.launch(
                    arrayOf(
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",  // .doc & .docx
                        "application/vnd.ms-powerpoint",
                        "application/vnd.openxmlformats-officedocument.presentationml.presentation",  // .ppt & .pptx
                        "application/vnd.ms-excel",
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",  // .xls & .xlsx
                        "text/plain",
                        "application/pdf",
                        "application/zip",
                        "application/vnd.android.package-archive"
                    )
                )


            } catch (e: Exception) {
                Log.e("Error", e.toString())
            }
        }

        dialog.show()
    }

    private fun callTakePictureIntent() {
        file = File.createTempFile(
            "IMG_",
            ".jpg",
            requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        )

        outputFileUri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.provider",
            file
        )

        takePicture.launch(outputFileUri)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvSelectDoc.setOnClickListener {
            showCustomDialog()
            //captureImage()
        }
        val adapter = PDFAdapter(list) { name, path ->
            val intent = Intent(activity, PdfShowActivity::class.java)
            intent.putExtra("name", name)
            intent.putExtra("path", path)
            startActivity(intent)
            dismiss()

        }
        binding.tvSubmit.setOnClickListener {
            if (documentUri != null) {
                uploadFile()
            } else {
                uploadDoc()
            }

        }
        binding.tvCancelButton.setOnClickListener {
            dismiss()
        }
        binding.pdfRcv.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.pdfRcv.adapter = adapter
    }

    override fun getTheme(): Int {
        return R.style.CustomBottomSheetDialogTheme
    }

/*
    private fun captureImage() {
        if (!checkPermission(requireActivity())) {
            permissionsSetup()
        } else {
            openActivityForResult()
        }
    }

     fun openActivityForResult() {
        startForResult.launch(Intent(requireContext(), AppScanActivity::class.java))
    }*/

    fun Context.getFileName(uri: Uri): String? = when (uri.scheme) {
        ContentResolver.SCHEME_CONTENT -> getContentFileName(uri)
        else -> uri.path?.let(::File)?.name
    }

    private fun Context.getContentFileName(uri: Uri): String? = runCatching {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            cursor.moveToFirst()
            return@use cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
                .let(cursor::getString)
        }
    }.getOrNull()

    val selectImageFromGalleryResult =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            uri?.let {
                documentUri = it
            }
        }


    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { isSaved ->
            if (isSaved) {
                filePath = file.path
                showImage()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Fail to capture image, try again",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    private fun showImage() {
        outputFileUri?.let {
            val bitmap = it.let { decodeBitmapUri(requireActivity(), it) }
            binding.image.visibility = View.VISIBLE
            binding.image.setImageBitmap(bitmap)
            Log.e("image bitmap", "$bitmap ")
            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        }
    }

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        outputFileUri = uri
        filePath = getFile(requireActivity(), outputFileUri!!).path
        showImage()
    }


/*
    val startForResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intent = result.data
                val extras = intent?.extras
                documentUri = null
                outputFileUri = Uri.parse(extras?.getString("filepath"))
                outputFileUri?.let {
                    val bitmap = it.let { decodeBitmapUri(requireActivity(), it) }
                    binding.image.visibility = View.VISIBLE
                    binding.image.setImageBitmap(bitmap)
                    Log.e("image bitmap", "$bitmap ")
                    val bmOptions = BitmapFactory.Options()
                    val byteArrayOutputStream = ByteArrayOutputStream()
                    bitmap?.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)

                    */
/* Utils.bitmapToMat(bitmap, input_image)
                     if (input_image.channels() == 4) {
                         Imgproc.cvtColor(input_image, input_image, Imgproc.COLOR_RGBA2BGR)
                     }*//*

                    //Harshid


                    //   val textBlocks = textRecognizer.detect(Frame.Builder().setBitmap(newBitmap).build())
                    */
/*   for (i in 0 until textBlocks.size()) {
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
                       }
                       // End of Harshid

                       readTextAPI(
                           documentsListItem?.type, firstname + " " + lastname + " " + address + " " +
                                   city + " " + state + " " + zip + " " + dob + " " + license
                       )
                       activityClickPhotoBinding.profileImage.setImageURI(outputFileUri)
                       imageAdded()*//*

                }
            }
        }
*/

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
            callTakePictureIntent()
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(activity!!, Manifest.permission.CAMERA) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(activity!!, Manifest.permission.READ_MEDIA_IMAGES)) {
                    showDialogCamera(resources.getString(R.string.some_req_permissions))
                } else {
                    explainPermission(resources.getString(R.string.open_settings))
                }
            } else {
                if (ActivityCompat.shouldShowRequestPermissionRationale(activity!!, Manifest.permission.CAMERA) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(activity!!, Manifest.permission.READ_EXTERNAL_STORAGE) ||
                    ActivityCompat.shouldShowRequestPermissionRationale(activity!!, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    showDialogCamera(resources.getString(R.string.some_req_permissions))
                } else {
                    explainPermission(resources.getString(R.string.open_settings))
                }
            }
        }
    }

    private fun explainPermission(string: String) {
        MaterialAlertDialogBuilder(requireContext())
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
                    requireActivity().packageName,
                    null
                )
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.data = uri
                startActivity(intent)
            }
            .show()
    }

    private fun showDialogCamera(string: String) {
        MaterialAlertDialogBuilder(requireContext())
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

    fun checkPermission(packageContext: Activity?): Boolean {
        val SD_CARD =
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            )
        val READ_CARD =
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        val CAMERA = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)

        val listPermissionsNeeded: MutableList<String> = ArrayList()
        if (CAMERA != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.CAMERA)
        }
        if (READ_CARD != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        if (SD_CARD != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }

        return listPermissionsNeeded.isEmpty()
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

    private fun uploadFile() {

        if (documentUri == null) {
            Toast.makeText(
                requireContext(),
                "Unable to load doc. Try again",
                Toast.LENGTH_LONG
            )
        }

        val file = getFile(requireActivity(), documentUri!!)
        Log.e("File size", "${file.length()}" ?: "")

        //Toast.makeText(requireContext(),"File size is: ${file.length()}",Toast.LENGTH_SHORT).show()

        showLoading()

        convertImageToPdf(context, Uri.fromFile(file), 1)
    }

    private fun uploadDoc() {
        if (filePath.isNullOrBlank()) {
            Toast.makeText(
                requireContext(),
                "Unable to load image. Try again",
                Toast.LENGTH_LONG
            )
                .show()
            return@uploadDoc
        }
        // }

        showLoading()

        convertImageToPdf(context, Uri.parse(filePath), 2);
    }

    fun showLoading() {
        try {
            hideLoading()
            alertDialog = ConstantUtils.showLoadingDialog(requireActivity())
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) e.printStackTrace()
        }
    }

    fun hideLoading() {
        try {
            if (alertDialog != null && alertDialog!!.isShowing) {
                alertDialog!!.dismiss()
            }
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) e.printStackTrace()
        }
    }

    override fun onReady(path: String?, which : Int,docName:String?) {
        if (which == 1) {
            AndroidNetworking.upload(SIGNED_DOCUMENT)
                .addMultipartFile("signed_document", File(path))
                .addMultipartParameter("document_type", "signed_document")
                .addHeaders(
                    "Authorization",
                    "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
                )
                .setPriority(Priority.HIGH)
                .setTag("UPDATE_DOCUMENT_FILES")
                .build()
                .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }
                .getAsObject(
                    UpdateDocumentResponse::class.java,
                    object : ParsedRequestListener<UpdateDocumentResponse?> {
                        override fun onResponse(response: UpdateDocumentResponse?) {
                            documentUri = null
                            Log.e(
                                "image",
                                "onResponse:${
                                    response
                                        ?.message
                                } ",
                            )
                            response?.message?.let {
                                Toast.makeText(requireActivity(), it, Toast.LENGTH_SHORT).show()
                            }
                            hideLoading()
                            dismiss()
                        }

                        override fun onError(anError: ANError) {
                            hideLoading()
                            anError.message?.let { Log.e("image", "onError:$it ") }
                        }
                    })
        }else{
            AndroidNetworking.upload(UPDATE_DOCUMENT)
                .addMultipartFile("image", File(filePath))
                .addMultipartParameter("document_type", "signed_document")
                .addHeaders(
                    "Authorization",
                    "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
                )
                .setPriority(Priority.HIGH)
                .setTag("UPDATE_DOCUMENT")
                .build()
                .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }
                .getAsObject(
                    UpdateDocumentResponse::class.java,
                    object : ParsedRequestListener<UpdateDocumentResponse?> {
                        override fun onResponse(response: UpdateDocumentResponse?) {
                            filePath = null;
                            Log.e(
                                "image",
                                "onResponse:${
                                    response
                                        ?.message
                                } ",
                            )

                            response?.message?.let {
                                Toast.makeText(requireActivity(), it, Toast.LENGTH_SHORT).show()
                            }
                            hideLoading()
                            dismiss()
                        }

                        override fun onError(anError: ANError) {
                            hideLoading()
                            anError.message?.let { Log.e("image", "onError:$it ") }
                        }
                    })
        }
    }
}