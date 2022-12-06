package com.bkassistant.scannerapp.documents.adddocumen

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.util.SparseArray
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
import androidx.core.app.ActivityCompat
import com.addisonelliott.segmentedbutton.SegmentedButtonGroup
import com.androidnetworking.AndroidNetworking
import com.androidnetworking.common.Priority
import com.androidnetworking.error.ANError
import com.androidnetworking.interfaces.ParsedRequestListener
import com.bkassistant.scannerapp.AppScanActivity
import com.bkassistant.scannerapp.R
import com.bkassistant.scannerapp.base.BaseActivity
import com.bkassistant.scannerapp.databinding.ActivityClickDocumentPhotoBinding
import com.bkassistant.scannerapp.documents.adapter.AutoLoanCompanyAdapter
import com.bkassistant.scannerapp.documents.adapter.MortgageLoanCompanyAdapter
import com.bkassistant.scannerapp.documents.getdocument.GetDocumentsActivity
import com.bkassistant.scannerapp.model.configuration.ConfigurationMainResponse
import com.bkassistant.scannerapp.model.configuration.ConfigurationState
import com.bkassistant.scannerapp.model.documentslist.*
import com.bkassistant.scannerapp.model.updatedocument.UpdateDocumentResponse
import com.bkassistant.scannerapp.profile.adapter.MyStateListAdapter
import com.bkassistant.scannerapp.utils.*
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Co_Debtor_Social_Security_Card
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Current_Auto_Loan_Statement
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Current_Auto_Loan_Statement_1
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Current_Auto_Loan_Statement_2
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Current_Auto_Loan_Statement_3
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Current_Auto_Loan_Statement_4
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Current_Auto_Loan_Statement_5
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Current_Auto_Loan_Statement_6
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Last_Year_Tax_Returns
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.PERMISSIONS
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Prior_Year_Tax_Returns
import com.bkassistant.scannerapp.utils.ConstantUtils.Companion.Social_Security_Card
import com.bumptech.glide.Glide
import com.google.android.gms.vision.Frame
import com.google.android.gms.vision.text.TextBlock
import com.google.android.gms.vision.text.TextRecognizer
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.youtube.player.internal.p
import com.google.android.youtube.player.internal.s
import com.google.firebase.ml.vision.FirebaseVision
import com.google.firebase.ml.vision.common.FirebaseVisionImage
import com.google.firebase.ml.vision.document.FirebaseVisionCloudDocumentRecognizerOptions
import com.google.firebase.ml.vision.document.FirebaseVisionDocumentTextRecognizer
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.tencent.paddleocrncnn.PaddleOCRNcnn
import kotlinx.android.synthetic.main.activity_click_document_photo.*
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Rect
import org.opencv.imgproc.Imgproc
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Matcher
import java.util.regex.Pattern
import com.tencent.paddleocrncnn.Result


/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class AddDocumentPhotoActivity : BaseActivity() {
    private var recognizer: com.google.mlkit.vision.text.TextRecognizer? = null
    var configurationStateList: List<ConfigurationState> = arrayListOf()
    var autoLoanCompanyList: List<AutoLoanCompanyListData> = arrayListOf()
    var mortgageLoanCompanyList: List<MortgageLoanCompanyListData> = arrayListOf()
    lateinit var activityClickDocumentPhotoBinding: ActivityClickDocumentPhotoBinding
    var outputFileUri: Uri? = null
    var documentsListItem: DocumentListDatum? = null
    var autoLoanCompanyName: String? = ""
    var autoLoanCompanyAddress: String? = ""
    var autoLoanCompanyCity: String? = ""
    var autoLoanCompanyState: String? = ""
    var autoLoanCompanyZip: String? = ""
    var ocrCompanyName: String? = ""
    var selectedIdentificationNo = ""
    private val LOG_TAG = "Text API"
    var state: String? = null
    var input_image = Mat()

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
        }
        val ocr_required = documentsListItem?.ocrNeeded

        if (ocr_required == true) {
            imageDeleted()
        }
        if (ocr_required == false) {
            viewadded()
        }

        when {
            documentsListItem!!.type.equals(Last_Year_Tax_Returns, true) -> {
                activityClickDocumentPhotoBinding.pleaseUpload.setText(R.string.please_upload_this_document_shown_above_first)
                activityClickDocumentPhotoBinding.pleaseUpload.visibility = View.VISIBLE
            }
            documentsListItem!!.type.equals(Prior_Year_Tax_Returns, true) -> {
                activityClickDocumentPhotoBinding.pleaseUpload.setText(R.string.please_upload_this_document_shown_above_first)
                activityClickDocumentPhotoBinding.pleaseUpload.visibility = View.VISIBLE
            }
//            documentsListItem!!.type.equals(
//                Current_Auto_Loan_Statement,
//                true
//            ) || documentsListItem!!.type.equals(
//                Current_Auto_Loan_Statement_1,
//                true
//            ) || documentsListItem!!.type.equals(Current_Auto_Loan_Statement_2, true)
//                    || documentsListItem!!.type.equals(
//                Current_Auto_Loan_Statement_3,
//                true
//            ) || documentsListItem!!.type.equals(Current_Auto_Loan_Statement_4, true) ||
//                    documentsListItem!!.type.equals(
//                        Current_Auto_Loan_Statement_5,
//                        true
//                    ) || documentsListItem!!.type.equals(Current_Auto_Loan_Statement_6, true) -> {
            documentsListItem!!.type?.contains("Auto_Loan") == true || documentsListItem!!.type?.contains(
                "Other_Loan"
            ) == true -> {
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility =
                    View.VISIBLE
                showSelectCompanyDropdown()
            }
//            documentsListItem!!.type.equals(Current_Mortgage_Statement_1_1, true) -> {
            documentsListItem!!.type?.contains("Mortgage_Statement") == true -> {
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility =
                    View.VISIBLE
            }
            documentsListItem!!.type.equals(Social_Security_Card, true) -> {
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility =
                    View.VISIBLE
            }
            documentsListItem!!.type.equals(Co_Debtor_Social_Security_Card, true) -> {
                activityClickDocumentPhotoBinding.selectAutoLoanCompanyLayout.visibility = View.GONE
                activityClickDocumentPhotoBinding.selectSecurityNumberLayout.visibility =
                    View.VISIBLE
            }
        }

        activityClickDocumentPhotoBinding.scanImg.setOnClickListener {
//            if (documentsListItem?.type == "Drivers_License"
//                && documentsListItem?.type == "Co_Debtor_Drivers_License"
//                && documentsListItem?.type == "Social_Security_Card"
//                && documentsListItem?.type == "Co_Debtor_Social_Security_Card"
//                && documentsListItem?.type == "Vehicle_Registration"
//                && documentsListItem?.type == "Vehicle_Information"
//                && documentsListItem?.type == "Prior_Year_Tax_Returns"
//                && documentsListItem?.type == "Last_Year_Tax_Returns"
//                && documentsListItem?.type == "Miscellaneous_Doucments"
//                && documentsListItem?.type == "W2_Last_Year"
//                && documentsListItem?.type == "W2_Year_Before"
//                && documentsListItem?.type == "Insurance_Documents"
//                && documentsListItem?.type == "Other_Misc_Documents")
//            {   showToast("clicked")
//                captureImage()
//            }

            if (documentsListItem?.type == "Social_Security_Card") {
                val selectedSecurityNumber =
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
                }

            } else if (documentsListItem?.type == "Co_Debtor_Social_Security_Card") {
                val selectedSecurityNumber =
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
                }
//            } else if (documentsListItem?.type == "Current_Auto_Loan_Statement_1") {
            } else if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                    "Other_Loan"
                )
            ) {
                if (activityClickDocumentPhotoBinding.selectAutoLoanCompany.text == getString(R.string.select_company)) {
                    showToast("Please select company first")
                } else {
                    captureImage()
                }
            }
