package com.bkassistant.scannerapp.model.documentslist

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class DocumentsList {
    @SerializedName("title")
    @Expose
    var title: String? = null

    @SerializedName("list")
    @Expose
    var list: List<DocumentListDatum>? = null
}