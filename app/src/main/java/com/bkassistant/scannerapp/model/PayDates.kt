package com.bkassistant.scannerapp.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class PayDates : Serializable {


    @SerializedName("pay_date")
    @Expose
    var pay_date: String = ""

    @SerializedName("display_date")
    @Expose
    var display_date: String = ""

    @SerializedName("exists")
    @Expose
    var exists: Boolean=false



}