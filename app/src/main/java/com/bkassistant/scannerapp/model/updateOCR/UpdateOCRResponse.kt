package com.bkassistant.scannerapp.model.updateOCR


import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class UpdateOCRResponse (

    @SerializedName("data")
    @Expose
    var data: UpdateOCRResponseData? = null,

    @SerializedName("message")
    @Expose
    var message: String = "",

    @SerializedName("status")
    @Expose
    var status: Boolean = false
)
