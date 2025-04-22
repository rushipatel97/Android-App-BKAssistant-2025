package com.bkassistant.scannerapp.model.documentslist

import com.bkassistant.scannerapp.model.DebterPayCheckData
import com.bkassistant.scannerapp.pdf.SignDocument
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class DocumentsList {
    @SerializedName("title")
    @Expose
    var title: String? = null

    @SerializedName("payroll_login_link")
    @Expose
    var payroll_login_link: String = ""

    @SerializedName("sign_document")
    @Expose
    val signDocument: SignDocument? = null

    @SerializedName("list")
    @Expose
    var list: List<DocumentListDatum>? = null

    @SerializedName("not_own_document_types")
    @Expose
    var notOwnDocumentTypes: List<String>? = null

    @SerializedName("debtorPayCheckData")
    @Expose
    var debtorPayCheckData: List<DebterPayCheckData>? = null

    @SerializedName("auto_loan_companies")
    @Expose
    var auto_loan_companies: List<AutoLoanCompanyListData>? = null

    @SerializedName("mortgage_loan_companies")
    @Expose
    var mortgage_loan_companies: List<MortgageLoanCompanyListData>? = null

    @SerializedName("document_video")
    @Expose
    val document_video: TutorialVideoModel? = null

    @SerializedName("auto_loan_types")
    @Expose
//     val autoLoanTypes: AutoLoanTypes? = null
    val autoLoanTypes: java.util.ArrayList<AutoLoanTypes>? = null


    @SerializedName("category_based_list")
    @Expose
    val categoryBasedList: ArrayList<CategoryBasedListItem>? = null
}