package com.bkassistant.scannerapp.model.autoloancompany

import com.bkassistant.scannerapp.model.documentslist.DocumentListDatum
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class AutoLoanCompanyResponse {
    @SerializedName("data")
    @Expose
    var data: List<AutoLoanCompanyResponseData>? = null

    @SerializedName("message")
    @Expose
    var message: String = ""

    @SerializedName("status")
    @Expose
    var status: Boolean = false
    }
