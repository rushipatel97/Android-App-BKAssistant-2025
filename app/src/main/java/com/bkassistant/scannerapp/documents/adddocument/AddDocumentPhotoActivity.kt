package com.bkassistant.scannerapp.documents.adddocument

//import droidninja.filepicker.FilePickerConst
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
import android.text.Html
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.UnderlineSpan
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.MediaController
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.net.toUri
import coil.load
import com.addisonelliott.segmentedbutton.SegmentedButtonGroup
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.CustomSpinnerForEmpAdapter
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.ScannerApplication
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.crop.CropScreen
import com.bkassistant.scannerapp.crop.NewCropActivity
import com.bkassistant.scannerapp.databinding.ActivityClickDocumentPhotoBinding
import com.bkassistant.scannerapp.databinding.GuideDialogBinding
import com.bkassistant.scannerapp.databinding.OpenInformationBinding
import com.bkassistant.scannerapp.databinding.TaxDialogBinding
import com.bkassistant.scannerapp.documents.WebviewActivity
import com.bkassistant.scannerapp.documents.adapter.AutoLoanCompanyAdapter
import com.bkassistant.scannerapp.documents.adapter.MortgageLoanCompanyAdapter
import com.bkassistant.scannerapp.documents.getdocument.GetDocumentsActivity
import com.bkassistant.scannerapp.home.HomeActivity
import com.bkassistant.scannerapp.model.DebterPayCheckData
import com.bkassistant.scannerapp.model.OCRResponse
import com.bkassistant.scannerapp.model.PayDates
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.configuration.ConfigurationState
import com.bkassistant.scannerapp.model.configuration.ScannerGuideImage
import com.bkassistant.scannerapp.model.documentslist.AutoLoanCompanyListData
import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.bkassistant.scannerapp.model.documentslist.DocumentsMainResponse
import com.bkassistant.scannerapp.model.documentslist.MortgageLoanCompanyListData
import com.bkassistant.scannerapp.model.updatedocument.UpdateDocumentResponse
import com.bkassistant.scannerapp.model.updatedocument.UpdateSettingsDocumentResponse
import com.bkassistant.scannerapp.profile.adapter.MyStateListAdapter
import com.bkassistant.scannerapp.scanner.ViewerActivity
import com.bkassistant.scannerapp.utils.BkOcrLogics
import com.bkassistant.scannerapp.utils.BkUtils
import com.bkassistant.scannerapp.utils.CONFIGURATION
import com.bkassistant.scannerapp.utils.ConstantUtils
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Android_test_1
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Android_test_2
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.BK_Questionnaire_edited
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Co_Debtor_Bank_Assistance
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Co_Debtor_Pay_Stubs
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Co_Debtor_Social_Security_Card
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Debtor_Bank_Assistance
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Debtor_Pay_Stubs
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Insurance_Documents
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Just_Added_this_Document_Scanner
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Last_Year_Tax_Returns
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Last_Year_Two_Tax_Returns
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Miscellaneous_Doucments
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Other_Misc_Documents
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Prior_Year_Tax_Returns
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Social_Security_Card
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Vehicle_Registration
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.W2_Last_Year
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.W2_Year_Before
import com.bkassistant.scannerapp.utils.ConversionUtil.PdfReady
import com.bkassistant.scannerapp.utils.ConversionUtil.convertImageToPdf
import com.bkassistant.scannerapp.utils.DOCUMENTS_LIST
import com.bkassistant.scannerapp.utils.FileHelper
import com.bkassistant.scannerapp.utils.SharedData
import com.bkassistant.scannerapp.utils.UPDATE_DOCUMENT
import com.bkassistant.scannerapp.utils.UPDATE_SETTING
import com.bumptech.glide.Glide
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.livinglifetechway.quickpermissions_kotlin.runWithPermissions
import java.io.File


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class AddDocumentPhotoActivity : BaseActivity(), PdfReady {
    private var configurationStateList: List<ConfigurationState> = arrayListOf()
    private var autoLoanCompanyList: List<AutoLoanCompanyListData> = arrayListOf()
    private var mortgageLoanCompanyList: List<MortgageLoanCompanyListData> = arrayListOf()
    private lateinit var activityClickDocumentPhotoBinding: ActivityClickDocumentPhotoBinding
    private var outputFileUri: Uri? = null
    private var documentsListItem: DocumentListDatum? = null
    private var autoLoanCompanyName: String? = ""
    private var autoLoanCompanyAddress: String? = ""
    private var autoLoanCompanyCity: String? = ""
    private var autoLoanCompanyState: String? = ""
    private var autoLoanCompanyZip: String? = ""
    private var selectedIdentificationNo = "0"
    private var isFromGetDocument: Boolean? = false

    private var state: String? = null
    private var isCalledByAPi: Boolean = false
    private var propertyInt = 0
    private var documentType = ""
    private var empSelectedDate = ""
    private var empPayStubSelectedDate = ""
    private lateinit var debtorPayCheckDataList: List<DebterPayCheckData>
    var configurationImage: String? = ""
    var taxReturnStr: Boolean = false

    var photoFile: File? = null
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

                if (documentsListItem!!.type!!.contains(
                        "Pre_Filing_Bankruptcy_Certificate_CCC", true
                    )
                ) {
                    activityClickDocumentPhotoBinding.instructionLayout.visibility = View.VISIBLE
                }
                //activityClickDocumentPhotoBinding.titleName.text = documentsListItem!!.title
                if (documentsListItem!!.type?.equals(Debtor_Pay_Stubs) == true || documentsListItem!!.type?.equals(
                        Co_Debtor_Pay_Stubs
                    ) == true
                ) {
                    val spannableString = SpannableString(documentsListItem!!.title)
                    val startIndex = 0
                    val endIndex = documentsListItem!!.title!!.length

                    // Apply the underline span
                    spannableString.setSpan(
                        UnderlineSpan(), startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                    activityClickDocumentPhotoBinding.titleName.text = spannableString
                } else {
                    activityClickDocumentPhotoBinding.titleName.text = documentsListItem!!.title
                }

            }
            Log.i("sfasfasdfasf", "AddDocumentPhotoActivity " + documentsListItem!!.type!!)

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
                        activityClickDocumentPhotoBinding.titleName.text = temp.substring(
                            0, temp.length - 1
                        ) + "of " + temp.substring(temp.length - 1)
                    } else {
                        activityClickDocumentPhotoBinding.titleName.text =
                            documentsListItem!!.type.toString().replace("_", " ")
                    }
                }

                if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
                    activityClickDocumentPhotoBinding.checkbox.text =
                        "I don't have any mortgage loans"
                    documentType = BkUtils.Companion.DocumentType.Mortgage_Statement.name
                } else {
                    activityClickDocumentPhotoBinding.checkbox.text = "I don't have any auto loans"
                    documentType = BkUtils.Companion.DocumentType.Auto_Loan.name
                }

                activityClickDocumentPhotoBinding.checkbox.visibility = View.VISIBLE

                activityClickDocumentPhotoBinding.documentPicker.visibility = View.VISIBLE

            }
            else if (documentsListItem!!.type!!.contains(Debtor_Pay_Stubs) || documentsListItem!!.type!!.contains(
                    Co_Debtor_Pay_Stubs
                )
            ) {
                activityClickDocumentPhotoBinding.checkbox.gravity = Gravity.START
                activityClickDocumentPhotoBinding.checkbox.visibility = View.GONE
                activityClickDocumentPhotoBinding.checkbox.text =
                    "I did not receive any employment income over the last 7 months"
                activityClickDocumentPhotoBinding.checkbox.textSize = 11f
                activityClickDocumentPhotoBinding.checkbox.gravity = Gravity.CENTER_VERTICAL

                activityClickDocumentPhotoBinding.documentPicker.visibility = View.VISIBLE


                if (documentsListItem!!.type!!.contains(Debtor_Pay_Stubs)) {
                    documentType = BkUtils.Companion.DocumentType.Debtor_Pay_Stubs.name
                } else {
                    documentType = BkUtils.Companion.DocumentType.Co_Debtor_Pay_Stubs.name
                }

                Log.i("sfasfasdfasf", "payStub " + documentsListItem!!.type!!)
            }
            else if (documentsListItem!!.type!!.contains(Vehicle_Registration)) {
                activityClickDocumentPhotoBinding.checkbox.visibility = View.GONE
                activityClickDocumentPhotoBinding.checkbox.text = "I don't have any vehicles"

                activityClickDocumentPhotoBinding.documentPicker.visibility = View.VISIBLE

                documentType = BkUtils.Companion.DocumentType.Vehicle_Registration.name
            }
            else if (documentsListItem!!.type!!.contains(W2_Last_Year)) {
                activityClickDocumentPhotoBinding.checkbox.visibility = View.GONE
                activityClickDocumentPhotoBinding.checkbox.text =
                    "I don't have any W-2 last year documents"

                activityClickDocumentPhotoBinding.documentPicker.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.taxesPicker.visibility = View.VISIBLE
                documentType = BkUtils.Companion.DocumentType.W2_Last_Year.name
            }
            else if (documentsListItem!!.type!!.contains(W2_Year_Before)) {
                activityClickDocumentPhotoBinding.checkbox.visibility = View.GONE
                activityClickDocumentPhotoBinding.checkbox.text =
                    "I don't have any W-2 year before documents"

                activityClickDocumentPhotoBinding.documentPicker.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.taxesPicker.visibility = View.VISIBLE

                documentType = BkUtils.Companion.DocumentType.W2_Year_Before.name
            }
            else if (documentsListItem!!.type!!.contains(Insurance_Documents)) {
                activityClickDocumentPhotoBinding.checkbox.visibility = View.GONE
                activityClickDocumentPhotoBinding.checkbox.text =
                    "I don't have any insurance documents"

                activityClickDocumentPhotoBinding.documentPicker.visibility = View.VISIBLE

                documentType = BkUtils.Companion.DocumentType.Insurance_Documents.name

                startVideo(R.raw.misc)
            }
            else if (documentsListItem!!.type!!.contains(Last_Year_Tax_Returns)) {
                activityClickDocumentPhotoBinding.checkbox.visibility = View.GONE
                activityClickDocumentPhotoBinding.checkbox.text =
                    "I don't have any last year tax returns"

                activityClickDocumentPhotoBinding.documentPicker.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.taxesPicker.visibility = View.VISIBLE

                documentType = BkUtils.Companion.DocumentType.W2_Last_Year.name
            }
            else if (documentsListItem!!.type!!.contains(Prior_Year_Tax_Returns) || documentsListItem!!.type!!.contains(ConstantUtils.Prior_Year_Three_Tax_Returns)) {
                activityClickDocumentPhotoBinding.checkbox.visibility = View.GONE
                activityClickDocumentPhotoBinding.checkbox.text =
                    "I don't have any prior year tax returns"

                activityClickDocumentPhotoBinding.documentPicker.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.taxesPicker.visibility = View.VISIBLE

                documentType = BkUtils.Companion.DocumentType.W2_Year_Before.name
            }
            else if ((documentsListItem!!.type!!.contains(Debtor_Pay_Stubs)) || (documentsListItem!!.type!!.contains(
                    Co_Debtor_Pay_Stubs
                )) || (documentsListItem!!.type!!.contains(
                    Debtor_Bank_Assistance
                )) || (documentsListItem!!.type!!.contains(Co_Debtor_Bank_Assistance))
            ) {
                Log.i("sfasfasdfasf", "Co_Debtor_Pay_Stubs " + documentsListItem!!.type!!)

                if (documentsListItem!!.payroll_login_link == "") {
                    activityClickDocumentPhotoBinding.scrollView.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.scanImg.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.btnSeeHow.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.bottomDetails.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.payStubsView.visibility = View.GONE
                    activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.scanTextView.visibility = View.VISIBLE
                } else {
                    activityClickDocumentPhotoBinding.scrollView.visibility = View.GONE
                    activityClickDocumentPhotoBinding.scanImg.visibility = View.GONE
                    activityClickDocumentPhotoBinding.btnSeeHow.visibility = View.GONE
                    activityClickDocumentPhotoBinding.bottomDetails.visibility = View.GONE
                    activityClickDocumentPhotoBinding.payStubsView.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.GONE
                    activityClickDocumentPhotoBinding.scanTextView.visibility = View.GONE

                    if ((documentsListItem!!.type!!.contains(Debtor_Bank_Assistance)) || (documentsListItem!!.type!!.contains(
                            Co_Debtor_Bank_Assistance
                        ))
                    ) {
                        activityClickDocumentPhotoBinding.textViewPayroll.text =
                            getString(R.string.bank_statement_assistance)
                        activityClickDocumentPhotoBinding.textView4.visibility = View.VISIBLE
                        activityClickDocumentPhotoBinding.textView2.visibility = View.INVISIBLE
                        activityClickDocumentPhotoBinding.textView.text =
                            getString(R.string.bank_assistance_login)
                    }

                    activityClickDocumentPhotoBinding.videoImageView.setOnClickListener {
                        bottomsheetDilog()
                    }
                }

                activityClickDocumentPhotoBinding.loginButton.setOnClickListener {
                    ScannerApplication.isLoaded = true

                    val intnt = Intent(this, WebviewActivity::class.java)
                    intnt.putExtra("title", documentsListItem!!.title)
                    intnt.putExtra("url", documentsListItem!!.payroll_login_link)
                    startActivity(intnt)
                    finish()
                }

            }
            else if ((documentsListItem!!.type!!.contains(Social_Security_Card)) || documentsListItem!!.type!!.contains(
                    Co_Debtor_Social_Security_Card
                )
            ) {
                startVideo(R.raw.ssn)
                activityClickDocumentPhotoBinding.documentPicker.visibility = View.VISIBLE
            }
            else if (!(documentsListItem!!.type!!.contains(Social_Security_Card)) && !documentsListItem!!.type!!.contains(
                    Co_Debtor_Social_Security_Card
                )
            ) {

                activityClickDocumentPhotoBinding.documentPicker.visibility = View.VISIBLE

                documentType = BkUtils.Companion.DocumentType.PayStubs.name

                if (documentsListItem!!.is_attorney_doc == 1) {
                    startVideo(0)
                } else {
                    startVideo(R.raw.misc)
                }
            }
            val config = SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)
            if (!config?.scanner_guide_images.isNullOrEmpty()) {
                val matchingItem = config?.scanner_guide_images?.find { it.type == documentsListItem!!.type }
                 taxReturnStr = documentsListItem?.type?.let { type ->
                    type.contains(W2_Last_Year) ||
                            type.contains(W2_Year_Before) ||
                            type.contains(Last_Year_Tax_Returns) ||
                            type.contains(Prior_Year_Tax_Returns) ||
                            type.contains(Last_Year_Two_Tax_Returns) ||
                            type.contains(ConstantUtils.Prior_Year_Three_Tax_Returns)
                } ?: false

                if (taxReturnStr) {
                    activityClickDocumentPhotoBinding.btnSeeHow.visibility = View.GONE
                } else {
                    activityClickDocumentPhotoBinding.btnSeeHow.visibility = View.VISIBLE
                }
                if (matchingItem != null) {
                    // If a match is found, get the corresponding URL
                    configurationImage = matchingItem.image?.ifEmpty { "No available" }
                    println("Found matching type '${documentsListItem!!.type}'. URL: $configurationImage")
                } else {
                    println("No match found for type '${documentsListItem!!.type}'.")
                }
            }
        }

        activityClickDocumentPhotoBinding.checkbox.setOnCheckedChangeListener { _, isChecked ->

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
                } else if (documentsListItem!!.type!!.contains(Vehicle_Registration)) {
                    message = "Are you sure you don't have any vehicles?"
                } else if (documentsListItem!!.type!!.contains(Debtor_Pay_Stubs) || documentsListItem!!.type!!.contains(
                        Co_Debtor_Pay_Stubs
                    )
                ) {
                    message = "Are you sure you don't receive any employment income?"
                } else if (documentsListItem!!.type!!.contains(W2_Last_Year)) {
                    message = "Are you sure you don't have any W-2 last year documents?"
                } else if (documentsListItem!!.type!!.contains(W2_Year_Before)) {
                    message = "Are you sure you don't have any W-2 year before documents?"
                } else if (documentsListItem!!.type!!.contains(Insurance_Documents)) {
                    message = "Are you sure you don't have any insurance documents?"
                } else if (documentsListItem!!.type!!.contains(Last_Year_Tax_Returns)) {
                    message = "Are you sure you don't have any last year tax returns?"
                } else if (documentsListItem!!.type!!.contains(Prior_Year_Tax_Returns)) {
                    message = "Are you sure you don't have any prior year tax returns?"
                }
            } else {
                propertyInt = 0
                message =
                    "Are you sure you want to deselect \"" + activityClickDocumentPhotoBinding.checkbox.text + "\""
            }

            AlertDialog.Builder(this).setTitle("Confirmation").setMessage(message)
                .setCancelable(false).setPositiveButton("Confirm") { dialog, which ->
                    noLoanVehichle()
                    if (propertyInt == 0) {
                        showToast("You have successfully deselected \"" + activityClickDocumentPhotoBinding.checkbox.text + "\"")
                    }
                }.setNegativeButton("Cancel") { dialog, which ->
                    isCalledByAPi = true
                    activityClickDocumentPhotoBinding.checkbox.isChecked =
                        !activityClickDocumentPhotoBinding.checkbox.isChecked
                }.show()
        }

        activityClickDocumentPhotoBinding.documentPicker.setOnClickListener {
            if (activityClickDocumentPhotoBinding.checkbox.isChecked) {
                activityClickDocumentPhotoBinding.checkbox.isChecked = false
                return@setOnClickListener
            }

            if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                    "Other_Loan"
                )
            ) {
                if (activityClickDocumentPhotoBinding.selectAutoLoanCompany.text == getString(R.string.select_company)) {
                    showToast("Please select company first")
                    return@setOnClickListener
                }
            } else if (documentsListItem?.type!!.contains("Mortgage_Statement")) {
                if (activityClickDocumentPhotoBinding.selectAutoLoanCompany.text == getString(R.string.select_company)) {
                    showToast("Please select company first")
                    return@setOnClickListener
                }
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
        activityClickDocumentPhotoBinding.taxesPicker.setOnClickListener{
            if (taxReturnStr) {
                guideDialog()
            } else {
                taxDialog()
            }
        }
        isFromGetDocument = false
        if (intent.hasExtra("isFromGetDocument")) {
            isFromGetDocument = intent.getBooleanExtra("isFromGetDocument", false)

            if (isFromGetDocument!!) {
                if (!documentsListItem!!.type!!.contains(Debtor_Pay_Stubs) && !documentsListItem!!.type!!.contains(
                        Co_Debtor_Pay_Stubs
                    )
                ) {
                    activityClickDocumentPhotoBinding.checkbox.visibility = View.GONE
                }
            }
        }
        val ocr_required = documentsListItem?.ocrNeeded

        if (ocr_required == true) {
            imageDeleted()
        }
        if (ocr_required == false) {
            viewadded()
        }

        Log.d("====", "AddDocumentPhotoActivity :: type : " + documentsListItem!!.type)
        when {
            documentsListItem!!.type.equals(Last_Year_Tax_Returns, true) -> {
                activityClickDocumentPhotoBinding.pleaseUpload.setText(R.string.please_upload_this_document_shown_above_first)
                activityClickDocumentPhotoBinding.pleaseUpload.visibility = View.GONE
                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.segmentGroupSecurityNumber.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.taxTextView.visibility = View.VISIBLE

                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE

                startVideo(R.raw.taxreturns)
            }

            documentsListItem!!.type.equals(Prior_Year_Tax_Returns, true) -> {
                activityClickDocumentPhotoBinding.pleaseUpload.setText(R.string.please_upload_this_document_shown_above_first)
                activityClickDocumentPhotoBinding.pleaseUpload.visibility = View.GONE
                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.segmentGroupSecurityNumber.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.taxTextView.visibility = View.VISIBLE

                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE

                startVideo(R.raw.taxreturns)
            }

            documentsListItem!!.type.equals(
                "Prior_Year_Two_Tax_Returns", true
            ) || documentsListItem!!.type.equals("Prior_Year_Three_Tax_Returns", true) -> {
                activityClickDocumentPhotoBinding.taxTextView.visibility = View.VISIBLE

                startVideo(R.raw.taxreturns)
            }

            documentsListItem!!.type?.contains("Auto_Loan") == true || documentsListItem!!.type?.contains(
                "Other_Loan"
            ) == true -> {
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility =
                    View.VISIBLE
                showSelectCompanyDropdown()
                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
            }

            documentsListItem!!.type?.contains("Mortgage_Statement") == true -> {
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.segmentGroupSecurityNumber.visibility = View.GONE
            }

            documentsListItem!!.type.equals(Social_Security_Card, true) -> {
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.segmentGroupSecurityNumber.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.selectSecurityNumber.visibility = View.GONE
            }

            documentsListItem!!.type.equals(Co_Debtor_Social_Security_Card, true) -> {

                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.GONE

                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.segmentGroupSecurityNumber.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.selectSecurityNumber.visibility = View.GONE
            }

            //harshid
            documentsListItem!!.type?.equals(Debtor_Pay_Stubs) == true || documentsListItem!!.type?.equals(
                Co_Debtor_Pay_Stubs
            ) == true || documentsListItem!!.type!!.contains(
                Debtor_Bank_Assistance
            ) || documentsListItem!!.type!!.contains(Co_Debtor_Bank_Assistance) -> {
                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE

                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE

                if (documentsListItem!!.type?.equals(Debtor_Pay_Stubs) == true || documentsListItem!!.type?.equals(
                        Co_Debtor_Pay_Stubs
                    ) == true
                ) {
                    //activityClickDocumentPhotoBinding.titleName.setTextColor(resources.getColor(R.color.red))

                    activityClickDocumentPhotoBinding.taxTextView2.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.spinnerLayout.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.selectEmpTextView.visibility = View.VISIBLE

                    val fullText =
                        "Please upload all pay dates listed above for All employers.\nNote: Please use the crop feature in the app to remove any unnecessary elements, such as feet, tables, etc. Documents that are unclear or contain background images will be rejected by the Court."

                    // Create a SpannableString
                    val spannableString = SpannableString(fullText)

                    // Define the part to be colored red and underlined
                    val noteText =
                        "Note: Please use the crop feature in the app to remove any unnecessary elements, such as feet, tables, etc. Documents that are unclear or contain background images will be rejected by the Court."

                    // Find the start and end indices of the note text
                    val startIndex = fullText.indexOf(noteText)
                    val endIndex = startIndex + noteText.length

                    // Apply the color span (red)
                    spannableString.setSpan(
                        ForegroundColorSpan(resources.getColor(R.color.red_light)),
                        startIndex,
                        endIndex,
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                    )

                    // Apply the underline span
                    /* spannableString.setSpan(
                         UnderlineSpan(),
                         startIndex,
                         endIndex,
                         Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                     )*/

                    // Set the spannable string to the TextView
                    activityClickDocumentPhotoBinding.taxTextView2.text = spannableString/*activityClickDocumentPhotoBinding.taxTextView.text =
                        "Please upload ALL of your last 7 months of pay stubs.\nNote: These are Court docs you have to use the crop to remove background images, such as feet, tables etc."*/
                }
            }

            documentsListItem!!.type?.equals(Vehicle_Registration) == true || documentsListItem!!.type?.equals(
                W2_Last_Year
            ) == true || documentsListItem!!.type?.equals(W2_Year_Before) == true || documentsListItem!!.type?.equals(
                Insurance_Documents
            ) == true || documentsListItem!!.type?.equals(
                Other_Misc_Documents
            ) == true || documentsListItem!!.type?.equals(Android_test_1) == true || documentsListItem!!.type?.equals(
                Android_test_2
            ) == true || documentsListItem!!.type?.equals(BK_Questionnaire_edited) == true -> {

                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE

                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE
            }

            documentsListItem!!.type?.equals(Just_Added_this_Document_Scanner) == true -> {

                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE
            }
        }

        activityClickDocumentPhotoBinding.segmentGroupSecurityNumber.setOnPositionChangedListener {
            when (it) {
                0 -> {
                    selectedIdentificationNo = "0"
                    activityClickDocumentPhotoBinding.idTypeTextview.text = "SSN:"
                }

                1 -> {
                    selectedIdentificationNo = "1"
                    activityClickDocumentPhotoBinding.idTypeTextview.text = "ITIN:"
                }
            }
        }

        activityClickDocumentPhotoBinding.scanImg.setOnClickListener {
            if (activityClickDocumentPhotoBinding.checkbox.isChecked) {
                activityClickDocumentPhotoBinding.checkbox.isChecked = false
                return@setOnClickListener
            }

            if (documentsListItem?.type == "Social_Security_Card") {
                captureImage()


            } else if (documentsListItem?.type == "Co_Debtor_Social_Security_Card") {
                captureImage()


            } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                    "Other_Loan"
                )
            ) {
                if (activityClickDocumentPhotoBinding.selectAutoLoanCompany.text == getString(R.string.select_company)) {
                    showToast("Please select company first")
                } else {
                    captureImage()
                }
            } else if (documentsListItem?.type!!.contains("Mortgage_Statement")) {
                if (activityClickDocumentPhotoBinding.selectAutoLoanCompany.text == getString(R.string.select_company)) {
                    showToast("Please select company first")
                } else {
                    captureImage()
                }
            } else if (documentsListItem!!.type?.equals(Debtor_Pay_Stubs) == true || documentsListItem!!.type?.equals(
                    Co_Debtor_Pay_Stubs
                ) == true
            ) {
                if (empSelectedDate.isEmpty()) {
                    if (activityClickDocumentPhotoBinding.employeeSpinner.selectedItem.equals("Select employer from the dropdown")) {
                        showToast("Please select pay stub employer and date")
                    } else {
                        showToast("Please select date for pay stub upload")
                    }
                } else {
                    captureImage()
                }
            } else {
                captureImage()
            }
        }

        activityClickDocumentPhotoBinding.cancelDetails.setOnClickListener {
            captureImage()
        }

        activityClickDocumentPhotoBinding.back.setOnClickListener {
            val mainIntent = Intent(this, HomeActivity::class.java)
            startActivity(mainIntent)
            finishAffinity()
        }

        activityClickDocumentPhotoBinding.submitDetails.setOnClickListener {
            startSubmitUploadTask()
        }
        activityClickDocumentPhotoBinding.editLoanState.setOnClickListener {
            showSelectStateDialog()
        }
        getDocumentsListWS()
        activityClickDocumentPhotoBinding.selectAutoLoanCompany.setOnClickListener {
            showSelectCompanyDialog()
        }
        activityClickDocumentPhotoBinding.videoImg.setOnClickListener {
            bottomsheetDilog()
        }
        activityClickDocumentPhotoBinding.btnSeeHow.setOnClickListener {
            guideDialog()
        }

        if (documentsListItem!!.type.equals(Social_Security_Card) || documentsListItem!!.type.equals(
                Co_Debtor_Social_Security_Card
            )
        ) {
            val height = activityClickDocumentPhotoBinding.sampleDlImg.layoutParams.height
            activityClickDocumentPhotoBinding.sampleDlImg.layoutParams.height =
                (height + (height * 0.3).toInt()).toInt()
            Glide.with(this).load(R.drawable.ssn_card_video)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)
        } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            )
        ) {
            Glide.with(this).load(R.drawable.auto_statements_v2)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)
            startVideo(R.raw.autoloan)
        } else if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
            Glide.with(this).load(R.drawable.mortgage_scanner_v2)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)
            startVideo(R.raw.mortagage)
        } else if (documentsListItem!!.type!!.contains(Other_Misc_Documents) || documentsListItem!!.type!!.contains(
                "Misc"
            )
        ) {
            Glide.with(this).load(R.drawable.misc_v2)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)
            startVideo(R.raw.misc)

        } else if (documentsListItem!!.type!!.contains(Vehicle_Registration)) {
            startVideo(R.raw.vehicleregistration)/*
            val height = activityClickDocumentPhotoBinding.sampleDlImg.layoutParams.height
            activityClickDocumentPhotoBinding.sampleDlImg.layoutParams.height =
                (height + (height * 0.3).toInt()).toInt()

            Glide.with(this).load(R.drawable.vehicle_registration_video)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)*/
        } else if (documentsListItem!!.type.equals(W2_Last_Year) || documentsListItem!!.type.equals(
                W2_Year_Before
            )
        ) {
            Glide.with(this).load(R.drawable.tax_v2)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)

            startVideo(R.raw.misc)
        } else if (documentsListItem!!.type.equals(Prior_Year_Tax_Returns) || documentsListItem!!.type.equals(
                Last_Year_Tax_Returns
            )
        ) {
            Glide.with(this).load(R.drawable.tax_v2)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)
        } else if (documentsListItem!!.type.equals(Debtor_Pay_Stubs) || documentsListItem!!.type.equals(
                Co_Debtor_Pay_Stubs
            )
        ) {
            activityClickDocumentPhotoBinding.sampleDlImg2.visibility = View.GONE

            // startVideo(R.raw.debtor)
            /* Glide.with(this).load(R.drawable.pay_stab_v2)
                 .into(activityClickDocumentPhotoBinding.sampleDlImg)*/
        } else {
            if (documentsListItem!!.sampleImg!!.length > 0) {
                //activityClickDocumentPhotoBinding.sampleDlImg.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.sampleDlImg2.visibility = View.VISIBLE
                Glide.with(this).load(documentsListItem?.sampleImg)
                    .into(activityClickDocumentPhotoBinding.sampleDlImg)
            } else {
                //activityClickDocumentPhotoBinding.sampleDlImg.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.sampleDlImg2.visibility = View.VISIBLE
                Glide.with(this).load(R.drawable.misc_v2)
                    .into(activityClickDocumentPhotoBinding.sampleDlImg)
            }
        }
        Log.e("checkGetVehiclas", "isFromGetDocument: " + isFromGetDocument)
        if (!isFromGetDocument!!) {
            getVehicles()
        }
        photoFile = File(getExternalFilesDir("img"), "scan.jpg")
    }

    private fun startSubmitUploadTask(docName: String? = null) {
        if (isNetworkConnected(this)) {
            val editedSSN = activityClickDocumentPhotoBinding.editSsn.text.toString()
            val edited_loan_company =
                activityClickDocumentPhotoBinding.editLoanCompanyName.text.toString()
            val edited_amount_own = activityClickDocumentPhotoBinding.editLoanAmount.text.toString()
            val edited_account_number =
                activityClickDocumentPhotoBinding.editLoanAccNo.text.toString()
            val edited_date = activityClickDocumentPhotoBinding.editStatementDate.text.toString()
            val edited_monthly_payment =
                activityClickDocumentPhotoBinding.editLoanMonthlyPayment.text.toString()
            val edited_address = activityClickDocumentPhotoBinding.editLoanAddress.text.toString()
            val edited_city = activityClickDocumentPhotoBinding.editLoanCity.text.toString()
            val edited_state = activityClickDocumentPhotoBinding.editLoanState.text.toString()
            val edited_zip = activityClickDocumentPhotoBinding.editLoanZip.text.toString()
            val edited_past_due_amount =
                activityClickDocumentPhotoBinding.editLoanPastDueAmount.text.toString()
            val edited_vin_number =
                activityClickDocumentPhotoBinding.editLoanVinNumber.text.toString()
            val edited_interest_rate =
                activityClickDocumentPhotoBinding.editInterestRate.text.toString()

            if (documentsListItem?.type == Social_Security_Card) {
                //readTextAPIforSSN(documentsListItem?.type, editedSSN, selectedIdentificationNo)
            }
            if (documentsListItem?.type == Co_Debtor_Social_Security_Card) {
                // readTextAPIforSSN(documentsListItem?.type, editedSSN, selectedIdentificationNo)
            }

            // OCR Comment
            /*if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                    "Other_Loan"
                )
            ) {
                readTextAPIforAutoLoanDataUpload(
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
                )
            }*/
            // OCR Comment

            /*if (documentsListItem?.type!!.contains("Mortgage_Statement")) {
                readTextAPIforAutoLoanDataUpload(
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
                    edited_interest_rate
                )
            }*/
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

    private fun submitDocumentPopup(string: String, editedSSN: String) {
        MaterialAlertDialogBuilder(this).setTitle("Submit Document").setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }.setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                if (isNetworkConnected(this)) {
                    uploadDetailsWS(editedSSN)
                } else {
                    showToast(resources.getString(R.string.internet_not_available))
                }
            }.show()
    }

    private fun showSelectStateDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.state_list_dialog)
        val stateListView: ListView = dialog.findViewById(R.id.state_list_view)
        val myListAdapter = MyStateListAdapter(this, configurationStateList)

        stateListView.adapter = myListAdapter

        stateListView.setOnItemClickListener { adapterView, _, position, _ ->
            val itemAtPos: ConfigurationState =
                adapterView.getItemAtPosition(position) as ConfigurationState
            activityClickDocumentPhotoBinding.editLoanState.text = itemAtPos.stateName
            state = itemAtPos.stateCode
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun showSelectCompanyDialog() {
        val companyNameDialog = Dialog(this)
        companyNameDialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        companyNameDialog.setCancelable(true)
        companyNameDialog.setContentView(R.layout.state_list_dialog)
        if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            )
        ) {
            val autoLoanCompanyListView: ListView =
                companyNameDialog.findViewById(R.id.state_list_view)
            val autoLoanCompanyListAdapter = AutoLoanCompanyAdapter(this, autoLoanCompanyList)
            autoLoanCompanyListView.adapter = autoLoanCompanyListAdapter
            autoLoanCompanyListView.setOnItemClickListener { adapterView, _, position, _ ->
                val itemAtPos: AutoLoanCompanyListData =
                    adapterView.getItemAtPosition(position) as AutoLoanCompanyListData
                activityClickDocumentPhotoBinding.selectAutoLoanCompany.text = itemAtPos.alcomp_name
                autoLoanCompanyName = itemAtPos.alcomp_name
                autoLoanCompanyAddress = itemAtPos.alcomp_address
                autoLoanCompanyCity = itemAtPos.alcomp_city
                autoLoanCompanyState = itemAtPos.alcomp_state
                autoLoanCompanyZip = itemAtPos.alcomp_zip
                companyNameDialog.dismiss()
            }
        }
        if (documentsListItem?.type!!.contains("Mortgage_Statement")) {
            val mortgageLoanCompanyListView: ListView =
                companyNameDialog.findViewById(R.id.state_list_view)
            val mortgageLoanCompanyListAdapter =
                MortgageLoanCompanyAdapter(this, mortgageLoanCompanyList)
            mortgageLoanCompanyListView.adapter = mortgageLoanCompanyListAdapter
            mortgageLoanCompanyListView.setOnItemClickListener { adapterView, _, position, _ ->
                val itemAtPos: MortgageLoanCompanyListData =
                    adapterView.getItemAtPosition(position) as MortgageLoanCompanyListData
                activityClickDocumentPhotoBinding.selectAutoLoanCompany.text =
                    itemAtPos.mortgage_name
                autoLoanCompanyName = itemAtPos.mortgage_name
                autoLoanCompanyAddress = itemAtPos.mortgage_address
                autoLoanCompanyCity = itemAtPos.mortgage_city
                autoLoanCompanyState = itemAtPos.mortgage_state
                autoLoanCompanyZip = itemAtPos.mortgage_zip
                companyNameDialog.dismiss()
            }
        }
        companyNameDialog.show()
    }

    private fun showSelectCompanyDropdown() {
        val languages = resources.getStringArray(R.array.select_company_array)
        val arrayAdapter = ArrayAdapter(this, R.layout.dropdown_item, languages)
        activityClickDocumentPhotoBinding.autoCompleteTextView.setAdapter(arrayAdapter)

        activityClickDocumentPhotoBinding.autoCompleteTextView.setOnItemClickListener { adapterView, _, position, _ ->
            val itemAtPos: AutoLoanCompanyListData =
                adapterView.getItemAtPosition(position) as AutoLoanCompanyListData
            activityClickDocumentPhotoBinding.selectAutoLoanCompany.text = itemAtPos.alcomp_name
            autoLoanCompanyName = itemAtPos.alcomp_name
            autoLoanCompanyAddress = itemAtPos.alcomp_address
            autoLoanCompanyCity = itemAtPos.alcomp_city
            autoLoanCompanyState = itemAtPos.alcomp_state
            autoLoanCompanyZip = itemAtPos.alcomp_zip
        }
    }

    private fun showSelectEmployeeDropdown() {
        if (debtorPayCheckDataList.isNotEmpty()) {
            val empList = debtorPayCheckDataList.map { it.employer_name } as ArrayList<String>
            empList.add("Wasn't employed Last 7 months")
            empList.add(0, "Select employer from the dropdown")

            val arrayAdapter =
                CustomSpinnerForEmpAdapter(this, R.layout.custom_spinner_item, empList)
            activityClickDocumentPhotoBinding.employeeSpinner.adapter = arrayAdapter
            activityClickDocumentPhotoBinding.spinnerTvHint.visibility = View.GONE

            activityClickDocumentPhotoBinding.employeeSpinner.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?, view: View?, position: Int, id: Long
                    ) {
                        if (position > 0) {
                            val tempPosition = position - 1
                            if (tempPosition <= debtorPayCheckDataList.size - 1) {
                                Log.e(
                                    "getSelectedEmpPosition",
                                    ": " + tempPosition + " name " + debtorPayCheckDataList.get(
                                        tempPosition
                                    ).employer_name
                                )
                                activityClickDocumentPhotoBinding.selectEmpTextView.visibility =
                                    View.GONE

                                propertyInt = 0

                                setDateForEmployee(debtorPayCheckDataList.get(tempPosition).pay_dates)

                            } else {
                                empSelectedDate = ""
                                empPayStubSelectedDate = ""
                                activityClickDocumentPhotoBinding.chipGroup.removeAllViews()
                                activityClickDocumentPhotoBinding.selectEmpTextView.visibility =
                                    View.VISIBLE
                                activityClickDocumentPhotoBinding.empDateScroll.visibility =
                                    View.GONE
                                setDataForNotEmpForLastSevenMonth()
                                Log.e(
                                    "getSelectedEmpPosition",
                                    ": " + position + " else name " + empList.get(position)
                                )
                            }
                        } else {
                            empSelectedDate = ""
                            empPayStubSelectedDate = ""
                            activityClickDocumentPhotoBinding.chipGroup.removeAllViews()

                            activityClickDocumentPhotoBinding.selectEmpTextView.visibility =
                                View.VISIBLE
                            activityClickDocumentPhotoBinding.empDateScroll.visibility = View.GONE
                        }
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        // Handle the case where nothing is selected
                    }
                }


        }


    }

    private fun setDateForEmployee(payDatesList: List<PayDates>?) {
        activityClickDocumentPhotoBinding.empDateScroll.visibility = View.VISIBLE
        activityClickDocumentPhotoBinding.chipGroup.removeAllViews()
        val customFont = ResourcesCompat.getFont(this, R.font.outfit_regular)
        empSelectedDate = ""
        empPayStubSelectedDate = ""

        if (payDatesList.isNullOrEmpty()) {
            activityClickDocumentPhotoBinding.selectEmpTextView.visibility = View.VISIBLE
            activityClickDocumentPhotoBinding.empDateScroll.visibility = View.GONE
        }

        for (payDate in payDatesList!!) {
            val chip = Chip(this)
            chip.text = payDate.display_date
            chip.textSize = 14f
            chip.isCheckable = true
            chip.typeface = customFont

            if (payDate.exists) {
                chip.setChipBackgroundColorResource(com.zynksoftware.documentscanner.R.color.green_light2)
                chip.setTextColor(ContextCompat.getColor(this, R.color.black))
                chip.closeIcon = ContextCompat.getDrawable(this, R.drawable.check_mark)
                chip.isCloseIconVisible = true
                chip.isClickable = false
                chip.isFocusable = false
            } else {
                chip.setChipBackgroundColorResource(R.color.red_light)
                chip.setTextColor(ContextCompat.getColor(this, R.color.white))
                chip.isCloseIconVisible = false

                chip.setOnClickListener {

                    for (i in 0 until activityClickDocumentPhotoBinding.chipGroup.childCount) {
                        val childChip =
                            activityClickDocumentPhotoBinding.chipGroup.getChildAt(i) as Chip

                        if (childChip == chip) {
                            childChip.setChipBackgroundColorResource(com.zynksoftware.documentscanner.R.color.green_light2)
                            childChip.setTextColor(ContextCompat.getColor(this, R.color.black))
                        } else {
                            if (!childChip.isCloseIconVisible) {
                                childChip.setChipBackgroundColorResource(R.color.red_light)
                                childChip.setTextColor(ContextCompat.getColor(this, R.color.white))
                            }

                        }
                    }
                    empSelectedDate = payDate.display_date
                    empPayStubSelectedDate = payDate.pay_date
                }
            }

            // Listener to hide the icon when chip is selected
            chip.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    chip.isCheckedIconVisible = false
                }
            }

            // Add click listener for user actions


            activityClickDocumentPhotoBinding.chipGroup.addView(chip)
        }

        /*activityClickDocumentPhotoBinding.empDateRecyclerView.layoutManager =
            GridLayoutManager(this, 3)

        val adapter = EmpDateAdapter(this, payDatesList!!)
        activityClickDocumentPhotoBinding.empDateRecyclerView.adapter = adapter*/
    }

    private fun setDataForNotEmpForLastSevenMonth() {
        documentType = documentsListItem!!.title!!/* if (isCalledByAPi) {
             isCalledByAPi = false
             return
         }*/

        var message = ""

        propertyInt = 1
        if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
            message = "Are you sure you don't have any mortgage loans?"
        } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            )
        ) {
            message = "Are you sure you don't have auto loans?"
        } else if (documentsListItem!!.type!!.contains(Vehicle_Registration)) {
            message = "Are you sure you don't have any vehicles?"
        } else if (documentsListItem!!.type!!.contains(Debtor_Pay_Stubs) || documentsListItem!!.type!!.contains(
                Co_Debtor_Pay_Stubs
            )
        ) {
            message = "Are you sure you don't receive any employment income?"
        } else if (documentsListItem!!.type!!.contains(W2_Last_Year)) {
            message = "Are you sure you don't have any W-2 last year documents?"
        } else if (documentsListItem!!.type!!.contains(W2_Year_Before)) {
            message = "Are you sure you don't have any W-2 year before documents?"
        } else if (documentsListItem!!.type!!.contains(Insurance_Documents)) {
            message = "Are you sure you don't have any insurance documents?"
        } else if (documentsListItem!!.type!!.contains(Last_Year_Tax_Returns)) {
            message = "Are you sure you don't have any last year tax returns?"
        } else if (documentsListItem!!.type!!.contains(Prior_Year_Tax_Returns)) {
            message = "Are you sure you don't have any prior year tax returns?"
        }


        AlertDialog.Builder(this).setTitle("Confirmation").setMessage(message).setCancelable(false)
            .setPositiveButton("Confirm") { dialog, which ->
                noLoanVehichle()
                if (propertyInt == 0) {
                    showToast("You have successfully deselected \"" + activityClickDocumentPhotoBinding.checkbox.text + "\"")
                }
            }.setNegativeButton("Cancel") { dialog, which ->
                //isCalledByAPi = true
                activityClickDocumentPhotoBinding.employeeSpinner.setSelection(0)/* isCalledByAPi = true
                 activityClickDocumentPhotoBinding.checkbox.isChecked =
                     !activityClickDocumentPhotoBinding.checkbox.isChecked*/
            }.show()
    }

    private fun getDocumentsListWS() {
        showLoading()
        AndroidNetworking.get(DOCUMENTS_LIST).addHeaders(
            "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
        ).setTag("DOCUMENTS_LIST").setPriority(Priority.HIGH).build().getAsObject(
            DocumentsMainResponse::class.java,
            object : ParsedRequestListener<DocumentsMainResponse?> {
                override fun onResponse(response: DocumentsMainResponse?) {

                    if (documentsListItem!!.type!!.contains(Debtor_Pay_Stubs) || documentsListItem!!.type!!.contains(
                            Co_Debtor_Pay_Stubs
                        )
                    ) {
                        debtorPayCheckDataList = response?.data?.documents?.debtorPayCheckData!!
                        activityClickDocumentPhotoBinding.spinnerLayout.visibility = View.VISIBLE
                        showSelectEmployeeDropdown()
                        println("documentListResponse ${debtorPayCheckDataList.size}")
                    }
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
                    autoLoanCompanyList = response.data!!.documents?.auto_loan_companies!!
                    hideLoading()
                }
                response.data?.let {
                    mortgageLoanCompanyList = response.data!!.documents?.mortgage_loan_companies!!
                    hideLoading()
                }

            } else {
                hideLoading()
                showToast(response.message)

            }
        }
    }

    private fun bottomsheetDilog() {
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(R.layout.youtube_dilog)
        dialog.show()
        val webView = dialog.findViewById<WebView>(R.id.webview_tutorial)
        val img_cancel = dialog.findViewById<ImageView>(R.id.img_cancel)
        img_cancel?.setOnClickListener {
            dialog.cancel()
        }
        val webSettings = webView?.settings
        webSettings?.javaScriptEnabled = true
        webView?.settings?.layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN
        webView?.settings?.loadWithOverviewMode = true
        webView?.settings?.useWideViewPort = true
        if (documentsListItem?.tutorialVideo?.en != null) {
            webView?.loadUrl(documentsListItem?.tutorialVideo?.en!!)
        }
        val segment = dialog.findViewById<SegmentedButtonGroup>(R.id.segment_group_medicine)

        segment?.setOnPositionChangedListener {
            val webSet = webView?.settings
            webSet?.javaScriptEnabled = true
            webView?.settings?.layoutAlgorithm = WebSettings.LayoutAlgorithm.SINGLE_COLUMN
            webView?.settings?.loadWithOverviewMode = true
            webView?.settings?.useWideViewPort = true

            when (it) {
                0 -> {
                    webView?.loadUrl(documentsListItem?.tutorialVideo?.en!!)
                }

                1 -> {
                    webView?.loadUrl(documentsListItem?.tutorialVideo?.sp!!)
                }
            }
        }
        dialog.setCancelable(true)
    }
    override fun onBackPressed() {
        super.onBackPressed()
        val mainIntent = Intent(this, HomeActivity::class.java)
        startActivity(mainIntent)
        finishAffinity()
    }


    private fun captureImage() {
        if (!checkPermission(this)) {
            permissionsSetup()
        } else {
            openActivityForResult()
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

    private fun openActivityForResult() {
        ConstantUtils.isLicenseSSN =
            documentsListItem!!.type!!.contains(Co_Debtor_Social_Security_Card) || documentsListItem!!.type!!.contains(
                Social_Security_Card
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
            freeCropResult.launch(
                NewCropActivity.getJumpIntent(
                    this@AddDocumentPhotoActivity, false, photoFile, ConstantUtils.isLicenseSSN
                )
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }


    private val freeCropResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intent = result.data
                val extras = intent?.extras
                val savedUri = Uri.fromFile(File(extras?.getString("filepath")))
                if (ConstantUtils.isLicenseSSN) {
                    handleScanResult(savedUri.toString())
                } else {
                    Log.e("checkViewActiity", "AddDocument: ")
                    val viewIntent =
                        Intent(this@AddDocumentPhotoActivity, ViewerActivity::class.java)
                    viewIntent.putExtra("fileUri", savedUri.toString())
                    if (documentsListItem!!.type!!.contains(Other_Misc_Documents)) {
                        viewIntent.putExtra(
                            ViewerActivity.EXTRA_KEY_OPEN_FORM,
                            ViewerActivity.OTHER_MISC_DOCUMENT_SCAN
                        )
                    } else if (documentsListItem!!.type!!.contains(Miscellaneous_Doucments)) {
                        viewIntent.putExtra("isFromMiscellaneousDocument", true)
                    } else if (documentsListItem!!.type!!.contains(Debtor_Pay_Stubs) || documentsListItem!!.type!!.contains(
                            Co_Debtor_Pay_Stubs
                        )
                    ) {
                        viewIntent.putExtra("isFromPayStub", true)
                        viewIntent.putExtra("empSelectedDate", empSelectedDate)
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
                var docName = result.data?.getStringExtra(ViewerActivity.EXTRA_KEY_DOC_NAME)

                if (documentsListItem!!.type?.equals(Debtor_Pay_Stubs) == true || documentsListItem!!.type?.equals(
                        Co_Debtor_Pay_Stubs
                    ) == true
                ) {
                    if (empPayStubSelectedDate.isNotEmpty()) {
                        docName = empPayStubSelectedDate
                    }
                }

                Log.e("sfasfasdfasf", "path: " + path)
                Log.e("sfasfasdfasf", "docName: " + docName)
                if (path.isNullOrBlank().not()) {
                    handleScanResult(filePath = path!!, isUploadScreenRequired = false)
                    startSubmitUploadTask(docName)
                    return@registerForActivityResult
                }
            } else if ((result.resultCode == Activity.RESULT_CANCELED) || (result.resultCode == Activity.RESULT_FIRST_USER)) {

            } else {
                Toast.makeText(this, "Failed to load Image", Toast.LENGTH_SHORT).show()
            }
        }


    private fun handleScanResult(filePath: String, isUploadScreenRequired: Boolean = true) {
        //outputFileUri = Uri.parse(extras?.getString("filepath"))
        if (ConstantUtils.isLicenseSSN) {
            outputFileUri = Uri.parse(filePath)
        } else {
            outputFileUri = Uri.fromFile(File(filePath))
        }
        ConstantUtils.isLicenseSSN = false

        var type = ""
        if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
            type = "mortgage"
        } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            )
        ) {
            type = "loan"
        } else if (documentsListItem!!.type!!.contains(Prior_Year_Tax_Returns)) {
            type = "tax"
        } else if (documentsListItem!!.type!!.contains(Prior_Year_Tax_Returns)) {
            type = "tax2"
        } else if (documentsListItem!!.type!!.contains(W2_Last_Year) || documentsListItem!!.type!!.contains(
                W2_Year_Before
            )
        ) {
            type = "w2Statements"
        } else if (documentsListItem!!.type!!.contains(Co_Debtor_Social_Security_Card) || documentsListItem!!.type!!.contains(
                Social_Security_Card
            )
        ) {
            editSSN("")
            type = "ssn"
        }

        BkOcrLogics().mlkitReader(outputFileUri!!, this, type)

        activityClickDocumentPhotoBinding.profileImage.setImageURI(null)
        activityClickDocumentPhotoBinding.profileImage.setImageURI(outputFileUri)
        if (isUploadScreenRequired) {
            imageAdded()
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

    private fun imageAdded() {
        activityClickDocumentPhotoBinding.checkbox.visibility = View.GONE
        if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(".png") == true || outputFileUri!!.path?.contains(
                ".jpeg"
            ) == true
        ) {
            activityClickDocumentPhotoBinding.scrollView.visibility = View.VISIBLE
            activityClickDocumentPhotoBinding.profileImage.visibility = View.VISIBLE
            activityClickDocumentPhotoBinding.pdfView.visibility = View.GONE
        } else {
            activityClickDocumentPhotoBinding.scrollView.visibility = View.VISIBLE
            activityClickDocumentPhotoBinding.profileImage.visibility = View.GONE
            activityClickDocumentPhotoBinding.pdfView.visibility = View.VISIBLE
        }

        activityClickDocumentPhotoBinding.bottomDetails.visibility = View.VISIBLE
        activityClickDocumentPhotoBinding.addImage.visibility = View.GONE
        activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.GONE
        activityClickDocumentPhotoBinding.scanTextView.visibility = View.GONE
        //activityClickDocumentPhotoBinding.sampleDlImg.visibility = View.GONE
        activityClickDocumentPhotoBinding.sampleDlImg2.visibility = View.GONE
        activityClickDocumentPhotoBinding.videoView.stopPlayback()
       // activityClickDocumentPhotoBinding.viewforVideo.visibility = View.INVISIBLE
        activityClickDocumentPhotoBinding.taxTextView.visibility = View.GONE

        activityClickDocumentPhotoBinding.documentPicker.visibility = View.GONE
        activityClickDocumentPhotoBinding.scanImg.visibility = View.GONE
        activityClickDocumentPhotoBinding.btnSeeHow.visibility = View.GONE
        Log.e("checkFile", "AddDocument: ")

        when {
            documentsListItem!!.type.equals(Social_Security_Card, true) -> {
                activityClickDocumentPhotoBinding.editSsnLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
                showLoading()
            }

            documentsListItem!!.type.equals(Co_Debtor_Social_Security_Card, true) -> {
                activityClickDocumentPhotoBinding.editSsnLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
                showLoading()
            }

            documentsListItem!!.type.equals(Miscellaneous_Doucments, true) -> {
                activityClickDocumentPhotoBinding.editSsnLayout.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
                showLoading()
            }


            documentsListItem!!.type?.contains("Auto_Loan") == true || documentsListItem!!.type?.contains(
                "Other_Loan"
            ) == true -> {
                activityClickDocumentPhotoBinding.editAutoLoanCompanyNameLayout.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanStatementDateLayout.visibility =
                    View.GONE
                activityClickDocumentPhotoBinding.editAutoLoanAccountNoLayout.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanMonthlyPaymentLayout.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanAmountLayout.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanAddressLayout.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanCityLayout.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanStateLayout.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanZipLayout.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.editAutoLoanPastDueAmountLayout.visibility =
                    View.VISIBLE
                getProfileSetupWS()
                showLoading()
            }

            documentsListItem!!.type!!.contains("Mortgage_Statement") == true -> {
                activityClickDocumentPhotoBinding.editInterestRateLayout.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanCompanyNameLayout.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanStatementDateLayout.visibility =
                    View.GONE
                activityClickDocumentPhotoBinding.editAutoLoanAccountNoLayout.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanMonthlyPaymentLayout.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanAmountLayout.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanAddressLayout.visibility =
                    View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanCityLayout.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanStateLayout.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.editAutoLoanZipLayout.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.editAutoLoanPastDueAmountLayout.visibility =
                    View.VISIBLE
                getProfileSetupWS()
                showLoading()
            }

            documentsListItem!!.type.equals(Prior_Year_Tax_Returns, true) -> {
                activityClickDocumentPhotoBinding.apply {
                    lastPriorTaxYearLayout.visibility = View.GONE
                    lastPriorTaxWagesSalaryLayout.visibility = View.GONE
                    lastPriorTaxExcemptInterestLayout.visibility = View.GONE
                    lastPriorTaxQualifiedDividendsLayout.visibility = View.GONE
                    lastPriorTaxIraDistributionsLayout.visibility = View.GONE
                    lastPriorTaxPensionsAndAnnuitiesLayout.visibility = View.GONE
                    lastPriorTaxSocialSecurityBenefitsLayout.visibility = View.GONE
                }
            }

            documentsListItem!!.type!!.equals(Last_Year_Tax_Returns, true) -> {
                activityClickDocumentPhotoBinding.apply {
                    lastPriorTaxYearLayout.visibility = View.GONE
                    lastPriorTaxWagesSalaryLayout.visibility = View.GONE
                    lastPriorTaxExcemptInterestLayout.visibility = View.GONE
                    lastPriorTaxQualifiedDividendsLayout.visibility = View.GONE
                    lastPriorTaxIraDistributionsLayout.visibility = View.GONE
                    lastPriorTaxPensionsAndAnnuitiesLayout.visibility = View.GONE
                    lastPriorTaxSocialSecurityBenefitsLayout.visibility = View.GONE
                }
            }

            documentsListItem!!.type!!.equals(Vehicle_Registration, true) -> {
                activityClickDocumentPhotoBinding.apply {
                    activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility =
                        View.GONE
                    activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility =
                        View.GONE

                }
            }

            //harshid
            documentsListItem!!.type?.contains(Vehicle_Registration) == true || documentsListItem!!.type?.contains(
                W2_Last_Year
            ) == true || documentsListItem!!.type?.contains(W2_Year_Before) == true || documentsListItem!!.type?.contains(
                Insurance_Documents
            ) == true || documentsListItem!!.type?.contains(
                Other_Misc_Documents
            ) == true || documentsListItem!!.type?.contains(BK_Questionnaire_edited) == true -> {
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
            }
            //end of harshid

            else -> {
                hideLoading()
            }
        }
    }

    private fun editSSN(social_security_number: String?) {
        //Harshid
        if (selectedIdentificationNo == "0") {
            activityClickDocumentPhotoBinding.idTypeTextview.text = "SSN: "
        } else {
            activityClickDocumentPhotoBinding.idTypeTextview.text = "ITIN: "
        }
        activityClickDocumentPhotoBinding.editSsn.setText(social_security_number)
        hideLoading()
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
        when {
            documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            ) -> {

                activityClickDocumentPhotoBinding.editLoanCompanyName.setText(companyName)
                activityClickDocumentPhotoBinding.editLoanAccNo.setText(accountNo)
                activityClickDocumentPhotoBinding.editLoanAmount.setText(loanAmount)
                activityClickDocumentPhotoBinding.editLoanMonthlyPayment.setText(monthlyPayment)
                activityClickDocumentPhotoBinding.editLoanPastDueAmount.setText(pastDueAmount)
                activityClickDocumentPhotoBinding.editStatementDate.setText(loanDate)
                activityClickDocumentPhotoBinding.editLoanAddress.setText(address)
                activityClickDocumentPhotoBinding.editLoanCity.setText(city)
                activityClickDocumentPhotoBinding.editLoanState.text = state
                activityClickDocumentPhotoBinding.editLoanZip.setText(zip)
                activityClickDocumentPhotoBinding.editLoanVinNumber.setText(vinNumber)
                hideLoading()
            }

            documentsListItem!!.type!!.contains("Mortgage_Statement") -> {
                activityClickDocumentPhotoBinding.editLoanCompanyName.setText(companyName)
                activityClickDocumentPhotoBinding.editLoanAccNo.setText(accountNo)
                activityClickDocumentPhotoBinding.editLoanAmount.setText(loanAmount)
                activityClickDocumentPhotoBinding.editInterestRate.setText(interestRate)
                activityClickDocumentPhotoBinding.editLoanMonthlyPayment.setText(monthlyPayment)
                activityClickDocumentPhotoBinding.editLoanPastDueAmount.setText(pastDueAmount)
                activityClickDocumentPhotoBinding.editStatementDate.setText(loanDate)
                activityClickDocumentPhotoBinding.editLoanAddress.setText(address)
                activityClickDocumentPhotoBinding.editLoanCity.setText(city)
                activityClickDocumentPhotoBinding.editLoanState.text = state
                activityClickDocumentPhotoBinding.editLoanZip.setText(zip)
                activityClickDocumentPhotoBinding.editLoanVinNumber.setText(vinNumber)
                hideLoading()
            }
        }
    }

    private fun imageDeleted() {
        outputFileUri = null
        activityClickDocumentPhotoBinding.profileImage.visibility = View.GONE
        activityClickDocumentPhotoBinding.bottomDetails.visibility = View.GONE
        activityClickDocumentPhotoBinding.addImage.visibility = View.VISIBLE
        activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.VISIBLE
        activityClickDocumentPhotoBinding.scanTextView.visibility = View.VISIBLE
        //activityClickDocumentPhotoBinding.sampleDlImg.visibility = View.VISIBLE
        if (documentsListItem!!.type.equals(Debtor_Pay_Stubs) || documentsListItem!!.type.equals(
                Co_Debtor_Pay_Stubs
            )
        ) {
            activityClickDocumentPhotoBinding.sampleDlImg2.visibility = View.GONE
        } else {
            activityClickDocumentPhotoBinding.sampleDlImg2.visibility = View.VISIBLE
        }

    }

    private fun viewadded() {
        activityClickDocumentPhotoBinding.profileImage.visibility = View.GONE
        activityClickDocumentPhotoBinding.bottomDetails.visibility = View.GONE
        activityClickDocumentPhotoBinding.scanImg.visibility = View.VISIBLE
        activityClickDocumentPhotoBinding.btnSeeHow.visibility = View.VISIBLE
        activityClickDocumentPhotoBinding.addImage.visibility = View.VISIBLE
        if ((documentsListItem!!.type!!.contains(Debtor_Pay_Stubs)) || (documentsListItem!!.type!!.contains(
                Co_Debtor_Pay_Stubs
            )) || (documentsListItem!!.type!!.contains(Debtor_Bank_Assistance)) || (documentsListItem!!.type!!.contains(
                Co_Debtor_Bank_Assistance
            ))
        ) {
            if (documentsListItem!!.payroll_login_link == "") {
                activityClickDocumentPhotoBinding.documentPicker.visibility = View.VISIBLE


                activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.scanTextView.visibility = View.VISIBLE
            } else {
                activityClickDocumentPhotoBinding.documentPicker.visibility = View.GONE


                activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.GONE
                activityClickDocumentPhotoBinding.scanTextView.visibility = View.GONE
            }
        } else {
            activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.VISIBLE
            activityClickDocumentPhotoBinding.scanTextView.visibility = View.VISIBLE
        }

        //activityClickDocumentPhotoBinding.sampleDlImg.visibility = View.VISIBLE
        if (documentsListItem!!.type.equals(Debtor_Pay_Stubs) || documentsListItem!!.type.equals(
                Co_Debtor_Pay_Stubs
            )
        ) {
            activityClickDocumentPhotoBinding.sampleDlImg2.visibility = View.GONE
        } else {
            activityClickDocumentPhotoBinding.sampleDlImg2.visibility = View.VISIBLE
        }
    }

    private fun getProfileSetupWS() {
        showLoading()
        AndroidNetworking.get(CONFIGURATION).addHeaders(
            "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
        ).setTag("CONFIGURATION").setPriority(Priority.MEDIUM).build().getAsObject(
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

    private fun uploadDetailsWS(editedSSN: String, docName: String? = null) {
        showLoading()
        val fileRealPath = outputFileUri?.let { getRealPathFromURI(it) } ?: ""
        Log.e("checkFile", "outputFileUri: " + outputFileUri!!.path)
        Log.e("checkFile", "fileRealPath: " + fileRealPath)
        if (editedSSN.length == 9) {
            convertImageToPdf(this, Uri.parse(fileRealPath), 1, docName)
        } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            )
        ) {
            convertImageToPdf(this, Uri.parse(fileRealPath), 2, docName)
        } else {
            convertImageToPdf(this, Uri.parse(fileRealPath), 3, docName)
        }
    }

    private fun successAPI(response: UpdateDocumentResponse?) {
        response?.let {
            hideLoading()
            if (response.status!!) {
                if (documentsListItem!!.type.equals(Social_Security_Card) || documentsListItem!!.type.equals(
                        Co_Debtor_Social_Security_Card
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
                response.message?.let { it1 -> showToast(it1) }
            }
        }
    }

    fun setData(ocrResponse: OCRResponse?) {
        if (ocrResponse != null) {
            if (activityClickDocumentPhotoBinding.selectAutoLoanCompany.text != null) {
                var name = activityClickDocumentPhotoBinding.selectAutoLoanCompany.text.toString()

                if (activityClickDocumentPhotoBinding.selectAutoLoanCompany.text.toString() == "Mortgage Holder not listed above") {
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

    fun setDataSSN(ocrResponse: OCRResponse) {
        hideLoading()
        var str = ocrResponse.ssn
        str = str.replace("-", "")
        activityClickDocumentPhotoBinding.editSsn.setText(str)
    }

    override fun onReady(path: String?, which: Int, docName: String?) {

        Log.e("checkFile", "path: " + path)
        Log.e("checkFile", "which: " + which)
        Log.e("checkFile", "docName: " + docName)
        Log.e("checkFile", "docType: " + documentsListItem?.type)

        if (which == 1) {
            Log.i("dsfasdfadsfdsf", "request which 1 document_type  ${documentsListItem?.type}")
            AndroidNetworking.upload(UPDATE_DOCUMENT).addMultipartFile("image", File(path!!))
                .addMultipartParameter("document_type", documentsListItem?.type ?: "").addHeaders(
                    "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
                ).setPriority(Priority.HIGH).setTag("UPDATE_DOCUMENT").build()
                .setUploadProgressListener { _: Long, _: Long -> }.getAsObject(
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
                .addMultipartParameter("document_type", documentsListItem?.type ?: "").addHeaders(
                    "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
                ).setPriority(Priority.HIGH).setTag("UPDATE_DOCUMENT").build()
                .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }.getAsObject(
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
            val builder =
                AndroidNetworking.upload(UPDATE_DOCUMENT).addMultipartFile("image", File(path!!))
                    .addMultipartParameter("document_type", documentsListItem?.type ?: "")
            if (docName.isNullOrBlank().not() && documentsListItem!!.type!!.contains(
                    Other_Misc_Documents
                )
            ) {
                builder.addMultipartParameter("document_name", docName)
            }
            if (docName.isNullOrBlank().not() && documentsListItem!!.type!!.contains(
                    Miscellaneous_Doucments
                )
            ) {
                builder.addMultipartParameter("document_name", docName)
            }
            if (docName.isNullOrBlank().not() && (documentsListItem!!.type!!.contains(
                    Debtor_Pay_Stubs
                ) || documentsListItem!!.type!!.contains(Co_Debtor_Pay_Stubs))
            ) {
                builder.addMultipartParameter("document_paystub_date", docName)
                builder.addMultipartParameter("document_name", docName)
            }
            builder.addHeaders(
                "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            ).setPriority(Priority.HIGH).setTag("UPDATE_DOCUMENT").build()
                .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }.getAsObject(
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
                            anError.message?.let { showToast(it) }
                        }
                    })
        }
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
                Log.d("outputFileUri", "=========$outputFileUri")

                var type = ""
                if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
                    type = "mortgage"
                } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                        "Other_Loan"
                    )
                ) {
                    type = "loan"
                } else if (documentsListItem!!.type!!.contains(Prior_Year_Tax_Returns)) {
                    type = "tax"
                } else if (documentsListItem!!.type!!.contains(Prior_Year_Tax_Returns)) {
                    type = "tax2"
                } else if (documentsListItem!!.type!!.contains(W2_Last_Year) || documentsListItem!!.type!!.contains(
                        W2_Year_Before
                    )
                ) {
                    type = "w2Statements"
                } else if (documentsListItem!!.type!!.contains(Co_Debtor_Social_Security_Card) || documentsListItem!!.type!!.contains(
                        Social_Security_Card
                    )
                ) {
                    editSSN("")
                    type = "ssn"
                }

                if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                        ".png"
                    ) == true || outputFileUri!!.path?.contains(
                        ".jpeg"
                    ) == true
                ) {
                    BkOcrLogics().mlkitReader(outputFileUri!!, this@AddDocumentPhotoActivity, type)
                }

                if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                        ".png"
                    ) == true || outputFileUri!!.path?.contains(
                        ".jpeg"
                    ) == true
                ) {
                    activityClickDocumentPhotoBinding.profileImage.setImageURI(null)
                    activityClickDocumentPhotoBinding.profileImage.setImageURI(outputFileUri)
                } else {
                    activityClickDocumentPhotoBinding.pdfView.fromUri(outputFileUri).load()
                }

                imageAdded()
            }
        }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if ((requestCode == 121 || requestCode == 122 || requestCode == 125) && resultCode == Activity.RESULT_OK) {
            if (data != null) {
                if (requestCode == 122) {
                    outputFileUri = data.data!!

                    var isLicenseSSN = false
                    if (documentsListItem!!.type!!.contains(Co_Debtor_Social_Security_Card) || documentsListItem!!.type!!.contains(
                            Social_Security_Card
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
                    // docPaths.addAll(data.getParcelableArrayListExtra<Uri>(FilePickerConst.KEY_SELECTED_DOCS)!!)

                    if (docPaths.size == 0) {
                        return
                    }
                    outputFileUri = docPaths.get(0)
                }

                var type = ""
                if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
                    type = "mortgage"
                } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                        "Other_Loan"
                    )
                ) {
                    type = "loan"
                } else if (documentsListItem!!.type!!.contains(Prior_Year_Tax_Returns)) {
                    type = "tax"
                } else if (documentsListItem!!.type!!.contains(Prior_Year_Tax_Returns)) {
                    type = "tax2"
                } else if (documentsListItem!!.type!!.contains(W2_Last_Year) || documentsListItem!!.type!!.contains(
                        W2_Year_Before
                    )
                ) {
                    type = "w2Statements"
                } else if (documentsListItem!!.type!!.contains(Co_Debtor_Social_Security_Card) || documentsListItem!!.type!!.contains(
                        Social_Security_Card
                    )
                ) {
                    editSSN("")
                    type = "ssn"
                }

                if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                        ".png"
                    ) == true || outputFileUri!!.path?.contains(".jpeg") == true
                ) {
                    BkOcrLogics().mlkitReader(outputFileUri!!, this@AddDocumentPhotoActivity, type)
                }

                if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                        ".png"
                    ) == true || outputFileUri!!.path?.contains(".jpeg") == true
                ) {
                    activityClickDocumentPhotoBinding.profileImage.setImageURI(null)
                    activityClickDocumentPhotoBinding.profileImage.setImageURI(outputFileUri)
                } else {
                    activityClickDocumentPhotoBinding.pdfView.fromUri(outputFileUri).load()
                }

                imageAdded()
            }
        }
    }

    private fun noLoanVehichle() {
        val s = documentType.replace(" ", "_")

        val anbuilder = AndroidNetworking.post(UPDATE_SETTING).addBodyParameter("document_type", s)
            .addBodyParameter("not_own", propertyInt.toString()).addHeaders(
                "Authorization", "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            ).setPriority(Priority.HIGH).setTag("UPDATE_SETTING")

        anbuilder.build().setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }
            .getAsObject(
                UpdateSettingsDocumentResponse::class.java,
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
                            activityClickDocumentPhotoBinding.checkbox.isChecked = true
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

    private fun selectPDF() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "application/pdf"
        resultLauncher.launch(intent)
    }

    private fun startVideo(videoRaw: Int) {

        lateinit var video: Uri

        if (documentsListItem!!.is_attorney_doc == 1) {
            video = Uri.parse("android.resource://$packageName/" + R.raw.attorney)
        } else {
            if (videoRaw == 0) {
                return
            }
            video = Uri.parse("android.resource://$packageName/$videoRaw")
        }

        //activityClickDocumentPhotoBinding.videoView.setMediaController(MediaController(this))
        activityClickDocumentPhotoBinding.videoView.setMediaController(null)
        activityClickDocumentPhotoBinding.videoView.setVideoURI(video)
        if (documentsListItem!!.type.equals(Debtor_Pay_Stubs) || documentsListItem!!.type.equals(
                Co_Debtor_Pay_Stubs
            )
        ) {
            activityClickDocumentPhotoBinding.sampleDlImg2.visibility = View.GONE
        } else {
            activityClickDocumentPhotoBinding.sampleDlImg2.visibility = View.VISIBLE
        }
        activityClickDocumentPhotoBinding.videoView.visibility = View.VISIBLE
     //   activityClickDocumentPhotoBinding.viewforVideo.visibility = View.VISIBLE
        Handler(Looper.getMainLooper()).postDelayed(
            {
                activityClickDocumentPhotoBinding.videoView.start()
            }, 300
        )
        activityClickDocumentPhotoBinding.videoView.setOnPreparedListener { mp ->
            mp.isLooping = true // Optionally enable internal looping
        }
    }

    private fun openUploadDocWebView() {
        if (SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link == null || SharedData.getObject<ConfigurationMainResponse>(
                ConstantUtils.Configuration_Object
            )?.manual_doc_upload_link == ""
        ) {
            showToast("Please log-in to the application again to use this feature.")
            return
        }
        val loadURL =
            "${SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link}?document_type=${documentsListItem?.type}"
        println("URL==>$loadURL")
        val intent = Intent(this, WebviewActivity::class.java)
        intent.putExtra("title", "Document Upload")
        intent.putExtra("url", loadURL)
        startActivity(intent)/*val intent = Intent(this, WebviewActivity::class.java)
        intent.putExtra("title", "Document Upload")
        intent.putExtra(
            "url",
            SharedData.getObject<ConfigurationMainResponse>(ConstantUtils.Configuration_Object)?.manual_doc_upload_link
        )
        startActivity(intent)*/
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
            // Set up your image loader without using placeholder or error images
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
    private fun taxDialog(){
        // Inflate the custom dialog layout using ViewBinding
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        // Use ViewBinding to inflate layout
        val binding = TaxDialogBinding.inflate(LayoutInflater.from(this))
        dialog.setContentView(binding.root)
        dialog.setCancelable(false) // Prevent dismissing by clicking outside
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        // Close dialog when clicking the close button
        binding.btnClose.setOnClickListener {
            dialog.dismiss()
        }

        val htmlText = """<font color='#2247b8'>Online Access:</font> Download from Your Tax Filing Software""".trimIndent()
        val htmlText1 = """<font color='#2247b8'>Tax Preparer:</font> If a professional prepared your taxes, they generally keep a copy of them for up to 8 years. Contact them and ask for copies of the files tax returns. If you forgot who you filed them though. Look on the bottom of page two of your IRS tax return.""".trimIndent()
        val htmlText2 = """<font color='#2247b8'>IRS Website:</font> The IRS can provide you with a tax transcript (a summary) or a full copy of your return. For a Transcript (Free)""".trimIndent()
        val htmlText3 = """Visit the IRS Get Transcript Online tool. <font color='#2247b8'>https://www.irs.gov/individuals/get-transcript</font> """.trimIndent()
        binding.onlineAccess.text = Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY)
        binding.taxPreparer.text = Html.fromHtml(htmlText1, Html.FROM_HTML_MODE_LEGACY)
        binding.irsWebsite.text = Html.fromHtml(htmlText2, Html.FROM_HTML_MODE_LEGACY)
        binding.irsOnlineDescription.text = Html.fromHtml(htmlText3, Html.FROM_HTML_MODE_LEGACY)
        binding.irsOnlineDescription.setOnClickListener{
            val intent = Intent(this, WebviewActivity::class.java)
            intent.putExtra("title", "")
            intent.putExtra(
                "url", "https://www.irs.gov/individuals/get-transcript"
            )
            startActivity(intent)
        }
        dialog.show()
    }

}