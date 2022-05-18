package com.bkassistant.scannerapp.model.uploadDocuments

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
data class UploadFileResponse(
    @SerializedName("data")
    @Expose
    var data: String? = null,
    @SerializedName("message")
    @Expose
    var message: String = "",

    @SerializedName("status")
    @Expose
    var status: Boolean = false
)