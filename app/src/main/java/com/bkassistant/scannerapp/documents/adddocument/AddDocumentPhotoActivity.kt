package com.bkassistant.scannerapp.documents.adddocument

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.Window
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import com.addisonelliott.segmentedbutton.SegmentedButtonGroup
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.AppScanActivity
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.ScannerApplication
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.crop.CropScreen
import com.bkassistant.scannerapp.databinding.ActivityClickDocumentPhotoBinding
import com.bkassistant.scannerapp.documents.WebviewActivity
import com.bkassistant.scannerapp.documents.adapter.AutoLoanCompanyAdapter
import com.bkassistant.scannerapp.documents.adapter.MortgageLoanCompanyAdapter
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
import com.bkassistant.scannerapp.profile.adapter.MyStateListAdapter
import com.bkassistant.scannerapp.utils.*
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
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Other_Misc_Documents
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Prior_Year_Tax_Returns
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Social_Security_Card
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Vehicle_Registration
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.W2_Last_Year
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.W2_Year_Before
import com.bkassistant.scannerapp.utils.ConversionUtil.PdfReady
import com.bkassistant.scannerapp.utils.ConversionUtil.convertImageToPdf
import com.bkassistant.scannerapp.utils.FilePicker.showPicker
import com.bumptech.glide.Glide
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.livinglifetechway.quickpermissions_kotlin.runWithPermissions
import droidninja.filepicker.FilePickerConst
import kotlinx.android.synthetic.main.activity_click_document_photo.*
import kotlinx.android.synthetic.main.activity_click_document_photo.view.textView
import kotlinx.android.synthetic.main.activity_click_document_photo.view.textView2
import kotlinx.android.synthetic.main.activity_click_document_photo.view.textView4
import kotlinx.android.synthetic.main.activity_click_document_photo.view.textViewPayroll
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileNotFoundException


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class AddDocumentPhotoActivity : BaseActivity(), PdfReady {
    private var configurationStateList: List<ConfigurationState> = arrayListOf()
    private var autoLoanCompanyList: List<AutoLoanCompanyListData> = arrayListOf()
    private var mortgageLoanCompanyList: List<MortgageLoanCompanyListData> = arrayListOf()
    private lateinit var activityClickDocumentPhotoBinding: ActivityClickDocumentPhotoBinding
    var outputFileUri: Uri? = null
    var documentsListItem: DocumentListDatum? = null
    var autoLoanCompanyName: String? = ""
    var autoLoanCompanyAddress: String? = ""
    var autoLoanCompanyCity: String? = ""
    var autoLoanCompanyState: String? = ""
    var autoLoanCompanyZip: String? = ""
    var ocrCompanyName: String? = ""
    var selectedIdentificationNo = "0";
    var isFromGetDocument: Boolean? = false

    var state: String? = null
    var isCalledByAPi: Boolean = false
    var propertyInt = 0
    var documentType = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //activityClickDocumentPhotoBinding.editStatementDate.visibility = View.GONE
        println("autoLoanCompanyList" + autoLoanCompanyList.toString())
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

            if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                    "Other_Loan"
                )
                || documentsListItem!!.type!!.contains("Mortgage_Statement")
            ) {

                if (!documentsListItem!!.title.equals(
                        documentsListItem!!.type.toString().replace("_", " ")
                    )
                ) {
                    if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
                        val temp = documentsListItem!!.type.toString().replace("_", " ")
                        activityClickDocumentPhotoBinding.titleName.text = temp.substring(
                            0,
                            temp.length - 1
                        ) + "of " + temp.substring(temp.length - 1)
                    } else {
                        activityClickDocumentPhotoBinding.titleName.text =
                            documentsListItem!!.type.toString().replace("_", " ")
                    }
                }

                if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
                    checkbox.text = "I don't have any mortgage loans"
                    documentType = BkUtils.Companion.DocumentType.Mortgage_Statement.name
                } else {
                    checkbox.text = "I don't have any auto loans"
                    documentType = BkUtils.Companion.DocumentType.Auto_Loan.name
                }

                checkbox.visibility = View.VISIBLE

                document_picker.visibility = View.VISIBLE
                linearTutorialTextDoc.visibility = View.VISIBLE
            } else if (documentsListItem!!.type!!.contains(Vehicle_Registration)) {
                checkbox.visibility = View.VISIBLE
                checkbox.text = "I don't have any vehicles"

                document_picker.visibility = View.VISIBLE
                linearTutorialTextDoc.visibility = View.VISIBLE
                documentType = BkUtils.Companion.DocumentType.Vehicle_Registration.name
            } else if (documentsListItem!!.type!!.contains(W2_Last_Year)) {
                checkbox.visibility = View.VISIBLE
                checkbox.text = "I don't have any W-2 last year documents"

                document_picker.visibility = View.VISIBLE
                linearTutorialTextDoc.visibility = View.VISIBLE
                documentType = BkUtils.Companion.DocumentType.W2_Last_Year.name
            } else if (documentsListItem!!.type!!.contains(W2_Year_Before)) {
                checkbox.visibility = View.VISIBLE
                checkbox.text = "I don't have any W-2 year before documents"

                document_picker.visibility = View.VISIBLE
                linearTutorialTextDoc.visibility = View.VISIBLE
                documentType = BkUtils.Companion.DocumentType.W2_Year_Before.name
            } else if (documentsListItem!!.type!!.contains(Insurance_Documents)) {
                checkbox.visibility = View.VISIBLE
                checkbox.text = "I don't have any insurance documents"

                document_picker.visibility = View.VISIBLE
                linearTutorialTextDoc.visibility = View.VISIBLE
                documentType = BkUtils.Companion.DocumentType.Insurance_Documents.name
            } else if (documentsListItem!!.type!!.contains(Last_Year_Tax_Returns)) {
                checkbox.visibility = View.VISIBLE
                checkbox.text = "I don't have any last year tax returns"

                document_picker.visibility = View.VISIBLE
                linearTutorialTextDoc.visibility = View.VISIBLE
                documentType = BkUtils.Companion.DocumentType.Insurance_Documents.name
            } else if (documentsListItem!!.type!!.contains(Prior_Year_Tax_Returns)) {
                checkbox.visibility = View.VISIBLE
                checkbox.text = "I don't have any prior year tax returns"

                document_picker.visibility = View.VISIBLE
                linearTutorialTextDoc.visibility = View.VISIBLE
                documentType = BkUtils.Companion.DocumentType.Insurance_Documents.name
            } else if ((documentsListItem!!.type!!.contains(Debtor_Pay_Stubs)) || (documentsListItem!!.type!!.contains(Co_Debtor_Pay_Stubs)) ||
                (documentsListItem!!.type!!.contains(Debtor_Bank_Assistance)) || (documentsListItem!!.type!!.contains(Co_Debtor_Bank_Assistance))
            ) {
                //document_picker.visibility = View.VISIBLE
                //linearTutorialTextDoc.visibility = View.VISIBLE
                //documentType = BkUtils.Companion.DocumentType.PayStubs.name

                if (documentsListItem!!.payroll_login_link == "") {
                    activityClickDocumentPhotoBinding.scrollView.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.scanImg.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.bottomDetails.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.payStubsView.visibility = View.GONE
                    activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.scanTextView.visibility = View.VISIBLE
                } else {
                    activityClickDocumentPhotoBinding.scrollView.visibility = View.GONE
                    activityClickDocumentPhotoBinding.scanImg.visibility = View.GONE
                    activityClickDocumentPhotoBinding.bottomDetails.visibility = View.GONE
                    activityClickDocumentPhotoBinding.payStubsView.visibility = View.VISIBLE
                    activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.GONE
                    activityClickDocumentPhotoBinding.scanTextView.visibility = View.GONE

                    if((documentsListItem!!.type!!.contains(Debtor_Bank_Assistance)) || (documentsListItem!!.type!!.contains(Co_Debtor_Bank_Assistance))){
                        activityClickDocumentPhotoBinding.payStubsView.textViewPayroll.text = getString(R.string.bank_statement_assistance)
                        activityClickDocumentPhotoBinding.payStubsView.textView4.visibility = View.VISIBLE
                        activityClickDocumentPhotoBinding.payStubsView.textView2.visibility = View.INVISIBLE
                        activityClickDocumentPhotoBinding.payStubsView.textView.text = getString(R.string.bank_assistance_login)
                    }

                    activityClickDocumentPhotoBinding.videoImageView.setOnClickListener {
                        bottomsheetDilog()
                    }
                }

                activityClickDocumentPhotoBinding.loginButton.setOnClickListener {
                    ScannerApplication.isLoaded = true;

                    val intnt = Intent(this, WebviewActivity::class.java)
                    intnt.putExtra("title", documentsListItem!!.title)
                    intnt.putExtra("url", documentsListItem!!.payroll_login_link)
                    startActivity(intnt)
                    finish()
                }
            } else if (!(documentsListItem!!.type!!.contains(Social_Security_Card)) &&
                !documentsListItem!!.type!!.contains(Co_Debtor_Social_Security_Card)
            ) {
                document_picker.visibility = View.VISIBLE
                linearTutorialTextDoc.visibility = View.VISIBLE
                documentType = BkUtils.Companion.DocumentType.PayStubs.name
            }
        }

        activityClickDocumentPhotoBinding.checkbox.setOnCheckedChangeListener { _, isChecked ->

            documentType = documentsListItem!!.title!!
            if (isCalledByAPi) {
                isCalledByAPi = false
                return@setOnCheckedChangeListener
            }
            if (isChecked) {
                propertyInt = 1
            } else {
                propertyInt = 0
            }

            var message = ""
            if (isChecked) {
                propertyInt = 1
                if (documentsListItem!!.type!!.contains("Mortgage_Statement")) {
                    message = "Are you sure you don't have any mortgage loans?";
                } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                        "Other_Loan"
                    )
                ) {
                    message = "Are you sure you don't have auto loans?";
                } else if (documentsListItem!!.type!!.contains(Vehicle_Registration)) {
                    message = "Are you sure you don't have any vehicles?";
                } else if (documentsListItem!!.type!!.contains(W2_Last_Year)) {
                    message = "Are you sure you don't have any W-2 last year documents?";
                } else if (documentsListItem!!.type!!.contains(W2_Year_Before)) {
                    message = "Are you sure you don't have any W-2 year before documents?";
                } else if (documentsListItem!!.type!!.contains(Insurance_Documents)) {
                    message = "Are you sure you don't have any insurance documents?";
                } else if (documentsListItem!!.type!!.contains(Last_Year_Tax_Returns)) {
                    message = "Are you sure you don't have any last year tax returns?"
                } else if (documentsListItem!!.type!!.contains(Prior_Year_Tax_Returns)) {
                    message = "Are you sure you don't have any prior year tax returns?"
                }
            } else {
                propertyInt = 0
                message = "Are you sure you want to deselect \"" + checkbox.text + "\"";
            }

            AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("Confirm") { dialog, which ->
                    noLoanVehichle()
                    if (propertyInt == 0) {
                        showToast("You have successfully deselected \"" + checkbox.text + "\"")
                    }

                }.setNegativeButton("Cancel") { dialog, which ->
                    isCalledByAPi = true
                    activityClickDocumentPhotoBinding.checkbox.isChecked =
                        !activityClickDocumentPhotoBinding.checkbox.isChecked
                }.show()
        }

        document_picker.setOnClickListener {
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

            runWithPermissions(
                android.Manifest.permission.CAMERA,
                android.Manifest.permission.READ_EXTERNAL_STORAGE,
                android.Manifest.permission.WRITE_EXTERNAL_STORAGE

            ) {
                val colors = arrayOf("Gallery", "Files")
                val builder: AlertDialog.Builder = AlertDialog.Builder(this)
                builder.setItems(colors) { dialog, which ->
                    if (which == 0) {
                        ImagePicker.Companion.with(this)
                            .galleryOnly()
                            .start(122)
                    } else {
                        showPicker(this)
                    }
                }
                builder.show()

            }
        }

        isFromGetDocument = false
        if (intent.hasExtra("isFromGetDocument")) {
            isFromGetDocument = intent.getBooleanExtra("isFromGetDocument", false)

            if (isFromGetDocument!!) {
                activityClickDocumentPhotoBinding.checkbox.visibility = View.GONE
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

                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE
                //harshid, to open direct camera if from documents
                /*if (isFromGetDocument!!) {
                    captureImage()
                }*/
            }

            documentsListItem!!.type.equals(Prior_Year_Tax_Returns, true) -> {
                activityClickDocumentPhotoBinding.pleaseUpload.setText(R.string.please_upload_this_document_shown_above_first)
                activityClickDocumentPhotoBinding.pleaseUpload.visibility = View.GONE
                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.segmentGroupSecurityNumber.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE

                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE
                //harshid, to open direct camera if from documents
                /*if (isFromGetDocument!!) {
                    captureImage()
                }*/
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

                //harshid, to open direct camera if from documents
                /*if (isFromGetDocument!!) {
                    captureImage()
                }*/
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

                //harshid, to open direct camera if from documents
                /*if (isFromGetDocument!!) {
                    captureImage()
                }*/

            }

            //harshid
            documentsListItem!!.type?.equals(Debtor_Pay_Stubs) == true || documentsListItem!!.type?.equals(Co_Debtor_Pay_Stubs) == true || documentsListItem!!.type!!.contains(Debtor_Bank_Assistance) || documentsListItem!!.type!!.contains(Co_Debtor_Bank_Assistance)
            -> {
                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE

                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE


                //to open direct camera if from documents
                /*if (isFromGetDocument!!) {
                    captureImage()
                }*/
            }
            /*documentsListItem!!.type?.equals(Vehicle_Registration) == true -> {
                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE

                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE


                //to open direct camera if from documents
                if (isFromGetDocument!!) {
                    captureImage()
                }
            }*/
            documentsListItem!!.type?.equals(Vehicle_Registration) == true
                    || documentsListItem!!.type?.equals(W2_Last_Year) == true
                    || documentsListItem!!.type?.equals(W2_Year_Before) == true
                    || documentsListItem!!.type?.equals(Insurance_Documents) == true
                    || documentsListItem!!.type?.equals(Other_Misc_Documents) == true
                    || documentsListItem!!.type?.equals(Android_test_1) == true
                    || documentsListItem!!.type?.equals(Android_test_2) == true
                    || documentsListItem!!.type?.equals(BK_Questionnaire_edited) == true -> {

                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                //activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE

                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE

                //to open direct camera if from documents
                /*if (isFromGetDocument!!) {
                    captureImage()
                }*/
            }

            /*documentsListItem!!.type?.equals(BK_Questionnaire_edited) == true -> {

                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE

                //to open direct camera if from documents
                if (isFromGetDocument!!) {
                    captureImage()
                }
            }*/
            documentsListItem!!.type?.equals(Just_Added_this_Document_Scanner) == true -> {

                activityClickDocumentPhotoBinding.linearTutorialText.visibility = View.GONE
                activityClickDocumentPhotoBinding.tvTutorialText.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.ivPlayIcon.visibility = View.GONE
            }
            //end of harshid

        }

        // Harshid
        activityClickDocumentPhotoBinding.segmentGroupSecurityNumber.setOnPositionChangedListener {
            when (it) {
                0 -> {
                    selectedIdentificationNo = "0";
                    activityClickDocumentPhotoBinding.idTypeTextview.text = "SSN:"
                }

                1 -> {
                    selectedIdentificationNo = "1";
                    activityClickDocumentPhotoBinding.idTypeTextview.text = "ITIN:"
                }
            }
        }
        //End of Harshid

        activityClickDocumentPhotoBinding.scanImg.setOnClickListener {

            if (activityClickDocumentPhotoBinding.checkbox.isChecked) {
                activityClickDocumentPhotoBinding.checkbox.isChecked = false
                return@setOnClickListener
            }

            if (documentsListItem?.type == "Social_Security_Card") {
                //commented by Harshid
                /*val selectedSecurityNumber =
                    activityClickDocumentPhotoBinding.selectSecurityNumber.selectedItem.toString()
                if (selectedSecurityNumber == "Identifcation Type") {
                    showToast("Please select identification type")
                } else if (selectedSecurityNumber == "SSN") {
                    selectedIdentificationNo = "0";
                    activityClickDocumentPhotoBinding.idTypeTextview.text = "SSN:"
                    captureImage()
                } else if (selectedSecurityNumber == "ITIN") {
                    selectedIdentificationNo = "1";
                    activityClickDocumentPhotoBinding.idTypeTextview.text = "ITIN:"
                    captureImage()
                } else {
                    captureImage()
                }*/
                captureImage()


            } else if (documentsListItem?.type == "Co_Debtor_Social_Security_Card") {
                //commented by Harshid
                /*val selectedSecurityNumber =
                                  activityClickDocumentPhotoBinding.selectSecurityNumber.selectedItem.toString()
                              if (selectedSecurityNumber == "Identifcation Type") {
                                  showToast("Please select identification type")
                              } else if (selectedSecurityNumber == "SSN") {
                                  selectedIdentificationNo = "0";
                                  captureImage()
                              } else if (selectedSecurityNumber == "ITIN") {
                                  selectedIdentificationNo = "1";
                                  captureImage()
                              } else {
                                  captureImage()
                              }*/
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
            } else {
                captureImage()
            }
        }

        activityClickDocumentPhotoBinding.cancelDetails.setOnClickListener {
            captureImage()
        }

        activityClickDocumentPhotoBinding.back.setOnClickListener {
            finish()
        }

        activityClickDocumentPhotoBinding.submitDetails.setOnClickListener {
            if (isNetworkConnected(this)) {
                val editedSSN = activityClickDocumentPhotoBinding.editSsn.text.toString()
                val edited_loan_company =
                    activityClickDocumentPhotoBinding.editLoanCompanyName.text.toString()
                val edited_amount_own =
                    activityClickDocumentPhotoBinding.editLoanAmount.text.toString()
                val edited_account_number =
                    activityClickDocumentPhotoBinding.editLoanAccNo.text.toString()
                val edited_date =
                    activityClickDocumentPhotoBinding.editStatementDate.text.toString()
                val edited_monthly_payment =
                    activityClickDocumentPhotoBinding.editLoanMonthlyPayment.text.toString()
                val edited_address =
                    activityClickDocumentPhotoBinding.editLoanAddress.text.toString()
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
                    readTextAPIforSSN(
                        documentsListItem?.type,
                        editedSSN.toString(),
                        selectedIdentificationNo
                    )
                }
                if (documentsListItem?.type == Co_Debtor_Social_Security_Card) {
                    readTextAPIforSSN(
                        documentsListItem?.type,
                        editedSSN.toString(),
                        selectedIdentificationNo
                    )
                }
                if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                        "Other_Loan"
                    )
                ) {
                    readTextAPIforAutoLoanDataUpload(
                        documentsListItem?.type,
                        edited_loan_company.toString(),
                        edited_amount_own.toString(),
                        edited_account_number.toString(),
//                        edited_date.toString(),
                        edited_monthly_payment.toString(),
                        edited_address.toString(),
                        edited_city.toString(),
                        edited_state.toString(),
                        edited_zip.toString(),
                        edited_past_due_amount.toString(),
                        ""
//                        edited_vin_number.toString()
                    )
                }

                if (documentsListItem?.type!!.contains("Mortgage_Statement")) {
                    readTextAPIforAutoLoanDataUpload(
                        documentsListItem?.type,
                        edited_loan_company.toString(),
                        edited_amount_own.toString(),
                        edited_account_number.toString(),
//                        edited_date.toString(),
                        edited_monthly_payment.toString(),
                        edited_address.toString(),
                        edited_city.toString(),
                        edited_state.toString(),
                        edited_zip.toString(),
                        edited_past_due_amount.toString(),
                        edited_interest_rate.toString()
//                        edited_vin_number.toString()
                    )
                }
                submitDocumentPopup(resources.getString(R.string.are_you_sure), editedSSN)
            } else {
                showToast(resources.getString(R.string.internet_not_available))
            }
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

        if (documentsListItem!!.type.equals(Social_Security_Card) || documentsListItem!!.type.equals(
                Co_Debtor_Social_Security_Card
            )
        ) {
            Glide.with(this).load(R.drawable.ssn_scan_v2)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)
        } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            )
        ) {
            Glide.with(this).load(R.drawable.auto_statements_v2)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)
        } else if (documentsListItem!!.type!!.contains("Mortgage_Statement")
        ) {
            Glide.with(this).load(R.drawable.mortgage_scanner_v2)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)
        } else if (documentsListItem!!.type!!.contains(Other_Misc_Documents)
        ) {
            Glide.with(this).load(R.drawable.misc_v2)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)
        } else if (documentsListItem!!.type!!.contains(Vehicle_Registration)) {
            Glide.with(this).load(R.drawable.vehicle_registration_v2)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)
        } else if (documentsListItem!!.type.equals(W2_Last_Year) || documentsListItem!!.type.equals(
                W2_Year_Before
            )
        ) {
            Glide.with(this).load(R.drawable.tax_v2)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)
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
            Glide.with(this).load(R.drawable.pay_stab_v2)
                .into(activityClickDocumentPhotoBinding.sampleDlImg)
        } else {
            if (documentsListItem!!.sampleImg!!.length > 0) {
                activityClickDocumentPhotoBinding.sampleDlImg.visibility = View.VISIBLE
                Glide.with(this).load(documentsListItem?.sampleImg)
                    .into(activityClickDocumentPhotoBinding.sampleDlImg)
            } else {
                activityClickDocumentPhotoBinding.sampleDlImg.visibility = View.VISIBLE
                Glide.with(this).load(R.drawable.misc_v2)
                    .into(activityClickDocumentPhotoBinding.sampleDlImg)
            }

        }

        if (!isFromGetDocument!!) {
            getVehicles()
        }
    }

    private fun submitDocumentPopup(string: String, editedSSN: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Submit Document")
            .setMessage(string)
            .setCancelable(false)
            .setNeutralButton(resources.getString(R.string.cancel)) { dialog, which ->
                // Respond to neutral button press
                dialog.cancel()
            }
            .setPositiveButton(resources.getString(R.string.okay)) { dialog, which ->
                // Respond to positive button press
                dialog.cancel()
                if (isNetworkConnected(this)) {
                    uploadDetailsWS(editedSSN)
                } else {
                    showToast(resources.getString(R.string.internet_not_available))
                }
            }
            .show()
    }

    private fun showSelectStateDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.state_list_dialog)
        val stateListView = dialog.findViewById(R.id.state_list_view) as ListView
        val myListAdapter = MyStateListAdapter(this, configurationStateList)
        println("messages" + configurationStateList.toString())

        stateListView.adapter = myListAdapter

        stateListView.setOnItemClickListener { adapterView, _, position, _ ->
            val itemAtPos: ConfigurationState =
                adapterView.getItemAtPosition(position) as ConfigurationState
            activityClickDocumentPhotoBinding.editLoanState.setText(itemAtPos.stateName)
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
            val autoLoanCompanyListView =
                companyNameDialog.findViewById(R.id.state_list_view) as ListView
            val autoLoanCompanyListAdapter = AutoLoanCompanyAdapter(this, autoLoanCompanyList)
            autoLoanCompanyListView.adapter = autoLoanCompanyListAdapter
            autoLoanCompanyListView.setOnItemClickListener { adapterView, _, position, _ ->
                val itemAtPos: AutoLoanCompanyListData =
                    adapterView.getItemAtPosition(position) as AutoLoanCompanyListData
                activityClickDocumentPhotoBinding.selectAutoLoanCompany.setText(itemAtPos.alcomp_name)
                autoLoanCompanyName = itemAtPos.alcomp_name
                autoLoanCompanyAddress = itemAtPos.alcomp_address
                autoLoanCompanyCity = itemAtPos.alcomp_city
                autoLoanCompanyState = itemAtPos.alcomp_state
                autoLoanCompanyZip = itemAtPos.alcomp_zip
                companyNameDialog.dismiss()
            }
        }
        if (documentsListItem?.type!!.contains("Mortgage_Statement")) {
            val mortgageLoanCompanyListView =
                companyNameDialog.findViewById(R.id.state_list_view) as ListView
            val mortgageLoanCompanyListAdapter =
                MortgageLoanCompanyAdapter(this, mortgageLoanCompanyList)
            mortgageLoanCompanyListView.adapter = mortgageLoanCompanyListAdapter
            mortgageLoanCompanyListView.setOnItemClickListener { adapterView, _, position, _ ->
                val itemAtPos: MortgageLoanCompanyListData =
                    adapterView.getItemAtPosition(position) as MortgageLoanCompanyListData
                activityClickDocumentPhotoBinding.selectAutoLoanCompany.setText(itemAtPos.mortgage_name)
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
            activityClickDocumentPhotoBinding.selectAutoLoanCompany.setText(itemAtPos.alcomp_name)
            autoLoanCompanyName = itemAtPos.alcomp_name
            autoLoanCompanyAddress = itemAtPos.alcomp_address
            autoLoanCompanyCity = itemAtPos.alcomp_city
            autoLoanCompanyState = itemAtPos.alcomp_state
            autoLoanCompanyZip = itemAtPos.alcomp_zip
        }
    }

    private fun getDocumentsListWS() {
        showLoading()
        AndroidNetworking.get(DOCUMENTS_LIST)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setTag("DOCUMENTS_LIST")
            .setPriority(Priority.HIGH)
            .build()
            .getAsObject(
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

    fun bottomsheetDilog() {

        Log.d(
            "====",
            "bottomsheetDilog :: " + documentsListItem?.tutorialVideo?.en!! + " :: tutorialVideo : sp ::  " + documentsListItem?.tutorialVideo?.sp!!
        )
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
            val webSettings = webView?.settings
            webSettings?.javaScriptEnabled = true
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
        finish()
    }

    private fun captureImage() {
        if (!checkPermission(this)) {
            permissionsSetup()
        } else {
            openActivityForResult()
        }
    }

    fun openActivityForResult() {
        if (documentsListItem!!.type!!.contains(Co_Debtor_Social_Security_Card) || documentsListItem!!.type!!.contains(
                Social_Security_Card
            )
        ) {
            ConstantUtils.isLicenseSSN = true
        } else {
            ConstantUtils.isLicenseSSN = false
        }
        startForResult.launch(Intent(this, AppScanActivity::class.java))
    }

    val startForResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intent = result.data
                val extras = intent?.extras
                outputFileUri = Uri.parse(extras?.getString("filepath"))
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

                BkOcrLogics().mlkitReader(outputFileUri!!, this@AddDocumentPhotoActivity, type)

                activityClickDocumentPhotoBinding.profileImage.setImageURI(outputFileUri)
                imageAdded()

                /*outputFileUri?.let { it ->
                    val bitmap = it.let { decodeBitmapUri(this, it) }
                    *//*if (documentsListItem?.type == "Social_Security_Card") {

                        val byteArrayOutputStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)

                        *//**//*Utils.bitmapToMat(bitmap, input_image);
                        if (input_image.channels() == 4) {
                            Imgproc.cvtColor(input_image, input_image, Imgproc.COLOR_RGBA2BGR)
                        }*//**//*

                        // Harshid
                        var ssnumber = ""//BkUtils.getTextInfoFromBitmap(applicationContext, bitmap)
                        // End of Harshid

                        editSSN(ssnumber.replace("-", ""))
                        readTextAPIforSSN(documentsListItem?.type, "", "")
                    }

                    if (documentsListItem?.type == "Co_Debtor_Social_Security_Card") {
                        val bitmap = it.let { decodeBitmapUri(this, it) }
                        val bmOptions = BitmapFactory.Options()
                        val byteArrayOutputStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)

                        *//**//*Utils.bitmapToMat(bitmap, input_image);
                        if (input_image.channels() == 4) {
                            Imgproc.cvtColor(input_image, input_image, Imgproc.COLOR_RGBA2BGR)
                        }*//**//*

                        //Harshid
                        var ssnumber = ""//BkUtils.getTextInfoFromBitmap(applicationContext, bitmap)
                        //End of Harshid

                        editSSN(ssnumber.replace("-", ""))
                        readTextAPIforSSN(documentsListItem?.type, "", "")
                    }*//*

                    if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains("Other_Loan")) {
                        try {
                            val bitmap = it.let { decodeBitmapUri(this, it) }
                            var loanCompany_name = autoLoanCompanyName.toString()

                            var companyName = ""

                            var monthlyPayment = ""
                            var pastDueAmount = ""
                            var accountNo = ""
                            var statementDate = ""
                            var loanAmount = ""
                            var address = autoLoanCompanyAddress.toString()
                            var city = autoLoanCompanyCity.toString()
                            var state = autoLoanCompanyState.toString()
                            var zip = autoLoanCompanyZip.toString()
                            var vinNumber = ""
                            var interestRate = ""

                            val byteArrayOutputStream = ByteArrayOutputStream()
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream)

                            *//*Utils.bitmapToMat(bitmap, input_image);
                            if (input_image.channels() == 4) {
                                Imgproc.cvtColor(input_image, input_image, Imgproc.COLOR_RGBA2BGR)
                            }*//*

                            //Harshid
                            *//*val textRecognizer = TextRecognizer.Builder(
                                applicationContext
                            ).build()
                            val newBitmap = bitmap
                            newBitmap.compress(
                                Bitmap.CompressFormat.JPEG,
                                50,
                                ByteArrayOutputStream()
                            )

                            val textBlocks =
                                textRecognizer.detect(Frame.Builder().setBitmap(newBitmap).build())
                            for (i in 0 until textBlocks.size()) {
                                val textBlock = textBlocks[textBlocks.keyAt(i)]
                                if (textBlock.value.equals("accountnumber"))
                                    accountNo = textBlock.value
//                            else if (r.label.equals("outstanding"))
//                                lastname = r.label.replace("LN", "")
                                else if (textBlock.value.equals("interestrate"))
                                    interestRate = textBlock.value
                                else if (textBlock.value.equals("regularpayment"))
                                    monthlyPayment = textBlock.value
                                else if (textBlock.value.equals("totalamountdue"))
                                    loanAmount = textBlock.value
                                else if (textBlock.value.equals("loannumber"))
                                    accountNo = textBlock.value
                                else if (textBlock.value.equals("pastduepayment"))
                                    pastDueAmount = textBlock.value
//                            else if (r.label.equals("payoff"))
//                                license = r.label
                            }*//*
                            //End of Harshid

                            editAutoLoanDocument(
                                loanCompany_name,
                                accountNo,
                                loanAmount,
                                interestRate,
                                monthlyPayment,
                                pastDueAmount,
                                statementDate,
                                address,
                                city,
                                state,
                                zip,
                                vinNumber
                            )
                        } catch (
                            e: Exception
                        ) {
                            e.printStackTrace()
                        }
                    }

                    if (documentsListItem?.type!!.contains("Mortgage_Statement")) {
                        val bitmap = it.let { decodeBitmapUri(this, it) }
                        var loanCompany_name = autoLoanCompanyName.toString()

                        val byteArrayOutputStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)

                        var accountNo = ""
                        var interestRate = ""
                        var loanAmount = ""

                        var companyName = ""

                        var monthlyPayment = ""
                        var pastDueAmount = ""
                        var statementDate = ""
                        var address = autoLoanCompanyAddress.toString()
                        var city = autoLoanCompanyCity.toString()
                        var state = autoLoanCompanyState.toString()
                        var zip = autoLoanCompanyZip.toString()
                        var vinNumber = ""

                        *//*textRecognizer.process(InputImage.fromBitmap(bitmap, 0))
                            .addOnSuccessListener { visionText ->

                                visionText.textBlocks.find { block ->
                                    block.text.lowercase()
                                        .contains(ACC_NO) || block.text.lowercase()
                                        .contains(LOAN_NO)
                                }?.let { textBlock ->
                                    accountNo = textBlock.text.lowercase().replace(ACC_NO, "")
                                        .replace(LOAN_NO, "").replace(".", "")
                                        .replace(":", "").trim()
                                }

                                var rateBlockIndex = 0
                                var rateLineIndex = 0

                                var pBlockIndex = 0
                                var pLineIndex = 0

                                var overBlockIndex = 0
                                var overLineIndex = 0

                                var monthlyBlockIndex = 0
                                var monthlyLineIndex = 0

                                visionText.textBlocks.forEachIndexed { index, textBlock ->

                                    Log.e("ML Text", textBlock.text)

                                    textBlock.lines.forEachIndexed { lineIndex, line ->

                                        if (line.text.lowercase().contains(IN_RATE)) {
                                            rateBlockIndex = index + 1
                                            rateLineIndex = lineIndex

                                            if (visionText.textBlocks.size > rateBlockIndex && visionText.textBlocks[rateBlockIndex].lines.size > rateLineIndex) {
                                                interestRate =
                                                    visionText.textBlocks[rateBlockIndex].lines[rateLineIndex].text.replace(
                                                        "$",
                                                        ""
                                                    )
                                            }
                                        } else if (line.text.lowercase().contains(PRINCIPAL)) {
                                            pBlockIndex = index + 1
                                            pLineIndex = lineIndex

                                            if (visionText.textBlocks.size > pBlockIndex && visionText.textBlocks[pBlockIndex].lines.size > pLineIndex) {
                                                loanAmount =
                                                    visionText.textBlocks[pBlockIndex].lines[pLineIndex].text.replace(
                                                        "$",
                                                        ""
                                                    )
                                            }
                                        } else if (line.text.lowercase().contains(OVERDUE)) {
                                            overBlockIndex = index + 1
                                            overLineIndex = lineIndex

                                            if (visionText.textBlocks.size > overBlockIndex && visionText.textBlocks[overBlockIndex].lines.size > overLineIndex) {
                                                pastDueAmount =
                                                    visionText.textBlocks[overBlockIndex].lines[overLineIndex].text.replace(
                                                        "$",
                                                        ""
                                                    )
                                            }
                                        } else if (line.text.lowercase().contains(MONTHLY)) {
                                            monthlyBlockIndex = index + 1
                                            monthlyLineIndex = lineIndex

                                            if (visionText.textBlocks.size > monthlyBlockIndex && visionText.textBlocks[monthlyBlockIndex].lines.size > monthlyLineIndex) {
                                                monthlyPayment =
                                                    visionText.textBlocks[monthlyBlockIndex].lines[monthlyLineIndex].text.replace(
                                                        "$",
                                                        ""
                                                    )
                                            }
                                        }
                                    }

                                }

                                editAutoLoanDocument(
                                    loanCompany_name,
                                    accountNo,
                                    loanAmount,
                                    interestRate,
                                    monthlyPayment,
                                    pastDueAmount,
                                    statementDate,
                                    address,
                                    city,
                                    state,
                                    zip,
                                    vinNumber
                                )
                            }.addOnFailureListener {
                                Log.e("ML DATA Error", it.toString())

                                Toast.makeText(
                                    this@AddDocumentPhotoActivity,
                                    it.toString(),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }*//*

                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)

                    }
                    if (documentsListItem?.type == "Prior_Year_Tax_Returns") {
                        val bitmap = it.let { decodeBitmapUri(this, it) }
                        var year = ""
                        var b = ""
                        var c = ""

                        val byteArrayOutputStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)

                        *//*Utils.bitmapToMat(bitmap, input_image);
                        if (input_image.channels() == 4) {
                            Imgproc.cvtColor(input_image, input_image, Imgproc.COLOR_RGBA2BGR)
                        }*//*
                    }
                    if (documentsListItem?.type == Vehicle_Registration
                        || documentsListItem!!.type == W2_Last_Year
                        || documentsListItem!!.type == W2_Year_Before
                        || documentsListItem!!.type == Insurance_Documents
                        || documentsListItem!!.type == Other_Misc_Documents
                        || documentsListItem!!.type == BK_Questionnaire_edited
                    ) {
                        val bitmap = it.let { decodeBitmapUri(this, it) }
                        val byteArrayOutputStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
                    }
                    activityClickDocumentPhotoBinding.profileImage.setImageURI(outputFileUri)
                    imageAdded()
                }*/
            } else {
                Toast.makeText(this, "Failed to load Image", Toast.LENGTH_SHORT)
                    .show()
            }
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
                ) || ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.READ_MEDIA_IMAGES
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

        checkbox.visibility = View.GONE
        if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(".png") == true ||
            outputFileUri!!.path?.contains(".jpeg") == true
        ) {
            activityClickDocumentPhotoBinding.profileImage.visibility = View.VISIBLE
            activityClickDocumentPhotoBinding.pdfView.visibility = View.GONE
        } else {
            activityClickDocumentPhotoBinding.profileImage.visibility = View.GONE
            activityClickDocumentPhotoBinding.pdfView.visibility = View.VISIBLE
        }

        activityClickDocumentPhotoBinding.bottomDetails.visibility = View.VISIBLE
        activityClickDocumentPhotoBinding.addImage.visibility = View.GONE
        activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.GONE
        activityClickDocumentPhotoBinding.scanTextView.visibility = View.GONE
        activityClickDocumentPhotoBinding.sampleDlImg.visibility = View.GONE

        when {
            documentsListItem!!.type.equals(Social_Security_Card, true) -> {
                activityClickDocumentPhotoBinding.editSsnLayout.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility = View.GONE
                showLoading()
            }

            documentsListItem!!.type.equals(Co_Debtor_Social_Security_Card, true) -> {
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
                activityClickDocumentPhotoBinding.editInterestRateLayout.visibility =
                    View.VISIBLE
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
            documentsListItem!!.type?.contains(Vehicle_Registration) == true
                    || documentsListItem!!.type?.contains(W2_Last_Year) == true
                    || documentsListItem!!.type?.contains(W2_Year_Before) == true
                    || documentsListItem!!.type?.contains(Insurance_Documents) == true
                    || documentsListItem!!.type?.contains(Other_Misc_Documents) == true
                    || documentsListItem!!.type?.contains(BK_Questionnaire_edited) == true -> {
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility =
                    View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility =
                    View.GONE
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
            id_type_textview.text = "SSN: "
        } else {
            id_type_textview.text = "ITIN: "
        }
        activityClickDocumentPhotoBinding.editSsn.setText(social_security_number)
        hideLoading()


        //below commented by Harshid
        /*when {
            documentsListItem!!.type.equals(Social_Security_Card, true) -> {
                activityClickDocumentPhotoBinding.editSsn.setText(social_security_number)
                hideLoading()
            }
        }
        when {
            documentsListItem!!.type.equals(Co_Debtor_Social_Security_Card, true) -> {
                if (selectedIdentificationNo == "0") {
                    id_type_textview.text = "SSN: "
                } else {
                    id_type_textview.text = "ITIN: "
                }
                activityClickDocumentPhotoBinding.editSsn.setText(social_security_number)
                hideLoading()
            }
        }*/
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
            documentsListItem!!.type!!.contains("Auto_Loan") == true || documentsListItem!!.type!!.contains(
                "Other_Loan"
            ) == true -> {

                activityClickDocumentPhotoBinding.editLoanCompanyName.setText(companyName)
                activityClickDocumentPhotoBinding.editLoanAccNo.setText(accountNo)
                activityClickDocumentPhotoBinding.editLoanAmount.setText(loanAmount)
                activityClickDocumentPhotoBinding.editLoanMonthlyPayment.setText(monthlyPayment)
                activityClickDocumentPhotoBinding.editLoanPastDueAmount.setText(pastDueAmount)
                activityClickDocumentPhotoBinding.editStatementDate.setText(loanDate)
                activityClickDocumentPhotoBinding.editLoanAddress.setText(address)
                activityClickDocumentPhotoBinding.editLoanCity.setText(city)
                activityClickDocumentPhotoBinding.editLoanState.setText(state)
                activityClickDocumentPhotoBinding.editLoanZip.setText(zip)
                activityClickDocumentPhotoBinding.editLoanVinNumber.setText(vinNumber)
                hideLoading()
            }

            documentsListItem!!.type!!.contains("Mortgage_Statement") == true -> {
                activityClickDocumentPhotoBinding.editLoanCompanyName.setText(companyName)
                activityClickDocumentPhotoBinding.editLoanAccNo.setText(accountNo)
                activityClickDocumentPhotoBinding.editLoanAmount.setText(loanAmount)
                activityClickDocumentPhotoBinding.editInterestRate.setText(interestRate)
                activityClickDocumentPhotoBinding.editLoanMonthlyPayment.setText(monthlyPayment)
                activityClickDocumentPhotoBinding.editLoanPastDueAmount.setText(pastDueAmount)
                activityClickDocumentPhotoBinding.editStatementDate.setText(loanDate)
                activityClickDocumentPhotoBinding.editLoanAddress.setText(address)
                activityClickDocumentPhotoBinding.editLoanCity.setText(city)
                activityClickDocumentPhotoBinding.editLoanState.setText(state)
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
        activityClickDocumentPhotoBinding.sampleDlImg.visibility = View.VISIBLE
    }

    private fun viewadded() {
        activityClickDocumentPhotoBinding.profileImage.visibility = View.GONE
        activityClickDocumentPhotoBinding.bottomDetails.visibility = View.GONE
        activityClickDocumentPhotoBinding.scanImg.visibility = View.VISIBLE
        activityClickDocumentPhotoBinding.addImage.visibility = View.VISIBLE
        if ((documentsListItem!!.type!!.contains(Debtor_Pay_Stubs)) || (documentsListItem!!.type!!.contains(
                Co_Debtor_Pay_Stubs
            )) ||
            (documentsListItem!!.type!!.contains(Debtor_Bank_Assistance)) || (documentsListItem!!.type!!.contains(Co_Debtor_Bank_Assistance))
        ) {
            if (documentsListItem!!.payroll_login_link == "") {
                document_picker.visibility = View.VISIBLE
                linearTutorialTextDoc.visibility = View.VISIBLE

                activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.VISIBLE
                activityClickDocumentPhotoBinding.scanTextView.visibility = View.VISIBLE
            } else {
                document_picker.visibility = View.GONE
                linearTutorialTextDoc.visibility = View.GONE

                activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.GONE
                activityClickDocumentPhotoBinding.scanTextView.visibility = View.GONE
            }
        } else {
            activityClickDocumentPhotoBinding.imageViewAdd.visibility = View.VISIBLE
            activityClickDocumentPhotoBinding.scanTextView.visibility = View.VISIBLE
        }

        activityClickDocumentPhotoBinding.sampleDlImg.visibility = View.VISIBLE
    }

    private fun getProfileSetupWS() {
        showLoading()
        AndroidNetworking.get(CONFIGURATION)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setTag("CONFIGURATION")
            .setPriority(Priority.MEDIUM)
            .build()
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

    private fun uploadDetailsWS(editedSSN: String) {
        showLoading()
        val fileRealPath = outputFileUri?.let { getRealPathFromURI(it) } ?: ""
        if (editedSSN.length == 9) {
            convertImageToPdf(this, Uri.parse(fileRealPath), 1)
        } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            )
        ) {
            convertImageToPdf(this, Uri.parse(fileRealPath), 2)
        } else {
            convertImageToPdf(this, Uri.parse(fileRealPath), 3)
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

    fun setData(ocrResponse: OCRResponse) {

        var name = activityClickDocumentPhotoBinding.selectAutoLoanCompany.text.toString()

        if (activityClickDocumentPhotoBinding.selectAutoLoanCompany.text.toString() == "Mortgage Holder not listed above") {
            name = ocrResponse.serviceName
        }

        var address = autoLoanCompanyAddress.toString()
        var city = autoLoanCompanyCity.toString()
        var state = autoLoanCompanyState.toString()
        var zip = autoLoanCompanyZip.toString()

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

    fun setDataTax(ocrResponse: OCRResponse) {
        activityClickDocumentPhotoBinding.apply {
            lastPriorTaxYearLayout.visibility = View.VISIBLE
            lastPriorTaxWagesSalaryLayout.visibility = View.VISIBLE
            lastPriorTaxExcemptInterestLayout.visibility = View.VISIBLE
            lastPriorTaxQualifiedDividendsLayout.visibility = View.VISIBLE
            lastPriorTaxIraDistributionsLayout.visibility = View.VISIBLE
            lastPriorTaxPensionsAndAnnuitiesLayout.visibility = View.VISIBLE
            lastPriorTaxSocialSecurityBenefitsLayout.visibility = View.VISIBLE
        }
        last_prior_tax_social_security_benefits_text.setText(ocrResponse.otherIncomeFromSchedule)
        last_prior_tax_pensions_and_annuities_text.setText(ocrResponse.pensionsAndAnnuities)
        last_prior_tax_ira_distributions_text.setText(ocrResponse.iraDistributions)
        last_prior_tax_qualified_dividends_text.setText(ocrResponse.qualifiedDividends)
        last_prior_tax_excempt_interest_text.setText(ocrResponse.taxExemptInterest)
        last_prior_tax_wages_salary_text.setText(ocrResponse.wagesAndSalaries)
        last_prior_tax_year_text.setText(ocrResponse.year)
    }

    fun setDataSSN(ocrResponse: OCRResponse) {
        hideLoading()
        var str = ocrResponse.ssn
        str = str.replace("-", "")
        edit_ssn.setText(str)
    }

    override fun onReady(path: String?, which: Int) {
        if (which == 1) {
            AndroidNetworking.upload(UPDATE_DOCUMENT)
                .addMultipartFile("image", File(path))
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
                            Log.e("this call for upload succeeded", "yes")
                            successAPI(response)
                        }

                        override fun onError(anError: ANError) {
                            hideLoading()
                            anError.message?.let { showToast(it) }
                        }
                    })
        } else if (which == 2) {
            AndroidNetworking.upload(UPDATE_DOCUMENT)
                .addMultipartFile("image", File(path))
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
        } else if (which == 3) {
            AndroidNetworking.upload(UPDATE_DOCUMENT)
                .addMultipartFile("image", File(path))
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
                    val file = File(data.getStringExtra("uri"))
                    outputFileUri = Uri.fromFile(file)
                } else {
                    val docPaths: ArrayList<Uri> = ArrayList()
                    docPaths.addAll(data.getParcelableArrayListExtra<Uri>(FilePickerConst.KEY_SELECTED_DOCS)!!);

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
                    ) == true ||
                    outputFileUri!!.path?.contains(".jpeg") == true
                ) {
                    BkOcrLogics().mlkitReader(outputFileUri!!, this@AddDocumentPhotoActivity, type)
                }

                if (outputFileUri!!.path?.contains(".jpg") == true || outputFileUri!!.path?.contains(
                        ".png"
                    ) == true ||
                    outputFileUri!!.path?.contains(".jpeg") == true
                ) {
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

        val anbuilder = AndroidNetworking.post(UPDATE_SETTING)
            .addBodyParameter("document_type", s)
            .addBodyParameter("not_own", propertyInt.toString())
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setPriority(Priority.HIGH)
            .setTag("UPDATE_SETTING")

        anbuilder.build()
            .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }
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
        AndroidNetworking.get(UPDATE_SETTING)
            .addHeaders(
                "Authorization",
                "Bearer " + SharedData.getString(ConstantUtils.ACCESS_TOKEN)
            )
            .setPriority(Priority.HIGH)
            .setTag("UPDATE_SETTING")
            .build()
            .setUploadProgressListener { bytesUploaded: Long, totalBytes: Long -> }
            .getAsObject(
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
                            checkbox.isChecked = true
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
}

// mikecroak@me.com Pass: Dodge162#