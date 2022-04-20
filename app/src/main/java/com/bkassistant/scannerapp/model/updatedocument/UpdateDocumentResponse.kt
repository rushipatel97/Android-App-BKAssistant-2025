package com.bkassistant.scannerapp.model.updatedocument

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class UpdateDocumentResponse {
    @SerializedName("data")
    @Expose
    var data: UpdateDocumentSubResponse? = null

    @SerializedName("message")
    @Expose
    var message: String? = null

    @SerializedName("status")
    @Expose
    var status: Boolean? = null

}