package com.bkassistant.scannerapp.model.updatedocument

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class UpdateSettingsDocumentResponse {
    @SerializedName("data")
    @Expose
    var data: ArrayList<String> = ArrayList()

    @SerializedName("message")
    @Expose
    var message: String? = null

    @SerializedName("status")
    @Expose
    var status: Boolean? = null

}