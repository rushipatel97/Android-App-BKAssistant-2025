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
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.barcode.BarcodePreviewActivity
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityClickDlPhotoBinding
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.scan.ScanActivity
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.PERMISSIONS
import com.google.android.material.dialog.MaterialAlertDialogBuilder


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class AddDLPhotoActivity : BaseActivity() {

    lateinit var activityClickPhotoBinding: ActivityClickDlPhotoBinding
    var outputFileUri: Uri? = null
    var documentsListItem: DocumentListDatum? = null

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

        activityClickPhotoBinding.addImage.setOnClickListener {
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
    }

    private fun imageDeleted() {
        outputFileUri = null
        activityClickPhotoBinding.profileImage.visibility = View.GONE
        activityClickPhotoBinding.bottomDetails.visibility = View.GONE
        activityClickPhotoBinding.addImage.visibility = View.VISIBLE
    }

}