//            else if (documentsListItem?.type == "Current_Mortgage_Statement_1_1") {
            else if (documentsListItem?.type!!.contains("Mortgage_Statement")) {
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
//                if (documentsListItem?.type == Current_Auto_Loan_Statement || documentsListItem?.type == Current_Auto_Loan_Statement_1 || documentsListItem?.type == Current_Auto_Loan_Statement_2
//                    || documentsListItem?.type == Current_Auto_Loan_Statement_3 || documentsListItem?.type == Current_Auto_Loan_Statement_4
//                    || documentsListItem?.type == Current_Auto_Loan_Statement_4 || documentsListItem?.type == Current_Auto_Loan_Statement_5 || documentsListItem?.type == Current_Auto_Loan_Statement_6
//                ) {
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
//                if (documentsListItem?.type == Current_Mortgage_Statement_1_1) {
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
        Glide.with(this).load(documentsListItem?.sampleImg)
            .into(activityClickDocumentPhotoBinding.sampleDlImg)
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
//        if (documentsListItem?.type == Current_Auto_Loan_Statement || documentsListItem?.type == Current_Auto_Loan_Statement_1 || documentsListItem?.type == Current_Auto_Loan_Statement_2
//            || documentsListItem?.type == Current_Auto_Loan_Statement_3 || documentsListItem?.type == Current_Auto_Loan_Statement_4
//            || documentsListItem?.type == Current_Auto_Loan_Statement_4 || documentsListItem?.type == Current_Auto_Loan_Statement_5 || documentsListItem?.type == Current_Auto_Loan_Statement_6
//        ) {
        if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            )
        ) {
            val autoLoanCompanyListView = companyNameDialog.findViewById(R.id.state_list_view) as ListView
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
//        if (documentsListItem?.type == Current_Mortgage_Statement_1_1) {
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
//        val arrayAdapteutoCompleteTextView.setAdapter(autoLoanCompanyListAdapter)
        val languages = resources.getStringArray(R.array.select_company_array)

        var nameList = ArrayList<AutoLoanCompanyListData>()
//        nameList.add()

        val arrayAdapter = ArrayAdapter(this, R.layout.dropdown_item, languages)
        activityClickDocumentPhotoBinding.autoCompleteTextView.setAdapter(arrayAdapter)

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
//        val myYouTubeVideoUrl =
//            "https://www.youtube.com/embed/" + SharedData.getObject<ConfigurationMainResponse>(
//                ConstantUtils.Configuration_Object
//            )?.Derivers_Iic_video_id

//        val dataUrl = "<html>" +
//                "<body>" +
//                "<iframe width=\"100%\" height=\"100%\" src=\"" + myYouTubeVideoUrl + "\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>" +
//                "</body>" +
//                "</html>"
//        webView?.loadData(dataUrl, "text/html", "utf-8")
//        val videoLinkEng= documentsListItem?.tutorialVideo?.en
//        val videoLinkSp= documentsListItem?.tutorialVideo?.sp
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

//                    val myYouTubeVideoUrl =
//                        "https://www.youtube.com/embed/" + SharedData.getObject<ConfigurationMainResponse>(
//                            ConstantUtils.Configuration_Object
//                        )?.Derivers_Iic_video_id
//
//                    val dataUrl = "<html>" +
//                            "<body>" +
//                            "<iframe width=\"100%\" height=\"100%\" src=\"" + myYouTubeVideoUrl + "\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>" +
//                            "</body>" +
//                            "</html>"
//                    webView?.loadData(dataUrl, "text/html", "utf-8")
//                    val videoLinkEng = documentsListItem?.tutorialVideo?.en
//                    if (videoLinkEng != null) {
//                        webView?.loadUrl(videoLinkEng)
//                    }
                    webView?.loadUrl(documentsListItem?.tutorialVideo?.en!!)


                }
                1 -> {
//                    val myYouTubeVideoUrl =
//                        "https://www.youtube.com/embed/" + SharedData.getObject<ConfigurationMainResponse>(
//                            ConstantUtils.Configuration_Object
//                        )?.Derivers_Iic_video_id_sp
//
//                    val dataUrl = "<html>" +
//                            "<body>" +
//                            "<iframe width=\"100%\" height=\"100%\" src=\"" + myYouTubeVideoUrl + "\" frameborder=\"0\" allow=\"accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture\" allowfullscreen></iframe>" +
//                            "</body>" +
//                            "</html>"
//                    webView?.loadData(dataUrl, "text/html", "utf-8"
//                    val videoLinkSP = documentsListItem?.tutorialVideo?.sp
//                    if (videoLinkSP != null) {
                    webView?.loadUrl(documentsListItem?.tutorialVideo?.sp!!)
//                    }
                }
                else -> {}
            }
        }

        dialog.setCancelable(true)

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
        startForResult.launch(Intent(this, AppScanActivity::class.java))
    }

    val startForResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK) {
                val intent = result.data
                val extras = intent?.extras
                outputFileUri = Uri.parse(extras?.getString("filepath"))
//  urifile:///data/user/0/com.bkassistant.scannerapp/cache/compressor/cropped.jpg
                outputFileUri?.let {
                    val bitmap = it.let { decodeBitmapUri(this, it) }
                    if (documentsListItem?.type == "Social_Security_Card") {
                        val bmOptions = BitmapFactory.Options()
                        val byteArrayOutputStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)

                        Utils.bitmapToMat(bitmap, input_image);
                        if (input_image.channels() == 4)
                        {
                            Imgproc.cvtColor(input_image, input_image, Imgproc.COLOR_RGBA2BGR)
                        }
                        val field_results: Array<Result> =
                            PaddleOCRNcnn().FieldDetection(input_image.nativeObj, 416, 416, 1)
                        var ssnumber  = ""
                        for (r in field_results) {
                            var left = r.left
                            var top = r.top
                            var right = r.right
                            var bottom = r.bot
                            var field_image = Mat(input_image, Rect(left, top, right - left, bottom - top))
                            val conf = Bitmap.Config.ARGB_8888 // see other conf types
                            val field_bitmap = Bitmap.createBitmap(field_image.cols(), field_image.rows(), conf) // this creates a MUTABLE bitmap
                            Utils.matToBitmap(field_image, field_bitmap)
                            val objects: Array<PaddleOCRNcnn.Obj> = PaddleOCRNcnn().Detect(field_bitmap, false)

                            for (o in objects)
                            {
                                ssnumber += o.label
                            }
                        }
                        editSSN(ssnumber.replace("-", ""))
                        readTextAPIforSSN(documentsListItem?.type, "", "")
//                        val options = FirebaseVisionCloudDocumentRecognizerOptions.Builder()
//                            .setLanguageHints(Arrays.asList("en", "hi"))
//                            .build()
//                        val image = FirebaseVisionImage.fromBitmap(bitmap!!)
//                        val detector: FirebaseVisionDocumentTextRecognizer =
//                            FirebaseVision.getInstance()
//                                .getCloudDocumentTextRecognizer(options)
//                        detector.processImage(image)
//                            .addOnSuccessListener { firebaseVisionDocumentText ->
//                                println("Result is ${firebaseVisionDocumentText.text}")
////                                readTextAPI(firebaseVisionDocumentText.text)
//                                // Task completed successfully
//                                val resultText = firebaseVisionDocumentText.text
//                                val sample = resultText
//                                val chars = sample.toCharArray()
//                                val sb = StringBuilder()
//                                for (c in chars) {
//                                    if (Character.isDigit(c)) {
//                                        sb.append(c)
//                                    }
//                                }
//                                println("Number is ${sb}")
//                                val ssnumber = sb.toString()
//                                editSSN(ssnumber)
//                                readTextAPIforSSN(documentsListItem?.type, "", "")
//
//
//                            }
//                            .addOnFailureListener { e ->
//                                // Task failed with an exception
//                                // ...
//                            }
                    }
                    if (documentsListItem?.type == "Co_Debtor_Social_Security_Card") {

//                        val options = FirebaseVisionCloudDocumentRecognizerOptions.Builder()
//                            .setLanguageHints(Arrays.asList("en", "hi"))
//                            .build()
//                        val image = FirebaseVisionImage.fromBitmap(bitmap!!)
//
//                        val detector: FirebaseVisionDocumentTextRecognizer =
//                            FirebaseVision.getInstance()
//                                .getCloudDocumentTextRecognizer(options)
//                        detector.processImage(image)
//                            .addOnSuccessListener { firebaseVisionDocumentText ->
//                                println("Result is ${firebaseVisionDocumentText.text}")
////                                readTextAPI(firebaseVisionDocumentText.text)
//                                // Task completed successfully
//                                val resultText = firebaseVisionDocumentText.text
//                                val sample = resultText
//                                val chars = sample.toCharArray()
//                                val sb = StringBuilder()
//                                for (c in chars) {
//                                    if (Character.isDigit(c)) {
//                                        sb.append(c)
//                                    }
//                                }
//                                println("Number is ${sb}")
//                                val ssnumber = sb.toString()
//                                editSSN(ssnumber)
//                                readTextAPIforSSN(documentsListItem?.type, "", "")
//
//                            }
//                            .addOnFailureListener { e ->
//                                // Task failed with an exception
//                                // ...
//                            }
                        val bitmap = it.let { decodeBitmapUri(this, it) }
                        val bmOptions = BitmapFactory.Options()
                        val byteArrayOutputStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)

                        Utils.bitmapToMat(bitmap, input_image);
                        if (input_image.channels() == 4)
                        {
                            Imgproc.cvtColor(input_image, input_image, Imgproc.COLOR_RGBA2BGR)
                        }
                        val field_results: Array<Result> =
                            PaddleOCRNcnn().FieldDetection(input_image.nativeObj, 416, 416, 1)
                        var ssnumber = ""
                        for (r in field_results) {
                            var left = r.left
                            var top = r.top
                            var right = r.right
                            var bottom = r.bot
                            var field_image = Mat(input_image, Rect(left, top, right - left, bottom - top))
                            val conf = Bitmap.Config.ARGB_8888 // see other conf types
                            val field_bitmap = Bitmap.createBitmap(field_image.cols(), field_image.rows(), conf) // this creates a MUTABLE bitmap
                            Utils.matToBitmap(field_image, field_bitmap)
                            val objects: Array<PaddleOCRNcnn.Obj> = PaddleOCRNcnn().Detect(field_bitmap, false)

                            for (o in objects)
                            {
                                ssnumber += o.label
                            }
                        }
                        editSSN(ssnumber.replace("-", ""))
                        readTextAPIforSSN(documentsListItem?.type, "", "")
                    }
