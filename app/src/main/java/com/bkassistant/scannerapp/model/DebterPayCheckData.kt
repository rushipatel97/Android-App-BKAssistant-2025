package com.bkassistant.scannerapp.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class DebterPayCheckData : Serializable {


    @SerializedName("employer_name")
    @Expose
    var employer_name: String = ""

    @SerializedName("employer_pay_frequency")
    @Expose
    var employer_pay_frequency: String = ""

    @SerializedName("employer_id")
    @Expose
    var employer_id: Int? = null

    @SerializedName("pay_dates")
    @Expose
    var pay_dates: List<PayDates>? = null


}