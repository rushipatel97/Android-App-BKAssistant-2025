package com.bkassistant.scannerapp.model.autoloancompany

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class AutoLoanCompanyResponseData{
    @SerializedName("value")
    var value: String? = ""

    @SerializedName("address")
    var address: String? = ""

    @SerializedName("city")
    var city: String? = ""

    @SerializedName("state")
    var state: String? = ""

    @SerializedName("zip")
    var zip: String? = ""

}