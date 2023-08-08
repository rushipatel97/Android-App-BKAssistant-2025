package com.bkassistant.scannerapp.model.documentslist

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class TutorialVideoModel : Serializable  {
    @SerializedName("en")
    @Expose
     var en: String? = null

    @SerializedName("sp")
    @Expose
     var sp: String? = null
}