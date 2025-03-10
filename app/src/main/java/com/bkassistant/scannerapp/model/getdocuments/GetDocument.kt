package com.bkassistant.scannerapp.model.getdocuments

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class GetDocument : Serializable {

    @SerializedName("id")
    @Expose
    var id: Int? = null

    @SerializedName("image")
    @Expose
    var image: String? = null

    @SerializedName("vinNumber")
    @Expose
    var vinNumber: String? = null

    @SerializedName("display_date")
    @Expose
    var display_date: String? = null
}