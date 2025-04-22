package com.bkassistant.scannerapp.model.documentslist

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class MarkNorOwnResponse : Serializable {
    @SerializedName("data")
    @Expose
    var data: Any? = null

    @SerializedName("message")
    @Expose
    var message: String = ""

    @SerializedName("status")
    @Expose
    var status: Boolean = false
}