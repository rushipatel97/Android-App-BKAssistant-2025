package com.bkassistant.scannerapp.model.documentslist

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class AutoLoanTypes : Serializable {
    /*@SerializedName("Current_Auto_Loan_Statement_1")
    @Expose
    val currentAutoLoanStatement1: String? = null

    @SerializedName("Current_Auto_Loan_Statement_2")
    @Expose
    val currentAutoLoanStatement2: String? = null

    @SerializedName("Current_Auto_Loan_Statement_3")
    @Expose
    val currentAutoLoanStatement3: String? = null

    @SerializedName("Current_Auto_Loan_Statement_4")
    @Expose
    val currentAutoLoanStatement4: String? = null

    @SerializedName("Other_Loan_Statement_1")
    @Expose
    val otherLoanStatement1: String? = null

    @SerializedName("Other_Loan_Statement_2")
    @Expose
    val otherLoanStatement2: String? = null*/

    @SerializedName("key")
    @Expose
    val key: String? = null

    @SerializedName("value")
    @Expose
    val value: String? = null
}