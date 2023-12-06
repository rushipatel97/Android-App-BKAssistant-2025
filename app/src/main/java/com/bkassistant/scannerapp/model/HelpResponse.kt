package com.bkassistant.scannerapp.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class HelpResponse {
    @SerializedName("bk_data")
    @Expose
    var bk_data: GenericResponse? = null

    @SerializedName("attorney_data")
    @Expose
    var attorney_data: GenericResponse? = null

    @SerializedName("message")
    @Expose
    var message: String = ""

    @SerializedName("status")
    @Expose
    var status: Boolean = false

}