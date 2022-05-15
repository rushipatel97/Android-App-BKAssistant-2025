package com.bkassistant.scannerapp.model.getdocuments

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class GetDocumentData {
    @SerializedName("documents")
    @Expose
    var documents: List<GetDocument>? = null
}