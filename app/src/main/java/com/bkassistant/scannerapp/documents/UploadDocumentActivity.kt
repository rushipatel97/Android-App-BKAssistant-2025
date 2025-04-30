package com.bkassistant.scannerapp.documents


import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.AdapterView
import android.widget.MediaController
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import coil.load
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.ScannerApplication
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.crop.CropScreen
import com.bkassistant.scannerapp.crop.NewCropActivity
import com.bkassistant.scannerapp.databinding.ActivityUploadDocumentBinding
import com.bkassistant.scannerapp.databinding.OpenInformationBinding
import com.bkassistant.scannerapp.documents.getdocument.GetDocumentsActivity
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.OCRResponse
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.configuration.ConfigurationState
import com.bkassistant.scannerapp.model.documentslist.AutoLoanCompanyListData
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.documentslist.DocumentsMainResponse
import com.bkassistant.scannerapp.model.documentslist.MortgageLoanCompanyListData
import com.bkassistant.scannerapp.model.updatedocument.UpdateDocumentResponse
import com.bkassistant.scannerapp.model.updatedocument.UpdateSettingsDocumentResponse
import com.bkassistant.scannerapp.scanner.ViewerActivity
import com.bkassistant.scannerapp.utils.BkOcrLogics
import com.bkassistant.scannerapp.utils.BkUtils
import com.bkassistant.scannerapp.utils.CONFIGURATION
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConversionUtil
import com.bkassistant.scannerapp.utils.CustomSpinnerAdapter
import com.bkassistant.scannerapp.utils.DOCUMENTS_LIST
import com.bkassistant.scannerapp.utils.FileHelper
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPDATE_DOCUMENT
import com.bkassistant.scannerapp.utils.UPDATE_SETTING
import com.bumptech.glide.Glide
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.livinglifetechway.quickpermissions_kotlin.runWithPermissions
//import droidninja.filepicker.FilePickerConst
import java.io.File