//                    if (documentsListItem?.type == "Current_Auto_Loan_Statement_1") {
                    if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                            "Other_Loan"
                        )
                    ) {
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

                        val bmOptions = BitmapFactory.Options()
                        val byteArrayOutputStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)

                        Utils.bitmapToMat(bitmap, input_image);
                        if (input_image.channels() == 4)
                        {
                            Imgproc.cvtColor(input_image, input_image, Imgproc.COLOR_RGBA2BGR)
                        }
                        val field_results: Array<Result> =
                            PaddleOCRNcnn().FieldDetection(input_image.nativeObj, 800, 800, 0)
                        for (r in field_results) {
                            var left = r.left
                            var top = r.top
                            var right = r.right
                            var bottom = r.bot
                            var field_image = Mat(input_image, Rect(left, top, right - left, bottom - top))
                            val conf = Bitmap.Config.ARGB_8888 // see other conf types
                            val field_bitmap = Bitmap.createBitmap(field_image.cols(), field_image.rows(), conf) // this creates a MUTABLE bitmap
                            Utils.matToBitmap(field_image, field_bitmap)
                            val objects: Array<PaddleOCRNcnn.Obj> = PaddleOCRNcnn().Detect(field_bitmap, false)
                            var result = ""
                            for (o in objects)
                            {
                                result += o.label + " "
                            }
                            if (r.label.equals("accountnumber"))
                                accountNo = result
//                            else if (r.label.equals("outstanding"))
//                                lastname = r.label.replace("LN", "")
                            else if (r.label.equals("interestrate"))
                                interestRate = result
                            else if (r.label.equals("regularpayment"))
                                monthlyPayment = result
                            else if (r.label.equals("totalamountdue"))
                                loanAmount = result
                            else if (r.label.equals("loannumber"))
                                accountNo = result
                            else if (r.label.equals("pastduepayment"))
                                pastDueAmount = result
//                            else if (r.label.equals("payoff"))
//                                license = r.label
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

//                        val options = FirebaseVisionCloudDocumentRecognizerOptions.Builder()
//                            .setLanguageHints(Arrays.asList("en", "hi"))
//                            .build()
//                        val image = FirebaseVisionImage.fromBitmap(bitmap!!)
//                        buttonReadText(bitmap)
//
//                        val image1 = InputImage.fromBitmap(bitmap, 0)
//                        recognizeText(image1)
//                        val detector: FirebaseVisionDocumentTextRecognizer =
//                            FirebaseVision.getInstance()
//                                .getCloudDocumentTextRecognizer(options)
//                        detector.processImage(image)
//                            .addOnSuccessListener { firebaseVisionDocumentText ->
//                                println("Result is ${firebaseVisionDocumentText.text}")
//                                val resultText = firebaseVisionDocumentText.text
//                                val chars = resultText.toCharArray()
//                                val sb = StringBuilder()
//                                for (c in chars) {
//                                    if (Character.isDigit(c)) {
//                                        sb.append(c)
//                                    }
//                                }
//                                val arrayList: MutableList<String> = ArrayList()
//                                val wordArrayList: MutableList<String> = ArrayList()
//                                for (block in firebaseVisionDocumentText.blocks) {
//                                    val blockText = block.text
//                                    val blockFrame = block.boundingBox
//                                    println("arrayyblock: $blockFrame $blockText ")
//                                    for (paragraph in block.paragraphs) {
//                                        arrayList.add(paragraph.text)
//                                        val paragraphText = paragraph.text
//                                        val paragraphFrame = paragraph.boundingBox
//                                        println("paragraphText $paragraphFrame $paragraphText")
//                                        println("arrayy: $paragraphText")
//                                        for (word in paragraph.words) {
//                                            val wordText = word.text
//                                            wordArrayList.add(word.text)
//                                            println("arrayywordText $wordText")
//                                            for (symbol in word.symbols) {
//                                                val symbolText = symbol.text
//                                                println("symbolText $symbolText")
//                                            }
//                                        }
//                                    }
//                                }
//                                var loanCompany_name = autoLoanCompanyName.toString()
//
//                                var companyName = ""
//
//                                var monthlyPayment = ""
//                                var pastDueAmount = ""
//                                var accountNo = ""
//                                var statementDate = ""
//                                var loanAmount = ""
//                                var address = autoLoanCompanyAddress.toString()
//                                var city = autoLoanCompanyCity.toString()
//                                var state = autoLoanCompanyState.toString()
//                                var zip = autoLoanCompanyZip.toString()
//                                var vinNumber = ""
//                                var interestRate = ""
//
//
//                                val priceArrayList: MutableList<String> = ArrayList()
//                                val dateArrayList: MutableList<String> = ArrayList()
//
//                                var dollar = "$"
//                                var itr: Int = 0
//                                var indexValue: Int = 0
////                              Capital One Auto Finance
//                                if (loanCompany_name == "Capital One Auto Finance") {
//                                    for (element in wordArrayList) {
//                                        if (checkIfDateIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                            Log.e("capitalOneList", element.replace(",", ""))
//                                        }
//                                        if (element.length == 13 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("accno" + accountNo)
//                                        }
//                                        indexValue++
//                                    }
//                                    when (dateArrayList.size) {
//                                        3 -> {
//                                            statementDate =
//                                                dateArrayList[0].replace("Statement Date:", "")
//                                        }
//                                        4 -> {
//                                            statementDate =
//                                                dateArrayList[0].replace("Statement Date:", "")
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    Log.e("capitalOneList", priceArrayList.size.toString())
//                                    when (priceArrayList.size) {
//                                        7 -> {
//                                            monthlyPayment = priceArrayList[0]
//                                            pastDueAmount = priceArrayList[1]
//                                            loanAmount = priceArrayList[4]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                }
////                              Global Lending Services, LLC (BK)
//                                if (loanCompany_name == "Global Lending Services LLC") {
//                                    activityClickDocumentPhotoBinding.editAutoLoanVinNumberLayout.visibility =
//                                        View.VISIBLE
//                                    for (element in arrayList) {
//                                        if (checkStringDateIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        itr++
//                                    }
//                                    for (element in wordArrayList) {
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                        }
//                                        if (element.length == 10 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("accno" + accountNo)
//                                        }
//                                        if (element.length == 17) {
//                                            vinNumber = element
//                                            println("vinno" + vinNumber)
//                                        }
//                                        indexValue++
//                                    }
//                                    println("priceSize" + priceArrayList.size)
//                                    println("priceLastIndex" + priceArrayList.lastIndex)
//                                    println("priceList ${priceArrayList.toString()}")
//                                    when (dateArrayList.size) {
//                                        3 -> {
//                                            statementDate =
//                                                dateArrayList[1].replace("Statement Date: ", "")
//                                                    .replace("MONTHLY STATEMENT", "")
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    when (priceArrayList.size) {
//                                        6 -> {
//                                            monthlyPayment = priceArrayList[2]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[4]
//                                        }
//                                        7 -> {
//                                            monthlyPayment = priceArrayList[3]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[5]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                }
////                              Santander USA (BK)
//                                if (loanCompany_name == "Santander USA") {
//                                    var dateCounter = 0
//                                    var priceCounter = 0
//                                    for (element in arrayList) {
//                                        itr++
//                                    }
//                                    for (element in wordArrayList) {
//                                        if (checkIfDateMMddyyyyIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        if (element.length == 10 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("accno" + accountNo)
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                            Log.e("santList", element.replace(",", ""))
//                                        }
//                                        indexValue++
//                                    }
//                                    when (dateArrayList.size) {
//                                        4 -> {
//                                            statementDate =
//                                                dateArrayList[0].replace("Statement Date: ", "")
//                                                    .replace("MONTHLY STATEMENT", "")
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    Log.e("santList", priceArrayList.size.toString())
//
//                                    when (priceArrayList.size) {
//                                        11 -> {
//                                            monthlyPayment = priceArrayList[priceArrayList.size - 1]
//                                            pastDueAmount = priceArrayList[5]
//                                            loanAmount = priceArrayList[9]
//                                        }
//                                        12 -> {
//                                            monthlyPayment = priceArrayList[priceArrayList.size - 1]
//                                            pastDueAmount = priceArrayList[5]
//                                            loanAmount = priceArrayList[9]
//                                        }
//                                        13 -> {
//                                            monthlyPayment = priceArrayList[priceArrayList.size - 1]
//                                            pastDueAmount = priceArrayList[5]
//                                            loanAmount = priceArrayList[9]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                }
////                              Toyota Motor Credit (BK)
//                                if (loanCompany_name == "Toyota Motor Credit") {
//                                    for (element in arrayList) {
//                                        itr++
//                                    }
//                                    for (element in wordArrayList) {
//
//                                        if (checkIfDateMMddyyyyIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        if (element.length == 10 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("account $accountNo")
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                        }
//
//                                        indexValue++
//                                    }
//                                    if (dateArrayList.size > 0) {
//                                        statementDate =
//                                            dateArrayList[0].replace("Statement Date: ", "")
//                                                .replace("MONTHLY STATEMENT", "")
//                                    } else {
//                                        showToast("OCR statement date data is not accurate")
//                                    }
//                                    when (priceArrayList.size) {
//                                        9 -> {
//                                            monthlyPayment = priceArrayList[5]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[7]
//                                        }
//                                        10 -> {
//                                            monthlyPayment = priceArrayList[6]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[8]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                }
////                              Wells Fargo Dealer Services
//                                if (loanCompany_name == "Wells Fargo Dealer Services") {
//                                    for (element in wordArrayList) {
//                                        if (checkIfDateMMddyyyyIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        if (element.length == 10 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("accno" + accountNo)
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                        }
//                                        indexValue++
//                                    }
//                                    when (dateArrayList.size) {
//                                        6 -> {
//                                            statementDate = dateArrayList[4]
//                                        }
//                                        8 -> {
//                                            statementDate = dateArrayList[6]
//                                        }
//                                        9 -> {
//                                            statementDate = dateArrayList[6]
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    when (priceArrayList.size) {
//                                        11 -> {
//                                            monthlyPayment = priceArrayList[9]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[3]
//                                        }
//                                        12 -> {
//                                            monthlyPayment = priceArrayList[9]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[3]
//                                        }
//                                        13 -> {
//                                            monthlyPayment = priceArrayList[11]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[3]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                }
////                              Consumer Portfolio Services (BK)
//                                if (loanCompany_name == "Consumer Portfolio Services") {
//                                    for (element in wordArrayList) {
//                                        if (checkIfDateMMddyyyyIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        if (element.length == 10 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("accno" + accountNo)
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                        }
//                                        indexValue++
//                                    }
//                                    when (dateArrayList.size) {
//                                        2 -> {
//                                            statementDate = dateArrayList[0]
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    when (priceArrayList.size) {
//                                        10 -> {
//                                            monthlyPayment = priceArrayList[1]
//                                            pastDueAmount = priceArrayList[2]
//                                            loanAmount = priceArrayList[5]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                } else {
//                                    val companyNameP =
//                                        activityClickDocumentPhotoBinding.selectAutoLoanCompany.text.toString()
//                                    if (!companyNameP.isNullOrEmpty()) {
//                                        editAutoLoanDocument(
//                                            companyNameP,
//                                            accountNo,
//                                            loanAmount,
//                                            interestRate,
//                                            monthlyPayment,
//                                            pastDueAmount,
//                                            statementDate,
//                                            address,
//                                            city,
//                                            state,
//                                            zip,
//                                            vinNumber
//                                        )
//                                    } else {
//                                        Toast.makeText(
//                                            this,
//                                            "Missing Data in Api",
//                                            Toast.LENGTH_LONG
//                                        ).show()
//                                    }
//                                    hideLoading()
//                                }
//                                println("priceDateSize " + dateArrayList.size)
//                                println("priceDateLastIndex " + dateArrayList.lastIndex)
//                                println("priceDateList ${dateArrayList.toString()}")
//                                println("priceSize " + priceArrayList.size)
//                                println("priceLastIndex " + priceArrayList.lastIndex)
//                                println("priceList ${priceArrayList.toString()}")
//                            }

                    }
