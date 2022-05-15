package com.bkassistant.scannerapp.model.getdldocuments

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class GetDLDocumentResponse {
    @SerializedName("data")
    @Expose
    var data: GetDLDocumentData? = null

    @SerializedName("message")
    @Expose
    var message: String = ""

    @SerializedName("status")
    @Expose
    var status: Boolean = false
}