class UploadDocumentActivity : BaseActivity(), ConversionUtil.PdfReady {
    lateinit var uploadDocumentBinding: ActivityUploadDocumentBinding
    private var configurationStateList: List<ConfigurationState> = arrayListOf()
    private var autoLoanCompanyList: ArrayList<AutoLoanCompanyListData> = arrayListOf()
    private var mortgageLoanCompanyList: ArrayList<MortgageLoanCompanyListData> = arrayListOf()
    lateinit var companyArrayList: ArrayList<String>
    private var documentsListItem: DocumentListDatum? = null
    private var autoLoanCompanyName: String? = ""
    private var autoLoanCompanyAddress: String? = ""
    private var autoLoanCompanyCity: String? = ""
    private var autoLoanCompanyState: String? = ""
    private var autoLoanCompanyZip: String? = ""
    private var selectedIdentificationNo = "0"
    private var isCalledByAPi: Boolean = false
    private var propertyInt = 0
    private var documentType = ""
    private var filePathFromShare = ""
    private var isFromGetDocument: Boolean = false
    private var outputFileUri: Uri? = null
    var photoFile: File? = null
    var configurationImage: String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        uploadDocumentBinding = ActivityUploadDocumentBinding.inflate(layoutInflater)
        setContentView(uploadDocumentBinding.root)
        uploadDocumentBinding.backIv.setOnClickListener {
            val mainIntent = Intent(this, HomeActivity::class.java)
            startActivity(mainIntent)
            finishAffinity()
        }
        setUpUi()
    }
    override fun onBackPressed() {
        super.onBackPressed()
        val mainIntent = Intent(this, HomeActivity::class.java)
        startActivity(mainIntent)
        finishAffinity()
    }

    private fun setUpUi() {
        val intent = intent
        if (intent.hasExtra("documentsListItem")) {
            documentsListItem =
                intent.getSerializableExtra("documentsListItem") as DocumentListDatum?
            getDocumentsListWS()
            setAutoLoanCheckBox()
            setDocumentPicker()
            setScanDocument()
            Glide.with(this).load(R.drawable.auto_statements_v2)
                .into(uploadDocumentBinding.sampleDlImg)
            if (documentsListItem!!.type!!.contains("pre-filling bankruptcy",true)){
                uploadDocumentBinding.instructionLayout.visibility = View.VISIBLE
            }
            val config = SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)
            if (!config?.scanner_guide_images.isNullOrEmpty()) {
                val matchingItem = config?.scanner_guide_images?.find { it.type == documentsListItem!!.type }
                if (matchingItem != null) {
                    // If a match is found, get the corresponding URL
                    configurationImage = matchingItem.image?.ifEmpty { "No available" }
                    println("Found matching type '${documentsListItem!!.type}'. URL: $configurationImage")
                } else {
                    println("No match found for type '${documentsListItem!!.type}'.")
                }
            }  }
        uploadDocumentBinding.btnSeeHow.setOnClickListener{
            guideDialog()
        }
        uploadDocumentBinding.cancelDetails.setOnClickListener {
            captureImage()
        }

        uploadDocumentBinding.submitDetails.setOnClickListener {
            startSubmitUploadTask()
        }

        if (intent.hasExtra("filePathFromShare")) {
            filePathFromShare = intent.getStringExtra("filePathFromShare").toString()
            if (filePathFromShare != null && filePathFromShare.isNotEmpty()) {
                if (filePathFromShare.contains(".pdf")) {
                    setPdfRelatedData()
                } else {
                    setImageRelatedData()
                }
                return
            }
        }

        uploadDocumentBinding.spinnerLayout.visibility = View.VISIBLE
        uploadDocumentBinding.scanDocLayout.visibility = View.VISIBLE
        uploadDocumentBinding.btnSeeHow.visibility = View.VISIBLE
        //uploadDocumentBinding.clicktoaddRelative.visibility = View.VISIBLE
        //uploadDocumentBinding.icon.visibility = View.VISIBLE
        uploadDocumentBinding.autoLoansCheckBox.visibility = View.VISIBLE
        //uploadDocumentBinding.sampleDlImg.visibility = View.VISIBLE
        uploadDocumentBinding.documentPicker.visibility = View.VISIBLE


        uploadDocumentBinding.bottomDetails.visibility = View.GONE
        uploadDocumentBinding.editAutoLoanCompanyNameLayout.visibility =
            View.GONE
        uploadDocumentBinding.editAutoLoanStatementDateLayout.visibility =
            View.GONE
        uploadDocumentBinding.editAutoLoanAccountNoLayout.visibility =
            View.GONE
        uploadDocumentBinding.editAutoLoanMonthlyPaymentLayout.visibility =
            View.GONE
        uploadDocumentBinding.editAutoLoanAmountLayout.visibility = View.GONE
        uploadDocumentBinding.editAutoLoanAddressLayout.visibility =
            View.GONE
        uploadDocumentBinding.editAutoLoanCityLayout.visibility = View.GONE
        uploadDocumentBinding.editAutoLoanStateLayout.visibility = View.GONE
        uploadDocumentBinding.editAutoLoanZipLayout.visibility = View.GONE
        uploadDocumentBinding.editAutoLoanPastDueAmountLayout.visibility = View.GONE


        isFromGetDocument = false
        if (intent.hasExtra("isFromGetDocument")) {
            isFromGetDocument = intent.getBooleanExtra("isFromGetDocument", false)

            if (isFromGetDocument!!) {
                uploadDocumentBinding.autoLoansCheckBox.visibility = View.GONE
            }
        }
        if (!isFromGetDocument!!) {
            getVehicles()
        }

        documentsListItem.let {
            uploadDocumentBinding.titleName.text = documentsListItem!!.title
        }

        if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            ) || documentsListItem!!.type!!.contains("Mortgage_Statement")
        ) {

            if (!documentsListItem!!.title.equals(
                    documentsListItem!!.type.toString().replace("_", " ")
                )
            ) {
                if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
                    val temp = documentsListItem!!.type.toString().replace("_", " ")
                    uploadDocumentBinding.titleName.text =
                        temp.substring(
                            0,
                            temp.length - 1
                        ) + "of " + temp.substring(temp.length - 1)
                } else {
                    uploadDocumentBinding.titleName.text =
                        documentsListItem!!.type.toString().replace("_", " ")
                }
            }

            if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
                uploadDocumentBinding.autoLoansCheckBox.text =
                    "I don't have any mortgage loans"
                documentType = BkUtils.Companion.DocumentType.Mortgage_Statement.name

                startVideo(R.raw.mortagage)
            } else {
                uploadDocumentBinding.autoLoansCheckBox.text = "I don't have any auto loans"
                documentType = BkUtils.Companion.DocumentType.Auto_Loan.name

                startVideo(R.raw.autoloan)
            }

            uploadDocumentBinding.autoLoansCheckBox.visibility = View.VISIBLE
        }

        photoFile = File(getExternalFilesDir("img"), "scan.jpg")
        val ocr_required = documentsListItem?.ocrNeeded

        if (ocr_required == true) {
            imageDeleted()
        }
        if (ocr_required == false) {
            viewadded()
        }

    }

    private fun setPdfRelatedData() {
        outputFileUri = Uri.parse(filePathFromShare)
        /* val file = FileHelper.createFileFromUri(this, outputFileUri)
         outputFileUri = file.toUri()*/

        var type = "loan"

        if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                ".png"
            ) == true || outputFileUri!!.path?.contains(
                ".jpeg"
            ) == true
        ) {
            BkOcrLogics().mlkitReader(outputFileUri!!, this@UploadDocumentActivity, type)
        }

        if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                ".png"
            ) == true || outputFileUri!!.path?.contains(
                ".jpeg"
            ) == true
        ) {
            uploadDocumentBinding.profileImage.setImageURI(null)
            uploadDocumentBinding.profileImage.setImageURI(outputFileUri)
        } else {
            if (outputFileUri!!.path.equals("http")) {
                uploadDocumentBinding.pdfView.fromUri(outputFileUri).load()
            } else {
                val file = File(filePathFromShare)
                if (file.exists()) {
                    uploadDocumentBinding.pdfView.fromFile(file).load()
                    Log.e("loadPdfFile", "setPdfRelatedData: ")
                } else {
                    Log.e("loadPdfFile", "fileotFound: " + file.absolutePath)
                }

            }

        }

        imageAdded()
        HomeActivity.filePathFromShare = ""
    }

    private fun setImageRelatedData() {
        //outputFileUri = Uri.parse(filePathFromShare)
        outputFileUri = File(filePathFromShare).toUri()

        var type = "loan"

        if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                ".png"
            ) == true || outputFileUri!!.path?.contains(".jpeg") == true
        ) {
            BkOcrLogics().mlkitReader(outputFileUri!!, this@UploadDocumentActivity, type)
        }

        if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                ".png"
            ) == true || outputFileUri!!.path?.contains(".jpeg") == true
        ) {
            uploadDocumentBinding.profileImage.setImageURI(null)
            uploadDocumentBinding.profileImage.setImageURI(outputFileUri)
        } else {
            uploadDocumentBinding.pdfView.fromUri(outputFileUri).load()
        }

        imageAdded()
        HomeActivity.filePathFromShare = ""
    }

    private fun imageDeleted() {
        outputFileUri = null
        uploadDocumentBinding.profileImage.visibility = View.GONE
        uploadDocumentBinding.bottomDetails.visibility = View.GONE
        uploadDocumentBinding.scanDocLayout.visibility = View.VISIBLE
        uploadDocumentBinding.btnSeeHow.visibility = View.VISIBLE
        //uploadDocumentBinding.clicktoaddRelative.visibility = View.VISIBLE
        //uploadDocumentBinding.icon.visibility = View.VISIBLE
        //uploadDocumentBinding.sampleDlImg.visibility = View.VISIBLE
    }

    private fun viewadded() {
        uploadDocumentBinding.profileImage.visibility = View.GONE
        uploadDocumentBinding.bottomDetails.visibility = View.GONE
        uploadDocumentBinding.scanDocLayout.visibility = View.VISIBLE
        uploadDocumentBinding.btnSeeHow.visibility = View.VISIBLE
        //uploadDocumentBinding.clicktoaddRelative.visibility = View.VISIBLE
        //uploadDocumentBinding.icon.visibility = View.VISIBLE
        //uploadDocumentBinding.sampleDlImg.visibility = View.VISIBLE
    }

    private fun setScanDocument() {
        uploadDocumentBinding.scanDocLayout.setOnClickListener {
            if (uploadDocumentBinding.autoLoansCheckBox.isChecked) {
                uploadDocumentBinding.autoLoansCheckBox.isChecked = false
                return@setOnClickListener
            }

            if (uploadDocumentBinding.companySpinner.selectedItem.equals("Select Company")) {
                showToast("Please select company first")
            } else {
                captureImage()
            }
        }
    }

    private fun captureImage() {
        if (!checkPermission(this)) {
            permissionsSetup()
        } else {
            openActivityForResult()
        }
    }

    private fun permissionsSetup() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsResultCallback.launch(ConstantUtils.PERMISSIONS_TIRAMISU)
        } else {
            permissionsResultCallback.launch(ConstantUtils.PERMISSIONS)
        }
    }

    private val permissionsResultCallback =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            val granted = it.entries.all {
                it.value == true
            }
            if (granted) {
                openActivityForResult()
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ActivityCompat.shouldShowRequestPermissionRationale(
                            this, Manifest.permission.CAMERA
                        ) || ActivityCompat.shouldShowRequestPermissionRationale(
                            this, Manifest.permission.READ_MEDIA_IMAGES
                        )
                    ) {
                        showDialogCamera(resources.getString(R.string.some_req_permissions))
                    } else {
                        explainPermission(resources.getString(R.string.open_settings))
                    }
                } else {
                    if (ActivityCompat.shouldShowRequestPermissionRationale(
                            this, Manifest.permission.CAMERA
                        ) || ActivityCompat.shouldShowRequestPermissionRationale(
                            this, Manifest.permission.READ_EXTERNAL_STORAGE
                        ) || ActivityCompat.shouldShowRequestPermissionRationale(
                            this, Manifest.permission.WRITE_EXTERNAL_STORAGE
                        )
                    ) {
                        showDialogCamera(resources.getString(R.string.some_req_permissions))
                    } else {
                        explainPermission(resources.getString(R.string.open_settings))
                    }
                }
            }
        }

    private fun explainPermission(string: String) {
        MaterialAlertDialogBuilder(this).setTitle(resources.getString(R.string.missing_permission))
            .setMessage(string).setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }.setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                val uri = Uri.fromParts("package", this.packageName, null)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.data = uri
                startActivity(intent)
            }.show()
    }

    private fun showDialogCamera(string: String) {
        MaterialAlertDialogBuilder(this).setTitle(resources.getString(R.string.missing_permission))
            .setMessage(string).setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }.setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                permissionsSetup()
            }.show()
    }

    private fun openActivityForResult() {
        ConstantUtils.isLicenseSSN =
            documentsListItem!!.type!!.contains(ConstantUtils.Co_Debtor_Social_Security_Card) || documentsListItem!!.type!!.contains(
                ConstantUtils.Social_Security_Card
            )
        // startForResult.launch(Intent(this, AppScanActivity::class.java))
        val notGrantedPermissions = requiredPermissionsArray.filter {
            ContextCompat.checkSelfPermission(
                applicationContext, it
            ) != PackageManager.PERMISSION_GRANTED
        }
        if (notGrantedPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, notGrantedPermissions.toTypedArray(), 11)

        } else {
            Log.e("checkCameraLib", "freeCropResult")
            freeCropResult.launch(
                NewCropActivity.getJumpIntent(
                    this@UploadDocumentActivity, false, photoFile, ConstantUtils.isLicenseSSN
                )
            )
        }
    }

    private val freeCropResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                Log.e("checkCameraLib", "complete")

                val intent = result.data
                val extras = intent?.extras
                val savedUri = Uri.fromFile(File(extras?.getString("filepath")))
                if (ConstantUtils.isLicenseSSN || documentsListItem!!.type!!.contains("Auto_Loan") ||
                    documentsListItem!!.type!!.contains("Mortgage_Statement")
                ) {
                    handleScanResult(savedUri.toString())
                } else {
                    Log.e("checkViewActiity", "upload: ")
                    val viewIntent = Intent(this@UploadDocumentActivity, ViewerActivity::class.java)
                    viewIntent.putExtra("fileUri", savedUri.toString())
                    if (documentsListItem!!.type!!.contains(ConstantUtils.Other_Misc_Documents)) {
                        viewIntent.putExtra(
                            ViewerActivity.EXTRA_KEY_OPEN_FORM,
                            ViewerActivity.OTHER_MISC_DOCUMENT_SCAN
                        );
                    }
                    viewResult.launch(viewIntent)
                }

            } else if (result.resultCode == Activity.RESULT_CANCELED) {

            } else {
                Toast.makeText(this, "Failed to load Image", Toast.LENGTH_SHORT).show()
            }
        }
    private val viewResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val path = result.data?.getStringExtra("filepath")
                val docName = result.data?.getStringExtra(ViewerActivity.EXTRA_KEY_DOC_NAME)
                if (path.isNullOrBlank().not()) {
                    handleScanResult(filePath = path!!, isUploadScreenRequired = false)
                    startSubmitUploadTask(docName)
                    return@registerForActivityResult
                }
            } else if ((result.resultCode == Activity.RESULT_CANCELED) ||
                (result.resultCode == Activity.RESULT_FIRST_USER)
            ) {

            } else {
                Toast.makeText(this, "Failed to load Image", Toast.LENGTH_SHORT).show()
            }
        }

    private fun handleScanResult(filePath: String, isUploadScreenRequired: Boolean = true) {
        //outputFileUri = Uri.parse(extras?.getString("filepath"))
        /*if (ConstantUtils.isLicenseSSN) {
            outputFileUri = Uri.parse(filePath)
        } else {
            outputFileUri = Uri.fromFile(File(filePath))
        }*/
        outputFileUri = Uri.parse(filePath)
        ConstantUtils.isLicenseSSN = false

        var type = ""
        if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
            type = "mortgage"
        } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            )
        ) {
            type = "loan"
        } else if (documentsListItem!!.type!!.contains(ConstantUtils.Prior_Year_Tax_Returns)) {
            type = "tax"
        } else if (documentsListItem!!.type!!.contains(ConstantUtils.Prior_Year_Tax_Returns)) {
            type = "tax2"
        } else if (documentsListItem!!.type!!.contains(ConstantUtils.W2_Last_Year) || documentsListItem!!.type!!.contains(
                ConstantUtils.W2_Year_Before
            )
        ) {
            type = "w2Statements"
        }
        BkOcrLogics().mlkitReader(outputFileUri!!, this, type)

        uploadDocumentBinding.profileImage.setImageURI(null)
        uploadDocumentBinding.profileImage.setImageURI(outputFileUri)
        if (isUploadScreenRequired) {
            imageAdded()
        }
    }

    private fun startSubmitUploadTask(docName: String? = null) {
        if (isNetworkConnected(this)) {
            val editedSSN = ""
            val edited_loan_company =
                uploadDocumentBinding.editLoanCompanyName.text.toString()
            val edited_amount_own = uploadDocumentBinding.editLoanAmount.text.toString()
            val edited_account_number =
                uploadDocumentBinding.editLoanAccNo.text.toString()
            val edited_date = uploadDocumentBinding.editStatementDate.text.toString()
            val edited_monthly_payment =
                uploadDocumentBinding.editLoanMonthlyPayment.text.toString()
            val edited_address = uploadDocumentBinding.editLoanAddress.text.toString()
            val edited_city = uploadDocumentBinding.editLoanCity.text.toString()
            val edited_state = uploadDocumentBinding.editLoanState.text.toString()
            val edited_zip = uploadDocumentBinding.editLoanZip.text.toString()
            val edited_past_due_amount =
                uploadDocumentBinding.editLoanPastDueAmount.text.toString()
            val edited_vin_number =
                uploadDocumentBinding.editLoanVinNumber.text.toString()
            val edited_interest_rate = ""

            if (documentsListItem?.type == ConstantUtils.Social_Security_Card) {
               // readTextAPIforSSN(documentsListItem?.type, editedSSN, selectedIdentificationNo)
            }
            if (documentsListItem?.type == ConstantUtils.Co_Debtor_Social_Security_Card) {
               // readTextAPIforSSN(documentsListItem?.type, editedSSN, selectedIdentificationNo)
            }
           /* readTextAPIforAutoLoanDataUpload(
                documentsListItem?.type,
                edited_loan_company,
                edited_amount_own,
                edited_account_number,
                edited_monthly_payment,
                edited_address,
                edited_city,
                edited_state,
                edited_zip,
                edited_past_due_amount,
                ""
            )*/
            //submitDocumentPopup(resources.getString(R.string.are_you_sure), editedSSN)
            if (isNetworkConnected(this)) {
                uploadDetailsWS(editedSSN, docName)
            } else {
                showToast(resources.getString(R.string.internet_not_available))
            }
        } else {
            showToast(resources.getString(R.string.internet_not_available))
        }
    }

    private fun uploadDetailsWS(editedSSN: String, docName: String? = null) {
        showLoading()
        val fileRealPath = outputFileUri?.let { getRealPathFromURI(it) } ?: ""

        Log.e("checkFile", "outputFileUri: " + outputFileUri!!.path)
        Log.e("checkFile", "fileRealPath: " + fileRealPath)

        if (editedSSN.length == 9) {
            ConversionUtil.convertImageToPdf(this, Uri.parse(fileRealPath), 1, docName)
        } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            )
        ) {
            ConversionUtil.convertImageToPdf(this, Uri.parse(fileRealPath), 2, docName)
        } else {
            ConversionUtil.convertImageToPdf(this, Uri.parse(fileRealPath), 3, docName)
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

    private fun setDocumentPicker() {
        uploadDocumentBinding.documentPicker.setOnClickListener {
            if (uploadDocumentBinding.autoLoansCheckBox.isChecked) {
                uploadDocumentBinding.autoLoansCheckBox.isChecked = false
                return@setOnClickListener
            }
            if (uploadDocumentBinding.companySpinner.selectedItem.equals("Select Company")) {
                showToast("Please select company first")
                return@setOnClickListener
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                runWithPermissions(
                    Manifest.permission.CAMERA, Manifest.permission.READ_MEDIA_IMAGES
                ) {
                    //showDialogForGallery()
                    openUploadDocWebView()
                }
            } else {
                runWithPermissions(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) {
                    //showDialogForGallery()
                    openUploadDocWebView()
                }
            }
        }


        /*uploadDocumentBinding.clicktoaddRelative.setOnClickListener {
            uploadDocumentBinding.documentPicker.performClick()
        }*/
    }

    fun showDialogForGallery() {
        val colors = arrayOf("Gallery", "Files")
        val builder: AlertDialog.Builder = AlertDialog.Builder(this)
        builder.setItems(colors) { dialog, which ->
            if (which == 0) {
                ImagePicker.Companion.with(this).galleryOnly().start(122)
            } else {
                selectPDF()
            }
        }
        builder.show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if ((requestCode == 121 || requestCode == 122 || requestCode == 125) && resultCode == Activity.RESULT_OK) {
            if (data != null) {
                if (requestCode == 122) {
                    outputFileUri = data.data!!

                    var isLicenseSSN = false
                    if (documentsListItem!!.type!!.contains(ConstantUtils.Co_Debtor_Social_Security_Card) || documentsListItem!!.type!!.contains(
                            ConstantUtils.Social_Security_Card
                        )
                    ) {
                        isLicenseSSN = true
                    }

                    val mainIntent = Intent(this, CropScreen::class.java)
                    mainIntent.putExtra("outputFileUri", outputFileUri.toString())
                    mainIntent.putExtra("isLicenseSSN", isLicenseSSN)
                    startActivityForResult(mainIntent, 125)
                    return
                } else if (requestCode == 125) {
                    val file = File(data.getStringExtra("uri")!!)
                    outputFileUri = Uri.fromFile(file)
                } else {
                    val docPaths: ArrayList<Uri> = ArrayList()
                    //docPaths.addAll(data.getParcelableArrayListExtra<Uri>(FilePickerConst.KEY_SELECTED_DOCS)!!)

                    if (docPaths.size == 0) {
                        return
                    }
                    outputFileUri = docPaths.get(0)
                }

                var type = "loan"

                if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                        ".png"
                    ) == true || outputFileUri!!.path?.contains(".jpeg") == true
                ) {
                    BkOcrLogics().mlkitReader(outputFileUri!!, this@UploadDocumentActivity, type)
                }

                if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                        ".png"
                    ) == true || outputFileUri!!.path?.contains(".jpeg") == true
                ) {
                    uploadDocumentBinding.profileImage.setImageURI(null)
                    uploadDocumentBinding.profileImage.setImageURI(outputFileUri)
                } else {
                    uploadDocumentBinding.pdfView.fromUri(outputFileUri).load()
                }

                imageAdded()
            }
        }
    }

    private fun selectPDF() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "application/pdf"
        resultLauncher.launch(intent)
    }

    private val resultLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->

            val data = result.data
            if (data != null) {
                val sUri = data.data ?: return@registerForActivityResult

                val docPaths: ArrayList<Uri> = ArrayList()
                docPaths.add(sUri)

                outputFileUri = docPaths[0]
                val file = FileHelper.createFileFromUri(this, outputFileUri)
                outputFileUri = file.toUri()

                var type = "loan"

                if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                        ".png"
                    ) == true || outputFileUri!!.path?.contains(
                        ".jpeg"
                    ) == true
                ) {
                    BkOcrLogics().mlkitReader(outputFileUri!!, this@UploadDocumentActivity, type)
                }

                if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                        ".png"
                    ) == true || outputFileUri!!.path?.contains(
                        ".jpeg"
                    ) == true
                ) {
                    uploadDocumentBinding.profileImage.setImageURI(null)
                    uploadDocumentBinding.profileImage.setImageURI(outputFileUri)
                } else {
                    uploadDocumentBinding.pdfView.fromUri(outputFileUri).load()
                }

                imageAdded()
            }
        }

    private fun imageAdded() {
        uploadDocumentBinding.autoLoansCheckBox.visibility = View.GONE
        if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(".png") == true || outputFileUri!!.path?.contains(
                ".jpeg"
            ) == true
        ) {
            uploadDocumentBinding.profileImage.visibility = View.VISIBLE
            uploadDocumentBinding.pdfView.visibility = View.GONE
        } else {
            uploadDocumentBinding.profileImage.visibility = View.GONE
            uploadDocumentBinding.pdfView.visibility = View.VISIBLE
            Log.e("loadPdfFile", "visiblePdf: ")
        }
        uploadDocumentBinding.spinnerLayout.visibility = View.GONE
        uploadDocumentBinding.scanDocLayout.visibility = View.GONE
        uploadDocumentBinding.btnSeeHow.visibility = View.GONE
        //uploadDocumentBinding.clicktoaddRelative.visibility = View.GONE
        //uploadDocumentBinding.icon.visibility = View.GONE
        uploadDocumentBinding.autoLoansCheckBox.visibility = View.GONE
        uploadDocumentBinding.documentPicker.visibility = View.GONE
        uploadDocumentBinding.sampleDlImg.visibility = View.GONE
        uploadDocumentBinding.sampleDlImg2.visibility = View.GONE


        if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
            uploadDocumentBinding.editInterestRateLayout.visibility = View.GONE
        }
        Log.e("checkFile", "UploadDocument: " )

        if (HomeActivity.filePathFromShare.isNotEmpty() && (!documentsListItem!!.type!!.contains("Mortgage_Statement")
                    && !documentsListItem!!.type!!.contains("Auto_Loan"))
        ) {
            uploadDocumentBinding.bottomDetails.visibility = View.VISIBLE
            uploadDocumentBinding.editAutoLoanCompanyNameLayout.visibility =
                View.GONE
            uploadDocumentBinding.editAutoLoanStatementDateLayout.visibility =
                View.GONE
            uploadDocumentBinding.editAutoLoanAccountNoLayout.visibility =
                View.GONE
            uploadDocumentBinding.editAutoLoanMonthlyPaymentLayout.visibility =
                View.GONE
            uploadDocumentBinding.editAutoLoanAmountLayout.visibility = View.GONE
            uploadDocumentBinding.editAutoLoanAddressLayout.visibility =
                View.GONE
            uploadDocumentBinding.editAutoLoanCityLayout.visibility = View.GONE
            uploadDocumentBinding.editAutoLoanStateLayout.visibility = View.GONE
            uploadDocumentBinding.editAutoLoanZipLayout.visibility = View.GONE
            uploadDocumentBinding.editAutoLoanPastDueAmountLayout.visibility =
                View.GONE
        } else {
            uploadDocumentBinding.bottomDetails.visibility = View.VISIBLE
           /* uploadDocumentBinding.bottomDetails.visibility = View.VISIBLE
            uploadDocumentBinding.editAutoLoanCompanyNameLayout.visibility =
                View.VISIBLE*/
            uploadDocumentBinding.editAutoLoanStatementDateLayout.visibility =
                View.GONE
           /* uploadDocumentBinding.editAutoLoanAccountNoLayout.visibility =
                View.VISIBLE
            uploadDocumentBinding.editAutoLoanMonthlyPaymentLayout.visibility =
                View.VISIBLE
            uploadDocumentBinding.editAutoLoanAmountLayout.visibility = View.VISIBLE
            uploadDocumentBinding.editAutoLoanAddressLayout.visibility =
                View.VISIBLE
            uploadDocumentBinding.editAutoLoanCityLayout.visibility = View.VISIBLE
            uploadDocumentBinding.editAutoLoanStateLayout.visibility = View.VISIBLE
            uploadDocumentBinding.editAutoLoanZipLayout.visibility = View.VISIBLE
            uploadDocumentBinding.editAutoLoanPastDueAmountLayout.visibility =
                View.VISIBLE*/
        }


        getProfileSetupWS()
        showLoading()
    }

    private fun getProfileSetupWS() {
        showLoading()
        AndroidNetworking.get(CONFIGURATION).addHeaders(
            "Authorization",
            "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
        )
            .setTag("CONFIGURATION").setPriority(Priority.MEDIUM).build()
            .getAsObject(
                ConfigurationMainResponse::class.java,
                object : ParsedRequestListener<ConfigurationMainResponse?> {
                    override fun onResponse(response: ConfigurationMainResponse?) {
                        hideLoading()
                        successConfigurationAPI(response)
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun successConfigurationAPI(response: ConfigurationMainResponse?) {
        response?.let {
            if (response.status!!) {
                response.states?.let {
                    configurationStateList = response.states!!
                }
            }
            SharedData.saveObject(ConstantUtils.Configuration_Object, response)
        }
    }

    private fun getVehicles() {
        AndroidNetworking.get(UPDATE_SETTING).addHeaders(
            "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
        ).setPriority(Priority.HIGH).setTag("UPDATE_SETTING").build()
            .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }.getAsObject(
                UpdateSettingsDocumentResponse::class.java,
                object : ParsedRequestListener<UpdateSettingsDocumentResponse?> {
                    override fun onResponse(response: UpdateSettingsDocumentResponse?) {
                        hideLoading()

                        val s = response?.data.toString()
                        val notowned = s.replace("_", " ")
                        SharedData.saveString(ConstantUtils.NOOWNED, s)

                        if (documentsListItem?.title!! in notowned) {
                            propertyInt = 1
                            isCalledByAPi = true
                            uploadDocumentBinding.autoLoansCheckBox.isChecked = true
                        } else {
                            propertyInt = 0
                        }
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun setAutoLoanCheckBox() {
        uploadDocumentBinding.autoLoansCheckBox.setOnCheckedChangeListener { _, isChecked ->
            documentType = documentsListItem!!.title!!
            if (isCalledByAPi) {
                isCalledByAPi = false
                return@setOnCheckedChangeListener
            }
            propertyInt = if (isChecked) {
                1
            } else {
                0
            }
            var message = ""
            if (isChecked) {
                propertyInt = 1
                if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
                    message = "Are you sure you don't have any mortgage loans?"
                } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                        "Other_Loan"
                    )
                ) {
                    message = "Are you sure you don't have auto loans?"
                } else if (documentsListItem!!.type!!.contains(ConstantUtils.Vehicle_Registration)) {
                    message = "Are you sure you don't have any vehicles?"
                } else if (documentsListItem!!.type!!.contains(ConstantUtils.W2_Last_Year)) {
                    message = "Are you sure you don't have any W-2 last year documents?"
                } else if (documentsListItem!!.type!!.contains(ConstantUtils.W2_Year_Before)) {
                    message = "Are you sure you don't have any W-2 year before documents?"
                } else if (documentsListItem!!.type!!.contains(ConstantUtils.Insurance_Documents)) {
                    message = "Are you sure you don't have any insurance documents?"
                } else if (documentsListItem!!.type!!.contains(ConstantUtils.Last_Year_Tax_Returns)) {
                    message = "Are you sure you don't have any last year tax returns?"
                } else if (documentsListItem!!.type!!.contains(ConstantUtils.Prior_Year_Tax_Returns)) {
                    message = "Are you sure you don't have any prior year tax returns?"
                }
            } else {
                propertyInt = 0
                message =
                    "Are you sure you want to deselect \"" + uploadDocumentBinding.autoLoansCheckBox.text + "\""
            }
            AlertDialog.Builder(this).setTitle("Confirmation").setMessage(message)
                .setCancelable(false).setPositiveButton("Confirm") { dialog, which ->
                    noLoanVehichle()
                    if (propertyInt == 0) {
                        showToast("You have successfully deselected \"" + uploadDocumentBinding.autoLoansCheckBox.text + "\"")
                    }
                }.setNegativeButton("Cancel") { dialog, which ->
                    isCalledByAPi = true
                    uploadDocumentBinding.autoLoansCheckBox.isChecked =
                        !uploadDocumentBinding.autoLoansCheckBox.isChecked
                }.show()

        }
    }

    private fun noLoanVehichle() {
        val s = documentType.replace(" ", "_")

        val anbuilder = AndroidNetworking.post(UPDATE_SETTING).addBodyParameter("document_type", s)
            .addBodyParameter("not_own", propertyInt.toString()).addHeaders(
                "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            ).setPriority(Priority.HIGH).setTag("UPDATE_SETTING")

        anbuilder.build().setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }
            .getAsObject(UpdateSettingsDocumentResponse::class.java,
                object : ParsedRequestListener<UpdateSettingsDocumentResponse?> {
                    override fun onResponse(response: UpdateSettingsDocumentResponse?) {
                        ScannerApplication.isLoaded = true
                        hideLoading()
                        if (propertyInt == 1) {
                            finish()
                        }
                    }

                    override fun onError(anError: ANError) {
                        hideLoading()
                        anError.message?.let { showToast(it) }
                    }
                })
    }

    private fun getDocumentsListWS() {
        showLoading()
        AndroidNetworking.get(DOCUMENTS_LIST).addHeaders(
            "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
        ).setTag("DOCUMENTS_LIST").setPriority(Priority.HIGH).build().getAsObject(
            DocumentsMainResponse::class.java,
            object : ParsedRequestListener<DocumentsMainResponse?> {
                override fun onResponse(response: DocumentsMainResponse?) {
                    successDocumentsListAPI(response)
                }

                override fun onError(anError: ANError) {
                    hideLoading()
                    anError.message?.let { showToast(it) }
                }
            })
    }

    private fun successDocumentsListAPI(response: DocumentsMainResponse?) {
        response?.let {
            if (response.status) {
                response.data?.let {
                    autoLoanCompanyList =
                        ArrayList(response.data!!.documents?.auto_loan_companies!!)
                    hideLoading()
                    showSelectCompanyDropdown(1)
                }
                response.data?.let {
                    mortgageLoanCompanyList =
                        ArrayList(response.data!!.documents?.mortgage_loan_companies!!)
                    showSelectCompanyDropdown(2)
                    hideLoading()
                }
            } else {
                hideLoading()
                showToast(response.message)

            }
        }
    }

    private fun showSelectCompanyDropdown(which: Int) {
        var companyNameList: ArrayList<String?> = ArrayList()

        lateinit var autoLoan: AutoLoanCompanyListData
        lateinit var mortLoan: MortgageLoanCompanyListData

        if (which == 1 && documentsListItem!!.type!!.contains("Mortgage_Statement")) {
            return
        } else if (which == 2 && !documentsListItem!!.type!!.contains("Mortgage_Statement")) {
            return
        }

        if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
            for (aL in mortgageLoanCompanyList) {
                if (aL.mortgage_name!!.contains("Not Listed", true)) {
                    mortLoan = aL
                    mortgageLoanCompanyList.remove(aL)
                    break
                }
            }
            companyNameList = ArrayList(mortgageLoanCompanyList.map { it.mortgage_name })
            companyNameList.sortWith(compareBy { it })

            mortgageLoanCompanyList.add(mortLoan)
            companyNameList.add(mortLoan.mortgage_name)
        } else {
            for (aL in autoLoanCompanyList) {
                if (aL.alcomp_name!!.contains("Not Listed", true)) {
                    autoLoan = aL
                    autoLoanCompanyList.remove(aL)
                    break
                }
            }
            companyNameList = ArrayList(autoLoanCompanyList.map { it.alcomp_name })
            companyNameList.sortWith(compareBy { it })

            autoLoanCompanyList.add(autoLoan)
            companyNameList.add(autoLoan.alcomp_name)
        }

        companyNameList.add(0, "Select Company")
        val arrayAdapter =
            CustomSpinnerAdapter(this, R.layout.custom_spinner_item, companyNameList)
        uploadDocumentBinding.companySpinner.adapter = arrayAdapter
        uploadDocumentBinding.spinnerTvHint.visibility = View.GONE
        uploadDocumentBinding.companySpinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?, view: View?, position: Int, id: Long
                ) {
                    if (position > 0) {
                        val tempPosition = position - 1

                        if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {

                            autoLoanCompanyName =
                                mortgageLoanCompanyList[tempPosition].mortgage_name
                            autoLoanCompanyAddress =
                                mortgageLoanCompanyList.get(tempPosition).mortgage_address
                            autoLoanCompanyCity =
                                mortgageLoanCompanyList.get(tempPosition).mortgage_city
                            autoLoanCompanyState =
                                mortgageLoanCompanyList.get(tempPosition).mortgage_state
                            autoLoanCompanyZip =
                                mortgageLoanCompanyList.get(tempPosition).mortgage_zip
                        } else {
                            autoLoanCompanyName = autoLoanCompanyList.get(tempPosition).alcomp_name
                            autoLoanCompanyAddress =
                                autoLoanCompanyList.get(tempPosition).alcomp_address
                            autoLoanCompanyCity = autoLoanCompanyList.get(tempPosition).alcomp_city
                            autoLoanCompanyState =
                                autoLoanCompanyList.get(tempPosition).alcomp_state
                            autoLoanCompanyZip = autoLoanCompanyList.get(tempPosition).alcomp_zip
                        }
                    }
                }

                override fun onNothingSelected(parent: AdapterView<*>?) {
                    // Handle the case where nothing is selected
                }
            }
    }

    override fun onReady(path: String?, which: Int, docName: String?) {
        Log.e("checkFile", "path: " + path)
        Log.e("checkFile", "which: " + which)
        Log.e("checkFile", "docName: " + docName)

        if (which == 1) {
            Log.i("dsfasdfadsfdsf", "request which 1 document_type  ${documentsListItem?.type}")
            AndroidNetworking.upload(UPDATE_DOCUMENT).addMultipartFile("image", File(path!!))
                .addMultipartParameter("document_type", documentsListItem?.type ?: "")
                .addHeaders(
                    "Authorization",
                    "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
                ).setPriority(Priority.HIGH)
                .setTag("UPDATE_DOCUMENT").build().setUploadProgressListener { _: Long, _: Long -> }
                .getAsObject(
                    UpdateDocumentResponse::class.java,
                    object : ParsedRequestListener<UpdateDocumentResponse?> {
                        override fun onResponse(response: UpdateDocumentResponse?) {
                            hideLoading()
                            Log.e("this call for upload succeeded", "yes")
                            Log.i("dsfasdfadsfdsf", "success which 1 $response")
                            successAPI(response)
                        }

                        override fun onError(anError: ANError) {
                            Log.i("dsfasdfadsfdsf", "error which 1 ${anError}")

                            hideLoading()
                            anError.message?.let { showToast(it) }
                        }
                    })
        } else if (which == 2) {
            AndroidNetworking.upload(UPDATE_DOCUMENT).addMultipartFile("image", File(path))
                .addMultipartParameter("document_type", documentsListItem?.type ?: "")
                .addHeaders(
                    "Authorization",
                    "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
                ).setPriority(Priority.HIGH)
                .setTag("UPDATE_DOCUMENT").build()
                .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }
                .getAsObject(
                    UpdateDocumentResponse::class.java,
                    object : ParsedRequestListener<UpdateDocumentResponse?> {
                        override fun onResponse(response: UpdateDocumentResponse?) {
                            Log.i("dsfasdfadsfdsf", "success which 2 $response")

                            hideLoading()
                            successAPI(response)
                        }

                        override fun onError(anError: ANError) {
                            Log.i("dsfasdfadsfdsf", "error which 2 ${anError}")

                            hideLoading()
                            anError.message?.let { showToast(it) }
                        }
                    })
        } else if (which == 3) {
            Log.e("loadPdfFile", "path: " + path)
            Log.e("loadPdfFile", "type: " + documentsListItem?.type)

            val builder =
                AndroidNetworking.upload(UPDATE_DOCUMENT).addMultipartFile("image", File(path!!))
                    .addMultipartParameter("document_type", documentsListItem?.type ?: "")
            if (docName.isNullOrBlank().not() && documentsListItem!!.type!!.contains(
                    ConstantUtils.Other_Misc_Documents
                )
            ) {
                builder.addMultipartParameter("document_name", docName)
            }
            builder
                .addHeaders(
                    "Authorization",
                    "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
                ).setPriority(Priority.HIGH)
                .setTag("UPDATE_DOCUMENT").build()
                .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }
                .getAsObject(
                    UpdateDocumentResponse::class.java,
                    object : ParsedRequestListener<UpdateDocumentResponse?> {
                        override fun onResponse(response: UpdateDocumentResponse?) {
                            Log.i("dsfasdfadsfdsf", "error which 3 $response")

                            hideLoading()
                            successAPI(response)
                        }

                        override fun onError(anError: ANError) {
                            Log.i("dsfasdfadsfdsf", "error which 3 ${anError}")

                            hideLoading()
                            Log.e("loadPdfFile", "onReadyError: " + anError.message)
                            anError.message?.let { showToast(it) }
                        }
                    })
        }
    }

    private fun successAPI(response: UpdateDocumentResponse?) {
        response?.let {
            hideLoading()
            if (response.status!!) {
                if (documentsListItem!!.type.equals(ConstantUtils.Social_Security_Card) || documentsListItem!!.type.equals(
                        ConstantUtils.Co_Debtor_Social_Security_Card
                    )
                ) {
                    val mainIntent = Intent(this, HomeActivity::class.java)
                    mainIntent.flags =
                        Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(mainIntent)
                    hideLoading()
                    finishAffinity()
                } else {
                    val mainIntent = Intent(this, GetDocumentsActivity::class.java)
                    mainIntent.putExtra("documentsListItem", documentsListItem)
                    startActivity(mainIntent)
                    hideLoading()
                    finishAffinity()
                }
            } else {
                Log.e("loadPdfFile", "successAPI: " + response.message)
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }

    fun setData(ocrResponse: OCRResponse?) {
        if (ocrResponse != null) {
            if (uploadDocumentBinding.companySpinner.selectedItem != null) {
                var name = uploadDocumentBinding.companySpinner.selectedItem.toString()
                if (name == "Mortgage Holder not listed above") {
                    name = ocrResponse.serviceName
                }

                val address = autoLoanCompanyAddress.toString()
                val city = autoLoanCompanyCity.toString()
                val state = autoLoanCompanyState.toString()
                val zip = autoLoanCompanyZip.toString()

                editAutoLoanDocument(
                    name,
                    ocrResponse.accountNumber,
                    ocrResponse.loanTotalAmount,
                    ocrResponse.interestRate,
                    ocrResponse.monthlyPayment,
                    ocrResponse.pastDueAmount,
                    ocrResponse.statementDate,
                    address,
                    city,
                    state,
                    zip,
                    ""
                )
            }


        }

    }

    private fun editAutoLoanDocument(
        companyName: String,
        accountNo: String,
        loanAmount: String,
        interestRate: String,
        monthlyPayment: String,
        pastDueAmount: String,
        loanDate: String,
        address: String,
        city: String,
        state: String,
        zip: String,
        vinNumber: String
    ) {
        uploadDocumentBinding.editLoanCompanyName.setText(companyName)
        uploadDocumentBinding.editLoanAccNo.setText(accountNo)
        uploadDocumentBinding.editLoanAmount.setText(loanAmount)
        uploadDocumentBinding.editLoanMonthlyPayment.setText(monthlyPayment)
        uploadDocumentBinding.editLoanPastDueAmount.setText(pastDueAmount)
        uploadDocumentBinding.editStatementDate.setText(loanDate)
        uploadDocumentBinding.editLoanAddress.setText(address)
        uploadDocumentBinding.editLoanCity.setText(city)
        uploadDocumentBinding.editLoanState.text = state
        uploadDocumentBinding.editLoanZip.setText(zip)
        uploadDocumentBinding.editLoanVinNumber.setText(vinNumber)

        if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
            uploadDocumentBinding.editInterestRate.setText(interestRate)
        }
        hideLoading()
    }

    private fun openUploadDocWebView() {
        if (SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link == null ||
            SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link == ""
        ) {
            showToast("Please log-in to the application again to use this feature.")
            return
        }
        val loadURL= "${SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link}?document_type=${documentsListItem?.type}"
        println("URL==>$loadURL")
        val intent = Intent(this, WebviewActivity::class.java)
        intent.putExtra("title", "Document Upload")
        intent.putExtra("url", loadURL)
        startActivity(intent)
       /* val intent = Intent(this, WebviewActivity::class.java)
        intent.putExtra("title", "Document Upload")
        intent.putExtra(
            "url",
            SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link
        )
        startActivity(intent)*/
    }

    private fun startVideo(videoRaw: Int) {

        lateinit var video: Uri

        if (documentsListItem!!.is_attorney_doc == 1) {
            video = Uri.parse("android.resource://$packageName/" + R.raw.attorney)
        } else {
            video = Uri.parse("android.resource://$packageName/$videoRaw")
        }

        uploadDocumentBinding.videoView.setMediaController(MediaController(this))
        uploadDocumentBinding.videoView.setVideoURI(video);
        uploadDocumentBinding.sampleDlImg2.visibility = View.VISIBLE
        uploadDocumentBinding.videoView.visibility = View.VISIBLE
        Handler(Looper.getMainLooper()).postDelayed(
            {
                uploadDocumentBinding.videoView.start();
            }, 300
        )
        uploadDocumentBinding.videoView.setOnPreparedListener { mp ->
            mp.isLooping = true // Optionally enable internal looping
        }
    }

    private fun guideDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        // Use ViewBinding to inflate layout
        val binding = OpenInformationBinding.inflate(LayoutInflater.from(this))
        dialog.setContentView(binding.root)
        dialog.setCancelable(false) // Prevent dismissing by clicking outside
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        binding.imgCertification.load(configurationImage) {
            listener(
                onStart = {
                    // Show progress bar when loading starts
                    binding.progressLayout.visibility = View.VISIBLE
                },
                onSuccess = { _, _ ->
                    // Hide progress bar when image is successfully loaded
                    binding. progressLayout.visibility = View.GONE
                },
                onError = { _, _ ->
                    // Hide progress bar if loading fails
                    binding.progressLayout.visibility = View.GONE
                })
        }
        // Handle the button click inside the dialog
        binding.imgCancel.setOnClickListener {
            dialog.dismiss() // Close the dialog
        }
        // Show the dialog
        dialog.show()
    }
}