//                    if (documentsListItem?.type == "Current_Mortgage_Statement_1_1") {
                    if (documentsListItem?.type!!.contains("Mortgage_Statement")) {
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

                        val bmOptions = BitmapFactory.Options()
                        val byteArrayOutputStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)

                        Utils.bitmapToMat(bitmap, input_image);
                        if (input_image.channels() == 4)
                        {
                            Imgproc.cvtColor(input_image, input_image, Imgproc.COLOR_RGBA2BGR)
                        }
                        val field_results: Array<Result> =
                            PaddleOCRNcnn().FieldDetection(input_image.nativeObj, 800, 800, 0)
                        for (r in field_results) {
                            var left = r.left
                            var top = r.top
                            var right = r.right
                            var bottom = r.bot
                            var field_image = Mat(input_image, Rect(left, top, right - left, bottom - top))
                            val conf = Bitmap.Config.ARGB_8888 // see other conf types
                            val field_bitmap = Bitmap.createBitmap(field_image.cols(), field_image.rows(), conf) // this creates a MUTABLE bitmap
                            Utils.matToBitmap(field_image, field_bitmap)
                            val objects: Array<PaddleOCRNcnn.Obj> = PaddleOCRNcnn().Detect(field_bitmap, false)
                            var result = ""
                            for (o in objects)
                            {
                                result += o.label + " "
                            }
                            if (r.label.equals("accountnumber"))
                                accountNo = result
//                            else if (r.label.equals("outstanding"))
//                                lastname = r.label.replace("LN", "")
                            else if (r.label.equals("interestrate"))
                                interestRate = result
                            else if (r.label.equals("regularpayment"))
                                monthlyPayment = result
                            else if (r.label.equals("totalamountdue"))
                                loanAmount = result
                            else if (r.label.equals("loannumber"))
                                accountNo = result
                            else if (r.label.equals("pastduepayment"))
                                pastDueAmount = result
//                            else if (r.label.equals("payoff"))
//                                license = r.label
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
//                        val options = FirebaseVisionCloudDocumentRecognizerOptions.Builder()
//                            .setLanguageHints(Arrays.asList("en", "hi"))
//                            .build()
//                        val image = FirebaseVisionImage.fromBitmap(bitmap!!)
//
//                        val detector: FirebaseVisionDocumentTextRecognizer =
//                            FirebaseVision.getInstance()
//                                .getCloudDocumentTextRecognizer(options)
//                        detector.processImage(image)
//                            .addOnSuccessListener { firebaseVisionDocumentText ->
//                                println("Result is ${firebaseVisionDocumentText.text}")
//
//                                val resultText = firebaseVisionDocumentText.text
//                                val sample = resultText
//                                val chars = sample.toCharArray()
//                                val sb = StringBuilder()
//                                for (c in chars) {
//                                    if (Character.isDigit(c)) {
//                                        sb.append(c)
//                                    }
//                                }
//                                val arrayList: MutableList<String> = ArrayList()
//                                val wordArrayList: MutableList<String> = ArrayList()
//                                for (block in firebaseVisionDocumentText.blocks) {
//                                    for (paragraph in block.paragraphs) {
//                                        arrayList.add(paragraph.text)
//                                        val paragraphText = paragraph.text
//                                        println("arraypt$paragraphText")
//                                        val Alcomp_name = ""
//                                        for (word in paragraph.words) {
//                                            val wordText = word.text
//                                            wordArrayList.add(word.text)
//                                            println("arraywt $wordText")
//                                            for (symbol in word.symbols) {
//                                                val symbolText = symbol.text
//                                                println("symbolText $symbolText")
//                                            }
//                                        }
//                                    }
//                                }
//
//                                var loanCompany_name = autoLoanCompanyName.toString()
//                                Log.e("naimish", loanCompany_name);
//
//                                var companyName = ""
//
//                                var monthlyPayment = ""
//                                var pastDueAmount = ""
//                                var accountNo = ""
//                                var statementDate = ""
//                                var loanAmount = ""
//                                var address = autoLoanCompanyAddress.toString()
//                                Log.e("naimish", address);
//                                var city = autoLoanCompanyCity.toString()
//                                Log.e("naimish", city);
//                                var state = autoLoanCompanyState.toString()
//                                Log.e("naimish", state);
//
//                                var zip = autoLoanCompanyZip.toString()
//                                Log.e("naimish", zip);
//                                var vinNumber = ""
//                                var interestRate = ""
//
//                                var dollar = "$"
//                                var percent = "%"
//
//                                val priceArrayList: MutableList<String> = ArrayList()
//                                val dateArrayList: MutableList<String> = ArrayList()
//
//                                var itr: Int = 0
//                                var indexValue: Int = 0
////                                var pattern = getAccountNumberRegex(loanCompany_name)
//////                                for (wordArrayList in){
//////                                    Log.e()
//////                                }
////                                for (i in 0 until wordArrayList.size) {
////                                    val matcher: Matcher =
////                                        Pattern.compile(pattern)
////                                            .matcher(wordArrayList[i])
////                                    while (matcher.find()) {
////                                        if (matcher.group().equals("")) {
////                                            Log.e("accountNumber", matcher.group())
////                                        } else {
////                                            Log.e("accountNumber", matcher.group())
////                                        }
////                                    }
//////
//////                                    val m: Matcher = pattern.matcher(wordArrayList[i])
//////                                    m.find()
////                                    // 0,1,2,3,4    --> upto 4
////                                }
//
//                                activityClickDocumentPhotoBinding.editInterestRateLayout.visibility =
//                                    View.VISIBLE
//
////                              Carrington Mortgage Services  LLC
//                                if (loanCompany_name == "Carrington Mortgage Services  LLC") {
//                                    for (element in arrayList) {
//                                        itr++
//                                    }
//                                    for (element in wordArrayList) {
//
//                                        if (checkIfDateMMddyyyyIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        if (element.length == 10 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("account $accountNo")
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                            Log.e("CsrringtonList", element.replace(",", ""))
//
//                                        }
//
//                                        indexValue++
//                                    }
//                                    when (dateArrayList.size) {
//                                        2 -> {
//                                            statementDate = dateArrayList[0]
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    Log.e("CsrringtonList", priceArrayList.size.toString())
//                                    when (priceArrayList.size) {
//                                        17 -> {
//                                            monthlyPayment = priceArrayList[3]
//                                            pastDueAmount = priceArrayList[4]
//                                            loanAmount = priceArrayList[4]
//                                        }
//                                        18 -> {
//                                            monthlyPayment = priceArrayList[3]
//                                            pastDueAmount = priceArrayList[4]
//                                            loanAmount = priceArrayList[4]
//                                        }
//                                        19 -> {
//                                            monthlyPayment = priceArrayList[3]
//                                            pastDueAmount = priceArrayList[4]
//                                            loanAmount = priceArrayList[5]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
//                                    println("priceDateSize " + dateArrayList.size)
//                                    println("priceDateLastIndex " + dateArrayList.lastIndex)
//                                    println("priceDateList ${dateArrayList.toString()}")
//                                    println("priceSize " + priceArrayList.size)
//                                    println("priceLastIndex " + priceArrayList.lastIndex)
//                                    println("priceList ${priceArrayList.toString()}")
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                }
////                              Fay Servicing  LLC
//                                if (loanCompany_name == "Fay Servicing  LLC") {
//                                    for (element in arrayList) {
//                                        itr++
//                                    }
//                                    for (element in wordArrayList) {
//                                        if (checkIfDateMMddyyyyIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        if (element.length == 6 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("account $accountNo")
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                        }
//                                        indexValue++
//                                    }
//                                    when (dateArrayList.size) {
//                                        2 -> {
//                                            statementDate = dateArrayList[0]
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    when (priceArrayList.size) {
//                                        9 -> {
//                                            monthlyPayment = priceArrayList[5]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[7]
//                                        }
//                                        10 -> {
//                                            monthlyPayment = priceArrayList[6]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[8]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
//                                    println("priceDateSize " + dateArrayList.size)
//                                    println("priceDateLastIndex " + dateArrayList.lastIndex)
//                                    println("priceDateList ${dateArrayList.toString()}")
//                                    println("priceSize " + priceArrayList.size)
//                                    println("priceLastIndex " + priceArrayList.lastIndex)
//                                    println("priceList ${priceArrayList.toString()}")
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                }
////                              Mr. Cooper
//                                if (loanCompany_name == "Mr. Cooper") {
//                                    for (element in arrayList) {
//                                        itr++
//                                    }
//                                    for (element in wordArrayList) {
//                                        if (checkIfDateMMddyyyyIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        if (element.length == 10 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("account $accountNo")
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                            Log.e("Mr.coperList", element.replace(",", ""))
//                                        }
//                                        indexValue++
//                                    }
//                                    when (dateArrayList.size) {
//                                        7 -> {
//                                            statementDate = dateArrayList[3] //this is a date
//                                        }
//                                        8 -> {
//                                            statementDate = dateArrayList[2]
//                                        }
//                                        9 -> {
//                                            statementDate = dateArrayList[3]
//                                        }
//                                        10 -> {
//                                            statementDate = dateArrayList[3]
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    Log.e("Mr.coperList", priceArrayList.size.toString())
//                                    when (priceArrayList.size) {
//                                        9 -> {
//                                            monthlyPayment = priceArrayList[5]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[7]
//                                        }
//                                        10 -> {
//                                            monthlyPayment = priceArrayList[6]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[8]
//                                        }
//                                        34 -> {
//                                            monthlyPayment = priceArrayList[4]
//                                            pastDueAmount = priceArrayList[6]
//                                            loanAmount = priceArrayList[11]
//                                            interestRate = priceArrayList[12]
//                                        }
//                                        35 -> {
//                                            monthlyPayment = priceArrayList[4]
//                                            pastDueAmount = priceArrayList[6]
//                                            loanAmount = priceArrayList[10]
//                                            interestRate = priceArrayList[9]
//                                        }
//                                        36 -> {
//                                            monthlyPayment = priceArrayList[0]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[8]
//                                            interestRate = priceArrayList[9]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
////                                    println("priceDateSize "+dateArrayList.size)
////                                    println("priceDateLastIndex "+dateArrayList.lastIndex)
////                                    println("priceDateList ${dateArrayList.toString()}")
//                                    println("priceSize " + priceArrayList.size)
//                                    println("priceLastIndex " + priceArrayList.lastIndex)
//                                    println("priceList ${priceArrayList.toString()}")
////                                    println("priced $loanCompany_name $accountNo $loanAmount $interestRate $monthlyPayment $pastDueAmount $statementDate $address $city $state $zip $vinNumber")
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                }
////Goloballeding Sevice
////                                if (loanCompany_name == "Mr. Cooper")
////                              NewRez  LLC
//                                if (loanCompany_name == "NewRez  LLC") {
//                                    for (element in arrayList) {
//                                        itr++
//                                    }
//                                    for (element in wordArrayList) {
//                                        if (checkIfDateMMddyyyyIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        if (element.length == 10 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("account $accountNo")
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                        }
//                                        indexValue++
//                                    }
//                                    when (dateArrayList.size) {
//                                        3 -> {
//                                            statementDate = dateArrayList[0]
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    when (priceArrayList.size) {
//                                        9 -> {
//                                            monthlyPayment = priceArrayList[5]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[7]
//                                        }
//                                        10 -> {
//                                            monthlyPayment = priceArrayList[6]
//                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[8]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
////                                    println("priceDateSize "+dateArrayList.size)
////                                    println("priceDateLastIndex "+dateArrayList.lastIndex)
////                                    println("priceDateList ${dateArrayList.toString()}")
//                                    println("priceSize " + priceArrayList.size)
//                                    println("priceLastIndex " + priceArrayList.lastIndex)
//                                    println("priceList ${priceArrayList.toString()}")
////                                    println("priced $loanCompany_name $accountNo $loanAmount $interestRate $monthlyPayment $pastDueAmount $statementDate $address $city $state $zip $vinNumber")
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                }
////                              PennyMac Loan Services  LLC (BK)
//                                if (loanCompany_name == "PennyMac Loan Services  LLC (BK)") {
//                                    for (element in arrayList) {
//                                        if (checkStringDateIsValid(element)) {
//                                            dateArrayList.add(
//                                                element.toString().replace("Statement Date: ", "")
//                                            )
//                                        }
//                                        itr++
//                                    }
//                                    for (element in wordArrayList) {
//
//                                        if (element.length == 10 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("account $accountNo")
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                        }
//                                        indexValue++
//                                    }
//                                    when (dateArrayList.size) {
//                                        2 -> {
//                                            statementDate =
//                                                dateArrayList[0].replace("Statement Date: ", "")
//                                        }
//                                        3 -> {
//                                            statementDate =
//                                                dateArrayList[0].replace("Statement Date: ", "")
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    when (priceArrayList.size) {
//                                        24 -> {
//                                            monthlyPayment = priceArrayList[20]
////                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[6]
//                                            interestRate = priceArrayList[9]
//                                        }
//                                        26 -> {
////                                            monthlyPayment = priceArrayList[21]
////                                            pastDueAmount = priceArrayList[18]
//                                            loanAmount = priceArrayList[6]
//                                            interestRate = priceArrayList[9]
//                                        }
//                                        28 -> {
////                                            monthlyPayment = priceArrayList[24]
////                                            pastDueAmount = priceArrayList[18]
//                                            loanAmount = priceArrayList[6]
//                                            interestRate = priceArrayList[9]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
////                                    println("priceDateSize "+dateArrayList.size)
////                                    println("priceDateLastIndex "+dateArrayList.lastIndex)
////                                    println("priceDateList ${dateArrayList.toString()}")
//                                    println("priceSize " + priceArrayList.size)
//                                    println("priceLastIndex " + priceArrayList.lastIndex)
//                                    println("priceList ${priceArrayList.toString()}")
////                                    println("priced $loanCompany_name $accountNo $loanAmount $interestRate $monthlyPayment $pastDueAmount $statementDate $address $city $state $zip $vinNumber")
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                }
////                              RoundPoint Mortgage Servicing Corporation
//                                if (loanCompany_name == "RoundPoint Mortgage Servicing Corporation") {
//                                    for (element in arrayList) {
//                                        itr++
//                                    }
//                                    for (element in wordArrayList) {
//                                        if (checkIfDateMMddyyyyIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        if (element.length == 10 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("account $accountNo")
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                            Log.e("roundPointList", element.replace(",", ""))
//                                        }
//                                        indexValue++
//                                    }
//                                    when (dateArrayList.size) {
//                                        12 -> {
//                                            statementDate = dateArrayList[5]
//                                        }
//                                        13 -> {
//                                            statementDate = dateArrayList[6]
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    Log.e("roundPointList", priceArrayList.size.toString())
//                                    when (priceArrayList.size) {
//                                        24 -> {
//                                            monthlyPayment = priceArrayList[20]
////                                            pastDueAmount = priceArrayList[0]
//                                            loanAmount = priceArrayList[6]
//                                            interestRate = priceArrayList[9]
//                                        }
//                                        26 -> {
////                                            monthlyPayment = priceArrayList[21]
////                                            pastDueAmount = priceArrayList[18]
//                                            loanAmount = priceArrayList[6]
//                                            interestRate = priceArrayList[9]
//                                        }
//                                        28 -> {
////                                            monthlyPayment = priceArrayList[24]
////                                            pastDueAmount = priceArrayList[18]
//                                            loanAmount = priceArrayList[6]
//                                            interestRate = priceArrayList[9]
//                                        }
//                                        36 -> {
//                                            monthlyPayment = priceArrayList[priceArrayList.size - 1]
//                                            pastDueAmount = priceArrayList[27]
//                                            loanAmount = priceArrayList[0]
//                                            interestRate = priceArrayList[2]
//                                        }
//                                        35 -> {
//                                            monthlyPayment = priceArrayList[priceArrayList.size - 1]
//                                            pastDueAmount = priceArrayList[26]
//                                            loanAmount = priceArrayList[0]
//                                            interestRate = priceArrayList[2]
//                                        }
//                                        34 -> {
//                                            monthlyPayment = priceArrayList[priceArrayList.size - 1]
//                                            pastDueAmount = priceArrayList[25]
//                                            loanAmount = priceArrayList[0]
//                                            interestRate = priceArrayList[2]
//                                        }
//                                        33 -> {
//                                            monthlyPayment = priceArrayList[priceArrayList.size - 1]
//                                            pastDueAmount = priceArrayList[23]
//                                            loanAmount = priceArrayList[0]
//                                            interestRate = priceArrayList[2]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
////                                    println("priceDateSize "+dateArrayList.size)
////                                    println("priceDateLastIndex "+dateArrayList.lastIndex)
////                                    println("priceDateList ${dateArrayList.toString()}")
//                                    println("priceSize " + priceArrayList.size)
////                                    println("priceLastIndex "+priceArrayList.lastIndex)
//                                    println("priceList ${priceArrayList.toString()}")
////                                    println("priced $loanCompany_name $accountNo $loanAmount $interestRate $monthlyPayment $pastDueAmount $statementDate $address $city $state $zip $vinNumber")
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                }
////                              Rushmore Loan Management Services  LLC
//                                if (loanCompany_name == "Rushmore Loan Management Services  LLC") {
//                                    for (element in arrayList) {
//                                        itr++
//                                    }
//                                    for (element in wordArrayList) {
//                                        if (checkIfDateMMddyyyyIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        if (element.length == 10 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("account $accountNo")
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                            Log.e("rushMoreList", element.replace(",", ""))
//                                        }
//                                        indexValue++
//                                    }
//                                    when (dateArrayList.size) {
//                                        2 -> {
//                                            statementDate = dateArrayList[0]
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    Log.e("rushMoreList", priceArrayList.size.toString())
//                                    when (priceArrayList.size) {
//                                        24 -> {
//                                            monthlyPayment = priceArrayList[17]
//                                            pastDueAmount = priceArrayList[13]
//                                            loanAmount = priceArrayList[19]
//                                            interestRate = priceArrayList[20]
//                                        }
//                                        25 -> {
//                                            monthlyPayment = priceArrayList[19]
//                                            pastDueAmount = priceArrayList[15]
//                                            loanAmount = priceArrayList[21]
//                                            interestRate = priceArrayList[22]
//                                        }
//                                        26 -> {
//                                            monthlyPayment = priceArrayList[18]
//                                            pastDueAmount = priceArrayList[14]
//                                            loanAmount = priceArrayList[20]
//                                            interestRate = priceArrayList[21]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
////                                    println("priceDateSize "+dateArrayList.size)
////                                    println("priceDateLastIndex "+dateArrayList.lastIndex)
////                                    println("priceDateList ${dateArrayList.toString()}")
////                                    println("priceSize "+priceArrayList.size)
////                                    println("priceLastIndex "+priceArrayList.lastIndex)
////                                    println("priceList ${priceArrayList.toString()}")
////                                    println("priced $loanCompany_name $accountNo $loanAmount $interestRate $monthlyPayment $pastDueAmount $statementDate $address $city $state $zip $vinNumber")
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                }
////                              Specialized Loan Servicing  LLC (BK)
//                                if (loanCompany_name == "Specialized Loan Servicing  LLC (BK)") {
//                                    for (element in arrayList) {
//                                        itr++
//                                    }
//                                    for (element in wordArrayList) {
//                                        if (checkIfDateMMddyyyyIsValid(element)) {
//                                            dateArrayList.add(element.toString())
//                                        }
//                                        if (element.length == 10 && isNumeric(element)) {
//                                            accountNo = element
//                                            println("account $accountNo")
//                                        }
//                                        if (checkIfPriceIsValid(element)) {
//                                            priceArrayList.add(element.replace(",", ""))
//                                            Log.e("specializedLoanList", element.replace(",", ""))
//
//                                        }
//                                        indexValue++
//                                    }
//                                    when (dateArrayList.size) {
//                                        14 -> {
//                                            statementDate = dateArrayList[1]
//                                        }
//                                        15 -> {
//                                            statementDate = dateArrayList[1]
//                                        }
//                                        16 -> {
//                                            statementDate = dateArrayList[1]
//                                        }
//                                        17 -> {
//                                            statementDate = dateArrayList[1]
//                                        }
//                                        else -> {
//                                            showToast("OCR statement date data is not accurate")
//                                        }
//                                    }
//                                    Log.e("specializedLoanList", priceArrayList.size.toString())
//                                    when (priceArrayList.size) {
//                                        24 -> {
//                                            monthlyPayment = priceArrayList[17]
//                                            pastDueAmount = priceArrayList[13]
//                                            loanAmount = priceArrayList[19]
//                                            interestRate = priceArrayList[20]
//                                        }
//                                        25 -> {
//                                            monthlyPayment = priceArrayList[19]
//                                            pastDueAmount = priceArrayList[15]
//                                            loanAmount = priceArrayList[21]
//                                            interestRate = priceArrayList[22]
//                                        }
//                                        26 -> {
//                                            monthlyPayment = priceArrayList[18]
//                                            pastDueAmount = priceArrayList[14]
//                                            loanAmount = priceArrayList[20]
//                                            interestRate = priceArrayList[21]
//                                        }
//                                        else -> {
//                                            showToast("OCR price data is not accurate")
//                                        }
//                                    }
////                                    println("priceDateSize "+dateArrayList.size)
////                                    println("priceDateLastIndex "+dateArrayList.lastIndex)
////                                    println("priceDateList ${dateArrayList.toString()}")
//                                    println("priceSize " + priceArrayList.size)
////                                    println("priceLastIndex "+priceArrayList.lastIndex)
//                                    println("priceList ${priceArrayList.toString()}")
////                                    println("priced $loanCompany_name $accountNo $loanAmount $interestRate $monthlyPayment $pastDueAmount $statementDate $address $city $state $zip $vinNumber")
//                                    editAutoLoanDocument(
//                                        loanCompany_name,
//                                        accountNo,
//                                        loanAmount,
//                                        interestRate,
//                                        monthlyPayment,
//                                        pastDueAmount,
//                                        statementDate,
//                                        address,
//                                        city,
//                                        state,
//                                        zip,
//                                        vinNumber
//                                    )
//                                } else {
//                                    val companyNameP = loanCompany_name
//                                    if (!companyNameP.isNullOrEmpty()) {
//                                        editAutoLoanDocument(
//                                            companyNameP,
//                                            accountNo,
//                                            loanAmount,
//                                            interestRate,
//                                            monthlyPayment,
//                                            pastDueAmount,
//                                            statementDate,
//                                            address,
//                                            city,
//                                            state,
//                                            zip,
//                                            vinNumber
//                                        )
//                                        //hideLoading()
//                                    } else {
//                                        Toast.makeText(
//                                            this,
//                                            "Missing Data in Api",
//                                            Toast.LENGTH_LONG
//                                        ).show()
//                                    }
//                                    hideLoading()
//                                }
//                            }
                    }
                    if (documentsListItem?.type == "Prior_Year_Tax_Returns") {
                        val bitmap = it.let { decodeBitmapUri(this, it) }
                        var year = ""
                        var b = ""
                        var c = ""

                        val bmOptions = BitmapFactory.Options()
                        val byteArrayOutputStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)

                        Utils.bitmapToMat(bitmap, input_image);
                        if (input_image.channels() == 4)
                        {
                            Imgproc.cvtColor(input_image, input_image, Imgproc.COLOR_RGBA2BGR)
                        }
                        val field_results: Array<Result> =
                            PaddleOCRNcnn().FieldDetection(input_image.nativeObj, 800, 800, 0)
                        for (r in field_results) {
                            var left = r.left
                            var top = r.top
                            var right = r.right
                            var bottom = r.bot
                            var field_image = Mat(input_image, Rect(left, top, right - left, bottom - top))
                            val conf = Bitmap.Config.ARGB_8888 // see other conf types
                            val field_bitmap = Bitmap.createBitmap(field_image.cols(), field_image.rows(), conf) // this creates a MUTABLE bitmap
                            Utils.matToBitmap(field_image, field_bitmap)
                            val objects: Array<PaddleOCRNcnn.Obj> = PaddleOCRNcnn().Detect(field_bitmap, false)
                            var result = ""
                            for (o in objects)
                            {
                                result += o.label + " "
                            }
                            if (r.label.equals("a"))
                                year = result
                            else if (r.label.equals("b"))
                                b = result
                            else if (r.label.equals("c"))
                                c = result

                        }

