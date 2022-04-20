package com.bkassistant.scannerapp.model.deletedocument

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class DeleteDocumentResponse {
    @SerializedName("message")
    @Expose
    var message: String = ""

    @SerializedName("data")
    @Expose
    var data: Any? = null

    @SerializedName("status")
    @Expose
    var status: Boolean = false
}