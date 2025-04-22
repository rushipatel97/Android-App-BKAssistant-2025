package com.bkassistant.scannerapp.model.documentslist

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class CategoryBasedListItem {
    @SerializedName("category_heading")
    @Expose
    val categoryHeading: String = ""

    @SerializedName("sub_heading")
    @Expose
    val subHeading: String = ""

    @SerializedName("list")
    @Expose
    val documentList: List<DocumentListDatum>? = null

}