//                        val options = FirebaseVisionCloudDocumentRecognizerOptions.Builder()
//                            .setLanguageHints(Arrays.asList("en", "hi"))
//                            .build()
//                        val image = FirebaseVisionImage.fromBitmap(bitmap!!)
//                        val detector: FirebaseVisionDocumentTextRecognizer =
//                            FirebaseVision.getInstance()
//                                .getCloudDocumentTextRecognizer(options)
//                        detector.processImage(image)
//                            .addOnSuccessListener { firebaseVisionDocumentText ->
//                                println("Result is ${firebaseVisionDocumentText.text}")
//                                val resultText = firebaseVisionDocumentText.text
//                                val sample = resultText
//                                val chars = sample.toCharArray()
//                                val sb = StringBuilder()
//                                for (c in chars) {
//                                    if (Character.isDigit(c)) {
//                                        sb.append(c)
//                                    }
//                                }
//                                val arrayList: MutableList<String> = ArrayList()
//                                for (block in firebaseVisionDocumentText.blocks) {
//                                    val blockText = block.text
//                                    Log.e("block text =", "$blockText")
//                                    println("blockText $blockText")
//                                    for (paragraph in block.paragraphs) {
//                                        arrayList.add(paragraph.text)
//                                        val paragraphText = paragraph.text
//                                        println("paragraphText $paragraphText")
//                                        for (word in paragraph.words) {
//                                            val wordText = word.text
//                                            println("wordText $wordText")
//                                            for (symbol in word.symbols) {
//                                                val symbolText = symbol.text
//                                                println("symbolText $symbolText")
//                                            }
//                                        }
//                                    }
//                                }
//                                var loanCompany_name = ""
//                                var monthlyPayment = ""
//                                var accountNo = ""
//                                var loandate = ""
//                                var amountOwn = ""
//                                var itr: Int = 0;
//                                for (element in arrayList) {
//                                    if (itr == 0) {
//                                        loanCompany_name = element
//                                    }
//                                    if (itr == 42) {
//                                        loandate = element
//                                    }
//                                    if (itr == 27) {
//                                        amountOwn = element
//                                    }
//                                    if (itr == 55) {
//                                        monthlyPayment = element
//                                    }
//                                    if (itr == 43) {
//                                        accountNo = element
//                                    }
//                                    itr++;
//                                }
//                                //editAutoLoanDocument("Pedro",accountNo,"","","","","","","", "", "", "")
//                                //Toast.makeText(this,"Account? $accountNo",Toast.LENGTH_SHORT).show()
//                                try {
//                                    val pensionAndAnnualties = arrayList[45].toString()
//                                    Log.e("anualties = ", "$pensionAndAnnualties")
//                                } catch (e: Exception) {
//                                    Log.e(
//                                        "pedro exception at pension Anualties:",
//                                        "${e.printStackTrace()}"
//                                    )
//                                }
//                            }
                    }
                    activityClickDocumentPhotoBinding.profileImage.setImageURI(outputFileUri)
