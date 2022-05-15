package com.bkassistant.scannerapp.model.getdldocuments

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

/**
 * Created by Maroof Ahmed Siddique
 * maroofahmedsiddique@gmail.com
 */
class GetDLDocumentData {
    @SerializedName("documents")
    @Expose
    var documents: List<GetDLDocument>? = null
}