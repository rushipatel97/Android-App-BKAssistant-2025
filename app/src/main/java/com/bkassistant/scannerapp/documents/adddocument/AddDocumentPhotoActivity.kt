package com.bkassistant.scannerapp.documents.adddocument

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityClickDocumentPhotoBinding
import com.bkassistant.scannerapp.documents.getdocument.GetDocumentsActivity
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.updatedocument.UpdateDocumentResponse
import com.bkassistant.scannerapp.scan.ScanActivity
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.PERMISSIONS
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPDATE_DOCUMENT
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class AddDocumentPhotoActivity : BaseActivity() {

    lateinit var activityClickDocumentPhotoBinding: ActivityClickDocumentPhotoBinding
    var outputFileUri: Uri? = null
    var documentsListItem: DocumentListDatum? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        activityClickDocumentPhotoBinding =
            ActivityClickDocumentPhotoBinding.inflate(layoutInflater)
        setContentView(activityClickDocumentPhotoBinding.root)

        val intent = intent
        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            documentsListItem.let {
                activityClickDocumentPhotoBinding.titleName.text = documentsListItem!!.title
            }
        }
        imageDeleted()

        activityClickDocumentPhotoBinding.addImage.setOnClickListener {
            captureImage()
        }

        activityClickDocumentPhotoBinding.cancelDetails.setOnClickListener {
            captureImage()
        }

        activityClickDocumentPhotoBinding.back.setOnClickListener {
            finish()
        }

        activityClickDocumentPhotoBinding.submitDetails.setOnClickListener {
            if (isNetworkConnected(this)) {
                uploadDetailsWS()
            } else {
                showToast(resources.getString(R.string.internet_not_available))
            }
        }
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
        startForResult.launch(Intent(this, ScanActivity::class.java))
    }

    val startForResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intent = result.data
                val extras = intent?.extras
                outputFileUri = Uri.parse(extras?.getString("filepath"))
                outputFileUri?.let {
                    activityClickDocumentPhotoBinding.profileImage.setImageURI(outputFileUri)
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
        activityClickDocumentPhotoBinding.profileImage.visibility = View.VISIBLE
        activityClickDocumentPhotoBinding.bottomDetails.visibility = View.VISIBLE
        activityClickDocumentPhotoBinding.addImage.visibility = View.GONE
    }

    private fun imageDeleted() {
        outputFileUri = null
        activityClickDocumentPhotoBinding.profileImage.visibility = View.GONE
        activityClickDocumentPhotoBinding.bottomDetails.visibility = View.GONE
        activityClickDocumentPhotoBinding.addImage.visibility = View.VISIBLE
    }

    private fun uploadDetailsWS() {

        showLoading()
        val fileRealPath = outputFileUri?.let { getRealPathFromURI(it) } ?: ""

        AndroidNetworking.upload(UPDATE_DOCUMENT)
            .addMultipartFile("image", File(fileRealPath))
            .addMultipartParameter("document_type", documentsListItem?.type ?: "")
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
                        hideLoading()
                        successAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successAPI(response: UpdateDocumentResponse?) {
        response?.let {
            if (response.status!!) {
                val mainIntent = Intent(this, GetDocumentsActivity::class.java)
                mainIntent.putExtra("documentsListItem", documentsListItem)
                startActivity(mainIntent)
                finishAffinity()
            } else {
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }

}