//                    editAutoLoanDocument("Pedro","","","","","","","","", "", "", "")
                    imageAdded()
                }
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

    private fun checkIfDateIsValid(date: String): Boolean {
        val format = SimpleDateFormat("dd/MM/yyyy")
        println("datecheck $date")
        format.isLenient = false
        try {
            format.parse(date)

        } catch (e: ParseException) {
            return false
        }
        return true
    }

    private fun checkIfDateMMddyyyyIsValid(date: String): Boolean {
        val format = SimpleDateFormat("MM/dd/yyyy")
        println("datee $date")
        format.isLenient = false
        try {
            format.parse(date)

        } catch (e: ParseException) {
            return false
        }
        return true
    }

    private fun checkStringDateIsValid(date: String): Boolean {
        val format = SimpleDateFormat("MMMM dd, yyyy")
        var temp = date.replace("Statement Date: ", "")
        // With lenient parsing, the parser may use heuristics to interpret
        // inputs that do not precisely match this object's format.
        format.isLenient = false
        try {
            format.parse(temp)

        } catch (e: ParseException) {
            return false
        }
        return true
    }


    private fun checkIfPriceIsValid(args: String): Boolean {
        var temp = args.replace(",", "")
        println("args $temp")
        var numeric = true
        numeric = temp.matches("-?\\d+(\\.\\d+)?".toRegex())
        println("mpPP" + numeric)
        if (numeric && temp.indexOf(".") > 0) {
            return true
        } else {
            return false
        }
    }

    fun isNumeric(toCheck: String): Boolean {
        val regex = "-?[0-9]+(\\.[0-9]+)?".toRegex()
        return toCheck.matches(regex)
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
//            documentsListItem!!.type.equals(
//                Current_Auto_Loan_Statement,
//                true
//            ) || documentsListItem!!.type.equals(
//                Current_Auto_Loan_Statement_1,
//                true
//            ) || documentsListItem!!.type.equals(Current_Auto_Loan_Statement_2, true)
//                    || documentsListItem!!.type.equals(
//                Current_Auto_Loan_Statement_3,
//                true
//            ) || documentsListItem!!.type.equals(Current_Auto_Loan_Statement_4, true) ||
//                    documentsListItem!!.type.equals(
//                        Current_Auto_Loan_Statement_5,
//                        true
//                    ) || documentsListItem!!.type.equals(Current_Auto_Loan_Statement_6, true) -> {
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
//            documentsListItem!!.type.equals(Current_Mortgage_Statement_1_1, true) -> {
            documentsListItem!!.type!!.contains("Mortgage_Statement") == true -> {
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
                    lastPriorTaxYearLayout.visibility = View.VISIBLE
                    lastPriorTaxWagesSalaryLayout.visibility = View.VISIBLE
                    lastPriorTaxExcemptInterestLayout.visibility = View.VISIBLE
                    lastPriorTaxQualifiedDividendsLayout.visibility = View.VISIBLE
                    lastPriorTaxIraDistributionsLayout.visibility = View.VISIBLE
                    lastPriorTaxPensionsAndAnnuitiesLayout.visibility = View.VISIBLE
                    lastPriorTaxSocialSecurityBenefitsLayout.visibility = View.VISIBLE
                }
            }
            documentsListItem!!.type!!.equals(Last_Year_Tax_Returns, true) -> {
                activityClickDocumentPhotoBinding.apply {
                    lastPriorTaxYearLayout.visibility = View.VISIBLE
                    lastPriorTaxWagesSalaryLayout.visibility = View.VISIBLE
                    lastPriorTaxExcemptInterestLayout.visibility = View.VISIBLE
                    lastPriorTaxQualifiedDividendsLayout.visibility = View.VISIBLE
                    lastPriorTaxIraDistributionsLayout.visibility = View.VISIBLE
                    lastPriorTaxPensionsAndAnnuitiesLayout.visibility = View.VISIBLE
                    lastPriorTaxSocialSecurityBenefitsLayout.visibility = View.VISIBLE
                }
            }
            else -> {
                hideLoading()
            }
        }


    }

    private fun editSSN(social_security_number: String?) {

        when {
            documentsListItem!!.type.equals(Social_Security_Card, true) -> {
                activityClickDocumentPhotoBinding.editSsn.setText(social_security_number)
                hideLoading()
            }
        }
        when {
            documentsListItem!!.type.equals(Co_Debtor_Social_Security_Card, true) -> {
                Log.e("ssn edit text set", "Yes")
                if (selectedIdentificationNo == "0") {
                    id_type_textview.text = "SSN: "
                } else {
                    id_type_textview.text = "ITIN: "
                }
                activityClickDocumentPhotoBinding.editSsn.setText(social_security_number)
                hideLoading()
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
        when {
            documentsListItem!!.type!!.contains("Auto_Loan") == true || documentsListItem!!.type!!.contains(
                "Other_Loan"
            ) == true -> {
//            documentsListItem!!.type.equals(
//                Current_Auto_Loan_Statement,
//                true
//            ) || documentsListItem!!.type.equals(
//                Current_Auto_Loan_Statement_1,
//                true
//            ) || documentsListItem!!.type.equals(Current_Auto_Loan_Statement_2, true)
//                    || documentsListItem!!.type.equals(
//                Current_Auto_Loan_Statement_3,
//                true
//            ) || documentsListItem!!.type.equals(Current_Auto_Loan_Statement_4, true) ||
//                    documentsListItem!!.type.equals(
//                        Current_Auto_Loan_Statement_5,
//                        true
//                    ) || documentsListItem!!.type.equals(Current_Auto_Loan_Statement_6, true) -> {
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
//            documentsListItem!!.type.equals(Current_Mortgage_Statement_1_1, true) -> {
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
        activityClickDocumentPhotoBinding.sampleDlImg.visibility = View.VISIBLE
    }

    private fun viewadded() {
        activityClickDocumentPhotoBinding.profileImage.visibility = View.GONE
        activityClickDocumentPhotoBinding.bottomDetails.visibility = View.GONE
        activityClickDocumentPhotoBinding.scanImg.visibility = View.VISIBLE
        activityClickDocumentPhotoBinding.addImage.visibility = View.VISIBLE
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
                            Log.e("this call for upload succeeded", "yes")
                            successAPI(response)
                        }

                        override fun onError(anError: ANError) {
                            hideLoading()
                            anError.message?.let { showToast(it) }
                        }
                    })
        }
//        if (documentsListItem!!.type == Current_Auto_Loan_Statement || documentsListItem!!.type == Current_Auto_Loan_Statement_1 || documentsListItem!!.type == Current_Auto_Loan_Statement_2 ||
//            documentsListItem!!.type == Current_Auto_Loan_Statement_3 || documentsListItem!!.type == Current_Auto_Loan_Statement_4 ||
//            documentsListItem!!.type == Current_Auto_Loan_Statement_5 || documentsListItem!!.type == Current_Auto_Loan_Statement_6
//        ) {
        if (documentsListItem!!.type!!.contains("Auto_Loan") || documentsListItem!!.type!!.contains(
                "Other_Loan"
            )
        ) {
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
        } else {

            if (editedSSN.length != 9)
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
                                Log.e("this call for upload succeeded 2", "yes")
                                successAPI(response)
                            }

                            override fun onError(anError: ANError) {
                                hideLoading()
                                anError.message?.let { showToast(it) }
                            }
                        })


        }

    }

    private fun successAPI(response: UpdateDocumentResponse?) {
        response?.let {
            if (response.status!!) {
                val mainIntent = Intent(this, GetDocumentsActivity::class.java)
                mainIntent.putExtra("documentsListItem", documentsListItem)
                startActivity(mainIntent)
                hideLoading()
                finishAffinity()
            } else {
                response.message?.let { it1 -> showToast(it1) }
                hideLoading()
            }
        }
    }

    fun buttonReadText(bitmap: Bitmap) {
        try {
            val textRecognizer = TextRecognizer.Builder(this).build()
            val frameImage = Frame.Builder().setBitmap(bitmap).build()
            val textBlockSparseArray: SparseArray<TextBlock> = textRecognizer.detect(frameImage)
            var stringImageText = ""
            for (i in 0 until textBlockSparseArray.size()) {
                val textBlock: TextBlock = textBlockSparseArray[textBlockSparseArray.keyAt(i)]
                stringImageText = stringImageText + " " + textBlock.getValue()
            }
            Log.e("scanedText", stringImageText)
        } catch (e: java.lang.Exception) {
            Log.e("scanedText", e.toString())
        }
    }

    private fun recognizeText(image: InputImage) {

        // [START get_detector_default]
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        // [END get_detector_default]

        // [START run_detector]
        val result = recognizer.process(image)
            .addOnSuccessListener { visionText ->
                processTextBlock(visionText)
                // Task completed successfully
                // [START_EXCLUDE]
                // [START get_text]
                for (block in visionText.textBlocks) {
                    val boundingBox = block.boundingBox
                    val cornerPoints = block.cornerPoints
                    val text = block.text
                    var textString = ""

                    for (line in block.lines) {
                        // ...
                        for (element in line.elements) {
                            textString = textString + element.text
                            Log.e("visionText", textString)

                            // ...
                        }
                    }
                }
                // [END get_text]
                // [END_EXCLUDE]
            }
            .addOnFailureListener { e ->
                // Task failed with an exception
                // ...
            }
        // [END run_detector]
    }

    private fun processTextBlock(result: Text) {
        // [START mlkit_process_text_block]
        val resultText = result.text
        for (block in result.textBlocks) {
            val blockText = block.text
            val blockCornerPoints = block.cornerPoints
            val blockFrame = block.boundingBox
            for (line in block.lines) {
                val lineText = line.text
                val lineCornerPoints = line.cornerPoints
                val lineFrame = line.boundingBox
                for (element in line.elements) {
                    val elementText = element.text
                    val elementCornerPoints = element.cornerPoints
                    val elementFrame = element.boundingBox
                }
            }
        }
        // [END mlkit_process_text_block]
    }

    fun getAccountNumberRegex(documentType: String): String {
        var patternText = ""
        if (documentType.equals("wells fargo") || documentType.equals("freedom mortgage") || documentType.equals(
                "selene®"
            ) || documentType.equals("newrez") || documentType.equals("usbank") || documentType.equals(
                "chase"
            ) || documentType.equals("mr. Cooper") || documentType.equals("carrington mortgage services") || documentType.equals(
                "specialized loan servicing"
            ) || documentType.equals("shellpoint mortgage servicing") || documentType.equals("rushmore loan") || documentType.equals(
                "roundpointmortgage"
            )
        ) {
            patternText = "[0-9]{10}"
        } else if (documentType.equals("pennymac loan services") || documentType.equals("loandepot") || documentType.equals(
                "carrington"
            )
        ) {
            patternText = "^[0-9]{10}$"
        } else if (documentType.equals("flagstar bank")) {
            patternText = "[0-9]{9}"
        } else if (documentType.equals("fay servicing") || documentType.equals("fayservicing")) {
            patternText = "^[0-9]{6}$"
        } else if (documentType.equals("bayview")) {
            patternText = "^[0-9]{6}$"
        } else if (documentType.equals("gregory funding")) {
            patternText = "[0-9]{6}-[0-9]{3}"
        } else if (documentType.equals("21st mortgage corporation")) {
            patternText = "[0-9]{6}-[0-9]{1}"
        }
        return patternText
    }

//    private fun getTextRecognizer(): TextRecognizer {
//        // [START mlkit_local_doc_recognizer]
//        return TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
//        // [END mlkit_local_doc_recognizer]
//    }
}